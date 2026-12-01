package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Task;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** Боря помогает разводить животных: подкармливает пару из своего мешка. */
public final class Животноводство implements Task {
    static final int RANK = 2;
    private long следующая;
    private int начал;
    private int сделано;

    @Override
    public String name() {
        return "помогает разводить зверей";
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
        if (ты == null || ты.isSpectator()) {
            return false;
        }
        List<AnimalEntity> звери = this.рядом((ServerWorld)world, ты);
        return this.пара(звери) != null && this.еда(who, звери) >= 0;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.начал = who.age;
        this.сделано = 0;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!(who.getEntityWorld() instanceof ServerWorld)) {
            return;
        }
        ServerWorld мир = (ServerWorld)who.getEntityWorld();
        PlayerEntity ты = мир.getClosestPlayer((Entity)who, 12.0);
        if (ты == null || ты.isSpectator()) {
            return;
        }
        List<AnimalEntity> звери = this.рядом(мир, ты);
        AnimalEntity[] пара = this.пара(звери);
        int слот = this.еда(who, звери);
        if (пара == null || слот < 0) {
            return;
        }
        who.bag().removeStack(слот, 1);
        пара[0].lovePlayer(ты);
        пара[1].lovePlayer(ты);
        ++this.сделано;
        Remark.сказать(who, Lines.ЖИВОТНОВОДСТВО, this);
        McFriend.LOGGER.info("Боря: звери — подкормил пару {} в {}", пара[0].getType().getTranslationKey(), ты.getBlockPos().toShortString());
        this.следующая = мир.getTime() + 200L;
    }

    private List<AnimalEntity> рядом(ServerWorld мир, PlayerEntity ты) {
        return new ArrayList<AnimalEntity>(мир.getEntitiesByClass(AnimalEntity.class, new Box(ты.getBlockPos()).expand(8.0), з -> з.isAlive() && !з.isInLove()));
    }

    private AnimalEntity[] пара(List<AnimalEntity> звери) {
        for (int i = 0; i < звери.size(); ++i) {
            for (int j = i + 1; j < звери.size(); ++j) {
                AnimalEntity а = звери.get(i);
                AnimalEntity б = звери.get(j);
                if (а.getType() == б.getType() && а.canBreedWith(б)) {
                    return new AnimalEntity[]{а, б};
                }
            }
        }
        return null;
    }

    private int еда(BoryaEntity who, List<AnimalEntity> звери) {
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack еда = who.bag().getStack(i);
            if (еда.isEmpty()) {
                continue;
            }
            for (AnimalEntity з : звери) {
                if (з.isBreedingItem(еда)) {
                    return i;
                }
            }
        }
        return -1;
    }

    @Override
    public void end(BoryaEntity who) {
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.сделано > 0 || who.age - this.начал > 400;
    }
}
