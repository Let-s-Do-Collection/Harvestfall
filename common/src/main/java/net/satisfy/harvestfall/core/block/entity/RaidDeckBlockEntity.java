package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.block.HoedownFloorBlock;
import net.satisfy.harvestfall.core.block.HoedownFloorBlock.Tile;
import net.satisfy.harvestfall.core.block.RaidDeckBlock;
import net.satisfy.harvestfall.core.entity.BigCheese;
import net.satisfy.harvestfall.core.entity.RavingPillager;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;

public class RaidDeckBlockEntity extends BlockEntity {
    public static final int COUNTDOWN = 1200;
    public static final double PARTY_RANGE = 48.0D;
    public static final Set<RaidDeckBlockEntity> PLAYING = Collections.newSetFromMap(new WeakHashMap<>());
    private static final int CROWD_INTERVAL = 20;
    private static final double CROWD_RANGE = 12.0D;
    private static final int CROWD_MIN_DISTANCE = 3;
    private static final int CROWD_MAX_DISTANCE = 9;
    private static final int CROWD_TRIES = 8;

    private ItemStack disc = ItemStack.EMPTY;
    private int countdown;
    private float spin;
    private float previousSpin;
    private boolean bossNearby;
    private final Map<BlockPos, BlockState> arena = new HashMap<>();
    private @Nullable BlockPos stage;
    private float stageYaw;
    private boolean bound;
    private boolean playing;
    private final JukeboxSongPlayer songPlayer;

    public RaidDeckBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.RAID_DECK.get(), pos, state);
        this.songPlayer = new JukeboxSongPlayer(this::onSongChanged, pos);
    }

    private void onSongChanged() {
        boolean now = this.songPlayer.isPlaying();
        if (now != this.playing) {
            this.playing = now;
            sync();
        } else {
            setChanged();
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RaidDeckBlockEntity deck) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        deck.songPlayer.tick(level, state);
        if (!deck.bound && level.getGameTime() % 100L == 0L && deck.isBossAround()) {
            deck.bound = true;
            deck.sync();
        }
        if (deck.countdown <= 0) {
            return;
        }
        deck.countdown--;
        if (deck.countdown > 0 && deck.countdown % CROWD_INTERVAL == 0) {
            deck.growCrowd(serverLevel);
        }
        if (deck.countdown % 40 == 0 && deck.countdown > 0) {
            serverLevel.sendParticles(ParticleTypes.NOTE, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D, 0, deck.progress(), 0.0D, 0.0D, 1.0D);
        }
        if (deck.countdown == 0) {
            deck.dropTheBeat(serverLevel);
            deck.sync();
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, RaidDeckBlockEntity deck) {
        deck.previousSpin = deck.spin;
        if (deck.countdown > 0) {
            deck.countdown--;
            deck.spin += 4.0F + 20.0F * deck.progress();
            PLAYING.add(deck);
        } else {
            PLAYING.remove(deck);
            if (deck.playing) {
                deck.spin += 12.0F;
            }
            if (level.getGameTime() % 10L == 0L) {
                deck.bossNearby = deck.hasDisc() && deck.isBossAround();
            }
            if (deck.bossNearby) {
                deck.spin += 24.0F;
            }
        }
    }

    private void growCrowd(ServerLevel level) {
        int wanted = Mth.ceil(progress() * Math.max(PlatformHelper.getBigCheeseMinRavingPillagers(), PlatformHelper.getBigCheeseMaxRavingPillagers()));
        int present = level.getEntitiesOfClass(RavingPillager.class, new AABB(this.worldPosition).inflate(CROWD_RANGE), LivingEntity::isAlive).size();
        if (present >= wanted) {
            return;
        }
        RandomSource random = level.getRandom();
        for (int i = 0; i < CROWD_TRIES; i++) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            float distance = CROWD_MIN_DISTANCE + random.nextFloat() * (CROWD_MAX_DISTANCE - CROWD_MIN_DISTANCE);
            BlockPos spot = groundNear(level, this.worldPosition.offset(Mth.floor(Mth.cos(angle) * distance), 0, Mth.floor(Mth.sin(angle) * distance)));
            if (spot == null) {
                continue;
            }
            RavingPillager raving_pillager = EntityTypeRegistry.RAVING_PILLAGER.get().create(level);
            if (raving_pillager == null) {
                return;
            }
            float yaw = (float) (Mth.atan2(this.worldPosition.getZ() - spot.getZ(), this.worldPosition.getX() - spot.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            raving_pillager.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, yaw, 0.0F);
            raving_pillager.setYHeadRot(yaw);
            raving_pillager.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.MOB_SUMMONED, null);
            level.addFreshEntity(raving_pillager);
            level.sendParticles(ParticleTypes.NOTE, spot.getX() + 0.5D, spot.getY() + 2.2D, spot.getZ() + 0.5D, 0, random.nextDouble(), 0.0D, 0.0D, 1.0D);
            return;
        }
    }

    private static BlockPos groundNear(ServerLevel level, BlockPos column) {
        for (int dy = 3; dy >= -4; dy--) {
            BlockPos pos = column.above(dy);
            if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                    && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                    && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
                    && level.getFluidState(pos).isEmpty()) {
                return pos;
            }
        }
        return null;
    }

    public static @Nullable RaidDeckBlockEntity nearest(ServerLevel level, BlockPos center) {
        RaidDeckBlockEntity best = null;
        double distance = PARTY_RANGE * PARTY_RANGE;
        int reach = Mth.ceil(PARTY_RANGE / 16.0D);
        ChunkPos middle = new ChunkPos(center);
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(middle.x + x, middle.z + z);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity entity : chunk.getBlockEntities().values()) {
                    if (entity instanceof RaidDeckBlockEntity deck && deck.worldPosition.distSqr(center) < distance) {
                        distance = deck.worldPosition.distSqr(center);
                        best = deck;
                    }
                }
            }
        }
        return best;
    }

    public void remember(BlockPos stage, float yaw, Map<BlockPos, BlockState> broken) {
        this.bound = true;
        this.stage = stage.immutable();
        this.stageYaw = yaw;
        this.arena.putAll(broken);
        setChanged();
    }

    private void rebuild(ServerLevel level) {
        for (Map.Entry<BlockPos, BlockState> entry : this.arena.entrySet()) {
            BlockPos pos = entry.getKey();
            if (!level.getBlockState(pos).canBeReplaced()) {
                continue;
            }
            BlockState state = entry.getValue();
            if (state.is(ObjectRegistry.HOEDOWN_FLOOR.get())) {
                state = state.setValue(HoedownFloorBlock.TILE, Tile.NEUTRAL).setValue(HoedownFloorBlock.LIT, false);
            }
            level.setBlock(pos, state, Block.UPDATE_ALL);
            level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 1.1D, pos.getZ() + 0.5D, 1, 0.2D, 0.05D, 0.2D, 0.01D);
        }
        this.arena.clear();
    }

    private void dropTheBeat(ServerLevel level) {
        rebuild(level);
        Direction facing = getBlockState().getValue(RaidDeckBlock.FACING);
        BlockPos spot = this.stage != null ? this.stage : this.worldPosition.relative(facing.getOpposite());
        BigCheese cheese = EntityTypeRegistry.BIG_CHEESE.get().create(level);
        if (cheese == null) {
            return;
        }
        float yaw = this.stage != null ? this.stageYaw : facing.toYRot();
        cheese.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, yaw, 0.0F);
        cheese.setYHeadRot(yaw);
        cheese.setYBodyRot(yaw);
        cheese.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.TRIGGERED, null);
        level.addFreshEntity(cheese);
        double x = spot.getX() + 0.5D;
        double y = spot.getY();
        double z = spot.getZ() + 0.5D;
        level.playSound(null, x, y, z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.HOSTILE, 3.0F, 1.0F);
        level.playSound(null, x, y, z, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.HOSTILE, 3.0F, 1.0F);
        level.sendParticles(ParticleTypes.FIREWORK, x, y + 1.5D, z, 80, 0.5D, 1.0D, 0.5D, 0.3D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.5D, z, 30, 0.6D, 0.4D, 0.6D, 0.02D);
    }

    public void insert(ItemStack stack) {
        this.disc = stack;
        sync();
    }

    public boolean isBound() {
        return this.bound;
    }

    public boolean isPlaying() {
        return this.playing;
    }

    public boolean playSong(ItemStack stack) {
        if (this.level == null) {
            return false;
        }
        Optional<Holder<JukeboxSong>> song = JukeboxSong.fromStack(this.level.registryAccess(), stack);
        if (song.isEmpty()) {
            return false;
        }
        this.disc = stack;
        this.songPlayer.play(this.level, song.get());
        sync();
        return true;
    }

    public ItemStack takeDisc() {
        if (this.level != null && this.songPlayer.isPlaying()) {
            this.songPlayer.stop(this.level, getBlockState());
        }
        ItemStack taken = this.disc;
        this.disc = ItemStack.EMPTY;
        this.countdown = 0;
        sync();
        return taken;
    }

    public void startCountdown() {
        this.countdown = COUNTDOWN;
        if (this.level instanceof ServerLevel serverLevel) {
            rebuild(serverLevel);
        }
        if (this.level != null) {
            this.level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.RECORDS, 1.5F, 0.5F);
        }
        sync();
    }

    public boolean hasDisc() {
        return !this.disc.isEmpty();
    }

    public ItemStack getDisc() {
        return this.disc;
    }

    public boolean isCountingDown() {
        return this.countdown > 0;
    }

    public int getCountdown() {
        return this.countdown;
    }

    public float progress() {
        return this.countdown <= 0 ? 0.0F : 1.0F - (float) this.countdown / COUNTDOWN;
    }

    public boolean isBossAround() {
        return this.level != null && !this.level.getEntitiesOfClass(BigCheese.class, new AABB(this.worldPosition).inflate(PARTY_RANGE), LivingEntity::isAlive).isEmpty();
    }

    public boolean isPartyRunning() {
        return isCountingDown() || isBossAround();
    }

    public float getSpin(float partialTick) {
        return Mth.lerp(partialTick, this.previousSpin, this.spin);
    }

    private void sync() {
        setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        PLAYING.remove(this);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.disc = tag.contains("Disc") ? ItemStack.parseOptional(registries, tag.getCompound("Disc")) : ItemStack.EMPTY;
        this.countdown = tag.getInt("Countdown");
        this.bound = tag.getBoolean("Bound");
        this.playing = tag.getBoolean("Playing");
        if (tag.contains("SongTicks") && this.level != null && !this.level.isClientSide && !this.disc.isEmpty()) {
            JukeboxSong.fromStack(registries, this.disc).ifPresent(song -> this.songPlayer.setSongWithoutPlaying(song, tag.getLong("SongTicks")));
        }
        this.stage = tag.contains("Stage") ? BlockPos.of(tag.getLong("Stage")) : null;
        this.stageYaw = tag.getFloat("StageYaw");
        this.arena.clear();
        HolderGetter<Block> blocks = registries.lookupOrThrow(Registries.BLOCK);
        for (Tag entry : tag.getList("Arena", Tag.TAG_COMPOUND)) {
            CompoundTag block = (CompoundTag) entry;
            this.arena.put(BlockPos.of(block.getLong("Pos")), NbtUtils.readBlockState(blocks, block.getCompound("State")));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.disc.isEmpty()) {
            tag.put("Disc", this.disc.save(registries));
        }
        tag.putInt("Countdown", this.countdown);
        tag.putBoolean("Bound", this.bound);
        if (this.songPlayer.getSong() != null) {
            tag.putLong("SongTicks", this.songPlayer.getTicksSinceSongStarted());
        }
        if (this.stage != null) {
            tag.putLong("Stage", this.stage.asLong());
            tag.putFloat("StageYaw", this.stageYaw);
        }
        ListTag list = new ListTag();
        for (Map.Entry<BlockPos, BlockState> entry : this.arena.entrySet()) {
            CompoundTag block = new CompoundTag();
            block.putLong("Pos", entry.getKey().asLong());
            block.put("State", NbtUtils.writeBlockState(entry.getValue()));
            list.add(block);
        }
        tag.put("Arena", list);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (!this.disc.isEmpty()) {
            tag.put("Disc", this.disc.save(registries));
        }
        tag.putInt("Countdown", this.countdown);
        tag.putBoolean("Bound", this.bound);
        tag.putBoolean("Playing", this.playing);
        return tag;
    }
}
