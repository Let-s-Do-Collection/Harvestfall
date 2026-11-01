package net.satisfy.harvestfall.core.block.entity;

import net.satisfy.harvestfall.core.network.HarvestfallNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.TransformerBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.core.ward.WardData;
import net.satisfy.harvestfall.core.ward.WardHull;
import net.satisfy.harvestfall.core.world.structure.MineTracker;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public class WardBeaconBlockEntity extends BlockEntity {
    private static final int CHECK_INTERVAL = 20;
    private static final int TRANSFORMER_RANGE = 20;
    private static final int TANK_RANGE = 16;
    private static final int HULL_REFRESH = 40;
    private static final int START_SEARCH = 2;
    private static final double ANNOUNCE_RANGE = 64.0D;
    private static final ResourceKey<DamageType> BEAM_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Harvestfall.identifier("ward_beam"));
    private static final double BEAM_RADIUS = 0.35D;
    private static final float BEAM_DAMAGE_AMOUNT = 12.0F;
    private static final double BEAM_KNOCKBACK = 0.8D;
    private static final int SPIRE_RADIUS = 6;
    private static final int SPIRE_BELOW = 1;
    private static final int SPIRE_JAGGED = 4;
    private static final float SPIRE_CRUMBLE = 0.45F;
    private static final int SPIRE_ABOVE = 6;
    private static final int SPIRE_MAX_BLOCKS = 256;
    private static final Set<WardBeaconBlockEntity> LOADED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final String SILO = "harvestfall:mine/farmhouse_silo";
    private List<BoundingBox> areas = List.of();
    private List<BoundingBox> seal = List.of();
    private boolean sealScanned;
    private boolean registered;
    private List<BlockPos> transformers = List.of();
    private boolean water = true;
    private boolean power = true;
    private List<LockedRustBandedDoorBlockEntity.Face> hull = List.of();
    private long hullScan = -HULL_REFRESH;

    public WardBeaconBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.WARD_BEACON.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WardBeaconBlockEntity beacon) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!beacon.registered) {
            beacon.registered = true;
            WardData.get(serverLevel).put(pos, beacon.worldAreas());
            WardData.get(serverLevel).bar(pos, beacon.moved(beacon.seal));
        }
        if (!beacon.sealScanned && level.getGameTime() % CHECK_INTERVAL == 0L) {
            beacon.seal = beacon.scanSeal(serverLevel);
            if (beacon.sealScanned) {
                beacon.setChanged();
            }
        }
        if (level.getGameTime() % CHECK_INTERVAL == 0L) {
            beacon.updateStrands(serverLevel);
        }
        if (beacon.water || beacon.power) {
            beacon.scorch(serverLevel);
        }
    }

    private void scorch(ServerLevel level) {
        double cx = this.worldPosition.getX() + 0.5D;
        double cz = this.worldPosition.getZ() + 0.5D;
        AABB beam = new AABB(cx - BEAM_RADIUS, this.worldPosition.getY() + 1.0D, cz - BEAM_RADIUS, cx + BEAM_RADIUS, level.getMaxBuildHeight(), cz + BEAM_RADIUS);
        List<LivingEntity> victims = level.getEntitiesOfClass(LivingEntity.class, beam, entity -> entity.isAlive() && !entity.isSpectator());
        if (victims.isEmpty()) {
            return;
        }
        DamageSource source = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(BEAM_DAMAGE));
        for (LivingEntity victim : victims) {
            if (victim instanceof Player player && player.getAbilities().invulnerable) {
                continue;
            }
            if (victim.hurt(source, BEAM_DAMAGE_AMOUNT)) {
                double dx = victim.getX() - cx;
                double dz = victim.getZ() - cz;
                double length = Math.sqrt(dx * dx + dz * dz);
                if (length < 1.0E-3D) {
                    dx = level.getRandom().nextDouble() - 0.5D;
                    dz = level.getRandom().nextDouble() - 0.5D;
                    length = Math.sqrt(dx * dx + dz * dz);
                }
                victim.setDeltaMovement(dx / length * BEAM_KNOCKBACK, 0.3D, dz / length * BEAM_KNOCKBACK);
                victim.hurtMarked = true;
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, victim.getX(), victim.getY(0.5D), victim.getZ(), 20, 0.3D, 0.5D, 0.3D, 0.3D);
                level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.8F, 1.6F);
            }
        }
    }

    private void updateStrands(ServerLevel level) {
        List<BlockPos> transformers = nearby(level, this.worldPosition, TRANSFORMER_RANGE, ObjectRegistry.TRANSFORMER.get());
        if (transformers.size() != this.transformers.size() || !this.transformers.containsAll(transformers)) {
            transformers.sort(Comparator.comparingDouble(pos -> tankDistance(level, pos)));
            this.transformers = List.copyOf(transformers);
        }
        transformers = this.transformers;
        boolean water = transformers.size() < 2 || !running(level, transformers.get(0));
        boolean power = transformers.isEmpty() || !running(level, transformers.get(transformers.size() < 2 ? 0 : 1));
        if (!water && !power) {
            shatter(level);
            return;
        }
        if (water != this.water || power != this.power) {
            this.water = water;
            this.power = power;
            level.playSound(null, this.worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0F, 1.4F);
            setChanged();
        }
    }

    private static boolean running(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getValue(TransformerBlock.ACTIVE) && !state.getValue(TransformerBlock.BROKEN);
    }

    private static double tankDistance(Level level, BlockPos transformer) {
        double best = Double.MAX_VALUE;
        for (BlockPos pos : nearby(level, transformer, TANK_RANGE, ObjectRegistry.WATER_TANK.get())) {
            best = Math.min(best, pos.distSqr(transformer));
        }
        return best;
    }

    private static List<BlockPos> nearby(Level level, BlockPos center, int range, Block block) {
        List<BlockPos> found = new ArrayList<>();
        int minChunkX = SectionPos.blockToSectionCoord(center.getX() - range);
        int maxChunkX = SectionPos.blockToSectionCoord(center.getX() + range);
        int minChunkZ = SectionPos.blockToSectionCoord(center.getZ() - range);
        int maxChunkZ = SectionPos.blockToSectionCoord(center.getZ() + range);
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                if (!(level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false) instanceof LevelChunk chunk)) {
                    continue;
                }
                for (BlockEntity entity : chunk.getBlockEntities().values()) {
                    BlockPos pos = entity.getBlockPos();
                    if (Math.abs(pos.getX() - center.getX()) <= range && Math.abs(pos.getY() - center.getY()) <= range && Math.abs(pos.getZ() - center.getZ()) <= range && entity.getBlockState().is(block)) {
                        found.add(pos.immutable());
                    }
                }
            }
        }
        return found;
    }

    public boolean hasWaterStrand() {
        return this.water;
    }

    public boolean hasPowerStrand() {
        return this.power;
    }

    private void shatter(ServerLevel level) {
        double x = this.worldPosition.getX() + 0.5D;
        double y = this.worldPosition.getY() + 0.5D;
        double z = this.worldPosition.getZ() + 0.5D;
        WardData.get(level).remove(this.worldPosition);
        level.playSound(null, x, y, z, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2.0F, 0.8F);
        level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.5F, 1.2F);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 60, 0.5D, 0.5D, 0.5D, 0.4D);
        level.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 3, 0.3D, 0.3D, 0.3D, 0.0D);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y + 1.5D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.destroyBlock(this.worldPosition, false);
        if (PlatformHelper.isSiloExplosionEnabled()) {
            this.ripSpire(level);
        }
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(x, y, z) <= ANNOUNCE_RANGE * ANNOUNCE_RANGE) {
                player.playNotifySound(SoundEventRegistry.WARD_BEACON_BROKEN.get(), SoundSource.MASTER, 1.0F, 1.0F);
                HarvestfallNetwork.screenNotice(player, Component.translatable("notice.harvestfall.ward_broken"), 120);
            }
        }
    }

    private void ripSpire(ServerLevel level) {
        BlockPos origin = this.worldPosition;
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        List<BlockPos> spire = new ArrayList<>();
        List<BlockPos> crumbled = new ArrayList<>();
        RandomSource random = level.getRandom();
        Map<Long, Integer> floors = new HashMap<>();
        visited.add(origin);
        queue.add(origin);
        while (!queue.isEmpty() && spire.size() < SPIRE_MAX_BLOCKS) {
            BlockPos current = queue.poll();
            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                if (!visited.add(next) || Math.abs(next.getX() - origin.getX()) > SPIRE_RADIUS || Math.abs(next.getZ() - origin.getZ()) > SPIRE_RADIUS || next.getY() > origin.getY() + SPIRE_ABOVE) {
                    continue;
                }
                int floor = floors.computeIfAbsent((long) next.getX() << 32 | next.getZ() & 0xFFFFFFFFL, key -> origin.getY() - SPIRE_BELOW - random.nextInt(SPIRE_JAGGED));
                if (next.getY() < floor) {
                    continue;
                }
                BlockState state = level.getBlockState(next);
                if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity() || state.getDestroySpeed(level, next) < 0.0F) {
                    continue;
                }
                queue.add(next);
                if (next.getY() > floor + 1 || random.nextFloat() > SPIRE_CRUMBLE) {
                    spire.add(next);
                } else {
                    crumbled.add(next);
                }
            }
        }
        Set<BlockPos> ripped = new HashSet<>(spire);
        crumbled.sort(Comparator.comparingInt(BlockPos::getY));
        for (BlockPos pos : crumbled) {
            BlockPos below = pos.below();
            if (ripped.contains(below) || level.getBlockState(below).isAir()) {
                ripped.add(pos);
                spire.add(pos);
            }
        }
        for (BlockPos pos : spire) {
            BlockState state = level.getBlockState(pos);
            if (state.hasProperty(SlabBlock.TYPE) && state.getValue(SlabBlock.TYPE) == SlabType.TOP) {
                state = state.setValue(SlabBlock.TYPE, SlabType.BOTTOM);
            }
            FallingBlockEntity falling = FallingBlockEntity.fall(level, pos, state);
            double dx = pos.getX() - origin.getX() + (random.nextDouble() - 0.5D);
            double dz = pos.getZ() - origin.getZ() + (random.nextDouble() - 0.5D);
            double length = Math.max(0.5D, Math.sqrt(dx * dx + dz * dz));
            double force = 0.3D + random.nextDouble() * 0.5D;
            double lift = 0.6D + random.nextDouble() * 0.6D + (pos.getY() - origin.getY()) * 0.08D;
            falling.setDeltaMovement(dx / length * force, lift, dz / length * force);
            falling.hurtMarked = true;
        }
    }

    private List<BoundingBox> scanSeal(ServerLevel level) {
        Structure mine = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(MineTracker.MINE);
        if (mine == null) {
            return List.of();
        }
        StructureStart start = null;
        int chunkX = SectionPos.blockToSectionCoord(this.worldPosition.getX());
        int chunkZ = SectionPos.blockToSectionCoord(this.worldPosition.getZ());
        for (int dx = -START_SEARCH; dx <= START_SEARCH && start == null; dx++) {
            for (int dz = -START_SEARCH; dz <= START_SEARCH && start == null; dz++) {
                StructureStart candidate = level.getChunk(chunkX + dx, chunkZ + dz).getStartForStructure(mine);
                if (candidate != null && candidate.isValid() && candidate.getBoundingBox().isInside(this.worldPosition)) {
                    start = candidate;
                }
            }
        }
        if (start == null) {
            return List.of();
        }
        this.sealScanned = true;
        List<BoundingBox> boxes = new ArrayList<>();
        List<BoundingBox> open = new ArrayList<>();
        boolean fresh = this.areas.isEmpty();
        for (StructurePiece piece : start.getPieces()) {
            BoundingBox box = piece.getBoundingBox().moved(-this.worldPosition.getX(), -this.worldPosition.getY(), -this.worldPosition.getZ());
            if (piece.getBoundingBox().isInside(this.worldPosition)) {
                if (fresh) {
                    open.addFirst(box);
                }
                continue;
            }
            if (piece instanceof PoolElementStructurePiece pool && pool.getElement().toString().contains(SILO)) {
                if (fresh) {
                    open.add(box);
                }
                continue;
            }
            boxes.add(box);
        }
        if (fresh) {
            this.areas = List.copyOf(open);
        }
        return List.copyOf(boxes);
    }

    public List<BoundingBox> worldAreas() {
        List<BoundingBox> world = new ArrayList<>(moved(this.areas));
        world.addAll(moved(this.seal));
        return world;
    }

    private List<BoundingBox> moved(List<BoundingBox> boxes) {
        List<BoundingBox> world = new ArrayList<>();
        for (BoundingBox area : boxes) {
            world.add(area.moved(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ()));
        }
        return world;
    }

    public List<LockedRustBandedDoorBlockEntity.Face> getHull() {
        if (this.level != null && this.level.getGameTime() - this.hullScan >= HULL_REFRESH) {
            this.hullScan = this.level.getGameTime();
            List<LockedRustBandedDoorBlockEntity.Face> faces = new ArrayList<>();
            for (BoundingBox area : moved(this.areas)) {
                faces.addAll(WardHull.shell(this.level, area));
            }
            this.hull = List.copyOf(faces);
        }
        return this.hull;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.areas = List.copyOf(WardData.readAreas(tag.getList("Areas", Tag.TAG_INT_ARRAY)));
        this.water = !tag.contains("Water") || tag.getBoolean("Water");
        this.power = !tag.contains("Power") || tag.getBoolean("Power");
        this.seal = List.copyOf(WardData.readAreas(tag.getList("Seal", Tag.TAG_INT_ARRAY)));
        this.sealScanned = !this.seal.isEmpty();
        this.registered = false;
        this.hullScan = -HULL_REFRESH;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Areas", WardData.writeAreas(this.areas));
        tag.putBoolean("Water", this.water);
        tag.putBoolean("Power", this.power);
        tag.put("Seal", WardData.writeAreas(this.seal));
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("Areas", WardData.writeAreas(this.areas));
        tag.putBoolean("Water", this.water);
        tag.putBoolean("Power", this.power);
        tag.put("Seal", WardData.writeAreas(this.seal));
        return tag;
    }

    public static boolean sealedAt(Level level, BlockPos pos) {
        for (WardBeaconBlockEntity beacon : LOADED) {
            if (beacon.level != level || beacon.isRemoved() || !beacon.water && !beacon.power) {
                continue;
            }
            for (BoundingBox area : beacon.worldAreas()) {
                if (area.isInside(pos)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        LOADED.add(this);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        LOADED.remove(this);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.registered = false;
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
