package net.satisfy.harvestfall.core.emote;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.network.HarvestfallNetwork;
import net.satisfy.harvestfall.core.network.StatusSyncPayload;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Emotes {
    private static final double MOVE_LIMIT = 0.25D;
    private static final Map<UUID, Active> ACTIVE = new HashMap<>();

    public enum Emote {
        DANCE("dance", StatusSyncPayload.DANCE, 600, ParticleTypes.NOTE, 10, 0, false),
        WAVE("wave", StatusSyncPayload.WAVE, 50, null, 0, 0, false),
        CHEER("cheer", StatusSyncPayload.CHEER, 60, ParticleTypes.HAPPY_VILLAGER, 6, 0, false),
        SIT("sit", StatusSyncPayload.SIT, 6000, null, 0, 0, false),
        BOW("bow", StatusSyncPayload.BOW, 40, null, 0, 0, false),
        SHIVER("shiver", StatusSyncPayload.SHIVER, 200, ParticleTypes.SNOWFLAKE, 8, 0, false),
        POINT("point", StatusSyncPayload.POINT, 60, null, 0, 0, false),
        YAWN("yawn", StatusSyncPayload.YAWN, 70, ParticleTypes.CLOUD, 70, 30, true),
        BLOW_KISS("blow_kiss", StatusSyncPayload.BLOW_KISS, 45, ParticleTypes.HEART, 45, 20, true);

        public final String id;
        public final byte status;
        public final int length;
        @Nullable
        public final SimpleParticleType particle;
        public final int interval;
        public final int delay;
        public final boolean front;

        Emote(String id, byte status, int length, @Nullable SimpleParticleType particle, int interval, int delay, boolean front) {
            this.id = id;
            this.status = status;
            this.length = length;
            this.particle = particle;
            this.interval = interval;
            this.delay = delay;
            this.front = front;
        }
    }

    private Emotes() {
    }

    public static void init() {
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) -> {
            LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("emote").executes(context -> {
                stop(context.getSource().getPlayerOrException());
                return 1;
            });
            for (Emote emote : Emote.values()) {
                command.then(Commands.literal(emote.id).executes(context -> {
                    toggle(context.getSource().getPlayerOrException(), emote);
                    return 1;
                }));
            }
            dispatcher.register(command);
        });
        TickEvent.PLAYER_POST.register(Emotes::tick);
        PlayerEvent.PLAYER_QUIT.register(player -> ACTIVE.remove(player.getUUID()));
    }

    public static void clear() {
        ACTIVE.clear();
    }

    private static void toggle(ServerPlayer player, Emote emote) {
        Active active = ACTIVE.get(player.getUUID());
        stop(player);
        if (active != null && active.emote() == emote) {
            return;
        }
        ACTIVE.put(player.getUUID(), new Active(emote, player.position(), player.level().getGameTime() + emote.length));
        HarvestfallNetwork.syncStatus(player, emote.status, emote.length);
    }

    private static void stop(ServerPlayer player) {
        Active active = ACTIVE.remove(player.getUUID());
        if (active != null) {
            HarvestfallNetwork.syncStatus(player, active.emote().status, 0);
        }
    }

    private static void tick(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        Active active = ACTIVE.get(player.getUUID());
        if (active == null) {
            return;
        }
        if (!player.isAlive() || level.getGameTime() >= active.end() || player.position().distanceToSqr(active.start()) > MOVE_LIMIT * MOVE_LIMIT) {
            stop(serverPlayer);
            return;
        }
        Emote emote = active.emote();
        long elapsed = level.getGameTime() - (active.end() - emote.length) - emote.delay;
        if (emote.particle == null || elapsed < 0 || elapsed % emote.interval != 0) {
            return;
        }
        if (emote.particle == ParticleTypes.NOTE) {
            level.sendParticles(ParticleTypes.NOTE, player.getX(), player.getY() + 2.3D, player.getZ(), 0, (level.getGameTime() / emote.interval % 24) / 24.0D, 0.0D, 0.0D, 1.0D);
        } else if (emote.front) {
            Vec3 look = Vec3.directionFromRotation(0.0F, player.getYHeadRot()).scale(0.6D);
            level.sendParticles(emote.particle, player.getX() + look.x, player.getEyeY() - 0.1D, player.getZ() + look.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
        } else {
            level.sendParticles(emote.particle, player.getX(), player.getY() + 2.1D, player.getZ(), 2, 0.3D, 0.2D, 0.3D, 0.01D);
        }
    }

    private record Active(Emote emote, Vec3 start, long end) {
    }
}
