/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 (yarn 1.16.5+build.10).
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import java.nio.FloatBuffer;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.donila.friend.client.mixin.ModelCuboids;
import net.donila.friend.client.mixin.ModelHeads;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.AnimalModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.ModelWithHead;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Quaternion;
import net.minecraft.util.math.Vec3f;
import net.minecraft.util.math.Vec3d;

@ClientOnly
public final class Heads {
    private static final float СТЕРЖЕНЬ = 1.501f;

    private Heads() {
    }

    public static Vec3d где(Entity кто, float доля) {
        LivingEntity живой;
        if (!(кто instanceof LivingEntity) || (живой = (LivingEntity)кто).isBaby()) {
            return null;
        }
        EntityRenderer рисует = MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(кто);
        if (!(рисует instanceof LivingEntityRenderer)) {
            return null;
        }
        LivingEntityRenderer живойРисует = (LivingEntityRenderer)рисует;
        EntityModel модель = живойРисует.getModel();
        float тело = MathHelper.lerpAngleDegrees((float)доля, (float)живой.prevBodyYaw, (float)живой.bodyYaw);
        float голова = MathHelper.lerpAngleDegrees((float)доля, (float)живой.prevHeadYaw, (float)живой.headYaw);
        float наклон = MathHelper.lerp((float)доля, (float)живой.prevPitch, (float)живой.pitch);
        Heads.поставить(модель, живой, доля, MathHelper.wrapDegrees((float)(голова - тело)), наклон);
        MatrixStack стек = new MatrixStack();
        стек.translate(MathHelper.lerp((double)доля, (double)живой.prevX, (double)живой.getX()), MathHelper.lerp((double)доля, (double)живой.prevY, (double)живой.getY()), MathHelper.lerp((double)доля, (double)живой.prevZ, (double)живой.getZ()));
        стек.multiply(new Quaternion(Vec3f.POSITIVE_Y, 180.0f - тело, true));
        стек.scale(-1.0f, -1.0f, 1.0f);
        стек.scale(живой.getScaleFactor(), живой.getScaleFactor(), живой.getScaleFactor());
        стек.translate(0.0f, -1.501f, 0.0f);
        Лучший лучший = new Лучший();
        if (модель instanceof ModelWithHead) {
            ModelWithHead сГоловой = (ModelWithHead)модель;
            Heads.обойти(сГоловой.getHead(), стек, лучший, false);
        } else if (модель instanceof AnimalModel) {
            AnimalModel список = (AnimalModel)модель;
            Iterator<ModelPart> головы = ((ModelHeads)список).mcfriend$headParts().iterator();
            while (головы.hasNext()) {
                Heads.обойти(головы.next(), стек, лучший, false);
            }
        }
        if (лучший.объём < 0.0f) {
            return null;
        }
        return new Vec3d((double)лучший.середина.getX(), (double)лучший.середина.getY(), (double)лучший.середина.getZ());
    }

    private static void обойти(ModelPart деталь, MatrixStack стек, Лучший лучший, boolean толькоГолова) {
        Heads.обойтиЧасть(деталь, стек, лучший, толькоГолова, "root");
    }

    private static void обойтиЧасть(ModelPart часть, MatrixStack стек, Лучший лучший, boolean толькоГолова, String путь) {
        стек.push();
        часть.rotate(стек);
        MatrixStack.Entry поза = стек.peek();
        ModelCuboids доступ = (ModelCuboids)часть;
        ObjectList<ModelPart.Cuboid> кубики = доступ.mcfriend$cuboids();
        for (int номер = 0; номер < кубики.size(); ++номер) {
            ModelPart.Cuboid кубик = кубики.get(номер);
            if (толькоГолова && !путь.contains("head")) {
                continue;
            }
            float объём = (кубик.maxX - кубик.minX) * (кубик.maxY - кубик.minY) * (кубик.maxZ - кубик.minZ);
            if (объём <= лучший.объём) {
                continue;
            }
            лучший.объём = объём;
            лучший.середина.set((кубик.minX + кубик.maxX) / 32.0f, (кубик.minY + кубик.maxY) / 32.0f, (кубик.minZ + кубик.maxZ) / 32.0f);
            Heads.сдвинуть(поза.getModel(), лучший.середина);
        }
        ObjectList<ModelPart> дети = доступ.mcfriend$children();
        for (int номер = 0; номер < дети.size(); ++номер) {
            Heads.обойтиЧасть(дети.get(номер), стек, лучший, толькоГолова, путь + "/" + номер);
        }
        стек.pop();
    }

    private static void сдвинуть(Matrix4f матрица, Vec3f точка) {
        FloatBuffer буфер = FloatBuffer.allocate(16);
        матрица.writeRowFirst(буфер);
        float x = точка.getX();
        float y = точка.getY();
        float z = точка.getZ();
        точка.set(буфер.get(0) * x + буфер.get(1) * y + буфер.get(2) * z + буфер.get(3), буфер.get(4) * x + буфер.get(5) * y + буфер.get(6) * z + буфер.get(7), буфер.get(8) * x + буфер.get(9) * y + буфер.get(10) * z + буфер.get(11));
    }

    private static void поставить(EntityModel модель, LivingEntity живой, float доля, float головаВбок, float наклон) {
        float шаг = живой.limbAngle - живой.limbDistance * (1.0f - доля);
        float размах = Math.min(1.0f, MathHelper.lerp(доля, живой.lastLimbDistance, живой.limbDistance));
        float возраст = (float)живой.age + доля;
        модель.animateModel((Entity)живой, шаг, размах, доля);
        модель.setAngles((Entity)живой, шаг, размах, возраст, головаВбок, наклон);
    }

    @ClientOnly
    private static final class Лучший {
        float объём = -1.0f;
        final Vec3f середина = new Vec3f();

        private Лучший() {
        }
    }
}