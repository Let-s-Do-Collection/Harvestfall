package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.block.HarvestBellBlock;
import net.satisfy.harvestfall.core.block.WarningLightMode;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.core.util.Bumps;

public class HarvestBellBlockEntity extends BlockEntity {
    public static final int SWING_TICKS = 125;
    private static final int RING_EVENT = 1;
    private static final int BUMP_EVENT = 2;
    private static final float BUMP_IMPULSE = 1.0F;
    private static final long NOON = 6000L;
    private static final long MIDNIGHT = 18000L;
    private static final int SOUND_COOLDOWN = 20;
    private static final int STREAK_WINDOW = 60;
    private static final float STREAK_PITCH = 0.1F;
    private static final int MAX_STREAK = 10;
    private static final int GLOW_RANGE = 48;
    private static final int GLOW_TICKS = 200;
    private static final float STIFFNESS = 0.0144F;
    private static final float DAMPING = 0.975F;
    private static final float IMPULSE = 2.6F;
    private static final float MAX_ANGLE = 50.0F;
    private static final float TWIST_STIFFNESS = 0.03F;
    private static final float TWIST_DAMPING = 0.95F;
    private static final float TWIST_IMPULSE = 0.5F;
    private static final float BLOCKED_ANGLE = 4.0F;
    private static final float BOUNCE = -0.35F;

    private int swingTicks;
    private long lastSoundTick = -SOUND_COOLDOWN;
    private boolean powered;
    private boolean touched;
    private int streak;

    private float angleX;
    private float angleZ;
    private float twist;
    private float prevAngleX;
    private float prevAngleZ;
    private float prevTwist;
    private float velocityX;
    private float velocityZ;
    private float twistVelocity;

    public HarvestBellBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.HARVEST_BELL.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HarvestBellBlockEntity bell) {
        if (bell.swingTicks > 0) {
            int before = bell.getComparatorSignal();
            bell.swingTicks--;
            if (!level.isClientSide && bell.getComparatorSignal() != before) {
                level.updateNeighbourForOutputSignal(pos, state.getBlock());
            }
        }
        if (level.isClientSide) {
            bell.swing(level, pos);
            return;
        }
        if (Bumps.shouldCheck(level, pos)) {
            Entity entity = Bumps.touching(level, pos, state.getShape(level, pos));
            if (entity != null && !bell.touched) {
                bell.bump(level, pos, entity);
            }
            bell.touched = entity != null;
        }
        long time = level.getDayTime() % 24000L;
        if (time == NOON || time == MIDNIGHT) {
            bell.ring(level, pos, state.getValue(HarvestBellBlock.FACING).getOpposite());
        }
    }

    private void swing(Level level, BlockPos pos) {
        prevAngleX = angleX;
        prevAngleZ = angleZ;
        prevTwist = twist;
        velocityX = (velocityX - angleX * STIFFNESS) * DAMPING;
        velocityZ = (velocityZ - angleZ * STIFFNESS) * DAMPING;
        twistVelocity = (twistVelocity - twist * TWIST_STIFFNESS) * TWIST_DAMPING;
        float maxNorth = limit(level, pos, Direction.NORTH);
        float maxSouth = limit(level, pos, Direction.SOUTH);
        float maxEast = limit(level, pos, Direction.EAST);
        float maxWest = limit(level, pos, Direction.WEST);
        angleX += velocityX;
        if (angleX > maxNorth || angleX < -maxSouth) {
            angleX = Mth.clamp(angleX, -maxSouth, maxNorth);
            velocityX *= BOUNCE;
        }
        angleZ += velocityZ;
        if (angleZ > maxEast || angleZ < -maxWest) {
            angleZ = Mth.clamp(angleZ, -maxWest, maxEast);
            velocityZ *= BOUNCE;
        }
        twist += twistVelocity;
    }

    private static float limit(Level level, BlockPos pos, Direction direction) {
        BlockPos side = pos.relative(direction);
        return level.getBlockState(side).getCollisionShape(level, side).isEmpty() ? MAX_ANGLE : BLOCKED_ANGLE;
    }

    public boolean ring(Level level, BlockPos pos, Direction push) {
        if (level.isClientSide) {
            return true;
        }
        level.blockEvent(pos, getBlockState().getBlock(), RING_EVENT, push.get2DDataValue());
        int before = getComparatorSignal();
        swingTicks = SWING_TICKS;
        if (getComparatorSignal() != before) {
            level.updateNeighbourForOutputSignal(pos, getBlockState().getBlock());
        }
        long now = level.getGameTime();
        if (now - lastSoundTick >= SOUND_COOLDOWN) {
            streak = now - lastSoundTick <= STREAK_WINDOW ? Math.min(streak + 1, MAX_STREAK) : 0;
            lastSoundTick = now;
            boolean second = level.random.nextBoolean();
            level.playSound(null, pos, second ? SoundEventRegistry.HARVEST_BELL_RING_2.get() : SoundEventRegistry.HARVEST_BELL_RING_1.get(), SoundSource.BLOCKS, 4.0F, 1.0F + streak * STREAK_PITCH);
            revealRaiders(level, pos);
        }
        level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
        return true;
    }

    private void bump(Level level, BlockPos pos, Entity entity) {
        Direction push = Direction.getNearest(pos.getX() + 0.5D - entity.getX(), 0.0D, pos.getZ() + 0.5D - entity.getZ());
        level.blockEvent(pos, getBlockState().getBlock(), BUMP_EVENT, push.get2DDataValue());
        long now = level.getGameTime();
        if (now - lastSoundTick >= SOUND_COOLDOWN) {
            lastSoundTick = now;
            level.playSound(null, pos, SoundEventRegistry.HARVEST_BELL_RING_1.get(), SoundSource.BLOCKS, 0.8F, 1.1F);
        }
        level.gameEvent(entity, GameEvent.BLOCK_CHANGE, pos);
    }

    private void revealRaiders(Level level, BlockPos pos) {
        AABB area = new AABB(pos).inflate(GLOW_RANGE);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> WarningLightMode.RAIDERS.matches(entity, null))) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_TICKS));
        }
    }

    public boolean triggerEvent(int id, int param) {
        if (id == RING_EVENT) {
            swingTicks = SWING_TICKS;
            Direction push = Direction.from2DDataValue(param);
            velocityX -= push.getStepZ() * IMPULSE;
            velocityZ += push.getStepX() * IMPULSE;
            twistVelocity += (this.level != null && this.level.random.nextBoolean() ? 1.0F : -1.0F) * TWIST_IMPULSE;
            return true;
        }
        if (id == BUMP_EVENT) {
            Direction push = Direction.from2DDataValue(param);
            velocityX -= push.getStepZ() * BUMP_IMPULSE;
            velocityZ += push.getStepX() * BUMP_IMPULSE;
            twistVelocity += (this.level != null && this.level.random.nextBoolean() ? 1.0F : -1.0F) * TWIST_IMPULSE * 0.5F;
            return true;
        }
        return super.triggerEvent(id, param);
    }

    public void updatePower(Level level, BlockPos pos, boolean hasSignal, Direction push) {
        if (hasSignal == powered) {
            return;
        }
        powered = hasSignal;
        setChanged();
        if (hasSignal) {
            ring(level, pos, push);
        }
    }

    public int getComparatorSignal() {
        return swingTicks <= 0 ? 0 : Mth.ceil(swingTicks * 15.0F / SWING_TICKS);
    }

    public float getAngleX(float partialTick) {
        return Mth.lerp(partialTick, prevAngleX, angleX);
    }

    public float getAngleZ(float partialTick) {
        return Mth.lerp(partialTick, prevAngleZ, angleZ);
    }

    public float getTwist(float partialTick) {
        return Mth.lerp(partialTick, prevTwist, twist);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.powered = tag.getBoolean("Powered");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Powered", this.powered);
    }
}
