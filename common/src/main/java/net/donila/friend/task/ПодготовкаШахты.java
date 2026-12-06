package net.donila.friend.task;

import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;

public final class ПодготовкаШахты implements Task {
    static final int RANK = 13;
    private int trip = -1;
    private int послалВ = -100;

    @Override
    public String name() {
        return "подготовка к шахте";
    }

    @Override
    public String doing() {
        return "готовится к шахте";
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        СвояШахта ш = who.свояШахта();
        return (ш.идётЗаФакелами() || ш.проситФакелы())
            && !who.isSleeping()
            && !who.вОбмороке()
            && !who.погиб()
            && !who.ordered();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.trip = -1;
        this.послалВ = -100;
        if (who.свояШахта().проситФакелы()) {
            who.stop();
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel мир)) {
            return;
        }
        СвояШахта ш = who.свояШахта();
        if (ш.проситФакелы()) {
            if (who.цельХода() != null) {
                who.stop();
            }
            UUID чей = ш.проситФакелыЧей();
            if (чей != null && мир.getPlayerByUUID(чей) instanceof ServerPlayer игрок && игрок.isAlive()) {
                who.getLookControl().setLookAt(игрок, 30.0F, 30.0F);
            }
            return;
        }

        if (ш.идётЗаФакелами()) {
            BlockPos сундук = ш.сундукФакелов();
            if (сундук == null) {
                return;
            }
            double distSq = who.position().distanceToSqr(сундук.getX() + 0.5, сундук.getY() + 0.5, сундук.getZ() + 0.5);
            boolean таймаут = мир.getGameTime() - ш.сундукФакеловС() >= 240L;
            if (distSq <= 10.24 || таймаут) {
                who.stop();
                who.getLookControl().setLookAt(сундук.getX() + 0.5, сундук.getY() + 0.5, сундук.getZ() + 0.5);
                who.swing(InteractionHand.MAIN_HAND);
                мир.playSound(null, сундук, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5F, 1.0F);
                ш.завершитьСундукФакелов(who, мир);
                return;
            }
            if ((who.trip() != this.trip || who.цельХода() == null) && who.tickCount - this.послалВ >= 20) {
                who.hurry(true);
                who.sendTo(сундук);
                this.trip = who.trip();
                this.послалВ = who.tickCount;
            }
        }
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
    }

    @Override
    public boolean done(BoryaEntity who) {
        СвояШахта ш = who.свояШахта();
        return !ш.идётЗаФакелами() && !ш.проситФакелы();
    }
}
