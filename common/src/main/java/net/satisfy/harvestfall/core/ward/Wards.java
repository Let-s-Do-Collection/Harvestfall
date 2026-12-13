package net.satisfy.harvestfall.core.ward;

import net.satisfy.harvestfall.core.network.HarvestfallNetwork;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import dev.architectury.event.events.common.ExplosionEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.entity.BigCheese;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class Wards {
    private static final Map<ServerPlayer, Vec3> SAFE = new WeakHashMap<>();

    private Wards() {
    }

    public static void init() {
        BlockEvent.BREAK.register((level, pos, state, player, xp) -> !player.isCreative() && (protects(level, pos) || state.is(ObjectRegistry.WARD_BEACON.get())) ? EventResult.interruptFalse() : EventResult.pass());
        BlockEvent.PLACE.register((level, pos, state, entity) -> !(entity instanceof Player player && player.isCreative()) && protects(level, pos) ? deny(entity) : EventResult.pass());
        InteractionEvent.RIGHT_CLICK_BLOCK.register((player, hand, pos, face) -> !player.isCreative() && player.level() instanceof ServerLevel level && !isPuzzle(level.getBlockState(pos)) && sealed(level, pos) ? deny(player) : EventResult.pass());
        InteractionEvent.LEFT_CLICK_BLOCK.register((player, hand, pos, face) -> !player.isCreative() && player.level() instanceof ServerLevel level && level.getBlockState(pos).is(ObjectRegistry.WARD_BEACON.get()) ? EventResult.interruptFalse() : EventResult.pass());
        TickEvent.PLAYER_POST.register(Wards::repel);
        ExplosionEvent.DETONATE.register((level, explosion, entities) -> {
            List<AABB> arenas = BigCheese.arenas(level, explosion.center());
            WardData wards = level instanceof ServerLevel serverLevel ? WardData.get(serverLevel) : null;
            boolean warded = wards != null && !wards.isEmpty();
            if (!arenas.isEmpty() || warded) {
                explosion.getToBlow().removeIf(pos -> arenas.stream().anyMatch(arena -> arena.contains(pos.getCenter())) || warded && wards.protects(pos));
            }
        });
    }

    private static EventResult deny(Entity entity) {
        if (entity instanceof ServerPlayer player) {
            player.containerMenu.sendAllDataToRemote();
        }
        return EventResult.interruptFalse();
    }

    public static boolean protects(Level level, BlockPos pos) {
        return BigCheese.protects(level, pos) || level instanceof ServerLevel serverLevel && sealed(serverLevel, pos);
    }

    private static boolean sealed(ServerLevel level, BlockPos pos) {
        return WardData.get(level).protects(pos);
    }

    private static boolean isPuzzle(BlockState state) {
        return state.is(ObjectRegistry.TERMINAL.get()) || state.is(ObjectRegistry.WATER_PUMP.get()) || state.is(ObjectRegistry.WATER_TANK.get()) || state.is(ObjectRegistry.RUSTY_METAL_DOOR.get());
    }

    private static void repel(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || !(player.level() instanceof ServerLevel level) || player.isCreative() || player.isSpectator()) {
            return;
        }
        WardData wards = WardData.get(level);
        if (wards.isEmpty() || !wards.bars(player.blockPosition()) && !wards.bars(BlockPos.containing(player.getEyePosition()))) {
            if (!wards.isEmpty()) {
                SAFE.put(serverPlayer, player.position());
            }
            return;
        }
        Vec3 safe = SAFE.get(serverPlayer);
        if (safe == null) {
            return;
        }
        serverPlayer.teleportTo(safe.x, safe.y, safe.z);
        serverPlayer.setDeltaMovement(Vec3.ZERO);
        serverPlayer.hurtMarked = true;
        if (level.getGameTime() % 20L == 0L) {
            HarvestfallNetwork.screenNotice(serverPlayer, Component.translatable("message.harvestfall.ward_sealed").withStyle(ChatFormatting.GOLD), 40);
            level.playSound(null, player.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.6F, 1.6F);
        }
    }
}
