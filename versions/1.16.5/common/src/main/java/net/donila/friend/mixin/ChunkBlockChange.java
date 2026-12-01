/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.donila.friend.home.Placed;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={WorldChunk.class})
public abstract class ChunkBlockChange {
    @Inject(method={"setBlockState"}, at={@At(value="RETURN")})
    private void mcfriend$сменился(BlockPos pos, BlockState state, boolean moved, CallbackInfoReturnable<BlockState> cir) {
        World world;
        BlockState было = (BlockState)cir.getReturnValue();
        if (было != null && было.getBlock() != state.getBlock() && (world = ((WorldChunk)(Object)this).getWorld()) instanceof ServerWorld) {
            ServerWorld server = (ServerWorld)world;
            Placed.сменился(server, pos, было, state);
        }
    }
}

