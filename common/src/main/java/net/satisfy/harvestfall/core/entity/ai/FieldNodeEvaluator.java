package net.satisfy.harvestfall.core.entity.ai;

import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.satisfy.harvestfall.core.entity.Harvester;
import org.jetbrains.annotations.NotNull;

public class FieldNodeEvaluator extends WalkNodeEvaluator {
    private final Harvester harvester;
    private final Long2BooleanOpenHashMap fields = new Long2BooleanOpenHashMap();

    public FieldNodeEvaluator(Harvester harvester) {
        this.harvester = harvester;
    }

    @Override
    public void prepare(@NotNull PathNavigationRegion region, @NotNull Mob mob) {
        super.prepare(region, mob);
        fields.clear();
    }

    @Override
    public @NotNull PathType getPathType(@NotNull PathfindingContext context, int x, int y, int z) {
        if (harvester.isFieldBound() && !fields.computeIfAbsent(ChunkPos.asLong(x, z), key -> Harvester.isField(x, z))) {
            return PathType.BLOCKED;
        }
        return super.getPathType(context, x, y, z);
    }
}
