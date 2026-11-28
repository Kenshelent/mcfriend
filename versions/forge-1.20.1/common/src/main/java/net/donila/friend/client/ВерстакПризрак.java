package net.donila.friend.client;

import net.donila.friend.platform.Client;

import net.donila.friend.platform.Platform;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

@ClientOnly
public final class ВерстакПризрак {
    private static final int АЛЬФА = 120;
    private static boolean ждёт;
    private static boolean печка;

    private ВерстакПризрак() {
    }

    public static void показ(boolean on, boolean печь) {
        ждёт = on;
        печка = печь;
    }

    public static void forget() {
        ждёт = false;
    }

    public static void render(Client.WorldRender context) {
        if (ждёт) {
            Minecraft mc = Minecraft.getInstance();
            ClientLevel мир = context.world();
            MultiBufferSource буферы = context.consumers();
            if (мир != null && буферы != null && mc.player != null && mc.hitResult instanceof BlockHitResult прицел && прицел.getType() == Type.BLOCK) {
                BlockPos клетка = мир.getBlockState(прицел.getBlockPos()).canBeReplaced()
                    ? прицел.getBlockPos()
                    : прицел.getBlockPos().relative(прицел.getDirection());
                BlockState верстак = (печка ? Blocks.FURNACE : Blocks.CRAFTING_TABLE).defaultBlockState();
                BakedModel модель = mc.getBlockRenderer().getBlockModel(верстак);
                Vec3 камера = context.camera().getPosition();
                PoseStack стопка = context.matrixStack();
                стопка.pushPose();
                стопка.translate(клетка.getX() - камера.x, клетка.getY() - камера.y, клетка.getZ() - камера.z);
                стопка.translate(0.5F, 0.5F, 0.5F);
                стопка.scale(0.996F, 0.996F, 0.996F);
                стопка.translate(-0.5F, -0.5F, -0.5F);
                VertexConsumer кисть = new ВерстакПризрак.Прозрачно(буферы.getBuffer(Sheets.translucentCullBlockSheet()), можно(мир, клетка));
                mc.getBlockRenderer()
                    .getModelRenderer()
                    .renderModel(
                        стопка.last(), кисть, верстак, модель, 1.0F, 1.0F, 1.0F, LevelRenderer.getLightColor(мир, клетка), OverlayTexture.NO_OVERLAY
                    );
                стопка.popPose();
            }
        }
    }

    private static boolean можно(ClientLevel мир, BlockPos p) {
        BlockState там = мир.getBlockState(p);
        return там.canBeReplaced() && там.getFluidState().isEmpty() && мир.getBlockState(p.below()).isFaceSturdy(мир, p.below(), Direction.UP)
            ? мир.getEntitiesOfClass(LivingEntity.class, new AABB(p), e -> e instanceof Player || e instanceof BoryaEntity).isEmpty()
            : false;
    }

    @ClientOnly
    private record Прозрачно(VertexConsumer кисть, boolean можно) implements VertexConsumer {
        private int цвет(int a, int r, int g, int b) {
            int альфа = a * 120 / 255;
            return this.можно ? альфа << 24 | r << 16 | g << 8 | b : альфа << 24 | r << 16 | g * 2 / 5 << 8 | b * 2 / 5;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.кисть.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            int ц = this.цвет(alpha, red, green, blue);
            this.кисть.color(ц >> 16 & 0xFF, ц >> 8 & 0xFF, ц & 0xFF, ц >>> 24);
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            this.кисть.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            // В 1.21 обёртка проксировала setUv1 — это и есть оверлей. Без проксирования вершина
            // остаётся незаполненной, и формат с оверлеем падает на endVertex.
            this.кисть.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            this.кисть.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            this.кисть.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            this.кисть.endVertex();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
            this.кисть.defaultColor(red, green, blue, alpha);
        }

        @Override
        public void unsetDefaultColor() {
            this.кисть.unsetDefaultColor();
        }

        @Override
        public void vertex(
            float x,
            float y,
            float z,
            float red,
            float green,
            float blue,
            float alpha,
            float u,
            float v,
            int overlay,
            int light,
            float normalX,
            float normalY,
            float normalZ
        ) {
            // Та же семантика, что у прежнего addVertex в 1.21: цвет приходит упакованными каналами,
            // прогоняется через цвет() и уходит в кисть по одному каналу за вызов.
            int ц = this.цвет((int)(alpha * 255.0F), (int)(red * 255.0F), (int)(green * 255.0F), (int)(blue * 255.0F));
            this.vertex(x, y, z);
            this.color(ц >> 16 & 0xFF, ц >> 8 & 0xFF, ц & 0xFF, ц >>> 24);
            this.uv(u, v);
            this.overlayCoords(overlay & 0xFFFF, overlay >>> 16 & 0xFFFF);
            this.uv2(light & 0xFFFF, light >>> 16 & 0xFFFF);
            this.normal(normalX, normalY, normalZ);
            this.endVertex();
        }
    }
}
