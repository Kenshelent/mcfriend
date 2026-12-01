/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 (yarn 1.16.5+build.10).
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.McFriend;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

@ClientOnly
public class BoryaRenderer
extends WalkerRenderer {
    private static final Identifier SKIN = McFriend.id("textures/entity/borya2.png");

    public BoryaRenderer(EntityRenderDispatcher dispatcher) {
        super(dispatcher, SKIN, new BoryaModel(0.0f));
        this.addFeature(new FaceLayer<>(this));
        this.addFeature(new ArmorFeatureRenderer<>(this, new BipedEntityModel<>(0.5f), new BipedEntityModel<>(1.0f)));
    }

    @Override
    public Vec3d getPositionOffset(WalkerEntity who, float доляКадра) {
        return who.isInSneakingPose() ? new Vec3d(0.0, -0.125, 0.0) : super.getPositionOffset(who, доляКадра);
    }

    @Override
    public void render(WalkerEntity who, float поворот, float доляКадра, MatrixStack поза, VertexConsumerProvider буферы, int свет) {
        ((PlayerEntityModel)this.getModel()).sneaking = who.isInSneakingPose();
        super.render(who, поворот, доляКадра, поза, буферы, свет);
        if (BubbleHud.надГоловой()) {
            Bubbles.draw((Entity)who, поза, буферы, свет);
        }
    }
}