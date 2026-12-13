package net.satisfy.harvestfall.core.network;

import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.minecraft.server.level.ServerLevel;
import net.satisfy.harvestfall.client.ShockedClientState;
import net.satisfy.harvestfall.client.StaggeredClientState;
import net.satisfy.harvestfall.client.StatusClientState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.client.TerminalScreens;
import net.satisfy.harvestfall.client.gui.overlay.ScreenNotices;
import net.satisfy.harvestfall.client.gui.overlay.PlaceTitles;
import net.satisfy.harvestfall.client.sound.MineMusic;
import net.minecraft.network.chat.Component;
import net.satisfy.harvestfall.core.block.TerminalBlock;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.ward.WardCode;

import java.util.Map;
import java.util.WeakHashMap;

public class HarvestfallNetwork {
    private static final double TERMINAL_REACH = 8.0D;
    private static final long TERMINAL_COOLDOWN = 20L;
    private static final Map<ServerPlayer, Long> TERMINAL_ATTEMPTS = new WeakHashMap<>();

    public static void init() {
        NetworkManager.registerReceiver(NetworkManager.c2s(), TerminalCodePayload.TYPE, TerminalCodePayload.CODEC, (payload, context) -> context.queue(() -> handleTerminalCode(payload, context.getPlayer())));
        NetworkManager.registerReceiver(NetworkManager.c2s(), SpotlightAimPayload.TYPE, SpotlightAimPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer serverPlayer) {
                SpotlightBlockEntity.confirmAim(serverPlayer, null);
            }
        }));
        if (Platform.getEnvironment() == Env.CLIENT) {
            NetworkManager.registerReceiver(NetworkManager.s2c(), StaggeredSyncPayload.TYPE, StaggeredSyncPayload.CODEC, (payload, context) -> context.queue(() -> StaggeredClientState.handle(payload)));
            NetworkManager.registerReceiver(NetworkManager.s2c(), ShockedSyncPayload.TYPE, ShockedSyncPayload.CODEC, (payload, context) -> context.queue(() -> ShockedClientState.handle(payload)));
            NetworkManager.registerReceiver(NetworkManager.s2c(), TerminalResultPayload.TYPE, TerminalResultPayload.CODEC, (payload, context) -> context.queue(() -> TerminalScreens.handle(payload)));
            NetworkManager.registerReceiver(NetworkManager.s2c(), StatusSyncPayload.TYPE, StatusSyncPayload.CODEC, (payload, context) -> context.queue(() -> StatusClientState.handle(payload)));
            NetworkManager.registerReceiver(NetworkManager.s2c(), MineSyncPayload.TYPE, MineSyncPayload.CODEC, (payload, context) -> context.queue(() -> MineMusic.handle(payload)));
            NetworkManager.registerReceiver(NetworkManager.s2c(), PlaceSyncPayload.TYPE, PlaceSyncPayload.CODEC, (payload, context) -> context.queue(() -> PlaceTitles.handle(payload)));
            NetworkManager.registerReceiver(NetworkManager.s2c(), ScreenNoticePayload.TYPE, ScreenNoticePayload.CODEC, (payload, context) -> context.queue(() -> ScreenNotices.handle(payload)));
        } else {
            NetworkManager.registerS2CPayloadType(StaggeredSyncPayload.TYPE, StaggeredSyncPayload.CODEC);
            NetworkManager.registerS2CPayloadType(ShockedSyncPayload.TYPE, ShockedSyncPayload.CODEC);
            NetworkManager.registerS2CPayloadType(StatusSyncPayload.TYPE, StatusSyncPayload.CODEC);
            NetworkManager.registerS2CPayloadType(TerminalResultPayload.TYPE, TerminalResultPayload.CODEC);
            NetworkManager.registerS2CPayloadType(MineSyncPayload.TYPE, MineSyncPayload.CODEC);
            NetworkManager.registerS2CPayloadType(PlaceSyncPayload.TYPE, PlaceSyncPayload.CODEC);
            NetworkManager.registerS2CPayloadType(ScreenNoticePayload.TYPE, ScreenNoticePayload.CODEC);
        }
    }

    public static void screenNotice(ServerPlayer player, Component message, int duration) {
        NetworkManager.sendToPlayer(player, new ScreenNoticePayload(message, duration));
    }

    public static void syncStaggered(ServerPlayer player, int duration) {
        if (player.level() instanceof ServerLevel level) {
            level.getChunkSource().broadcast(player, NetworkManager.toPacket(NetworkManager.s2c(), new StaggeredSyncPayload(player.getId(), duration), level.registryAccess()));
        }
    }

    public static void syncStatus(LivingEntity entity, byte status, int duration) {
        if (entity.level() instanceof ServerLevel level) {
            level.getChunkSource().broadcastAndSend(entity, NetworkManager.toPacket(NetworkManager.s2c(), new StatusSyncPayload(entity.getId(), status, duration), level.registryAccess()));
        }
    }

    public static void syncShocked(ServerPlayer player, int duration) {
        if (player.level() instanceof ServerLevel level) {
            level.getChunkSource().broadcast(player, NetworkManager.toPacket(NetworkManager.s2c(), new ShockedSyncPayload(player.getId(), duration), level.registryAccess()));
        }
    }

    private static void handleTerminalCode(TerminalCodePayload payload, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || !(serverPlayer.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = payload.pos();
        if (serverPlayer.distanceToSqr(pos.getCenter()) > TERMINAL_REACH * TERMINAL_REACH || !level.isLoaded(pos)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (!state.is(ObjectRegistry.TERMINAL.get())) {
            return;
        }
        long now = level.getGameTime();
        Long last = TERMINAL_ATTEMPTS.get(serverPlayer);
        if (last != null && now - last < TERMINAL_COOLDOWN) {
            NetworkManager.sendToPlayer(serverPlayer, new TerminalResultPayload(false));
            return;
        }
        TERMINAL_ATTEMPTS.put(serverPlayer, now);
        boolean granted = WardCode.matches(level, payload.code());
        if (granted) {
            TerminalBlock.power(level, pos, state);
        } else {
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 1.0F, 0.5F);
        }
        NetworkManager.sendToPlayer(serverPlayer, new TerminalResultPayload(granted));
    }
}
