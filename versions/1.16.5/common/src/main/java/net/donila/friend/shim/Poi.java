package net.donila.friend.shim;

import java.util.Comparator;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.poi.PointOfInterest;
import net.minecraft.world.poi.PointOfInterestStorage;
import net.minecraft.world.poi.PointOfInterestType;

/**
 * 1.16.5 POI helpers. 1.21 getNearestPosition/getSortedTypesAndPositions take a position
 * predicate; 1.16.5 getInSquare does not, so filtering by position is done here. The
 * caller's selection logic (nearest free bed, etc.) is preserved.
 */
public final class Poi {
    private Poi() {
    }

    public static Stream<BlockPos> positions(ServerWorld мир, Predicate<PointOfInterestType> тип,
                                             Predicate<BlockPos> где, BlockPos от, int радиус,
                                             PointOfInterestStorage.OccupationStatus статус) {
        return мир.getPointOfInterestStorage().getInSquare(тип, от, радиус, статус)
                .map(PointOfInterest::getPos)
                .filter(где);
    }

    public static BlockPos nearest(ServerWorld мир, Predicate<PointOfInterestType> тип,
                                   Predicate<BlockPos> где, BlockPos от, int радиус,
                                   PointOfInterestStorage.OccupationStatus статус) {
        return positions(мир, тип, где, от, радиус, статус)
                .min(Comparator.comparingDouble(p -> p.getSquaredDistance(от)))
                .orElse(null);
    }
}