package net.satisfy.harvestfall.core.ward;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import dev.architectury.event.events.common.ExplosionEvent;
import dev.architectury.event.events.common.InteractionEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.entity.BigCheese;

import java.util.List;

public final class Wards {
    private Wards() {
    }

    public static void init() {
        BlockEvent.BREAK.register((level, pos, state, player, xp) -> !player.isCreative() && protects(level, pos) ? EventResult.interruptFalse() : EventResult.pass());
        BlockEvent.PLACE.register((level, pos, state, entity) -> !(entity instanceof Player player && player.isCreative()) && protects(level, pos) ? EventResult.interruptFalse() : EventResult.pass());
        InteractionEvent.RIGHT_CLICK_BLOCK.register((player, hand, pos, face) -> !player.isCreative() && player.level() instanceof ServerLevel level && isEntrance(level.getBlockState(pos)) && sealed(level, pos) ? EventResult.interruptFalse() : EventResult.pass());
        ExplosionEvent.DETONATE.register((level, explosion, entities) -> {
            List<AABB> arenas = BigCheese.arenas(level, explosion.center());
            WardData wards = level instanceof ServerLevel serverLevel ? WardData.get(serverLevel) : null;
            boolean warded = wards != null && !wards.isEmpty();
            if (!arenas.isEmpty() || warded) {
                explosion.getToBlow().removeIf(pos -> arenas.stream().anyMatch(arena -> arena.contains(pos.getCenter())) || warded && wards.protects(pos));
            }
        });
    }

    public static boolean protects(Level level, BlockPos pos) {
        return BigCheese.protects(level, pos) || level instanceof ServerLevel serverLevel && sealed(serverLevel, pos);
    }

    private static boolean sealed(ServerLevel level, BlockPos pos) {
        return WardData.get(level).protects(pos);
    }

    private static boolean isEntrance(BlockState state) {
        return state.getBlock() instanceof DoorBlock || state.getBlock() instanceof TrapDoorBlock || state.getBlock() instanceof FenceGateBlock;
    }
}
