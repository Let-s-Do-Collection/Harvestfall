package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.entity.Outlaw;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class RappelAnchorBlockEntity extends BlockEntity {
    public static final int ROPE_TIME = 160;
    public static final int ROPE_DROP_SPEED = 3;
    private static final int RETRACT_TIME = 20;
    private static final int ARM_RANGE = 32;
    private static final int MAX_ROPE = 32;
    private static final int GOGGLES_DELAY = 25;
    private static final int SLIDE_DELAY = 20;
    private static final int WAVE_GAP = 200;
    private static final int STAGGER = 8;
    private static final double TRIGGER_RADIUS = 12.0D;
    private static final double SLIDE_SPEED = 0.3D;
    private static final int LANDING_SEARCH = 4;
    private static final int ROPES_PER_TRIGGER = 3;
    private static final double MIN_PLAYER_DISTANCE = 3.0D;
    private static final int MAX_SLIDE_TICKS = 20 * 10;

    private final List<Rider> riders = new ArrayList<>();
    private boolean armed;
    private int ropeTicks;
    private int ropeLength;
    private int ropePlaced;
    private final List<Drop> drops = new ArrayList<>();

    public RappelAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.RAPPEL_ANCHOR.get(), pos, state);
    }

    public int getRopeTicks() {
        return ropeTicks;
    }

    public int getRopeLength() {
        return ropeLength;
    }

    public static void armAround(Level level, BlockPos center, boolean armed) {
        forEachNear(level, center, ARM_RANGE, blockEntity -> {
            if (blockEntity instanceof RappelAnchorBlockEntity anchor) {
                anchor.armed = armed;
                anchor.setChanged();
            } else if (blockEntity instanceof RappelTriggerBlockEntity trigger) {
                trigger.arm(armed);
            }
        });
    }

    public static void triggerAround(Level level, BlockPos trigger, boolean force) {
        List<RappelAnchorBlockEntity> candidates = new ArrayList<>();
        forEachNear(level, trigger, MAX_ROPE, blockEntity -> {
            if (blockEntity instanceof RappelAnchorBlockEntity anchor && anchor.canFire(level, trigger, force)) {
                candidates.add(anchor);
            }
        });
        candidates.sort(Comparator.comparingDouble(anchor -> horizontalDistance(anchor.getBlockPos(), trigger)));
        int count = Math.min(ROPES_PER_TRIGGER, candidates.size());
        if (count == 0) {
            return;
        }
        candidates.get(0).schedule(trigger, 0, false);
        candidates.get(1 % count).schedule(trigger, STAGGER, false);
        candidates.get(2 % count).schedule(trigger, WAVE_GAP, true);
        candidates.get(3 % count).schedule(trigger, WAVE_GAP + STAGGER, false);
    }

    private static double horizontalDistance(BlockPos a, BlockPos b) {
        double dx = a.getX() - b.getX();
        double dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz;
    }

    private static void forEachNear(Level level, BlockPos center, int range, Consumer<BlockEntity> action) {
        int minX = (center.getX() - range) >> 4;
        int maxX = (center.getX() + range) >> 4;
        int minZ = (center.getZ() - range) >> 4;
        int maxZ = (center.getZ() + range) >> 4;
        List<BlockEntity> found = new ArrayList<>();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (!level.hasChunk(x, z)) {
                    continue;
                }
                for (BlockEntity blockEntity : level.getChunk(x, z).getBlockEntities().values()) {
                    if (blockEntity.getBlockPos().closerThan(center, range)) {
                        found.add(blockEntity);
                    }
                }
            }
        }
        found.forEach(action);
    }

    private boolean canFire(Level level, BlockPos trigger, boolean force) {
        BlockPos pos = getBlockPos();
        return (armed || force) && drops.isEmpty() && trigger.getY() < pos.getY()
                && horizontalDistance(pos, trigger) <= TRIGGER_RADIUS * TRIGGER_RADIUS
                && pos.getY() - measureRope(level) <= trigger.getY();
    }

    private void schedule(BlockPos trigger, int delay, boolean armored) {
        drops.add(new Drop(trigger.immutable(), delay, armored));
    }

    private void tickDrops(ServerLevel level) {
        Iterator<Drop> iterator = drops.iterator();
        while (iterator.hasNext()) {
            Drop drop = iterator.next();
            int ticks = drop.ticks++;
            BlockPos pos = getBlockPos();
            if (ticks == drop.delay) {
                ropeLength = measureRope(level);
                ropeTicks = ROPE_TIME;
                level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
                sync();
            } else if (ticks == drop.delay + GOGGLES_DELAY) {
                level.playSound(null, pos, SoundEventRegistry.TRUESIGHT_GOGGLES_EQUIP.get(), SoundSource.HOSTILE, 1.5F, 0.8F);
            } else if (ticks >= drop.delay + GOGGLES_DELAY + SLIDE_DELAY) {
                iterator.remove();
                spawnRappeller(level, drop.trigger, drop.armored);
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RappelAnchorBlockEntity anchor) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        anchor.tickRiders(serverLevel);
        if (anchor.ropeTicks > 0) {
            anchor.ropeTicks--;
            if (anchor.ropeTicks == 0) {
                anchor.sync();
            }
        }
        anchor.updateRope(level);
        anchor.tickDrops(serverLevel);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, RappelAnchorBlockEntity anchor) {
        if (anchor.ropeTicks > 0) {
            anchor.ropeTicks--;
        }
    }

    private int measureRope(Level level) {
        BlockPos.MutableBlockPos cursor = getBlockPos().mutable().move(0, -1, 0);
        int length = 0;
        while (length < MAX_ROPE && level.getBlockState(cursor).getCollisionShape(level, cursor).isEmpty()) {
            cursor.move(0, -1, 0);
            length++;
        }
        return length;
    }

    private void updateRope(Level level) {
        int target = ropeTicks <= 0 ? 0 : ropeTicks > RETRACT_TIME ? ropeLength : Mth.ceil(ropeLength * ropeTicks / (float) RETRACT_TIME);
        BlockPos pos = getBlockPos();
        for (int step = 0; step < ROPE_DROP_SPEED && ropePlaced < target; step++) {
            BlockPos at = pos.below(ropePlaced + 1);
            BlockState current = level.getBlockState(at);
            if (!current.isAir() && !current.is(ObjectRegistry.RAPPEL_ROPE.get())) {
                ropeLength = ropePlaced;
                break;
            }
            level.setBlock(at, ObjectRegistry.RAPPEL_ROPE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            ropePlaced++;
            setChanged();
        }
        for (int step = 0; step < ROPE_DROP_SPEED && ropePlaced > target; step++) {
            BlockPos at = pos.below(ropePlaced);
            if (level.getBlockState(at).is(ObjectRegistry.RAPPEL_ROPE.get())) {
                level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            ropePlaced--;
            setChanged();
        }
    }

    public static void clearRope(Level level, BlockPos anchor) {
        BlockPos.MutableBlockPos cursor = anchor.mutable().move(0, -1, 0);
        for (int i = 0; i < MAX_ROPE && level.getBlockState(cursor).is(ObjectRegistry.RAPPEL_ROPE.get()); i++) {
            level.setBlock(cursor, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            cursor.move(0, -1, 0);
        }
    }

    private void spawnRappeller(ServerLevel level, BlockPos trigger, boolean armored) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || ropeLength < 3) {
            return;
        }
        RandomSource random = level.getRandom();
        Mob mob = (armored ? EntityTypeRegistry.IRONWARDEN.get() : EntityTypeRegistry.OUTLAW.get()).create(level);
        if (mob == null) {
            return;
        }
        BlockPos pos = getBlockPos();
        double y = pos.getY() - mob.getBbHeight() - 0.2D;
        mob.moveTo(pos.getX() + 0.5D, y, pos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        if (mob instanceof Outlaw raider && raider.isArcher()) {
            raider.setArcher(false);
        }
        mob.setPersistenceRequired();
        mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ObjectRegistry.TRUESIGHT_GOGGLES.get()));
        mob.setDropChance(EquipmentSlot.HEAD, 0.0F);
        mob.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, MAX_SLIDE_TICKS + 40, 0, false, false));
        mob.setNoGravity(true);
        mob.setNoAi(true);
        level.addFreshEntityWithPassengers(mob);
        riders.add(new Rider(mob.getUUID(), trigger, 0));
        level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.HOSTILE, 1.0F, 0.7F);
    }

    private void tickRiders(ServerLevel level) {
        Iterator<Rider> iterator = riders.iterator();
        List<Rider> updated = new ArrayList<>();
        while (iterator.hasNext()) {
            Rider rider = iterator.next();
            iterator.remove();
            Entity entity = level.getEntity(rider.mob());
            if (!(entity instanceof Mob mob) || !mob.isAlive()) {
                continue;
            }
            BlockPos pos = getBlockPos();
            double stop = rider.trigger().getY();
            if (mob.getY() > stop + 0.1D && rider.ticks() < MAX_SLIDE_TICKS) {
                mob.setPos(pos.getX() + 0.5D, Math.max(stop, mob.getY() - SLIDE_SPEED), pos.getZ() + 0.5D);
                mob.setDeltaMovement(0.0D, -SLIDE_SPEED, 0.0D);
                ropeTicks = Math.max(ropeTicks, 40);
                updated.add(new Rider(rider.mob(), rider.trigger(), rider.ticks() + 1));
                continue;
            }
            release(level, mob, rider.trigger());
        }
        riders.addAll(updated);
    }

    private void release(ServerLevel level, Mob mob, BlockPos landing) {
        mob.setNoGravity(false);
        mob.setNoAi(false);
        Player target = level.getNearestPlayer(mob, MAX_ROPE);
        BlockPos rope = new BlockPos(getBlockPos().getX(), landing.getY(), getBlockPos().getZ());
        BlockPos spot = findLandingSpot(level, rope, rope, target);
        if (spot == null) {
            spot = findLandingSpot(level, landing, null, target);
        }
        if (spot != null) {
            mob.teleportTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D);
        }
        mob.setDeltaMovement(0.0D, 0.0D, 0.0D);
        mob.hurtMarked = true;
        mob.resetFallDistance();
        mob.removeEffect(MobEffects.SLOW_FALLING);
        mob.getNavigation().stop();
        if (target != null && !target.isCreative() && !target.isSpectator()) {
            mob.setTarget(target);
            mob.getNavigation().moveTo(target, 1.1D);
        }
    }

    private static boolean isStandable(Level level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState ground = level.getBlockState(below);
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
                && ground.isFaceSturdy(level, below, Direction.UP);
    }

    private static @Nullable BlockPos findLandingSpot(Level level, BlockPos center, @Nullable BlockPos prefer, @Nullable Player target) {
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int dy : new int[]{0, 1, -1}) {
            if (best != null) {
                break;
            }
            for (int dx = -LANDING_SEARCH; dx <= LANDING_SEARCH; dx++) {
                for (int dz = -LANDING_SEARCH; dz <= LANDING_SEARCH; dz++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!isStandable(level, pos)) {
                        continue;
                    }
                    double toPlayer = target == null ? Double.MAX_VALUE : target.distanceToSqr(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
                    if (prefer != null && toPlayer < MIN_PLAYER_DISTANCE * MIN_PLAYER_DISTANCE) {
                        continue;
                    }
                    double score = prefer != null ? pos.distSqr(prefer) : -toPlayer;
                    if (score < bestScore) {
                        bestScore = score;
                        best = pos.immutable();
                    }
                }
            }
        }
        return best;
    }

    private void sync() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel serverLevel) {
            for (Rider rider : riders) {
                if (serverLevel.getEntity(rider.mob()) instanceof Mob mob) {
                    release(serverLevel, mob, rider.trigger());
                }
            }
            riders.clear();
        }
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Armed", armed);
        tag.putInt("RopeTicks", ropeTicks);
        tag.putInt("RopeLength", ropeLength);
        tag.putInt("RopePlaced", ropePlaced);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        armed = tag.getBoolean("Armed");
        ropeTicks = tag.getInt("RopeTicks");
        ropeLength = tag.getInt("RopeLength");
        if (tag.contains("RopePlaced")) {
            ropePlaced = tag.getInt("RopePlaced");
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("RopeTicks", ropeTicks);
        tag.putInt("RopeLength", ropeLength);
        return tag;
    }

    private static final class Drop {
        private final BlockPos trigger;
        private final int delay;
        private final boolean armored;
        private int ticks;

        private Drop(BlockPos trigger, int delay, boolean armored) {
            this.trigger = trigger;
            this.delay = delay;
            this.armored = armored;
        }
    }

    private record Rider(UUID mob, BlockPos trigger, int ticks) {
    }
}
