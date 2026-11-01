package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.block.ShutterBlock;
import net.satisfy.harvestfall.core.block.WindowsillLedgeBlock;
import net.satisfy.harvestfall.platform.PlatformHelper;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.core.util.Bumps;

public class ShutterBlockEntity extends BlockEntity {
    public static final float OPEN_ANGLE = 180.0F;
    private static final float AXIS_OFFSET = 1.5F / 16.0F;
    private static final double HALF_THICKNESS = 1.6 / 16.0;
    private static final float KNOCK_SPEED = 1.0F;
    private static final int STORM_CHECK_INTERVAL = 20;
    private static final double PHYSICS_RANGE = 48.0;
    private static final int STORM_BREAK_CHANCE = 30;
    private static final int RAPID_WINDOW = 40;
    private static final int RAPID_TOGGLES = 3;
    private static final int RAPID_BREAK_CHANCE = 3;
    private static final float SHELTERED_STRENGTH = 0.1F;
    private static final float OPEN_SPRING = 0.006F;
    private static final float CLOSED_SPRING = 0.035F;
    private static final float DAMPING = 0.94F;
    private static final float TOGGLE_KICK = 15.0F;
    private static final float LATCH_SPEED = 12.0F;
    private static final float BANG_SPEED = 1.5F;
    private static final float BOUNCE = 0.35F;
    private static final int GUST_LENGTH = 14;
    private static final float CREAK_SPEED = 1.5F;
    private static final int CREAK_LENGTH = 190;

    private final long seed;
    private float angle = Float.NaN;
    private float previousAngle;
    private float velocity;
    private boolean wasOpen;
    private boolean sheltered;
    private float maxAngle = OPEN_ANGLE;
    private BlockPos obstacle;
    private int bangCooldown;
    private int creakCooldown;
    private long lastToggle;
    private ShutterBlockEntity leader;
    private BlockState leaderFor;
    private int rapidToggles;
    private boolean touched;

    public ShutterBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.SHUTTER.get(), pos, state);
        this.seed = Mth.getSeed(pos.getX(), 0, pos.getZ());
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, ShutterBlockEntity shutter) {
        if (shutter.leader() != shutter) {
            return;
        }
        boolean open = state.getValue(ShutterBlock.OPEN);
        boolean latched = state.getValue(ShutterBlock.LATCHED);
        if (level.getNearestPlayer(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, PHYSICS_RANGE, false) == null) {
            float rest = open ? shutter.maxAngle : 0.0F;
            shutter.angle = rest;
            shutter.previousAngle = rest;
            shutter.velocity = 0.0F;
            shutter.wasOpen = open;
            return;
        }
        if (Float.isNaN(shutter.angle) || level.getGameTime() % 20L == 0L) {
            shutter.sheltered = true;
            shutter.maxAngle = OPEN_ANGLE;
            shutter.obstacle = null;
            for (BlockPos part = pos; ShutterBlock.sameColumn(state, level.getBlockState(part)); part = part.above()) {
                shutter.sheltered &= !level.canSeeSky(part);
                BlockPos beside = part.relative(ShutterBlock.hingeSide(state));
                float limit = limitAngle(level, state, beside);
                if (limit < shutter.maxAngle) {
                    shutter.maxAngle = limit;
                    shutter.obstacle = beside;
                }
            }
        }
        float maxAngle = shutter.maxAngle;
        float target = open ? maxAngle : 0.0F;
        if (Float.isNaN(shutter.angle)) {
            shutter.angle = target;
            shutter.previousAngle = target;
            shutter.wasOpen = open;
        }
        shutter.previousAngle = shutter.angle;
        if (shutter.bangCooldown > 0) {
            shutter.bangCooldown--;
        }
        if (shutter.creakCooldown > 0) {
            shutter.creakCooldown--;
        }
        if (open != shutter.wasOpen) {
            shutter.velocity += open ? TOGGLE_KICK : -TOGGLE_KICK;
            shutter.wasOpen = open;
        }
        if (!PlatformHelper.isShutterSwingingEnabled()) {
            shutter.angle = Mth.approach(shutter.angle, target, LATCH_SPEED);
            shutter.velocity = 0.0F;
            return;
        }
        if (latched && Math.abs(shutter.velocity) < 1.0F) {
            shutter.angle = Mth.approach(shutter.angle, target, LATCH_SPEED);
            shutter.velocity = 0.0F;
            return;
        }
        float strength = shutter.sheltered ? SHELTERED_STRENGTH : WindVaneBlockEntity.strength(level, 1.0F);
        float gust = shutter.gust(level.getGameTime(), strength);
        float force;
        if (open) {
            force = (target - shutter.angle) * OPEN_SPRING - gust * (0.3F + 2.6F * strength * strength);
        } else {
            force = -shutter.angle * CLOSED_SPRING + Math.max(0.0F, gust - 0.4F) * 3.0F * strength * strength * strength;
        }
        shutter.velocity = (shutter.velocity + force) * DAMPING;
        shutter.angle += shutter.velocity;
        if (shutter.creakCooldown == 0 && Math.abs(shutter.velocity) > CREAK_SPEED) {
            shutter.creakCooldown = CREAK_LENGTH + level.getRandom().nextInt(100);
            level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundEventRegistry.SHUTTER_CREAK.get(), SoundSource.BLOCKS, Mth.clamp(Math.abs(shutter.velocity) / 10.0F, 0.3F, 1.0F), 0.9F + level.getRandom().nextFloat() * 0.2F, false);
        }
        if (shutter.angle > maxAngle) {
            shutter.knock(level, Math.abs(shutter.velocity));
            shutter.hit(level, pos, maxAngle);
        } else if (shutter.angle < 0.0F) {
            shutter.hit(level, pos, 0.0F);
        }
    }

    public static float limitAngle(Level level, BlockState shutter, BlockPos beside) {
        BlockState state = level.getBlockState(beside);
        VoxelShape shape = state.getCollisionShape(level, beside);
        if (shape.isEmpty()) {
            return OPEN_ANGLE;
        }
        Direction facing = shutter.getValue(ShutterBlock.FACING);
        Direction hinge = ShutterBlock.hingeSide(shutter);
        float limit = OPEN_ANGLE;
        for (AABB box : shape.toAabbs()) {
            double outMin = facing.getAxisDirection() == Direction.AxisDirection.POSITIVE ? box.min(facing.getAxis()) : 1.0 - box.max(facing.getAxis());
            double outMax = facing.getAxisDirection() == Direction.AxisDirection.POSITIVE ? box.max(facing.getAxis()) : 1.0 - box.min(facing.getAxis());
            double alongMin = hinge.getAxisDirection() == Direction.AxisDirection.POSITIVE ? box.min(hinge.getAxis()) : 1.0 - box.max(hinge.getAxis());
            double alongMax = hinge.getAxisDirection() == Direction.AxisDirection.POSITIVE ? box.max(hinge.getAxis()) : 1.0 - box.min(hinge.getAxis());
            for (double along : new double[]{alongMin, alongMax}) {
                for (double out : new double[]{outMin, outMax}) {
                    limit = Math.min(limit, contactAngle(along, out - AXIS_OFFSET));
                }
            }
        }
        return limit;
    }

    private static float contactAngle(double along, double out) {
        if (along * along + out * out > 1.0) {
            return OPEN_ANGLE;
        }
        for (float opening = 0.0F; opening <= OPEN_ANGLE; opening += 1.0F) {
            double phi = Math.toRadians(OPEN_ANGLE - opening);
            double clearance = along * Math.sin(phi) - out * Math.cos(phi);
            double reach = along * Math.cos(phi) + out * Math.sin(phi);
            if (clearance < HALF_THICKNESS && reach > 0.0) {
                return Math.max(0.0F, opening - 1.0F);
            }
        }
        return OPEN_ANGLE;
    }

    private void knock(Level level, float speed) {
        if (obstacle == null || speed < KNOCK_SPEED) {
            return;
        }
        BlockState state = level.getBlockState(obstacle);
        if (!(state.getBlock() instanceof WindowsillLedgeBlock)) {
            return;
        }
        BlockPos lowerPos = WindowsillLedgeBlock.lowerPos(state, obstacle);
        BlockState lower = level.getBlockState(lowerPos);
        if (lower.getBlock() instanceof WindowsillLedgeBlock && level.getBlockEntity(lowerPos) instanceof WindowsillLedgeBlockEntity ledge) {
            ledge.knock(WindowsillLedgeBlock.nearestPot(lower, ShutterBlock.hingeSide(getBlockState()).getOpposite()), speed * 1.5F);
            level.playLocalSound(lowerPos.getX() + 0.5D, lowerPos.getY() + 1.0D, lowerPos.getZ() + 0.5D, SoundEvents.DECORATED_POT_HIT, SoundSource.BLOCKS, Mth.clamp(speed / 10.0F, 0.2F, 0.8F), 1.0F + level.getRandom().nextFloat() * 0.2F, false);
        }
    }

    public static void onPlayerToggle(Level level, BlockPos pos, BlockState state, boolean open) {
        if (!(level.getBlockEntity(pos) instanceof ShutterBlockEntity shutter)) {
            return;
        }
        long now = level.getGameTime();
        shutter.rapidToggles = now - shutter.lastToggle <= RAPID_WINDOW ? shutter.rapidToggles + 1 : 1;
        shutter.lastToggle = now;
        if (!open || shutter.rapidToggles < RAPID_TOGGLES || !PlatformHelper.isShutterBreakingPotsEnabled()) {
            return;
        }
        for (BlockPos part = pos; ShutterBlock.sameColumn(state, level.getBlockState(part)); part = part.below()) {
            pos = part;
        }
        for (BlockPos part = pos; ShutterBlock.sameColumn(state, level.getBlockState(part)); part = part.above()) {
            if (level.getRandom().nextInt(RAPID_BREAK_CHANCE) == 0) {
                breakObstructingPot(level, part, state);
            }
        }
    }

    private static void breakObstructingPot(Level level, BlockPos pos, BlockState state) {
        BlockPos beside = pos.relative(ShutterBlock.hingeSide(state));
        BlockState besideState = level.getBlockState(beside);
        if (!(besideState.getBlock() instanceof WindowsillLedgeBlock ledgeBlock) || limitAngle(level, state, beside) >= OPEN_ANGLE) {
            return;
        }
        BlockPos lowerPos = WindowsillLedgeBlock.lowerPos(besideState, beside);
        BlockState lower = level.getBlockState(lowerPos);
        if (lower.getBlock() instanceof WindowsillLedgeBlock) {
            ledgeBlock.shatterPot(level, lowerPos, WindowsillLedgeBlock.nearestPot(lower, ShutterBlock.hingeSide(state).getOpposite()));
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ShutterBlockEntity shutter) {
        checkBump(level, pos, state, shutter);
        if (level.getGameTime() % STORM_CHECK_INTERVAL != 0L || !level.isThundering() || !PlatformHelper.isShutterBreakingPotsEnabled()) {
            return;
        }
        if (!state.getValue(ShutterBlock.OPEN) || state.getValue(ShutterBlock.LATCHED) || !level.canSeeSky(pos) || level.getRandom().nextInt(STORM_BREAK_CHANCE) != 0) {
            return;
        }
        breakObstructingPot(level, pos, state);
    }

    private static void checkBump(Level level, BlockPos pos, BlockState state, ShutterBlockEntity shutter) {
        if (!PlatformHelper.isShutterSwingingEnabled() || ShutterBlock.sameColumn(state, level.getBlockState(pos.below())) || !Bumps.shouldCheck(level, pos)) {
            return;
        }
        boolean touching = false;
        for (BlockPos part = pos; !touching && ShutterBlock.sameColumn(state, level.getBlockState(part)); part = part.above()) {
            touching = Bumps.touching(level, part, level.getBlockState(part).getCollisionShape(level, part)) != null;
        }
        if (touching && !shutter.touched) {
            level.blockEvent(pos, state.getBlock(), ShutterBlock.EVENT_RATTLE, state.getValue(ShutterBlock.LATCHED) ? 2 : 6);
            level.playSound(null, pos, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.4F, 1.3F + level.getRandom().nextFloat() * 0.2F);
        }
        shutter.touched = touching;
    }

    private void hit(Level level, BlockPos pos, float limit) {
        float speed = Math.abs(velocity);
        angle = limit;
        velocity = -velocity * BOUNCE;
        if (speed < BANG_SPEED || bangCooldown > 0) {
            return;
        }
        bangCooldown = 4;
        float volume = Mth.clamp(speed / 10.0F, 0.4F, 1.0F);
        float pitch = 0.75F + level.getRandom().nextFloat() * 0.25F + (1.0F - volume) * 0.3F;
        level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, limit > 0.0F ? SoundEvents.WOODEN_DOOR_CLOSE : SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, volume, pitch, false);
    }

    private float gust(long time, float strength) {
        float t = time + (seed & 0xFFL) * 0.37F;
        float wave = (Mth.sin(t * 0.045F) + 0.6F * Mth.sin(t * 0.11F + 1.3F) + 0.3F * Mth.sin(t * 0.27F + 0.5F)) / 1.9F;
        long bucket = Math.floorDiv(time, GUST_LENGTH);
        float progress = (float) Math.floorMod(time, GUST_LENGTH) / GUST_LENGTH;
        float burst = Mth.lerp(progress * progress * (3.0F - 2.0F * progress), burst(bucket, strength), burst(bucket + 1, strength));
        return Mth.clamp(wave * 0.5F + 0.15F + burst, -1.0F, 1.5F);
    }

    private float burst(long bucket, float strength) {
        long hash = Mth.getSeed((int) bucket, (int) seed, (int) (seed >>> 32));
        float roll = (hash >>> 8 & 0xFFFFL) / 65535.0F;
        float threshold = 1.0F - 0.35F * strength * strength;
        return roll > threshold ? (roll - threshold) / (1.0F - threshold) : 0.0F;
    }

    public ShutterBlockEntity leader() {
        if (level == null) {
            return this;
        }
        BlockState state = getBlockState();
        if (leader != null && leaderFor == state && !leader.isRemoved()) {
            return leader;
        }
        BlockPos bottom = worldPosition;
        while (ShutterBlock.sameColumn(state, level.getBlockState(bottom.below()))) {
            bottom = bottom.below();
        }
        leader = bottom.equals(worldPosition) || !(level.getBlockEntity(bottom) instanceof ShutterBlockEntity other) ? this : other;
        leaderFor = state;
        return leader;
    }

    public boolean triggerEvent(int id, int param) {
        if (level == null || !level.isClientSide) {
            return true;
        }
        ShutterBlockEntity leader = leader();
        if (leader != this) {
            return leader.triggerEvent(id, param);
        }
        if (id == ShutterBlock.EVENT_SLAM) {
            velocity += param;
            return true;
        }
        if (id == ShutterBlock.EVENT_RATTLE) {
            velocity += getBlockState().getValue(ShutterBlock.OPEN) ? -param : param;
            return true;
        }
        return super.triggerEvent(id, param);
    }

    public float getAngle(float partialTick) {
        ShutterBlockEntity leader = leader();
        if (leader != this) {
            return leader.getAngle(partialTick);
        }
        if (Float.isNaN(angle)) {
            return getBlockState().getValue(ShutterBlock.OPEN) ? OPEN_ANGLE : 0.0F;
        }
        return Mth.lerp(partialTick, previousAngle, angle);
    }
}
