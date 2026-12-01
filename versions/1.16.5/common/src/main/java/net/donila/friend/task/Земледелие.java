package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Task;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Боря помогает на грядках: убирает спелые культуры и подсаживает семена. */
public final class Земледелие implements Task {
    static final int RANK = 2;
    private long следующая;
    private int начал;
    private int сделано;

    @Override
    public String name() {
        return "помогает на грядках";
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld) || who.isSleeping() || who.вОбмороке()) {
            return false;
        }
        if (world.getTime() < this.следующая) {
            return false;
        }
        PlayerEntity ты = world.getClosestPlayer((Entity)who, 12.0);
        return ты != null && !ты.isSpectator() && this.найти((ServerWorld)world, ты, true) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.начал = who.age;
        this.сделано = 0;
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerWorld мир = (ServerWorld)who.getEntityWorld();
        PlayerEntity ты = мир.getClosestPlayer((Entity)who, 12.0);
        if (ты == null || ты.isSpectator()) {
            return;
        }
        BlockPos цель = this.найти(мир, ты, true);
        if (цель == null) {
            цель = this.найти(мир, ты, false);
        }
        if (цель == null) {
            return;
        }
        BlockState state = мир.getBlockState(цель);
        boolean убрал = false;
        if (state.getBlock() instanceof CropBlock && ((CropBlock)state.getBlock()).isMature(state)) {
            мир.breakBlock(цель, true, who, 0);
            убрал = true;
        } else {
            BlockPos над = цель.up();
            if (мир.getBlockState(над).isAir()) {
                int слот = this.семена(who);
                if (слот >= 0) {
                    ItemStack семена = who.bag().getStack(слот);
                    Block культура = this.культура(семена);
                    if (культура != null) {
                        мир.setBlockState(над, культура.getDefaultState().with(CropBlock.AGE, 0), 3);
                        who.bag().removeStack(слот, 1);
                        убрал = true;
                    }
                }
            }
        }
        if (убрал) {
            ++this.сделано;
            Remark.сказать(who, Lines.ЗЕМЛЕДЕЛИЕ, this);
            McFriend.LOGGER.info("Боря: грядки — {} в {}", убрал ? "убрал урожай/посадил" : "ничего", цель.toShortString());
        }
        this.следующая = мир.getTime() + 80L;
    }

    private BlockPos найти(ServerWorld мир, PlayerEntity ты, boolean спелые) {
        BlockPos ноги = ты.getBlockPos();
        BlockPos.Mutable к = new BlockPos.Mutable();
        for (int dx = -6; dx <= 6; ++dx) {
            for (int dz = -6; dz <= 6; ++dz) {
                for (int dy = -3; dy <= 1; ++dy) {
                    к.set(ноги.getX() + dx, ноги.getY() + dy, ноги.getZ() + dz);
                    BlockState state = мир.getBlockState((BlockPos)к);
                    if (!(state.getBlock() instanceof FarmlandBlock)) {
                        continue;
                    }
                    BlockState сверху = мир.getBlockState(к.up());
                    boolean годится = спелые ? сверху.getBlock() instanceof CropBlock && ((CropBlock)сверху.getBlock()).isMature(сверху) : сверху.isAir();
                    if (годится) {
                        return к.toImmutable();
                    }
                }
            }
        }
        return null;
    }

    private int семена(BoryaEntity who) {
        for (int i = 0; i < who.bag().size(); ++i) {
            if (this.культура(who.bag().getStack(i)) != null) {
                return i;
            }
        }
        return -1;
    }

    private Block культура(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        String путь = Registry.ITEM.getId(stack.getItem()).getPath();
        String имя = switch (путь) {
            case "wheat_seeds" -> "wheat";
            case "carrot" -> "carrots";
            case "potato" -> "potatoes";
            case "beetroot_seeds" -> "beetroots";
            case "melon_seeds" -> "melon_stem";
            case "pumpkin_seeds" -> "pumpkin_stem";
            case "torchflower_seeds" -> "torchflower_crop";
            case "pitcher_pod" -> "pitcher_crop";
            default -> null;
        };
        return имя == null ? null : Registry.BLOCK.get(new Identifier(имя));
    }

    @Override
    public void end(BoryaEntity who) {
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.сделано > 0 || who.age - this.начал > 400;
    }
}
