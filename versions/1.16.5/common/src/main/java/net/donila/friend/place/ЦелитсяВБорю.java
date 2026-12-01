/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.place;
import net.donila.friend.platform.Platform;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class ЦелитсяВБорю {
    private ЦелитсяВБорю() {
    }

    public static void register() {
        Platform.get().events().useBlock((игрок, мир, рука, куда) -> {
            ServerWorld сервер;
            block4: {
                block3: {
                    if (мир.isClient || !(мир instanceof ServerWorld)) break block3;
                    сервер = (ServerWorld)мир;
                    if (игрок.getStackInHand(рука).getItem() instanceof BlockItem) break block4;
                }
                return ActionResult.PASS;
            }
            BlockPos клетка = сервер.getBlockState(куда.getBlockPos()).getMaterial().isReplaceable() ? куда.getBlockPos() : куда.getBlockPos().offset(куда.getSide());
            for (BoryaEntity боря : сервер.getNonSpectatingEntities(BoryaEntity.class, new Box(клетка))) {
                боря.целишьсяВ(клетка);
            }
            return ActionResult.PASS;
        });
        Platform.get().events().blockBroken((мир, игрок, где, что, блок) -> {
            if (мир instanceof ServerWorld) {
                ServerWorld сервер = (ServerWorld)мир;
                for (BoryaEntity боря : сервер.getNonSpectatingEntities(BoryaEntity.class, new Box(где).expand(2.0))) {
                    боря.сломалРядом(где);
                }
            }
        });
    }
}

