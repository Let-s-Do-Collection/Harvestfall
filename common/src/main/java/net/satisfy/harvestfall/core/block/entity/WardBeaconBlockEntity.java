package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.block.TransformerBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.ward.WardData;
import net.satisfy.harvestfall.core.ward.WardHull;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class WardBeaconBlockEntity extends BlockEntity {
    private static final int CHECK_INTERVAL = 20;
    private static final int TRANSFORMER_RANGE = 12;
    private static final int TANK_RANGE = 16;
    private static final int HULL_REFRESH = 40;
    private List<BoundingBox> areas = List.of();
    private boolean registered;
    private List<BlockPos> transformers = List.of();
    private boolean water = true;
    private boolean power = true;
    private List<LockedIronBandedDoorBlockEntity.Face> hull = List.of();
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
        }
        if (level.getGameTime() % CHECK_INTERVAL == 0L) {
            beacon.updateStrands(serverLevel);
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
        level.destroyBlock(this.worldPosition, false);
    }

    public List<BoundingBox> worldAreas() {
        List<BoundingBox> world = new ArrayList<>();
        for (BoundingBox area : this.areas) {
            world.add(area.moved(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ()));
        }
        return world;
    }

    public List<LockedIronBandedDoorBlockEntity.Face> getHull() {
        if (this.level != null && this.level.getGameTime() - this.hullScan >= HULL_REFRESH) {
            this.hullScan = this.level.getGameTime();
            List<LockedIronBandedDoorBlockEntity.Face> faces = new ArrayList<>();
            for (BoundingBox area : worldAreas()) {
                faces.addAll(WardHull.scan(this.level, AABB.of(area)));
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
        this.registered = false;
        this.hullScan = -HULL_REFRESH;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Areas", WardData.writeAreas(this.areas));
        tag.putBoolean("Water", this.water);
        tag.putBoolean("Power", this.power);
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
        return tag;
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
