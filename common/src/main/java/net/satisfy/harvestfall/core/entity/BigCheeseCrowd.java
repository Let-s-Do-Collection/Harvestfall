package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

final class BigCheeseCrowd {
    private static final double CROWD_MIN_DISTANCE = 2.5D;
    private static final double CROWD_MAX_DISTANCE = 7.5D;
    private static final Guard[][] PACKS = {
            {Guard.OUTLAW, Guard.OUTLAW},
            {Guard.OUTLAW, Guard.OUTLAW, Guard.MAGE},
            {Guard.OUTLAW, Guard.OUTLAW},
            {Guard.OUTLAW, Guard.OUTLAW, Guard.MAGE}
    };

    private final BigCheese boss;
    private final BigCheeseStage stage;

    BigCheeseCrowd(BigCheese boss, BigCheeseStage stage) {
        this.boss = boss;
        this.stage = stage;
    }

    void spawnRavingPillagers(ServerLevel level) {
        if (this.stage.floor().isEmpty()) {
            this.stage.collectFloor();
        }
        RandomSource random = this.boss.getRandom();
        int min = Math.min(PlatformHelper.getBigCheeseMinRavingPillagers(), PlatformHelper.getBigCheeseMaxRavingPillagers());
        int max = Math.max(PlatformHelper.getBigCheeseMinRavingPillagers(), PlatformHelper.getBigCheeseMaxRavingPillagers());
        int count = Math.max(0, min + random.nextInt(max - min + 1) + this.boss.pick(-1, 0, 1));
        List<BlockPos> spots = new ArrayList<>();
        for (BlockPos tile : this.stage.floor()) {
            double distance = Math.sqrt(tile.distToCenterSqr(this.boss.getX(), tile.getY() + 0.5D, this.boss.getZ()));
            BlockPos above = tile.above();
            if (distance >= CROWD_MIN_DISTANCE && distance <= CROWD_MAX_DISTANCE
                    && level.getBlockState(above).getCollisionShape(level, above).isEmpty()
                    && level.getBlockState(above.above()).getCollisionShape(level, above.above()).isEmpty()) {
                spots.add(above);
            }
        }
        Collections.shuffle(spots, new Random(random.nextLong()));
        for (int i = 0; i < Math.min(count, spots.size()); i++) {
            BlockPos spot = spots.get(i);
            RavingPillager raving_pillager = EntityTypeRegistry.RAVING_PILLAGER.get().create(level);
            if (raving_pillager == null) {
                continue;
            }
            float yaw = faceBoss(spot);
            raving_pillager.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, yaw, 0.0F);
            raving_pillager.setYHeadRot(yaw);
            raving_pillager.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.MOB_SUMMONED, null);
            level.addFreshEntity(raving_pillager);
        }
    }

    void callPack(ServerLevel level, int pack) {
        if (this.stage.floor().isEmpty()) {
            this.stage.collectFloor();
        }
        RandomSource random = this.boss.getRandom();
        Guard[] guards = PACKS[Math.min(pack, PACKS.length - 1)];
        List<BlockPos> corners = this.stage.corners();
        List<Player> fighters = this.boss.fighters();
        level.playSound(null, this.boss.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 2.0F, 1.2F);
        for (int i = 0; i < guards.length; i++) {
            BlockPos spot = corners.get(i % corners.size());
            Mob guard = summon(level, guards[i], spot);
            if (guard == null) {
                continue;
            }
            if (!fighters.isEmpty()) {
                guard.setTarget(fighters.get(random.nextInt(fighters.size())));
            }
            level.addFreshEntity(guard);
            level.sendParticles(ParticleTypes.POOF, guard.getX(), guard.getY() + 1.0D, guard.getZ(), 12, 0.3D, 0.6D, 0.3D, 0.02D);
        }
    }

    private @Nullable Mob summon(ServerLevel level, Guard type, BlockPos spot) {
        Mob guard = type == Guard.MAGE ? EntityTypeRegistry.CINDERRAIDER.get().create(level) : EntityTypeRegistry.OUTLAW.get().create(level);
        if (guard == null) {
            return null;
        }
        guard.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, faceBoss(spot), 0.0F);
        guard.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.MOB_SUMMONED, null);
        if (guard instanceof Cinderraider mage) {
            mage.setHealer(false);
            mage.setBouncer();
        } else if (guard instanceof Outlaw raider) {
            raider.setArcher(false);
            raider.setBouncer(true);
            raider.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ObjectRegistry.TRUESIGHT_GOGGLES.get()));
            raider.setDropChance(EquipmentSlot.HEAD, 0.0F);
        }
        return guard;
    }

    private float faceBoss(BlockPos spot) {
        return (float) (Mth.atan2(this.boss.getZ() - spot.getZ() - 0.5D, this.boss.getX() - spot.getX() - 0.5D) * Mth.RAD_TO_DEG) - 90.0F;
    }

    private enum Guard {
        OUTLAW, MAGE
    }
}
