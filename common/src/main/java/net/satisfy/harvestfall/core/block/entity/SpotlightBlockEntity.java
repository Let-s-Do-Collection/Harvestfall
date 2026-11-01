package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.harvestfall.core.block.SpotlightBlock;
import net.satisfy.harvestfall.core.entity.BigCheese;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

public class SpotlightBlockEntity extends BlockEntity {
    public static final double PIVOT_HEIGHT = 7.0D / 16.0D;
    private static final Map<UUID, GlobalPos> AIMING = new HashMap<>();
    private static final double MOTIF_RANGE = 32.0D;
    public static boolean motif;
    private static final int[] COLORS = {0xB026FF, 0xE1FF00, 0x00E5FF, 0xFF2BD6};
    private static final int HELPER_COLOR = 0x39FF14;
    private static final float TURN_SPEED = 0.12F;
    private static final float PARTY_TURN_SPEED = 0.3F;
    private static final float ALERT_TURN_SPEED = 0.4F;
    private static final int ALERT_COLOR = 0xFF1A1A;
    private static final int BLAST_COLOR = 0xFFFFFF;
    private static final int STAR_COLOR = 0xFFD98A;
    private static final int SEARCH_COLOR = 0xDDEEFF;
    private static final long STROBE_TICKS = 3L;
    private static final float FOLLOW_TURN_SPEED = 0.2F;
    private static final float MIN_PITCH = -0.35F;
    private static final float MAX_PITCH = 1.5F;
    private static final double ENEMY_RANGE = 24.0D;
    private static final double PLAYER_RANGE = 32.0D;
    private static final double AIM_RANGE = 48.0D;
    private static final int SEARCH_INTERVAL = 10;

    private Mode mode = Mode.RANDOM;
    private Cue cue = Cue.NONE;
    private Vector3f party = new Vector3f(1.0F);
    private Vector3f prevParty = new Vector3f(1.0F);
    private @Nullable BlockPos helperTarget;
    private @Nullable Vec3 manualTarget;
    private @Nullable UUID aimer;
    private int followed = -1;
    private int motifTarget = -1;
    private float yaw;
    private float pitch = 0.55F;
    private float prevYaw;
    private float prevPitch = 0.55F;
    private float glow;
    private float star;
    private int tint = STAR_COLOR;
    private @Nullable DyeColor dye;
    private float prevStar;
    private float prevGlow;
    private boolean aimed;

    public SpotlightBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.SPOTLIGHT.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, SpotlightBlockEntity spotlight) {
        spotlight.prevYaw = spotlight.yaw;
        spotlight.prevPitch = spotlight.pitch;
        spotlight.prevGlow = spotlight.glow;
        float speed = TURN_SPEED;
        float wantedYaw;
        float wantedPitch;
        Vec3 point = spotlight.wantedPoint(level);
        if (point != null) {
            Vector3f local = spotlight.toLocal(point.subtract(spotlight.pivot()));
            wantedYaw = (float) Mth.atan2(-local.x, -local.z);
            wantedPitch = (float) Math.asin(local.y / Math.max(1.0E-4F, local.length()));
            speed = FOLLOW_TURN_SPEED;
        } else {
            float seed = (hash(pos) & 0xFFFF) / 1000.0F;
            float time = level.getGameTime() + seed * 97.0F;
            if (spotlight.mode == Mode.PARTY && spotlight.cue != Cue.NONE) {
                wantedYaw = seed + time * 0.18F;
                wantedPitch = 0.35F + Mth.sin(time * 0.3F + seed) * 0.45F;
                speed = ALERT_TURN_SPEED;
            } else if (spotlight.mode == Mode.PARTY) {
                int step = Mth.floor(BigCheese.beats(level.getGameTime(), 0.0F));
                wantedYaw = seed + step * 0.9F + Mth.sin(step * 2.3F + seed) * 0.8F;
                wantedPitch = (step & 1) == 0 ? 0.85F : 0.3F;
                speed = PARTY_TURN_SPEED;
            } else {
                wantedYaw = seed + time * 0.012F + Mth.sin(time * 0.031F) * 0.9F;
                wantedPitch = 0.55F + Mth.sin(time * 0.047F + seed) * 0.3F;
            }
        }
        wantedPitch = Mth.clamp(wantedPitch, MIN_PITCH, MAX_PITCH);
        if (!spotlight.aimed) {
            spotlight.yaw = spotlight.prevYaw = wantedYaw;
            spotlight.pitch = spotlight.prevPitch = wantedPitch;
            spotlight.aimed = true;
        }
        float turn = Mth.wrapDegrees((wantedYaw - spotlight.yaw) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        spotlight.yaw += turn * speed;
        spotlight.pitch += (wantedPitch - spotlight.pitch) * speed;
        boolean tinted = spotlight.cue == Cue.STAR || spotlight.cue == Cue.SEARCH || spotlight.cue == Cue.ALERT && spotlight.mode != Mode.PARTY;
        spotlight.glow += ((spotlight.helperTarget != null && !tinted ? 1.0F : 0.0F) - spotlight.glow) * 0.15F;
        spotlight.prevStar = spotlight.star;
        spotlight.star += ((tinted ? 1.0F : 0.0F) - spotlight.star) * 0.2F;
        if (tinted) {
            spotlight.tint = spotlight.cue == Cue.STAR ? STAR_COLOR : spotlight.cue == Cue.SEARCH ? SEARCH_COLOR : ALERT_COLOR;
        }
        spotlight.prevParty = spotlight.party;
        spotlight.party = spotlight.party.lerp(spotlight.partyTarget(level), 0.5F);
    }

    private Vector3f partyTarget(Level level) {
        int rgb = switch (this.cue) {
            case ALERT, STROBE -> ALERT_COLOR;
            case BLAST -> BLAST_COLOR;
            default -> Mth.hsvToRgb((Mth.floor(BigCheese.beats(level.getGameTime(), 0.0F)) * 0.13F + (hash(this.worldPosition) & 0xFF) / 255.0F) % 1.0F, 0.85F, 1.0F);
        };
        return new Vector3f(((rgb >> 16) & 0xFF) / 255.0F, ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F);
    }

    public float getIntensity() {
        if (this.mode != Mode.PARTY || this.level == null) {
            return 1.0F;
        }
        return switch (this.cue) {
            case STROBE -> PlatformHelper.reduceFlashingLights() ? 1.0F : (this.level.getGameTime() / STROBE_TICKS) % 2 == 0 ? 1.4F : 0.1F;
            case BLAST -> PlatformHelper.reduceFlashingLights() ? 1.0F : 2.2F;
            default -> 1.0F;
        };
    }

    public void setCue(Cue cue) {
        if (this.cue != cue) {
            this.cue = cue;
            sync();
        }
    }

    private @Nullable Vec3 wantedPoint(Level level) {
        if (this.helperTarget != null) {
            return Vec3.atCenterOf(this.helperTarget).add(0.0D, 0.5D, 0.0D);
        }
        if (motif && (hash(this.worldPosition) & 1) == 0) {
            BigCheese cheese = this.motifTarget >= 0 && level.getEntity(this.motifTarget) instanceof BigCheese found && found.isAlive() ? found : null;
            if (searchTick(level)) {
                Vec3 center = Vec3.atCenterOf(this.worldPosition);
                cheese = level.getEntitiesOfClass(BigCheese.class, new AABB(this.worldPosition).inflate(MOTIF_RANGE), BigCheese::isAlive)
                        .stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(center))).orElse(null);
                this.motifTarget = cheese == null ? -1 : cheese.getId();
            }
            if (cheese != null) {
                return cheese.position().add(0.0D, 1.6D, 0.0D);
            }
        }
        if (this.aimer != null) {
            Player player = level.getPlayerByUUID(this.aimer);
            if (player != null) {
                return aimPoint(player);
            }
        }
        return switch (this.mode) {
            case MANUAL -> this.manualTarget;
            case ENEMIES -> follow(level, ENEMY_RANGE, entity -> entity instanceof Enemy);
            case PLAYERS -> follow(level, PLAYER_RANGE, entity -> entity instanceof Player player && !player.isSpectator());
            default -> null;
        };
    }

    private @Nullable Vec3 follow(Level level, double range, Predicate<Entity> filter) {
        Entity current = this.followed >= 0 ? level.getEntity(this.followed) : null;
        boolean valid = current instanceof LivingEntity living && living.isAlive() && filter.test(current) && current.distanceToSqr(Vec3.atCenterOf(this.worldPosition)) <= range * range;
        if (!valid) {
            current = null;
            this.followed = -1;
        }
        if (searchTick(level)) {
            Vec3 center = Vec3.atCenterOf(this.worldPosition);
            current = level.getEntitiesOfClass(LivingEntity.class, new AABB(this.worldPosition).inflate(range), entity -> entity.isAlive() && filter.test(entity))
                    .stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(center))).orElse(null);
            this.followed = current == null ? -1 : current.getId();
        }
        return current == null ? null : current.position().add(0.0D, current.getBbHeight() * 0.6D, 0.0D);
    }

    private boolean searchTick(Level level) {
        return Math.floorMod(level.getGameTime() + hash(this.worldPosition), SEARCH_INTERVAL) == 0;
    }

    private static int hash(BlockPos pos) {
        return Mth.murmurHash3Mixer(pos.getX() * 73856093 ^ pos.getY() * 19349663 ^ pos.getZ() * 83492791);
    }

    public Direction getFacing() {
        return this.getBlockState().hasProperty(SpotlightBlock.FACING) ? this.getBlockState().getValue(SpotlightBlock.FACING) : Direction.UP;
    }

    public Quaternionf getMount() {
        return mount(getFacing());
    }

    public static Quaternionf mount(Direction facing) {
        return switch (facing) {
            case DOWN -> new Quaternionf().rotateYXZ(0.0F, -Mth.PI, 0.0F);
            case NORTH -> new Quaternionf().rotateYXZ(0.0F, -Mth.HALF_PI, 0.0F);
            case SOUTH -> new Quaternionf().rotateYXZ(-Mth.PI, -Mth.HALF_PI, 0.0F);
            case EAST -> new Quaternionf().rotateYXZ(-Mth.HALF_PI, -Mth.HALF_PI, 0.0F);
            case WEST -> new Quaternionf().rotateYXZ(-Mth.PI * 1.5F, -Mth.HALF_PI, 0.0F);
            default -> new Quaternionf();
        };
    }

    public Vec3 pivot() {
        Vector3f offset = getMount().transform(new Vector3f(0.0F, (float) (PIVOT_HEIGHT - 0.5D), 0.0F));
        return Vec3.atCenterOf(this.worldPosition).add(offset.x, offset.y, offset.z);
    }

    private Vector3f toLocal(Vec3 world) {
        return getMount().conjugate().transform(new Vector3f((float) world.x, (float) world.y, (float) world.z));
    }

    public float getYaw(float partialTick) {
        return this.prevYaw + Mth.wrapDegrees((this.yaw - this.prevYaw) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * partialTick;
    }

    public float getPitch(float partialTick) {
        return Mth.lerp(partialTick, this.prevPitch, this.pitch);
    }

    public int getColor(float partialTick) {
        int base;
        if (this.mode == Mode.PARTY) {
            Vector3f color = new Vector3f(this.prevParty).lerp(this.party, partialTick);
            base = (int) (color.x * 255.0F) << 16 | (int) (color.y * 255.0F) << 8 | (int) (color.z * 255.0F);
        } else {
            base = this.dye != null ? this.dye.getFireworkColor() : COLORS[Math.floorMod(hash(this.worldPosition), COLORS.length)];
        }
        float helper = Mth.lerp(partialTick, this.prevGlow, this.glow);
        int r = (int) Mth.lerp(helper, (base >> 16) & 0xFF, (HELPER_COLOR >> 16) & 0xFF);
        int g = (int) Mth.lerp(helper, (base >> 8) & 0xFF, (HELPER_COLOR >> 8) & 0xFF);
        int b = (int) Mth.lerp(helper, base & 0xFF, HELPER_COLOR & 0xFF);
        float star = Mth.lerp(partialTick, this.prevStar, this.star);
        r = (int) Mth.lerp(star, r, (this.tint >> 16) & 0xFF);
        g = (int) Mth.lerp(star, g, (this.tint >> 8) & 0xFF);
        b = (int) Mth.lerp(star, b, this.tint & 0xFF);
        return r << 16 | g << 8 | b;
    }

    public Mode getMode() {
        return this.mode;
    }

    public boolean isAiming() {
        return this.aimer != null;
    }

    public boolean isHelping() {
        return this.helperTarget != null;
    }

    public void setTarget(@Nullable BlockPos target) {
        if (target == null ? this.helperTarget == null : target.equals(this.helperTarget)) {
            return;
        }
        this.helperTarget = target == null ? null : target.immutable();
        sync();
    }

    public void cycleMode(ServerPlayer player) {
        if (this.aimer != null) {
            stopAiming();
        }
        this.helperTarget = null;
        this.cue = Cue.NONE;
        Mode next = this.mode.next();
        if (next == Mode.MANUAL && this.manualTarget == null) {
            next = next.next();
        }
        this.mode = next;
        sync();
        click(1.2F);
        BlockNotice.send(player, this.worldPosition, Component.translatable("notice.harvestfall.spotlight.mode." + this.mode.getSerializedName()));
    }

    public boolean dye(ServerPlayer player, DyeColor color) {
        if (this.dye == color) {
            return false;
        }
        this.dye = color;
        sync();
        if (this.level != null) {
            this.level.playSound(null, this.worldPosition, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        BlockNotice.send(player, this.worldPosition, Component.translatable("notice.harvestfall.spotlight.dyed"));
        return true;
    }

    public static void clearAiming() {
        AIMING.clear();
    }

    public void toggleAiming(ServerPlayer player) {
        if (player.getUUID().equals(this.aimer)) {
            stopAiming();
            BlockNotice.send(player, this.worldPosition, Component.translatable("notice.harvestfall.spotlight.aim_cancelled"));
            return;
        }
        GlobalPos previous = AIMING.get(player.getUUID());
        ServerLevel previousLevel = previous != null ? player.server.getLevel(previous.dimension()) : null;
        if (previousLevel != null && previousLevel.isLoaded(previous.pos()) && previousLevel.getBlockEntity(previous.pos()) instanceof SpotlightBlockEntity other && other != this) {
            other.stopAiming();
        }
        this.aimer = player.getUUID();
        AIMING.put(player.getUUID(), GlobalPos.of(player.level().dimension(), this.worldPosition));
        sync();
        click(1.6F);
        BlockNotice.send(player, this.worldPosition, Component.translatable("notice.harvestfall.spotlight.aiming"));
    }

    public void stopAiming() {
        if (this.aimer == null) {
            return;
        }
        AIMING.remove(this.aimer);
        this.aimer = null;
        sync();
    }

    private static Vec3 aimPoint(Player player) {
        HitResult hit = player.pick(AIM_RANGE, 1.0F, false);
        return hit.getType() == HitResult.Type.MISS ? player.getEyePosition().add(player.getLookAngle().scale(AIM_RANGE)) : hit.getLocation();
    }

    public static boolean confirmAim(ServerPlayer player, @Nullable BlockPos clicked) {
        GlobalPos aiming = AIMING.get(player.getUUID());
        if (aiming == null || !aiming.dimension().equals(player.level().dimension()) || player.isShiftKeyDown() && aiming.pos().equals(clicked)) {
            return false;
        }
        if (!(player.serverLevel().getBlockEntity(aiming.pos()) instanceof SpotlightBlockEntity spotlight)) {
            AIMING.remove(player.getUUID());
            return false;
        }
        spotlight.manualTarget = aimPoint(player);
        spotlight.mode = Mode.MANUAL;
        spotlight.stopAiming();
        spotlight.click(0.8F);
        BlockNotice.send(player, spotlight.worldPosition, Component.translatable("notice.harvestfall.spotlight.aim_set"));
        return true;
    }

    private void click(float pitch) {
        if (this.level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5F, pitch);
        }
    }

    private void sync() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        readSynced(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        writeSynced(tag, false);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        writeSynced(tag, true);
        return tag;
    }

    private void writeSynced(CompoundTag tag, boolean client) {
        tag.putString("Mode", this.mode.getSerializedName());
        if (this.dye != null) {
            tag.putString("Dye", this.dye.getSerializedName());
        }
        if (client) {
            tag.putString("Cue", this.cue.getSerializedName());
        }
        if (this.helperTarget != null) {
            tag.put("Target", NbtUtils.writeBlockPos(this.helperTarget));
        }
        if (this.manualTarget != null) {
            writeAimOffset(tag, this.manualTarget.subtract(Vec3.atLowerCornerOf(this.worldPosition)));
        }
        if (client && this.aimer != null) {
            tag.putUUID("Aimer", this.aimer);
        }
    }

    private void readSynced(CompoundTag tag) {
        this.mode = Mode.byName(tag.getString("Mode"));
        this.dye = tag.contains("Dye") ? DyeColor.byName(tag.getString("Dye"), null) : null;
        this.cue = Cue.byName(tag.getString("Cue"));
        this.helperTarget = NbtUtils.readBlockPos(tag, "Target").orElse(null);
        Vec3 offset = readAimOffset(tag);
        this.manualTarget = offset != null ? Vec3.atLowerCornerOf(this.worldPosition).add(offset) : tag.contains("AimX") ? new Vec3(tag.getDouble("AimX"), tag.getDouble("AimY"), tag.getDouble("AimZ")) : null;
        this.aimer = tag.hasUUID("Aimer") ? tag.getUUID("Aimer") : null;
    }

    public static @Nullable Vec3 readAimOffset(CompoundTag tag) {
        return tag.contains("AimDX") ? new Vec3(tag.getDouble("AimDX"), tag.getDouble("AimDY"), tag.getDouble("AimDZ")) : null;
    }

    public static void writeAimOffset(CompoundTag tag, Vec3 offset) {
        tag.putDouble("AimDX", offset.x);
        tag.putDouble("AimDY", offset.y);
        tag.putDouble("AimDZ", offset.z);
    }

    public static void clearAim(CompoundTag tag) {
        for (String key : new String[]{"AimX", "AimY", "AimZ", "AimDX", "AimDY", "AimDZ"}) {
            tag.remove(key);
        }
    }

    public enum Mode implements StringRepresentable {
        RANDOM, ENEMIES, PLAYERS, PARTY, MANUAL;

        public Mode next() {
            return values()[(this.ordinal() + 1) % values().length];
        }

        public static Mode byName(String name) {
            for (Mode mode : values()) {
                if (mode.getSerializedName().equals(name)) {
                    return mode;
                }
            }
            return RANDOM;
        }

        @Override
        public @NotNull String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public enum Cue implements StringRepresentable {
        NONE, ALERT, STROBE, BLAST, STAR, SEARCH;

        public static Cue byName(String name) {
            for (Cue cue : values()) {
                if (cue.getSerializedName().equals(name)) {
                    return cue;
                }
            }
            return NONE;
        }

        @Override
        public @NotNull String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
