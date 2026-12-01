/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn):
 * - Screen+ScreenHandlerProvider -> HandledScreen<ОкноБори> (SPI registerMenuScreen требует HandledScreen);
 *   render полностью переопределён (слоты/фон HandledScreen не рисуются, как в оригинале),
 *   mouseClicked/mouseDragged/mouseReleased не зовут super (в оригинале super = Screen без детей),
 *   tick/removed без super (HandledScreen добавил бы проверку смерти и handler.close).
 * - DrawContext -> MatrixStack + DrawableHelper/TextRenderer/ItemRenderer; drawGuiTexture -> drawTexture;
 *   drawBorder -> 4 fill; drawItemTooltip -> Screen.renderTooltip; drawSprite есть в 1.16.5 (javap).
 * - shouldPause -> isPauseScreen; close -> onClose; inventoryKey -> keyInventory;
 *   ScreenHandler.onClosed (1.21) -> close(PlayerEntity) (1.16.5, javap).
 * - InventoryScreen.drawEntity: 1.16.5 6-арг (центрX, низY, размер, mouseX-центрX, mouseY-низY, entity).
 * - SoundEvents.BLOCK_VAULT_* (1.21) -> BLOCK_CHEST_OPEN/CLOSE (ближайший аналог в 1.16.5).
 * - Иконки сердца/еды: 1.21 hud-спрайты -> регионы GUI_ICONS_TEXTURE (52,0)/(52,27) 9x9 -> 18x18.
 * - Identifier текстур: 1.16.5 bindTexture сам добавляет textures/ и .png.
 */
package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;

import net.minecraft.text.LiteralText;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayDeque;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.okno.КуклаБори;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориФигура;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.ЖелезныеВещи;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.World;
import net.minecraft.util.math.Matrix4f;
import org.lwjgl.opengl.GL11;

@ClientOnly
public final class ОкноБориScreen
extends HandledScreen<ОкноБори> {
    static volatile ОкноБориСостояние состояние;
    private static КуклаБори кукла;
    private static int куклаЧья;
    private static final ArrayDeque<ОкноБориФигура> ждутКукле;
    static final int КУКЛЕ_ЗАПАС = 3;
    private static final int ШИР = 370;
    private static final int ВЫС = 244;
    private static final int КАРТ_Ш = 374;
    private static final int КАРТ_В = 253;
    private static final Identifier РАМКА;
    private static final Identifier ТАБЛИЧКА;
    private static final int ТАБЛ_Ш = 84;
    private static final int ТАБЛ_В = 26;
    private static final int ТАБЛ_X = 143;
    private static final int РАМКА_Ш = 374;
    private static final int РАМКА_В = 248;
    private static final int ПОЛОСА = 12;
    private static final int ПОЛОСА_НИЗ = 13;
    private static final int УГОЛОК = 26;
    private static final int ШАГ_РИСУНКА = 16;
    private static final int ЦX = 185;
    private static final int ЦY = 122;
    private static final int СЖАТО = 14;
    private static final double ФОН_МС = 150.0;
    private static final double УГОЛКИ_МС = 160.0;
    private static final double ПЕРЕЛЁТ = 1.4;
    private static final double ТАБЛ_С = 125.0;
    private static final double ТАБЛ_МС = 210.0;
    private static final double ВНУТРИ_С = 165.0;
    private static final double ВНУТРИ_МС = 150.0;
    private static final double УПРУГОСТЬ = 1.25;
    private static final double ПЕРИОД = 0.8;
    private static final double КОНЕЦ;
    private static final int ТЁМНЫЙ = -15527149;
    private static final long НАЧАТЬ = Long.MIN_VALUE;
    private long откр = Long.MIN_VALUE;
    private long закр = -1L;
    private double закрОт;
    private boolean звукТаблички;
    private Framebuffer резкий;
    private static final Identifier СЕРДЦЕ;
    private static final Identifier ЕДА;
    private static final Identifier МОЛНИЯ;
    private static final int БРОНЯ_X = 17;
    private static final int БРОНЯ_Y = 30;
    private static final int БРОНЯ_Я = 32;
    private static final int БРОНЯ_ШАГ = 38;
    private static final int БОРЯ_X1 = 53;
    private static final int БОРЯ_Y1 = 30;
    private static final int БОРЯ_X2 = 197;
    private static final int БОРЯ_Y2 = 176;
    private static final int ИНСТР_X = 17;
    private static final int ИНСТР_Y = 184;
    private static final int ИНСТР_Я = 22;
    private static final int ЩИТ_X = 175;
    private static final int П_X1 = 203;
    private static final int П_X2 = 353;
    private static final int ГДЕ_Y1 = 30;
    private static final int ГДЕ_Y2 = 58;
    private static final int ДЕЛО_Y1 = 62;
    private static final int ДЕЛО_Y2 = 104;
    private static final int ПОЛОСЫ_Y1 = 108;
    private static final int ПОЛОСЫ_Y2 = 170;
    private static final int НУЖНО_Y1 = 174;
    private static final int НУЖНО_Y2 = 206;
    private static final int ЧАСТЕЙ = 10;
    private static final int ЧАСТЬ = 12;
    private static final int ПОДПИСЬ = -4934476;
    private static final int БЕЛЫЙ = -1;
    private static final int РУКА = -1522361;
    private static final Identifier[] СИЛУЭТ;
    private final ОкноБори menu;
    private float k = 1.0f;
    private float x0;
    private float y0;
    private boolean тянем;

    static void фигура(ОкноБориФигура ф) {
        MinecraftClient игра = MinecraftClient.getInstance();
        if (игра.world == null || !(игра.currentScreen instanceof ОкноБориScreen)) {
            return;
        }
        if (кукла == null || кукла.getEntityWorld() != игра.world || куклаЧья != ф.боря()) {
            кукла = new КуклаБори((World)игра.world);
            куклаЧья = ф.боря();
        }
        ждутКукле.add(ф);
        while (ждутКукле.size() > 3) {
            ждутКукле.poll();
        }
    }

    static void забытьКуклу() {
        ждутКукле.clear();
    }

    public ОкноБориScreen(ОкноБори menu, PlayerInventory твой, Text title) {
        super(menu, твой, title);
        this.menu = menu;
        МирКопия.ОН.очистить();
        СуществаВОкне.очистить();
    }

    @Override
    public ОкноБори getScreenHandler() {
        return this.menu;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /* HandledScreen требует abstract drawBackground; render переопределён целиком и не зовёт его. */
    @Override
    protected void drawBackground(MatrixStack g, float delta, int mouseX, int mouseY) {
    }

    private void раскладка() {
        Window окно = this.client.getWindow();
        int p = (int)Math.max(1.0, Math.floor(Math.min(0.6 * (double)окно.getFramebufferWidth() / 370.0, 0.75 * (double)окно.getFramebufferHeight() / 244.0)));
        double gs = окно.getScaleFactor();
        this.k = (float)((double)p / gs);
        this.x0 = (float)(Math.floor((double)(окно.getFramebufferWidth() - 370 * p) / 2.0) / gs);
        this.y0 = (float)(Math.floor((double)(окно.getFramebufferHeight() - 244 * p) / 2.0 + (double)(3 * p)) / gs);
    }

    @Override
    public void render(MatrixStack g, int mouseX, int mouseY, float delta) {
        double t = this.миг();
        if (this.закр >= 0L && t <= 0.0) {
            return;
        }
        this.фон(g, mouseX, mouseY, delta, ОкноБориScreen.плавно(ОкноБориScreen.зажать(t / 150.0, 0.0, 1.0)));
        this.раскладка();
        ОкноБориСостояние с = состояние;
        boolean раскрыта = t >= 160.0;
        MatrixStack pose = g;
        pose.push();
        pose.translate(this.x0, this.y0, 0.0f);
        pose.scale(this.k, this.k, 1.0f);
        RenderSystem.enableBlend();
        if (раскрыта) {
            this.текстура(g, РАМКА, -2, -7, 0.0f, 0.0f, 374, 253, 374, 253);
            this.ящик(g, 53, 30, 197, 176);
            this.броня(g);
            this.инструменты(g, с);
            this.справа(g, с);
        } else {
            this.рамка(g, t);
        }
        pose.pop();
        if (раскрыта) {
            this.боря(g, с, mouseX, mouseY);
            double а = 1.0 - ОкноБориScreen.плавно(ОкноБориScreen.зажать((t - 165.0) / 150.0, 0.0, 1.0));
            if (а > 0.002) {
                pose.push();
                pose.translate(this.x0, this.y0, 400.0f);
                pose.scale(this.k, this.k, 1.0f);
                DrawableHelper.fill(g, 10, 10, 360, 233, (int)Math.round(а * 255.0) << 24 | 0x131313);
                pose.pop();
            }
        }
        this.табличка(g, t);
        if (t >= КОНЕЦ && this.закр < 0L) {
            this.подсказка(g, mouseX, mouseY);
        }
    }

    /* 1.16.5: bindTexture + DrawableHelper.drawTexture вместо DrawContext.drawTexture(Identifier,...). */
    private void текстура(MatrixStack g, Identifier id, int x, int y, float u, float v, int w, int h, int texW, int texH) {
        this.client.getTextureManager().bindTexture(id);
        DrawableHelper.drawTexture(g, x, y, u, v, w, h, texW, texH);
    }

    /*
     * 1.16.5: drawGuiTexture(спрайт/файл) -> регионы icons.png (сердце/еда) или файл МОЛНИЯ 9x9.
     * СЕРДЦЕ/ЕДА оставлены маркерами как в оригинале; МОЛНИЯ — модовый файл 9x9 -> 18x18.
     */
    private void значок(MatrixStack g, Identifier id, int x, int y, int w, int h) {
        // Спрайт источника — 9x9. Рисуем ровно 9x9 в текстурных координатах и растягиваем
        // матрицей до w x h: иначе drawTexture(w,h,...) захватывает соседние спрайты из
        // icons.png (розовая каша) и тайлит 9x9-молнию.
        g.push();
        g.translate((double)x, (double)y, 0.0);
        g.scale((float)w / 9.0f, (float)h / 9.0f, 1.0f);
        if (id == МОЛНИЯ) {
            this.client.getTextureManager().bindTexture(МОЛНИЯ);
            DrawableHelper.drawTexture(g, 0, 0, 0.0f, 0.0f, 9, 9, 9, 9);
        } else if (id == СЕРДЦЕ) {
            this.client.getTextureManager().bindTexture(DrawableHelper.GUI_ICONS_TEXTURE);
            DrawableHelper.drawTexture(g, 0, 0, 52.0f, 0.0f, 9, 9, 256, 256);
        } else {
            this.client.getTextureManager().bindTexture(DrawableHelper.GUI_ICONS_TEXTURE);
            DrawableHelper.drawTexture(g, 0, 0, 52.0f, 27.0f, 9, 9, 256, 256);
        }
        g.pop();
    }

    private double миг() {
        long сейчас = Util.getMeasuringTimeMs();
        if (this.откр == Long.MIN_VALUE) {
            this.откр = сейчас;
            ОкноБориScreen.звук(SoundEvents.BLOCK_CHEST_OPEN, 0.25, 1.0);
        }
        double t = Math.min((double)(сейчас - this.откр), КОНЕЦ);
        if (this.закр >= 0L) {
            return Math.max(0.0, this.закрОт - (double)(сейчас - this.закр));
        }
        if (!this.звукТаблички && t >= 125.0) {
            this.звукТаблички = true;
            ОкноБориScreen.звук(SoundEvents.ENTITY_ITEM_PICKUP, 0.15, 0.8);
        }
        return t;
    }

    private static void звук(SoundEvent з, double громкость, double высота) {
        MinecraftClient.getInstance().getSoundManager().play((SoundInstance)PositionedSoundInstance.master((SoundEvent)з, (float)высота, (float)громкость));
    }

    static double зажать(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    private static double плавно(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static double сПерелётом(double t, double c1) {
        double c3 = c1 + 1.0;
        return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
    }

    private static double упруго(double t, double a, double п) {
        if (t <= 0.0) {
            return 0.0;
        }
        if (t >= 1.0) {
            return 1.0;
        }
        a = Math.max(1.0, a);
        double s = п / (Math.PI * 2) * Math.asin(1.0 / a);
        return a * Math.pow(2.0, -10.0 * t) * Math.sin((t - s) * 2.0 * Math.PI / п) + 1.0;
    }

    private static double ход(double t, double t0, double t1) {
        double p = ОкноБориScreen.зажать((t - t0) / Math.max(1.0, t1 - t0), 0.0, 1.0);
        return p >= 1.0 ? 1.0 : ОкноБориScreen.сПерелётом(p, 1.4);
    }

    private static int[] размер(double t) {
        double ex = ОкноБориScreen.ход(t, 0.0, 96.0);
        double ey = ОкноБориScreen.ход(t, 64.0, 160.0);
        return new int[]{(int)Math.round(14.0 + 173.0 * ex), (int)Math.round(14.0 + 110.0 * ey)};
    }

    private void рамка(MatrixStack g, double t) {
        int[] пол = ОкноБориScreen.размер(t);
        int x = 185 - пол[0];
        int y = 122 - пол[1];
        int w = 2 * пол[0];
        int h = 2 * пол[1];
        if (w > 24 && h > 25) {
            DrawableHelper.fill(g, x + 12, y + 12, x + w - 12, y + h - 13, -15527149);
        }
        this.вдоль(g, x, y, w, 5, 12);
        this.вдоль(g, x, y + h - 13, w, 240, 13);
        this.поперёк(g, x, y, h, 0, 12);
        this.поперёк(g, x + w - 12, y, h, 362, 12);
        this.текстура(g, РАМКА, x, y, 0.0f, 5.0f, 26, 26, 374, 253);
        this.текстура(g, РАМКА, x + w - 26, y, 348.0f, 5.0f, 26, 26, 374, 253);
        this.текстура(g, РАМКА, x, y + h - 26, 0.0f, 227.0f, 26, 26, 374, 253);
        this.текстура(g, РАМКА, x + w - 26, y + h - 26, 348.0f, 227.0f, 26, 26, 374, 253);
    }

    private void вдоль(MatrixStack g, int x, int y, int w, int v, int tt) {
        int n;
        for (int d = x; d < x + w; d += n) {
            int s;
            for (s = d + 2; s < 26; s += 16) {
            }
            while (s >= 348) {
                s -= 16;
            }
            n = Math.min(x + w - d, 348 - s);
            this.текстура(g, РАМКА, d, y, (float)s, (float)v, n, tt, 374, 253);
        }
    }

    private void поперёк(MatrixStack g, int x, int y, int h, int u, int tt) {
        int n;
        for (int d = y; d < y + h; d += n) {
            int s;
            for (s = d + 7; s < 31; s += 16) {
            }
            while (s >= 227) {
                s -= 16;
            }
            n = Math.min(y + h - d, 227 - s);
            this.текстура(g, РАМКА, x, d, (float)u, (float)s, tt, n, 374, 253);
        }
    }

    private void табличка(MatrixStack g, double t) {
        double м;
        double pt = (t - 125.0) / 210.0;
        if (pt <= 0.0) {
            return;
        }
        double d = м = pt >= 1.0 ? 1.0 : ОкноБориScreen.упруго(pt, 1.25, 0.8);
        if (Math.abs(м - 1.0) < 0.005) {
            м = 1.0;
        }
        if (м <= 0.001) {
            return;
        }
        int верх = t >= 160.0 ? -2 : 122 - ОкноБориScreen.размер(t)[1];
        int тy = верх - 5;
        MatrixStack pose = g;
        pose.push();
        pose.translate(this.x0, this.y0, 500.0f);
        pose.scale(this.k, this.k, 1.0f);
        RenderSystem.enableBlend();
        if (м == 1.0) {
            this.текстура(g, ТАБЛИЧКА, 143, тy, 0.0f, 0.0f, 84, 26, 84, 26);
        } else {
            pose.translate(185.0, (double)тy + 13.0, 0.0);
            pose.scale((float)м, (float)м, 1.0f);
            this.текстура(g, ТАБЛИЧКА, -42, -13, 0.0f, 0.0f, 84, 26, 84, 26);
        }
        pose.pop();
    }

    private void фон(MatrixStack g, int mouseX, int mouseY, float доля, double аф) {
        boolean таять;
        Framebuffer мир = this.client.getFramebuffer();
        boolean bl = таять = аф < 1.0;
        if (таять) {
            if (this.резкий == null || this.резкий.textureWidth != мир.textureWidth || this.резкий.textureHeight != мир.textureHeight) {
                if (this.резкий != null) {
                    this.резкий.delete();
                }
                this.резкий = new Framebuffer(мир.textureWidth, мир.textureHeight, false, MinecraftClient.IS_SYSTEM_MAC);
            }
            GlStateManager.bindFramebuffer(36008, мир.fbo);
            GlStateManager.bindFramebuffer(36009, this.резкий.fbo);
            GlStateManager.blitFramebuffer(0, 0, мир.textureWidth, мир.textureHeight, 0, 0, мир.textureWidth, мир.textureHeight, 16384, 9728);
            this.резкий.beginWrite(false);
            RenderSystem.colorMask(false, false, false, true);
            RenderSystem.clearColor(0.0f, 0.0f, 0.0f, 1.0f);
            RenderSystem.clear(16384, MinecraftClient.IS_SYSTEM_MAC);
            RenderSystem.colorMask(true, true, true, true);
            мир.beginWrite(false);
        } else if (this.резкий != null) {
            this.резкий.delete();
            this.резкий = null;
        }
        this.renderBackground(g);
        if (таять) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableTexture();
            RenderSystem.bindTexture(this.резкий.getColorAttachment());
            RenderSystem.color4f(1.0f, 1.0f, 1.0f, 1.0f);
            Matrix4f м = g.peek().getModel();
            float a = (float)(1.0 - аф);
            BufferBuilder bb = Tessellator.getInstance().getBuffer();
            bb.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            bb.vertex(м, 0.0f, 0.0f, 0.0f).texture(0.0f, 1.0f).color(1.0f, 1.0f, 1.0f, a);
            bb.vertex(м, 0.0f, (float)this.height, 0.0f).texture(0.0f, 0.0f).color(1.0f, 1.0f, 1.0f, a);
            bb.vertex(м, (float)this.width, (float)this.height, 0.0f).texture(1.0f, 0.0f).color(1.0f, 1.0f, 1.0f, a);
            bb.vertex(м, (float)this.width, 0.0f, 0.0f).texture(1.0f, 1.0f).color(1.0f, 1.0f, 1.0f, a);
            bb.end();
            BufferRenderer.draw(bb);
        }
    }

    @Override
    public void tick() {
        СуществаВОкне.тик();
        ОкноБориФигура ф = ждутКукле.poll();
        if (ф != null && кукла != null && кукла.getEntityWorld() == this.client.world) {
            кукла.принять(ф);
        }
        if (this.закр >= 0L && this.миг() <= 0.0 && this.client.player != null) {
            this.client.player.closeHandledScreen();
        }
    }

    private void даль(MatrixStack g, ОкноБориСостояние с, int x, int y) {
        if (this.client.player == null) {
            return;
        }
        double dx = (double)с.x() + 0.5 - this.client.player.getX();
        double dy = (double)с.y() - this.client.player.getY();
        double dz = (double)с.z() + 0.5 - this.client.player.getZ();
        String слова = ОкноБориScreen.далью(Math.sqrt(dx * dx + dy * dy + dz * dz));
        int влезет = 348 - x;
        int ширина = this.textRenderer.getWidth(слова);
        if (ширина <= влезет) {
            this.textRenderer.drawWithShadow(g, слова, x, y, -1);
            return;
        }
        float мельче = (float)влезет / (float)ширина;
        g.push();
        g.translate(x, y + (1.0f - мельче) * 9.0f / 2.0f, 0.0f);
        g.scale(мельче, мельче, 1.0f);
        this.textRenderer.drawWithShadow(g, слова, 0, 0, -1);
        g.pop();
    }

    private boolean вКрае() {
        return this.client.world != null && ДругойМир.Мир.какой((World)this.client.world) == ДругойМир.Мир.КРАЙ;
    }

    private boolean вДругомМире() {
        return this.client.world != null && !ДругойМир.верхний((World)this.client.world);
    }

    private void шум(MatrixStack g, int x1, int y1, int x2, int y2) {
        DrawableHelper.fill(g, x1, y1, x2, y2, -15198184);
        int шаг = Math.max(2, Math.round(this.k));
        java.util.Random жребий = new java.util.Random(Util.getMeasuringTimeMs() / 50L);
        for (int y = y1; y < y2; y += шаг) {
            for (int x = x1; x < x2; x += шаг) {
                int v = 40 + жребий.nextInt(200);
                DrawableHelper.fill(g, x, y, Math.min(x + шаг, x2), Math.min(y + шаг, y2), 0xFF000000 | v << 16 | v << 8 | v);
            }
        }
    }

    static String далью(double блоков) {
        long n = Math.round(блоков);
        if (блоков < 1.0) {
            return "рядом с тобой";
        }
        boolean одном = n % 10L == 1L && n % 100L != 11L;
        return "в " + n + (одном ? " блоке" : " блоках") + " от тебя";
    }

    private void ящик(MatrixStack g, int x1, int y1, int x2, int y2) {
        DrawableHelper.fill(g, x1, y1, x2, y2, -10855846);
        DrawableHelper.fill(g, x1, y1, x2 - 1, y2 - 1, -16053493);
        DrawableHelper.fill(g, x1 + 1, y1 + 1, x2 - 1, y2 - 1, -1072557550);
    }

    private void ячейка(MatrixStack g, int x, int y, int я) {
        DrawableHelper.fill(g, x, y, x + я, y + я, -9539986);
        DrawableHelper.fill(g, x, y, x + я - 1, y + я - 1, -15066598);
        DrawableHelper.fill(g, x + 1, y + 1, x + я - 1, y + я - 1, -13750738);
    }

    private void вещь(MatrixStack g, ItemStack что, int x, int y, float мас) {
        if (что.isEmpty()) {
            return;
        }
        // 1.16.5 ItemRenderer.renderInGui НЕ читает MatrixStack — он рисует в RenderSystem
        // model-view. Поэтому переносим текущую позу панели в RenderSystem, иначе предметы
        // улетают в (0,0) экрана (голова-Боря/инструменты в левом верхнем углу).
        RenderSystem.pushMatrix();
        RenderSystem.multMatrix(g.peek().getModel());
        RenderSystem.translatef((float)x, (float)y, 0.0f);
        RenderSystem.scalef(мас, мас, 1.0f);
        this.itemRenderer.renderInGui(что, 0, 0);
        this.itemRenderer.renderGuiItemOverlay(this.textRenderer, что, 0, 0);
        RenderSystem.popMatrix();
    }

    private void броня(MatrixStack g) {
        for (int i = 0; i < 4; ++i) {
            int x = 17;
            int y = 30 + i * 38;
            ItemStack что = this.menu.getSlot(8 + i).getStack();
            this.ячейка(g, x, y, 32);
            if (что.isEmpty()) {
                RenderSystem.enableBlend();
                // 1.16.5: bind the slot silhouette directly instead of an atlas sprite lookup.
                this.текстура(g, СИЛУЭТ[i], x + 8, y + 8, 0.0f, 0.0f, 16, 16, 16, 16);
                continue;
            }
            this.вещь(g, что, x + 4, y + 4, 1.5f);
        }
    }

    private static int инструментX(int i) {
        return i < 7 ? 17 + i * 22 : 175;
    }

    private void инструменты(MatrixStack g, ОкноБориСостояние с) {
        for (int i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
            ItemStack вРуке;
            int x = ОкноБориScreen.инструментX(i);
            int y = 184;
            ItemStack что = this.menu.getSlot(i).getStack();
            this.ячейка(g, x, y, 22);
            if (!что.isEmpty()) {
                this.вещь(g, что, x + 3, y + 3, 1.0f);
                continue;
            }
            ItemStack itemStack = вРуке = с == null ? ItemStack.EMPTY : ОкноБориScreen.вРукеДля(с, МешокБори.В_ОКНЕ[i]);
            if (!вРуке.isEmpty()) {
                this.окантовка(g, x + 1, y + 1, 20, 20, -1522361);
                this.вещь(g, вРуке, x + 3, y + 3, 1.0f);
                continue;
            }
            Identifier контур = путьКонтура(МешокБори.контур(МешокБори.В_ОКНЕ[i]));
            if (контур == null) continue;
            RenderSystem.enableBlend();
            this.текстура(g, контур, x + 3, y + 3, 0.0f, 0.0f, 16, 16, 16, 16);
        }
    }

    /*
     * Slot outlines are stored as short sprite ids. 1.16.5 bindTexture needs a full
     * path, and the bow/arrows/blocks outlines ship with the mod, not with vanilla.
     */
    private static Identifier путьКонтура(Identifier сп) {
        String p = сп.getPath();
        String имя = p.substring(p.lastIndexOf('/') + 1);
        // Tool outlines are 1.21 vanilla sprites; they were copied into the mod's own
        // textures so 1.16.5 has them too. Armor outlines exist in 1.16.5 vanilla.
        if (имя.startsWith("empty_armor_slot_")) {
            return new Identifier("minecraft", "textures/" + p + ".png");
        }
        return new Identifier("mcfriend", "textures/" + p + ".png");
    }

    /* DrawContext.drawBorder (1.21) -> 4 полоски fill (1.16.5). */
    private void окантовка(MatrixStack g, int x, int y, int w, int h, int цвет) {
        DrawableHelper.fill(g, x, y, x + w, y + 1, цвет);
        DrawableHelper.fill(g, x, y + h - 1, x + w, y + h, цвет);
        DrawableHelper.fill(g, x, y + 1, x + 1, y + h - 1, цвет);
        DrawableHelper.fill(g, x + w - 1, y + 1, x + w, y + h - 1, цвет);
    }

    private static ItemStack вРукеДля(ОкноБориСостояние с, int ячейка) {
        for (ItemStack что : new ItemStack[]{с.вРуке(), с.вЛевой()}) {
            int своя = МешокБори.своя(что);
            if (своя != ячейка || своя == 35) continue;
            return что;
        }
        return ItemStack.EMPTY;
    }

    private void справа(MatrixStack g, ОкноБориСостояние с) {
        int x = 208;
        this.ящик(g, 203, 30, 353, 58);
        this.textRenderer.drawWithShadow(g, "Где он:", x, 35, -4934476);
        this.ящик(g, 203, 62, 353, 104);
        this.textRenderer.drawWithShadow(g, "Что делает:", x, 67, -4934476);
        this.ящик(g, 203, 108, 353, 170);
        this.ящик(g, 203, 174, 353, 206);
        this.textRenderer.drawWithShadow(g, "Ему нужно:", x, 179, -4934476);
        if (с == null) {
            return;
        }
        if (this.вКрае()) {
            this.textRenderer.drawWithShadow(g, "X: ?   Y: ?   Z: ?", x, 47, -1);
        } else {
            this.textRenderer.drawWithShadow(g, "X: " + с.x() + "   Y: " + с.y() + "   Z: " + с.z(), x, 47, -1);
        }
        if (!this.вДругомМире()) {
            this.даль(g, с, x + this.textRenderer.getWidth("Где он: "), 35);
        }
        int ty = 80;
        int тx = x + 20;
        this.значокДела(g, с, x, ty);
        List<OrderedText> строки = this.textRenderer.wrapLines((StringVisitable)new LiteralText((String)с.дело()), 348 - тx);
        if (строки.size() == 1) {
            this.textRenderer.drawWithShadow(g, (OrderedText)строки.get(0), тx, ty + 4, -1);
        } else {
            for (int i = 0; i < Math.min(2, строки.size()); ++i) {
                this.textRenderer.drawWithShadow(g, (OrderedText)строки.get(i), тx, ty + i * 10, -1);
            }
        }
        this.полоса(g, СЕРДЦЕ, 112, ОкноБориScreen.доля(с.здоровье(), с.здоровьеИз()), -2086872, -38310, -7466992);
        this.полоса(g, ЕДА, 131, ОкноБориScreen.доля(с.сытость(), с.сытостьИз()), -1010146, -15254, -6663672);
        this.полоса(g, МОЛНИЯ, 150, ОкноБориScreen.доля(с.силы(), с.силыИз()), -13719312, -7415553, -15442278);
        if (с.блоки() >= 0.0f) {
            int ny = 188;
            this.вещь(g, new ItemStack((ItemConvertible)Items.DIRT), x, ny, 1.0f);
            this.textRenderer.drawWithShadow(g, "Блоки", x + 20, ny + 4, -1);
            int полных = с.блоки() <= 0.0f ? 0 : Math.max(1, Math.round(с.блоки() * 10.0f));
            int px = x + 22 + this.textRenderer.getWidth("Блоки") + 6;
            int py = ny + 3;
            int часть = Math.max(4, Math.min(12, (348 - px) / 10));
            for (int i = 0; i < 10; ++i) {
                int x1 = px + i * часть;
                int x2 = x1 + часть - 1;
                DrawableHelper.fill(g, x1, py, x2, py + 10, -16119286);
                if (i < полных) {
                    DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 9, -7644629);
                    DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 3, -4617643);
                    DrawableHelper.fill(g, x1 + 1, py + 7, x2 - 1, py + 9, -10864616);
                    continue;
                }
                DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
            }
        }
        if (с.вещи() != 0) {
            boolean мелко = с.блоки() >= 0.0f;
            float мас = мелко ? 0.75f : 1.0f;
            int шаг = мелко ? 13 : 18;
            int vx = мелко ? x + this.textRenderer.getWidth("Ему нужно:") + 6 : x;
            int vy = мелко ? 176 : 188;
            for (ДеревянныеВещи.Вещь вещь : ДеревянныеВещи.Вещь.values()) {
                for (ДеревянныеВещи.Ступень ст : ДеревянныеВещи.Ступень.values()) {
                    ДеревянныеВещи.Заказ з = new ДеревянныеВещи.Заказ(вещь, ст);
                    if ((с.вещи() & з.бит()) == 0 || vx + шаг > 351) continue;
                    this.вещь(g, new ItemStack((ItemConvertible)з.предмет()), vx, vy, мас);
                    vx += шаг;
                }
            }
            for (ЖелезныеВещи.Доспех д : ЖелезныеВещи.Доспех.values()) {
                if ((с.вещи() & д.бит()) == 0 || vx + шаг > 351) continue;
                this.вещь(g, new ItemStack((ItemConvertible)д.предмет()), vx, vy, мас);
                vx += шаг;
            }
        }
    }

    private void значокДела(MatrixStack g, ОкноБориСостояние с, int x, int y) {
        if (с.значокОсобый() == 1 || с.значокОсобый() == 2) {
            RenderSystem.enableBlend();
            this.значок(g, с.значокОсобый() == 1 ? СЕРДЦЕ : МОЛНИЯ, x - 1, y - 1, 18, 18);
        } else {
            this.вещь(g, с.значок(), x, y, 1.0f);
        }
    }

    private static float доля(float сколько, float из) {
        return из <= 0.0f ? 0.0f : Math.max(0.0f, Math.min(1.0f, сколько / из));
    }

    private void полоса(MatrixStack g, Identifier значок, int y, float доля, int цвет, int свет, int тень) {
        int x = 208;
        RenderSystem.enableBlend();
        this.значок(g, значок, x, y, 18, 18);
        int полных = доля <= 0.0f ? 0 : Math.max(1, Math.round(доля * 10.0f));
        int px = x + 24;
        int py = y + 4;
        for (int i = 0; i < 10; ++i) {
            int x1 = px + i * 12;
            int x2 = x1 + 12 - 1;
            DrawableHelper.fill(g, x1, py, x2, py + 10, -16119286);
            if (i < полных) {
                DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 9, цвет);
                DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 3, свет);
                DrawableHelper.fill(g, x1 + 1, py + 7, x2 - 1, py + 9, тень);
                continue;
            }
            DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
        }
    }

    private void боря(MatrixStack g, ОкноБориСостояние с, int mouseX, int mouseY) {
        КуклаБори копия = кукла;
        int чей = с != null ? с.боря() : (копия != null ? куклаЧья : -1);
        Entity найден = чей < 0 || this.client.world == null ? null : this.client.world.getEntityById(чей);
        КуклаБори кого = найден instanceof КуклаБори ? (КуклаБори)найден : копия;
        if (this.вКрае()) {
            this.шум(g, Math.round(this.x0 + 54.0f * this.k), Math.round(this.y0 + 31.0f * this.k), Math.round(this.x0 + 196.0f * this.k), Math.round(this.y0 + 175.0f * this.k));
            return;
        }
        if (кого == null) {
            return;
        }
        if (КамераБори.можно()) {
            double gs = this.client.getWindow().getScaleFactor();
            КамераБори.рисовать(g, (LivingEntity)кого, (int)Math.round((double)(this.x0 + 54.0f * this.k) * gs), (int)Math.round((double)(this.y0 + 31.0f * this.k) * gs), (int)Math.round((double)(this.x0 + 196.0f * this.k) * gs), (int)Math.round((double)(this.y0 + 175.0f * this.k) * gs), this.client.getTickDelta());
            return;
        }
        int x1 = Math.round(this.x0 + 55.0f * this.k);
        int y1 = Math.round(this.y0 + 32.0f * this.k);
        int x2 = Math.round(this.x0 + 195.0f * this.k);
        int y2 = Math.round(this.y0 + 174.0f * this.k);
        int мас = Math.round((float)(y2 - y1) * 0.42f);
        int cx = (x1 + x2) / 2;
        // 1.16.5 drawEntity() places the model's FEET at (x, y); to centre the model in the
        // panel rect, drop the feet by half the model height below the rect centre.
        int cy = (y1 + y2) / 2 + Math.round((float)мас * 0.85f);
        InventoryScreen.drawEntity(cx, cy, мас, (float)(cx - mouseX), (float)(cy - mouseY), (LivingEntity)кого);
    }

    private void подсказка(MatrixStack g, int mouseX, int mouseY) {
        int x;
        int i;
        float mx = ((float)mouseX - this.x0) / this.k;
        float my = ((float)mouseY - this.y0) / this.k;
        ItemStack над = ItemStack.EMPTY;
        for (i = 0; i < 4; ++i) {
            x = 17;
            int y = 30 + i * 38;
            if (!(mx >= (float)x) || !(mx < (float)(x + 32)) || !(my >= (float)y) || !(my < (float)(y + 32))) continue;
            над = this.menu.getSlot(8 + i).getStack();
        }
        for (i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
            x = ОкноБориScreen.инструментX(i);
            if (!(mx >= (float)x) || !(mx < (float)(x + 22)) || !(my >= 184.0f) || !(my < 206.0f)) continue;
            над = this.menu.getSlot(i).getStack();
            ОкноБориСостояние с = состояние;
            if (!над.isEmpty() || с == null) continue;
            над = ОкноБориScreen.вРукеДля(с, МешокБори.В_ОКНЕ[i]);
        }
        if (!над.isEmpty()) {
            this.renderTooltip(g, над, mouseX, mouseY);
        }
    }

    private boolean вКамере(double mouseX, double mouseY) {
        double mx = (mouseX - (double)this.x0) / (double)this.k;
        double my = (mouseY - (double)this.y0) / (double)this.k;
        return mx >= 54.0 && mx < 196.0 && my >= 31.0 && my < 175.0;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.закр >= 0L) {
            return true;
        }
        if (button == 0 && КамераБори.можно() && this.вКамере(mouseX, mouseY)) {
            this.тянем = true;
            КамераБори.взять();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (this.тянем) {
            КамераБори.тянуть(deltaX / (double)(144.0f * this.k), deltaY / (double)(146.0f * this.k));
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && this.тянем) {
            this.тянем = false;
            КамераБори.отпустить();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.закр >= 0L) {
            return true;
        }
        if (ОкноБориКлиент.клавиша != null && ОкноБориКлиент.клавиша.matchesKey(keyCode, scanCode)) {
            if (!ОкноБориКлиент.зажатаБыла) {
                this.onClose();
            }
            return true;
        }
        if (this.client.options.keyInventory.matchesKey(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        /* Хвост Screen.keyPressed (1.16.5): ESC; детей-виджетов у экрана нет, Tab-навигация пуста. */
        if (keyCode == 256 && this.shouldCloseOnEsc()) {
            this.onClose();
            return true;
        }
        return false;
    }

    @Override
    public void onClose() {
        if (this.закр >= 0L) {
            return;
        }
        if (this.откр == Long.MIN_VALUE) {
            this.client.player.closeHandledScreen();
            return;
        }
        this.закр = Util.getMeasuringTimeMs();
        this.закрОт = Math.min((double)(this.закр - this.откр), КОНЕЦ);
        this.тянем = false;
        КамераБори.отпустить();
        ОкноБориScreen.звук(SoundEvents.BLOCK_CHEST_CLOSE, 0.25, 1.0);
    }

    @Override
    public void removed() {
        if (this.client.player != null) {
            this.menu.close((PlayerEntity)this.client.player);
        }
        кукла = null;
        МирКопия.ОН.очистить();
        СуществаВОкне.очистить();
        КамераБори.закрыть();
        if (this.резкий != null) {
            this.резкий.delete();
            this.резкий = null;
        }
    }

    static {
        ждутКукле = new ArrayDeque();
        // 1.16.5 bindTexture takes the full texture path; the short sprite form
        // ("gui/okno/x") only resolves on 1.21.2+, and here it yields the missing texture.
        РАМКА = McFriend.id("textures/gui/okno/borya_window_frame.png");
        ТАБЛИЧКА = McFriend.id("textures/gui/okno/borya_window_plaque.png");
        КОНЕЦ = Math.max(335.0, 315.0);
        СЕРДЦЕ = new Identifier("hud/heart/full");
        ЕДА = new Identifier("hud/food_full");
        МОЛНИЯ = McFriend.id("textures/gui/sprites/okno/energy.png");
        // Vanilla stores these as short sprite ids; 1.16.5 bindTexture needs the full path.
        СИЛУЭТ = new Identifier[]{
                new Identifier("textures/item/empty_armor_slot_helmet.png"),
                new Identifier("textures/item/empty_armor_slot_chestplate.png"),
                new Identifier("textures/item/empty_armor_slot_leggings.png"),
                new Identifier("textures/item/empty_armor_slot_boots.png")};
    }
}
