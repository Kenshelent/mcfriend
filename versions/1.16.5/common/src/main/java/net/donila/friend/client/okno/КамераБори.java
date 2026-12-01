/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - ShaderProgram (1.17+) -> net.minecraft.client.gl.JsonEffectGlShader (1.16.5):
 *   getUniformOrDefault -> getUniformByNameOrDummy, addSampler -> bindSampler(String, IntSupplier),
 *   bind/unbind -> enable/disable, chunkOffset -> getUniformByName("ChunkOffset"),
 *   initializeUniforms -> ручная установка ModelViewMat/ProjMat/ScreenSize + GL-матрицы.
 *   Регистрация шейдера вынесена в fabric-обёртку (см. ОкноБориКлиент.register и поставитьШейдер).
 * - RenderSystem fixed-function: нет setShader, setProjectionMatrix, getModelViewStack, ShaderFog-методов;
 *   матрицы через matrixMode/pushMatrix/loadIdentity/multMatrix/popMatrix, туман через fogStart/fogEnd/fog.
 * - Tessellator/BufferBuilder 1.16.5: begin(int GLmode, VertexFormat), end() void, sortQuads(f,f,f),
 *   VertexBuffer(VertexFormat).upload(BufferBuilder).draw(Matrix4f, int); нет BuiltBuffer/BufferAllocator/VertexSorter.
 * - org.joml -> net.minecraft.util.math: perspective -> Matrix4f.viewboxMatrix(fovDeg,aspect,near,far),
 *   rotateX/rotateY -> Quaternion(Vec3f, deg, true), rotationYXZ -> hamiltonProduct.
 * - DiffuseLighting.disableForLevel(Matrix4f); ParticleManager.renderParticles(MatrixStack, Immediate, Lightmap, Camera, float).
 * - BlockPos.ofFloored -> new BlockPos(...); toCenterPos -> Vec3d.ofCenter; Random.create -> new Random.
 * - Biome.getPrecipitation() без аргумента (1.16.5); hasPrecipitation -> getPrecipitation() != NONE.
 * - FogShape.SPHERE (1.18+) -> линейный GL-туман + setupNvFogDistance (радиальный, если драйвер поддерживает).
 * - вДымке: покадровый fog-альфа-бленд шейдера не выражается в fixed-function — приближение линейным
 *   туманом fogEnd = 30*(1-доля) цветом фона (помечено как отклонение в отчёте).
 */
package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.okno.ОкноБориСостояние;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.JsonEffectGlShader;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import java.util.Random;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Quaternion;
import net.minecraft.util.math.Vec3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@ClientOnly
public final class КамераБори {
    static JsonEffectGlShader шейдер;
    static final float ВПОЛОБОРОТА = 40.0f;
    static final float НАКЛОН = 15.0f;
    static final float НАКЛОН_МИН = -10.0f;
    static final float НАКЛОН_МАКС = 80.0f;
    static final float ДАЛЬ = 4.2f;
    static final float ОБЗОР = 50.0f;
    static final float ТУМАН_ОТ = 22.0f;
    static final float ТУМАН_ДО = 30.0f;
    static final float ВЫРЕЗ = 1.25f;
    static final float ВЫРЕЗ_НЕ_ДОХОДЯ = 0.45f;
    static final float ВЫРЕЗ_ВЫШЕ_НОГ = 1.05f;
    static final float[] ЗЕМЛЯ;
    static final float ПОДСВЕТКА = 0.25f;
    static final int СВЕТ_БОРИ = 11;
    static final int СВЕТ_ВЕЩЕЙ = 9;
    static final int СВЕТ_СУЩЕСТВ = 9;
    private static final Identifier ДОЖДЬ;
    private static final Identifier СНЕГ;
    static final int ОСАДКИ_ВОКРУГ = 10;
    private static final float[] СТРУЙКА_X;
    private static final float[] СТРУЙКА_Z;
    static final long СТРОИТЬ_НС = 5000000L;
    static final float МЫШЬ_ВБОК = 240.0f;
    static final float МЫШЬ_ВВЕРХ = 120.0f;
    private static final float ГРАД = (float)Math.PI / 180;
    private static final Long2ObjectOpenHashMap<Сетка> СЕТКИ;
    private static Framebuffer картинка;
    private static Framebuffer маска;
    private static float база;
    private static float тянутоВбок;
    private static float тянутоВверх;
    private static boolean тянут;
    private static long было;
    private static float небо;
    private static float водаТиков;
    private static float водаОт;
    private static float водаДо;
    static final float ВОДА_ОТ = -8.0f;
    static final float ВОДА_ДО = 96.0f;
    private static final КамераЧастиц КАМЕРА_ЧАСТИЦ;

    private КамераБори() {
    }

    /*
     * Точка входа для fabric-обёртки: в 1.16.5 нет CoreShaderRegistrationCallback/SPI-хука шейдеров.
     * Обёртка создаёт new JsonEffectGlShader(resourceManager, "okno_mir") и зовёт этот сеттер.
     */
    public static void поставитьШейдер(JsonEffectGlShader программа) {
        шейдер = программа;
    }

    static boolean можно() {
        return шейдер != null;
    }

    static void взять() {
        тянут = true;
    }

    static void тянуть(double поШирине, double поВысоте) {
        тянутоВбок += (float)(поШирине * 240.0);
        тянутоВверх = MathHelper.clamp((float)(тянутоВверх + (float)(поВысоте * 120.0)), -25.0f, 65.0f);
    }

    static void отпустить() {
        тянут = false;
    }

    static void закрыть() {
        for (Сетка с : СЕТКИ.values()) {
            КамераБори.освободить(с);
        }
        СЕТКИ.clear();
        МирКопия.ОН.убранные.clear();
        if (картинка != null) {
            картинка.delete();
            картинка = null;
        }
        if (маска != null) {
            маска.delete();
            маска = null;
        }
        база = Float.NaN;
        небо = Float.NaN;
        водаТиков = 0.0f;
        водаДо = 0.0f;
        водаОт = 0.0f;
        тянутоВбок = 0.0f;
        тянутоВверх = 0.0f;
        тянут = false;
        было = 0L;
    }

    private static void освободить(Сетка с) {
        for (VertexBuffer vb : с.слои()) {
            if (vb == null) continue;
            vb.close();
        }
    }

    static void рисовать(MatrixStack g, LivingEntity кого, int x1, int y1, int x2, int y2, float доля) {
        float[] фон;
        MinecraftClient игра = MinecraftClient.getInstance();
        int w = x2 - x1;
        int h = y2 - y1;
        if (w <= 0 || h <= 0 || шейдер == null) {
            return;
        }
        long сейчас = Util.getMeasuringTimeMs();
        float dt = было == 0L ? 0.0f : Math.min(0.1f, (float)(сейчас - было) / 1000.0f);
        было = сейчас;
        Vec3d он = new Vec3d(MathHelper.lerp(доля, кого.prevX, кого.getX()), MathHelper.lerp(доля, кого.prevY, кого.getY()), MathHelper.lerp(доля, кого.prevZ, кого.getZ()));
        float цель = MathHelper.lerpAngleDegrees(доля, кого.prevBodyYaw, кого.bodyYaw) + 180.0f - 40.0f;
        float f = база = Float.isNaN(база) ? цель : база + MathHelper.wrapDegrees(цель - база) * (1.0f - (float)Math.exp(-dt / 0.5f));
        if (!тянут) {
            float тает = (float)Math.exp(-dt / 0.25f);
            тянутоВбок *= тает;
            тянутоВверх *= тает;
        }
        float поворот = база + тянутоВбок;
        float наклон = MathHelper.clamp(15.0f + тянутоВверх, -10.0f, 80.0f);
        Vec3d середина = он.add(0.0, (double)(кого.getHeight() * 0.55f), 0.0);
        Vec3d камера = середина.subtract(Vec3d.fromPolar(наклон, поворот).multiply(4.2f));
        КамераБори.строить(камера);
        ОкноБориСостояние с = ОкноБориScreen.состояние;
        float солнце = с == null ? 0.0f : с.солнце();
        float дождь = с == null ? 0.0f : с.дождь();
        float гроза = с == null ? 0.0f : с.гроза();
        МирКопия мир = МирКопия.ОН;
        int надГоловой = мир.getLightLevel(LightType.SKY, new BlockPos(он.x, он.y + (double)кого.getStandingEyeHeight(), он.z));
        небо = Float.isNaN(небо) ? (float)надГоловой : небо + ((float)надГоловой - небо) * (1.0f - (float)Math.exp(-dt / 0.6f));
        float[] вода = КамераБори.вода(мир, камера, dt);
        float[] fArray = фон = вода != null ? вода : КамераБори.фон(мир, он, солнце, дождь, гроза, небо / 15.0f);
        if (картинка == null) {
            картинка = new Framebuffer(w, h, true, MinecraftClient.IS_SYSTEM_MAC);
            маска = new Framebuffer(w, h, false, MinecraftClient.IS_SYSTEM_MAC);
        } else if (КамераБори.картинка.textureWidth != w || КамераБори.картинка.textureHeight != h) {
            картинка.resize(w, h, MinecraftClient.IS_SYSTEM_MAC);
            маска.resize(w, h, MinecraftClient.IS_SYSTEM_MAC);
        }
        картинка.setClearColor(фон[0], фон[1], фон[2], 1.0f);
        картинка.clear(MinecraftClient.IS_SYSTEM_MAC);
        картинка.beginWrite(true);
        Matrix4f проекция = Matrix4f.viewboxMatrix(ОБЗОР, (float)w / (float)h, 0.05f, 128.0f);
        Matrix4f вид = new Matrix4f();
        вид.multiply(new Quaternion(Vec3f.POSITIVE_X, наклон, true));
        вид.multiply(new Quaternion(Vec3f.POSITIVE_Y, поворот + 180.0f, true));
        КамераБори.мир(игра, проекция, вид, камера, середина, он, фон, солнце, дождь, гроза, w, h);
        КамераБори.вещиИБоря(игра, кого, проекция, вид, камера, середина, он, доля, поворот, наклон, фон);
        КамераБори.прозрачное(игра, проекция, вид, камера);
        КамераБори.частицы(игра, проекция, вид, камера, поворот, наклон, доля, фон);
        игра.getFramebuffer().beginWrite(true);
        КамераБори.вставить(g, игра, x1, y1, x2, y2);
    }

    private static float[] фон(МирКопия мир, Vec3d он, float солнце, float дождь, float гроза, float открыто) {
        float k;
        float серый;
        Biome место = мир.место(MathHelper.floor(он.x), MathHelper.floor(он.y), MathHelper.floor(он.z));
        int цвет = место != null ? место.getSkyColor() : 7907327;
        float яр = 0.18f + 0.82f * MathHelper.clamp(MathHelper.cos(солнце * ((float)Math.PI * 2)) * 2.0f + 0.5f, 0.0f, 1.0f);
        float r = (float)(цвет >> 16 & 0xFF) / 255.0f * яр;
        float g = (float)(цвет >> 8 & 0xFF) / 255.0f * яр;
        float b = (float)(цвет & 0xFF) / 255.0f * яр;
        if (дождь > 0.0f) {
            серый = (r * 0.3f + g * 0.59f + b * 0.11f) * 0.6f;
            k = 1.0f - дождь * 0.75f;
            r = r * k + серый * (1.0f - k);
            g = g * k + серый * (1.0f - k);
            b = b * k + серый * (1.0f - k);
        }
        if (гроза > 0.0f) {
            серый = (r * 0.3f + g * 0.59f + b * 0.11f) * 0.2f;
            k = 1.0f - гроза * 0.75f;
            r = r * k + серый * (1.0f - k);
            g = g * k + серый * (1.0f - k);
            b = b * k + серый * (1.0f - k);
        }
        float пещера = 0.035f;
        return new float[]{MathHelper.lerp(открыто, пещера, r), MathHelper.lerp(открыто, пещера, g), MathHelper.lerp(открыто, пещера * 1.25f, b)};
    }

    private static float[] вода(МирКопия мир, Vec3d камера, float dt) {
        BlockPos где = new BlockPos(камера);
        FluidState в = мир.getFluidState(где);
        boolean вВоде = в.isIn(FluidTags.WATER) && камера.y < (double)((float)где.getY() + в.getHeight((BlockView)мир, где));
        float тиков = dt * 20.0f;
        float f = водаТиков = вВоде ? Math.min(600.0f, водаТиков + тиков) : Math.max(0.0f, водаТиков - 10.0f * тиков);
        if (!вВоде) {
            водаДо = 0.0f;
            водаОт = 0.0f;
            return null;
        }
        float зрение = водаТиков >= 600.0f ? 1.0f : MathHelper.clamp(водаТиков / 100.0f, 0.0f, 1.0f) * 0.6f + (водаТиков < 100.0f ? 0.0f : MathHelper.clamp((водаТиков - 100.0f) / 500.0f, 0.0f, 1.0f)) * 0.39999998f;
        водаОт = -8.0f;
        водаДо = 96.0f * Math.max(0.25f, зрение);
        Biome место = мир.место(где.getX(), где.getY(), где.getZ());
        int цвет = место != null ? место.getWaterFogColor() : 329011;
        float r = (float)(цвет >> 16 & 0xFF) / 255.0f;
        float g = (float)(цвет >> 8 & 0xFF) / 255.0f;
        float b = (float)(цвет & 0xFF) / 255.0f;
        if (r > 0.0f && g > 0.0f && b > 0.0f) {
            float w = Math.min(1.0f / r, Math.min(1.0f / g, 1.0f / b));
            r = r * (1.0f - зрение) + r * w * зрение;
            g = g * (1.0f - зрение) + g * w * зрение;
            b = b * (1.0f - зрение) + b * w * зрение;
        }
        return new float[]{r, g, b};
    }

    private static float водаДоля(double отКамеры) {
        return водаДо > водаОт ? (float)КамераБори.зажать((отКамеры - (double)водаОт) / (double)(водаДо - водаОт), 0.0, 1.0) : 0.0f;
    }

    private static void строить(Vec3d камера) {
        МирКопия мир = МирКопия.ОН;
        for (long где : мир.убранные.toLongArray()) {
            Сетка с = (Сетка)СЕТКИ.remove(где);
            if (с == null) continue;
            КамераБори.освободить(с);
        }
        мир.убранные.clear();
        long начало = System.nanoTime();
        while (!мир.грязные.isEmpty() && System.nanoTime() - начало < 5000000L) {
            Сетка новая;
            long где = КамераБори.ближний(мир.грязные, камера);
            мир.грязные.remove(где);
            Сетка старая = (Сетка)СЕТКИ.remove(где);
            if (старая != null) {
                КамераБори.освободить(старая);
            }
            if ((новая = КамераБори.построить(мир, где, камера)) == null) continue;
            СЕТКИ.put(где, новая);
        }
    }

    private static long ближний(LongOpenHashSet какие, Vec3d камера) {
        long лучший = 0L;
        double ближе = Double.MAX_VALUE;
        LongIterator it = какие.iterator();
        while (it.hasNext()) {
            double dz;
            double dy;
            long где = it.nextLong();
            double dx = (double)(ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackX(где)) + 8) - камера.x;
            double d = dx * dx + (dy = (double)(ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackY(где)) + 8) - камера.y) * dy + (dz = (double)(ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackZ(где)) + 8) - камера.z) * dz;
            if (!(d < ближе)) continue;
            ближе = d;
            лучший = где;
        }
        return лучший;
    }

    /*
     * 1.16.5: BufferBuilder сам владеет памятью (нет BufferAllocator); begin(int, VertexFormat);
     * sortQuads(f,f,f) до end(); end() void; VertexBuffer(VertexFormat).upload(BufferBuilder).
     * Пустой слой даёт VertexBuffer с 0 вершин (draw — no-op), в 1.21 endNullable возвращал null.
     */
    private static Сетка построить(МирКопия мир, long где, Vec3d камера) {
        ChunkSection секция = мир.секция(где);
        if (секция == null || секция.isEmpty()) {
            return null;
        }
        MinecraftClient игра = MinecraftClient.getInstance();
        BlockRenderManager блоки = игра.getBlockRenderManager();
        List<RenderLayer> слои = RenderLayer.getBlockLayers();
        BufferBuilder[] строят = new BufferBuilder[слои.size()];
        MatrixStack поза = new MatrixStack();
        Random случай = new Random();
        int ox = ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackX(где));
        int oy = ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackY(где));
        int oz = ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackZ(где));
        BlockPos.Mutable p = new BlockPos.Mutable();
        ArrayList<BlockEntity> вещи = new ArrayList<BlockEntity>();
        BlockModelRenderer.enableBrightnessCache();
        try {
            for (int y = 0; y < 16; ++y) {
                for (int z = 0; z < 16; ++z) {
                    for (int x = 0; x < 16; ++x) {
                        BlockEntity вещь;
                        BlockRenderType форма;
                        BlockState блок = секция.getBlockState(x, y, z);
                        if (блок.isAir()) continue;
                        p.set(ox + x, oy + y, oz + z);
                        FluidState вода = блок.getFluidState();
                        if (!вода.isEmpty()) {
                            int i2 = КамераБори.слой(слои, RenderLayers.getFluidLayer(вода));
                            блоки.renderFluid(p, (BlockRenderView)мир, (VertexConsumer)КамераБори.строитель(строят, i2, слои), вода);
                        }
                        if ((форма = блок.getRenderType()) == BlockRenderType.MODEL) {
                            int слойБлока = КамераБори.слой(слои, RenderLayers.getBlockLayer(блок));
                            поза.push();
                            поза.translate((float)x, (float)y, (float)z);
                            блоки.renderBlock(блок, p, (BlockRenderView)мир, поза, (VertexConsumer)КамераБори.строитель(строят, слойБлока, слои), true, случай);
                            поза.pop();
                            continue;
                        }
                        if (форма != BlockRenderType.ENTITYBLOCK_ANIMATED || !(блок.getBlock() instanceof BlockEntityProvider) || (вещь = ((BlockEntityProvider)блок.getBlock()).createBlockEntity((BlockView)мир)) == null) continue;
                        вещь.setLocation((World)игра.world, p.toImmutable());
                        вещи.add(вещь);
                    }
                }
            }
        }
        finally {
            BlockModelRenderer.disableBrightnessCache();
        }
        VertexBuffer[] готово = new VertexBuffer[слои.size()];
        for (int i = 0; i < слои.size(); ++i) {
            if (строят[i] == null) continue;
            if (слои.get(i) == RenderLayer.getTranslucent()) {
                строят[i].sortQuads((float)(камера.x - (double)ox), (float)(камера.y - (double)oy), (float)(камера.z - (double)oz));
            }
            строят[i].end();
            VertexBuffer vb = new VertexBuffer(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL);
            vb.bind();
            vb.upload(строят[i]);
            готово[i] = vb;
        }
        VertexBuffer.unbind();
        return new Сетка(готово, вещи);
    }

    private static BufferBuilder строитель(BufferBuilder[] строят, int i, List<RenderLayer> слои) {
        if (строят[i] == null) {
            строят[i] = new BufferBuilder(слои.get(i).getExpectedBufferSize());
            строят[i].begin(GL11.GL_QUADS, VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL);
        }
        return строят[i];
    }

    private static int слой(List<RenderLayer> слои, RenderLayer какой) {
        int i = слои.indexOf(какой);
        return i < 0 ? 0 : i;
    }

    /*
     * 1.16.5 fixed-function: проекция/вид ставятся в GL-матрицы (шейдер может читать
     * gl_ModelViewProjectionMatrix) и дублируются в uniform ModelViewMat/ProjMat (стиль 1.21).
     * ChunkOffset остаётся uniform-ом (контракт шейдера okno_mir), vb.draw получает чистый вид.
     */
    private static void мир(MinecraftClient игра, Matrix4f проекция, Matrix4f вид, Vec3d камера, Vec3d середина, Vec3d он, float[] фон, float солнце, float дождь, float гроза, int w, int h) {
        int i;
        JsonEffectGlShader sh = шейдер;
        List<RenderLayer> слои = RenderLayer.getBlockLayers();
        float д = 1.0f - MathHelper.clamp(1.0f - (MathHelper.cos(солнце * ((float)Math.PI * 2)) * 2.0f + 0.2f), 0.0f, 1.0f);
        д *= 1.0f - дождь * 5.0f / 16.0f;
        float темнота = (д *= 1.0f - гроза * 5.0f / 16.0f) * 0.8f + 0.2f;
        float оттенок = MathHelper.lerp(0.35f, темнота, 1.0f);
        Vec3d к = середина.subtract(камера);
        sh.getUniformByNameOrDummy("SkyFactor").set(темнота * 0.95f + 0.05f);
        sh.getUniformByNameOrDummy("SkyTint").set(оттенок, оттенок, 1.0f);
        sh.getUniformByNameOrDummy("Gamma").set(1.0f);
        sh.getUniformByNameOrDummy("Lift").set(0.25f);
        sh.getUniformByNameOrDummy("CutTo").set((float)к.x, (float)к.y, (float)к.z);
        sh.getUniformByNameOrDummy("CutRadius").set(1.25f);
        sh.getUniformByNameOrDummy("CutEnd").set(1.0f - 0.45f / (float)к.length());
        sh.getUniformByNameOrDummy("CutFeet").set((float)(он.y - камера.y) + 1.05f);
        sh.getUniformByNameOrDummy("CapTint").set(ЗЕМЛЯ[0], ЗЕМЛЯ[1], ЗЕМЛЯ[2], 1.0f);
        sh.getUniformByNameOrDummy("MaskSize").set((float)w, (float)h);
        sh.getUniformByNameOrDummy("FogCenter").set((float)(он.x - камера.x), (float)(середина.y - камера.y), (float)(он.z - камера.z));
        sh.getUniformByNameOrDummy("FogFrom").set(22.0f);
        sh.getUniformByNameOrDummy("FogTo").set(30.0f);
        sh.getUniformByNameOrDummy("FogTint").set(фон[0], фон[1], фон[2], 1.0f);
        sh.getUniformByNameOrDummy("WaterFrom").set(водаОт);
        sh.getUniformByNameOrDummy("WaterTo").set(водаДо);
        RenderSystem.enableTexture();
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        int атлас = игра.getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE).getGlId();
        RenderSystem.bindTexture(атлас);
        sh.bindSampler("DiffuseSampler", () -> атлас);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        маска.setClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        маска.clear(MinecraftClient.IS_SYSTEM_MAC);
        маска.beginWrite(true);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(проекция);
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(вид);
        for (i = 0; i < слои.size(); ++i) {
            if (КамераБори.сквозь(слои.get(i))) continue;
            КамераБори.нарисовать(игра, sh, слои, i, 1.0f, атлас, проекция, вид, камера);
        }
        картинка.beginWrite(true);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(true);
        GL11.glCullFace(1028);
        КамераБори.нарисовать(игра, sh, слои, слои.indexOf(RenderLayer.getSolid()), 2.0f, маска.getColorAttachment(), проекция, вид, камера);
        GL11.glCullFace(1029);
        RenderSystem.disableBlend();
        for (i = 0; i < слои.size(); ++i) {
            if (КамераБори.сквозь(слои.get(i))) continue;
            КамераБори.нарисовать(игра, sh, слои, i, 0.0f, атлас, проекция, вид, камера);
        }
        VertexBuffer.unbind();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.popMatrix();
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.popMatrix();
    }

    private static void частицы(MinecraftClient игра, Matrix4f проекция, Matrix4f вид, Vec3d камера, float поворот, float наклон, float доля, float[] фон) {
        if (игра.world == null) {
            return;
        }
        картинка.beginWrite(true);
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(проекция);
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(вид);
        RenderSystem.setupNvFogDistance();
        RenderSystem.enableFog();
        RenderSystem.fogMode(GL11.GL_LINEAR);
        RenderSystem.fogStart(водаДо > водаОт ? водаОт : 26.2f);
        RenderSystem.fogEnd(водаДо > водаОт ? Math.min(водаДо, 34.2f) : 34.2f);
        RenderSystem.fog(GL11.GL_FOG_COLOR, фон[0], фон[1], фон[2], 1.0f);
        RenderSystem.enableDepthTest();
        КАМЕРА_ЧАСТИЦ.поставить(камера, поворот, наклон);
        try {
            MatrixStack поза = new MatrixStack();
            поза.multiply(КАМЕРА_ЧАСТИЦ.getRotation());
            VertexConsumerProvider.Immediate буфер = игра.getBufferBuilders().getEntityVertexConsumers();
            игра.particleManager.renderParticles(поза, буфер, игра.gameRenderer.getLightmapTextureManager(), КАМЕРА_ЧАСТИЦ, доля);
            буфер.draw();
        }
        finally {
            RenderSystem.matrixMode(GL11.GL_PROJECTION);
            RenderSystem.popMatrix();
            RenderSystem.matrixMode(GL11.GL_MODELVIEW);
            RenderSystem.popMatrix();
            RenderSystem.disableFog();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(true);
        }
    }

    private static void прозрачное(MinecraftClient игра, Matrix4f проекция, Matrix4f вид, Vec3d камера) {
        JsonEffectGlShader sh = шейдер;
        List<RenderLayer> слои = RenderLayer.getBlockLayers();
        картинка.beginWrite(true);
        RenderSystem.enableTexture();
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        int атлас = игра.getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE).getGlId();
        RenderSystem.bindTexture(атлас);
        sh.bindSampler("DiffuseSampler", () -> атлас);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(770, 771, 1, 771);
        sh.getUniformByNameOrDummy("CutRadius").set(0.0f);
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(проекция);
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(вид);
        for (int i = 0; i < слои.size(); ++i) {
            if (!КамераБори.сквозь(слои.get(i))) continue;
            КамераБори.нарисовать(игра, sh, слои, i, 0.0f, атлас, проекция, вид, камера);
        }
        sh.getUniformByNameOrDummy("CutRadius").set(1.25f);
        VertexBuffer.unbind();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.popMatrix();
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.popMatrix();
    }

    private static boolean сквозь(RenderLayer слой) {
        return слой == RenderLayer.getTranslucent() || слой == RenderLayer.getTripwire();
    }

    private static void нарисовать(MinecraftClient игра, JsonEffectGlShader sh, List<RenderLayer> слои, int i, float режим, int вМаске, Matrix4f проекция, Matrix4f вид, Vec3d камера) {
        if (i < 0) {
            return;
        }
        RenderLayer слой = слои.get(i);
        игра.getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE).setFilter(false, слой != RenderLayer.getCutout());
        sh.getUniformByNameOrDummy("ModelViewMat").set(вид);
        sh.getUniformByNameOrDummy("ProjMat").set(проекция);
        sh.getUniformByNameOrDummy("ScreenSize").set((float)игра.getWindow().getFramebufferWidth(), (float)игра.getWindow().getFramebufferHeight());
        sh.getUniformByNameOrDummy("ColorModulator").set(1.0f, 1.0f, 1.0f, 1.0f);
        sh.getUniformByNameOrDummy("AlphaCut").set(слой == RenderLayer.getCutoutMipped() ? 0.5f : (слой == RenderLayer.getCutout() || слой == RenderLayer.getTripwire() ? 0.1f : 0.0f));
        sh.getUniformByNameOrDummy("Mode").set(режим);
        sh.bindSampler("MaskSampler", () -> вМаске);
        sh.enable();
        GlUniform сдвиг = sh.getUniformByName("ChunkOffset");
        for (Long2ObjectMap.Entry<Сетка> е : СЕТКИ.long2ObjectEntrySet()) {
            VertexBuffer vb = е.getValue().слои()[i];
            if (vb == null) continue;
            long где = е.getLongKey();
            if (сдвиг != null) {
                сдвиг.set((float)((double)ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackX(где)) - камера.x), (float)((double)ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackY(где)) - камера.y), (float)((double)ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackZ(где)) - камера.z));
                сдвиг.upload();
            }
            vb.bind();
            VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL.startDrawing(0L);
            vb.draw(вид, GL11.GL_QUADS);
            VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL.endDrawing();
        }
        if (сдвиг != null) {
            сдвиг.set(0.0f, 0.0f, 0.0f);
        }
        sh.disable();
    }

    private static float дымка(Vec3d т, Vec3d камера, Vec3d он, Vec3d середина) {
        double dx = т.x - (он.x - камера.x);
        double dy = т.y - (середина.y - камера.y);
        double dz = т.z - (он.z - камера.z);
        double d = Math.max(Math.sqrt(dx * dx + dz * dz), Math.abs(dy));
        double q = КамераБори.зажать((d - 22.0) / 8.0, 0.0, 1.0);
        return Math.max((float)(q * q * (3.0 - 2.0 * q)), КамераБори.водаДоля(т.length()));
    }

    private static double зажать(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    /*
     * Отклонение (fixed-function): шейдер 1.21 смешивал цвет сущности с туманом по alpha=доля.
     * GL-туман не умеет постоянный фактор; приближение: fogEnd = 30*(1-доля), цвет фона — чем дальше
     * и больше доля, тем сильнее сущность уходит в фон.
     */
    private static void вДымке(VertexConsumerProvider.Immediate буфер, float доля, float[] фон, Runnable что) {
        if (доля <= 0.001f) {
            что.run();
            буфер.draw();
            return;
        }
        RenderSystem.enableFog();
        RenderSystem.fogMode(GL11.GL_LINEAR);
        RenderSystem.fogStart(0.0f);
        RenderSystem.fogEnd(Math.max(0.001f, 30.0f * (1.0f - доля)));
        RenderSystem.fog(GL11.GL_FOG_COLOR, фон[0], фон[1], фон[2], 1.0f);
        что.run();
        буфер.draw();
        RenderSystem.disableFog();
    }

    private static void вещиИБоря(MinecraftClient игра, LivingEntity кого, Matrix4f проекция, Matrix4f вид, Vec3d камера, Vec3d середина, Vec3d он, float доля, float поворот, float наклон, float[] фон) {
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(проекция);
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(вид);
        DiffuseLighting.disableForLevel(вид);
        VertexConsumerProvider.Immediate буфер = игра.getBufferBuilders().getEntityVertexConsumers();
        MatrixStack поза = new MatrixStack();
        МирКопия мир = МирКопия.ОН;
        Vec3d к = середина.subtract(камера);
        float ноги = (float)(он.y - камера.y);
        BlockEntityRenderDispatcher рисуетВещи = BlockEntityRenderDispatcher.INSTANCE;
        for (Сетка с : СЕТКИ.values()) {
            for (BlockEntity вещь : с.вещи()) {
                BlockEntityRenderer<BlockEntity> р = рисуетВещи.get(вещь);
                BlockPos p = вещь.getPos();
                float туман = КамераБори.дымка(Vec3d.ofCenter(p).subtract(камера), камера, он, середина);
                if (р == null || туман >= 0.999f || КамераБори.вырезано(Vec3d.ofCenter(p).subtract(камера), к, ноги)) continue;
                поза.push();
                поза.translate((double)p.getX() - камера.x, (double)p.getY() - камера.y, (double)p.getZ() - камера.z);
                КамераБори.вДымке(буфер, туман, фон, () -> {
                    try {
                        р.render(вещь, доля, поза, (VertexConsumerProvider)буфер, КамераБори.свет(мир, p, 9), OverlayTexture.DEFAULT_UV);
                    }
                    catch (RuntimeException runtimeException) {
                        // empty catch block
                    }
                });
                поза.pop();
            }
        }
        EntityRenderDispatcher рисуетСуществ = игра.getEntityRenderDispatcher();
        Quaternion поворотКамеры = new Quaternion(Vec3f.POSITIVE_Y, 180.0f - поворот, true);
        поворотКамеры.hamiltonProduct(new Quaternion(Vec3f.POSITIVE_X, -наклон, true));
        рисуетСуществ.setRotation(поворотКамеры);
        рисуетСуществ.setRenderShadows(false);
        for (Entity кто : СуществаВОкне.кого()) {
            Vec3d где = new Vec3d(MathHelper.lerp(доля, кто.prevX, кто.getX()), MathHelper.lerp(доля, кто.prevY, кто.getY()), MathHelper.lerp(доля, кто.prevZ, кто.getZ()));
            Vec3d серединаКто = где.add(0.0, (double)кто.getHeight() * 0.5, 0.0).subtract(камера);
            float туман = КамераБори.дымка(серединаКто, камера, он, середина);
            BlockPos ногиКто = new BlockPos(где.x, где.y + 0.1, где.z);
            if (туман >= 0.999f || КамераБори.вырезано(серединаКто, к, ноги) || мир.есть(ногиКто) && мир.getBlockState(ногиКто).isOpaqueFullCube((BlockView)мир, ногиКто)) continue;
            int светКто = КамераБори.свет(мир, new BlockPos(где.x, где.y + (double)кто.getStandingEyeHeight(), где.z), 9);
            КамераБори.вДымке(буфер, туман, фон, () -> {
                try {
                    RenderSystem.runAsFancy(() -> рисуетСуществ.render(кто, где.x - камера.x, где.y - камера.y, где.z - камера.z, MathHelper.lerp(доля, кто.prevYaw, кто.yaw), доля, поза, (VertexConsumerProvider)буфер, светКто));
                }
                catch (RuntimeException runtimeException) {
                    // empty catch block
                }
            });
        }
        int свет = КамераБори.свет(мир, new BlockPos(он.x, он.y + (double)кого.getStandingEyeHeight(), он.z), 11);
        RenderSystem.runAsFancy(() -> рисуетСуществ.render((Entity)кого, он.x - камера.x, он.y - камера.y, он.z - камера.z, MathHelper.lerp(доля, кого.prevYaw, кого.yaw), доля, поза, (VertexConsumerProvider)буфер, свет));
        буфер.draw();
        рисуетСуществ.setRenderShadows(true);
        КамераБори.осадки(игра, мир, камера, доля);
        DiffuseLighting.enableGuiDepthLighting();
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.popMatrix();
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.popMatrix();
    }

    private static void осадки(MinecraftClient игра, МирКопия мир, Vec3d камера, float доля) {
        float сила;
        ОкноБориСостояние с = ОкноБориScreen.состояние;
        float f = сила = с == null ? 0.0f : с.дождь();
        if (сила <= 0.0f) {
            return;
        }
        игра.gameRenderer.getLightmapTextureManager().enable();
        int i = MathHelper.floor(камера.x);
        int j = MathHelper.floor(камера.y);
        int k = MathHelper.floor(камера.z);
        int l = 10;
        int m = -1;
        long тики = Util.getMeasuringTimeMs() / 50L;
        float g = (float)тики + доля;
        Tessellator т = Tessellator.getInstance();
        BufferBuilder б = null;
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableTexture();
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int n = k - l; n <= k + l; ++n) {
            for (int o = i - l; o <= i + l; ++o) {
                Biome место = мир.место(o, j, n);
                int q = мир.верх(o, n);
                if (место == null || место.getPrecipitation() == Biome.Precipitation.NONE || q == Integer.MIN_VALUE) continue;
                int по = (n - k + 16) * 32 + o - i + 16;
                double d = (double)СТРУЙКА_X[по] * 0.5;
                double e = (double)СТРУЙКА_Z[по] * 0.5;
                int r = Math.max(j - l, q);
                int s = Math.max(j + l, q);
                int t = Math.max(q, j);
                if (r == s) continue;
                Random случай = new Random((long)(o * o * 3121 + o * 45238971 ^ n * n * 418711 + n * 13761));
                p.set(o, r, n);
                Biome.Precipitation что = место.getPrecipitation();
                float x1 = (float)((double)o - камера.x - d + 0.5);
                float z1 = (float)((double)n - камера.z - e + 0.5);
                float x2 = (float)((double)o - камера.x + d + 0.5);
                float z2 = (float)((double)n - камера.z + e + 0.5);
                float верх = (float)((double)s - камера.y);
                float низ = (float)((double)r - камера.y);
                double dx = (double)o + 0.5 - камера.x;
                double dz = (double)n + 0.5 - камера.z;
                float даль = (float)Math.sqrt(dx * dx + dz * dz) / (float)l;
                p.set(o, t, n);
                int свет = WorldRenderer.getLightmapCoordinates((BlockRenderView)мир, p);
                if (что == Biome.Precipitation.RAIN) {
                    if (m != 0) {
                        if (m >= 0) {
                            т.draw();
                        }
                        m = 0;
                        игра.getTextureManager().bindTexture(ДОЖДЬ);
                        б = т.getBuffer();
                        б.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE_COLOR_LIGHT);
                    }
                    int u = (int)(тики & 0x1FFFFL);
                    int v = o * o * 3121 + o * 45238971 + n * n * 418711 + n * 13761 & 0xFF;
                    float h = 3.0f + случай.nextFloat();
                    float сдвиг = -((float)(u + v) + доля) / 32.0f * h % 32.0f;
                    float а = ((1.0f - даль * даль) * 0.5f + 0.5f) * сила;
                    б.vertex(x1, верх, z1).texture(0.0f, (float)r * 0.25f + сдвиг).color(1.0f, 1.0f, 1.0f, а).light(свет);
                    б.vertex(x2, верх, z2).texture(1.0f, (float)r * 0.25f + сдвиг).color(1.0f, 1.0f, 1.0f, а).light(свет);
                    б.vertex(x2, низ, z2).texture(1.0f, (float)s * 0.25f + сдвиг).color(1.0f, 1.0f, 1.0f, а).light(свет);
                    б.vertex(x1, низ, z1).texture(0.0f, (float)s * 0.25f + сдвиг).color(1.0f, 1.0f, 1.0f, а).light(свет);
                    continue;
                }
                if (что != Biome.Precipitation.SNOW) continue;
                if (m != 1) {
                    if (m >= 0) {
                        т.draw();
                    }
                    m = 1;
                    игра.getTextureManager().bindTexture(СНЕГ);
                    б = т.getBuffer();
                    б.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE_COLOR_LIGHT);
                }
                float падает = -((float)(тики & 0x1FFL) + доля) / 512.0f;
                float вбок = (float)(случай.nextDouble() + (double)g * 0.01 * (double)((float)случай.nextGaussian()));
                float вниз = (float)(случай.nextDouble() + (double)(g * (float)случай.nextGaussian()) * 0.001);
                float а = ((1.0f - даль * даль) * 0.3f + 0.5f) * сила;
                int небо = ((свет >> 16 & 0xFFFF) * 3 + 240) / 4;
                int факел = ((свет & 0xFFFF) * 3 + 240) / 4;
                б.vertex(x1, верх, z1).texture(0.0f + вбок, (float)r * 0.25f + падает + вниз).color(1.0f, 1.0f, 1.0f, а).light(факел, небо);
                б.vertex(x2, верх, z2).texture(1.0f + вбок, (float)r * 0.25f + падает + вниз).color(1.0f, 1.0f, 1.0f, а).light(факел, небо);
                б.vertex(x2, низ, z2).texture(1.0f + вбок, (float)s * 0.25f + падает + вниз).color(1.0f, 1.0f, 1.0f, а).light(факел, небо);
                б.vertex(x1, низ, z1).texture(0.0f + вбок, (float)s * 0.25f + падает + вниз).color(1.0f, 1.0f, 1.0f, а).light(факел, небо);
            }
        }
        if (m >= 0) {
            т.draw();
        }
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        игра.gameRenderer.getLightmapTextureManager().disable();
    }

    private static int свет(МирКопия мир, BlockPos p, int неТемнее) {
        return LightmapTextureManager.pack(Math.max(мир.getLightLevel(LightType.BLOCK, p), неТемнее), мир.getLightLevel(LightType.SKY, p));
    }

    private static boolean вырезано(Vec3d т, Vec3d к, float ноги) {
        double l2 = к.lengthSquared();
        if (l2 < 1.0E-4 || т.y <= (double)(ноги + 1.05f)) {
            return false;
        }
        double t = т.dotProduct(к) / l2;
        return t > 0.0 && t < 1.0 - (double)0.45f / Math.sqrt(l2) && т.distanceTo(к.multiply(t)) < 1.25;
    }

    private static void вставить(MatrixStack g, MinecraftClient игра, int x1, int y1, int x2, int y2) {
        float gs = (float)игра.getWindow().getScaleFactor();
        float ax = (float)x1 / gs;
        float ay = (float)y1 / gs;
        float bx = (float)x2 / gs;
        float by = (float)y2 / gs;
        Matrix4f m = g.peek().getModel();
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.enableTexture();
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        RenderSystem.bindTexture(картинка.getColorAttachment());
        RenderSystem.color4f(1.0f, 1.0f, 1.0f, 1.0f);
        BufferBuilder б = Tessellator.getInstance().getBuffer();
        б.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE);
        б.vertex(m, ax, ay, 0.0f).texture(0.0f, 1.0f);
        б.vertex(m, ax, by, 0.0f).texture(0.0f, 0.0f);
        б.vertex(m, bx, by, 0.0f).texture(1.0f, 0.0f);
        б.vertex(m, bx, ay, 0.0f).texture(1.0f, 1.0f);
        б.end();
        BufferRenderer.draw(б);
        RenderSystem.enableDepthTest();
    }

    static {
        ЗЕМЛЯ = new float[]{0.07f, 0.06f, 0.055f};
        ДОЖДЬ = new Identifier("textures/environment/rain.png");
        СНЕГ = new Identifier("textures/environment/snow.png");
        СТРУЙКА_X = new float[1024];
        СТРУЙКА_Z = new float[1024];
        for (int i = 0; i < 32; ++i) {
            for (int j = 0; j < 32; ++j) {
                float f = j - 16;
                float g = i - 16;
                float h = MathHelper.sqrt(f * f + g * g);
                КамераБори.СТРУЙКА_X[i << 5 | j] = -g / h;
                КамераБори.СТРУЙКА_Z[i << 5 | j] = f / h;
            }
        }
        СЕТКИ = new Long2ObjectOpenHashMap();
        база = Float.NaN;
        небо = Float.NaN;
        КАМЕРА_ЧАСТИЦ = new КамераЧастиц();
    }

    @ClientOnly
    private record Сетка(VertexBuffer[] слои, List<BlockEntity> вещи) {
    }

    @ClientOnly
    private static final class КамераЧастиц
    extends Camera {
        private КамераЧастиц() {
        }

        void поставить(Vec3d где, float поворот, float наклон) {
            this.setPos(где);
            this.setRotation(поворот, наклон);
        }
    }
}
