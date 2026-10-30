package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.foundation.registry.FoundationParticles;
import net.satisfy.harvestfall.core.block.TransformerBlock;
import net.satisfy.harvestfall.core.redstone.TransformerField;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.core.registry.TagRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Supplier;

public class TransformerBlockEntity extends BlockEntity {
    public static final List<RepairStep> REPAIR_STEPS = List.of(
            new RepairStep(() -> Items.COPPER_INGOT, 2),
            new RepairStep(() -> Items.REDSTONE, 4),
            new RepairStep(ObjectRegistry.RUSTY_PLATES::get, 2));
    private static final int LOAD_INTERVAL = 40;
    private static final int MAX_LOAD_SCAN = 16;
    private static final double LIGHTNING_RANGE = 10.0D;
    private static final int LIGHTNING_INTERVAL = 2;
    private static final int PUFF_MIN = 200;
    private static final int PUFF_MAX = 600;
    private static final int SOOT_COLOR = 0xFF1A1A1A;

    private int load;
    private int maxLoad = 1;
    private int overloadTicks;
    private int overchargeTicks;
    private int repair;
    private int fieldRange;
    private boolean alarm;
    private static final float NEEDLE_STOP = 1.08F;
    private static final float NEEDLE_IDLE = 0.38F;
    private static final float NEEDLE_FULL = 0.95F;
    private float needle;
    private float lastNeedle;
    private float needleVelocity;
    private float shake;
    private float lastShake;
    private float joltX;
    private float joltZ;
    private float lastJoltX;
    private float lastJoltZ;
    private float danger;
    private float lastDanger;
    private float heartbeat;
    private float lastHeartbeat;
    private int puffCooldown = -1;
    private float puff;
    private float lastPuff;

    public TransformerBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.TRANSFORMER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TransformerBlockEntity transformer) {
        transformer.tickServer(level, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TransformerBlockEntity transformer) {
        transformer.tickClient(level);
    }

    private void tickClient(Level level) {
        RandomSource random = level.getRandom();
        boolean straining = isActive() && (isOverloaded() || isOvercharged());

        lastNeedle = needle;
        needleVelocity = (needleVelocity + (needleTarget(level.getGameTime()) - needle) * 0.08F) * 0.8F;
        if (straining && random.nextInt(4) == 0) {
            needleVelocity += 0.03F + random.nextFloat() * 0.04F;
        }
        needle += needleVelocity;
        if (needle > NEEDLE_STOP) {
            needle = NEEDLE_STOP;
            needleVelocity = -Math.abs(needleVelocity) * 0.45F;
        } else if (needle < 0.0F) {
            needle = 0.0F;
            needleVelocity = Math.abs(needleVelocity) * 0.4F;
        }

        lastShake = shake;
        float share = Math.min(1.0F, load / (float) Math.max(1, maxLoad));
        float shakeTarget = !isActive() ? 0.0F : straining ? 1.6F : 0.2F + 0.8F * share;
        shake += (shakeTarget - shake) * 0.1F;

        lastJoltX = joltX;
        lastJoltZ = joltZ;
        joltX *= 0.55F;
        joltZ *= 0.55F;
        if (straining && random.nextInt(6) == 0) {
            jolt(random, 0.6F);
        }

        lastDanger = danger;
        float dangerTarget = isActive() && isOverloaded() && !isBroken() ? Mth.clamp(overloadTicks / (float) Math.max(1, PlatformHelper.getTransformerOverloadDuration()), 0.0F, 1.0F) : 0.0F;
        danger += (dangerTarget - danger) * 0.05F;
        lastHeartbeat = heartbeat;
        heartbeat += 0.035F + 0.12F * danger;

        lastPuff = puff;
        puff *= 0.8F;
        if (!isActive() || isBroken()) {
            puffCooldown = -1;
            return;
        }
        if (puffCooldown < 0) {
            puffCooldown = PUFF_MIN + random.nextInt(PUFF_MAX - PUFF_MIN);
        } else if (puffCooldown-- == 0) {
            backfire(level, random);
        }
    }

    private void backfire(Level level, RandomSource random) {
        puff = 1.0F;
        jolt(random, 1.0F);
        BlockState state = getBlockState();
        double x = TransformerBlock.mufflerX(state, worldPosition);
        double y = worldPosition.getY() + 1.25D;
        double z = TransformerBlock.mufflerZ(state, worldPosition);
        ColorParticleOption soot = ColorParticleOption.create(FoundationParticles.COLORED_STEAM.get(), SOOT_COLOR);
        for (int i = 0; i < 6; i++) {
            level.addParticle(soot, x + (random.nextDouble() - 0.5D) * 0.1D, y, z + (random.nextDouble() - 0.5D) * 0.1D, (random.nextDouble() - 0.5D) * 0.04D, 0.06D + random.nextDouble() * 0.05D, (random.nextDouble() - 0.5D) * 0.04D);
        }
        for (int i = 0; i < 4; i++) {
            level.addParticle(ParticleTypes.LARGE_SMOKE, x, y, z, (random.nextDouble() - 0.5D) * 0.03D, 0.08D + random.nextDouble() * 0.04D, (random.nextDouble() - 0.5D) * 0.03D);
        }
        for (int i = 0; i < 5; i++) {
            level.addParticle(ParticleTypeRegistry.ELECTRIC_SPARK.get(), x, y, z, (random.nextDouble() - 0.5D) * 0.15D, 0.1D + random.nextDouble() * 0.1D, (random.nextDouble() - 0.5D) * 0.15D);
        }
        level.playLocalSound(x, y, z, SoundEventRegistry.TRANSFORMER_BACKFIRE.get(), SoundSource.BLOCKS, 0.245F, 0.9F + random.nextFloat() * 0.2F, false);
    }

    public float getPuff(float partialTick) {
        return Mth.lerp(partialTick, lastPuff, puff);
    }

    public void jolt(RandomSource random, float strength) {
        joltX += (random.nextFloat() - 0.5F) * strength;
        joltZ += (random.nextFloat() - 0.5F) * strength;
    }

    private void tickServer(Level level, BlockState state) {
        long time = level.getGameTime() + Math.floorMod(worldPosition.hashCode(), LOAD_INTERVAL);
        if (overchargeTicks > 0 && --overchargeTicks == 0) {
            updateActive();
            sync();
        }
        if (time % LIGHTNING_INTERVAL == 0L && PlatformHelper.isTransformerLightningEnabled() && !level.getEntitiesOfClass(LightningBolt.class, new AABB(worldPosition).inflate(LIGHTNING_RANGE)).isEmpty()) {
            overcharge();
        }
        if (time % LOAD_INTERVAL != 0L) {
            return;
        }
        int newMax = PlatformHelper.getTransformerMaxLoad();
        int newLoad = isActive() ? countLoad(level) : 0;
        boolean changed = newLoad != load || newMax != maxLoad;
        load = newLoad;
        maxLoad = newMax;
        int oldOverload = overloadTicks;
        if (isActive() && !isOvercharged() && PlatformHelper.isTransformerOverloadEnabled() && load > maxLoad) {
            overloadTicks += LOAD_INTERVAL;
            if (overloadTicks >= PlatformHelper.getTransformerOverloadDuration()) {
                breakDown();
                return;
            }
        } else {
            overloadTicks = 0;
        }
        if (changed) {
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
        if (changed || oldOverload != overloadTicks) {
            updateAlarm();
            sync();
        }
    }

    private int countLoad(Level level) {
        int radius = Math.min(PlatformHelper.getTransformerRange(), MAX_LOAD_SCAN);
        int radiusSqr = radius * radius;
        int count = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + y * y + z * z > radiusSqr) {
                        continue;
                    }
                    cursor.set(worldPosition.getX() + x, worldPosition.getY() + y, worldPosition.getZ() + z);
                    if (level.isLoaded(cursor) && level.getBlockState(cursor).is(TagRegistry.TRANSFORMER_CONSUMERS)) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public void updateActive() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        boolean active = !state.getValue(TransformerBlock.BROKEN) && (state.getValue(TransformerBlock.POWERED) || isOvercharged());
        if (active != state.getValue(TransformerBlock.ACTIVE)) {
            level.setBlock(worldPosition, state.setValue(TransformerBlock.ACTIVE, active), Block.UPDATE_ALL);
        }
        if (!active) {
            overloadTicks = 0;
            load = 0;
        }
        int range = active ? currentRange() : 0;
        if (range != fieldRange) {
            int notify = Math.max(range, fieldRange) + TransformerField.FALLOFF;
            fieldRange = range;
            TransformerField.set(level, worldPosition, range);
            TransformerField.notifyArea(level, worldPosition, getBlockState().getBlock(), notify);
        }
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        updateAlarm();
    }

    private int currentRange() {
        return getFieldRangeClient();
    }

    private void updateAlarm() {
        boolean newAlarm = isBroken() || overloadTicks > 0;
        if (newAlarm == alarm || level == null) {
            return;
        }
        alarm = newAlarm;
        TransformerField.setAlarm(level, worldPosition, alarm);
        TransformerField.notifyArea(level, worldPosition, getBlockState().getBlock(), TransformerField.ALARM_RANGE);
    }

    private void overcharge() {
        if (level == null) {
            return;
        }
        boolean fresh = overchargeTicks == 0;
        overchargeTicks = PlatformHelper.getTransformerOverchargeDuration();
        if (!fresh) {
            return;
        }
        BlockState state = getBlockState();
        if (state.getValue(TransformerBlock.BROKEN)) {
            level.setBlock(worldPosition, state.setValue(TransformerBlock.BROKEN, false), Block.UPDATE_ALL);
            repair = 0;
        }
        overloadTicks = 0;
        level.playSound(null, worldPosition, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.5F, 1.4F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5D, worldPosition.getY() + 0.6D, worldPosition.getZ() + 0.5D, 40, 0.4D, 0.4D, 0.4D, 0.4D);
        }
        updateActive();
        sync();
    }

    private void breakDown() {
        if (level == null) {
            return;
        }
        overloadTicks = 0;
        repair = 0;
        level.setBlock(worldPosition, getBlockState().setValue(TransformerBlock.BROKEN, true), Block.UPDATE_ALL);
        double x = worldPosition.getX() + 0.5D;
        double y = worldPosition.getY() + 0.5D;
        double z = worldPosition.getZ() + 0.5D;
        level.explode(null, x, y, z, 1.5F, Level.ExplosionInteraction.NONE);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.4D, z, 20, 0.3D, 0.3D, 0.3D, 0.05D);
            serverLevel.sendParticles(ParticleTypes.LAVA, x, y + 0.4D, z, 8, 0.3D, 0.2D, 0.3D, 0.0D);
        }
        updateActive();
        sync();
    }

    public boolean tryRepair(Player player, ItemStack stack) {
        RepairStep step = getRepairStep();
        if (step == null || !stack.is(step.item().get()) || level == null) {
            return false;
        }
        if (level.isClientSide) {
            return true;
        }
        stack.consume(1, player);
        repair++;
        if (repair >= getRepairTotal()) {
            repair = 0;
            level.setBlock(worldPosition, getBlockState().setValue(TransformerBlock.BROKEN, false).setValue(TransformerBlock.POWERED, TransformerField.hasInput(level, worldPosition)), Block.UPDATE_ALL);
            level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.8F, 1.2F);
            if (player instanceof ServerPlayer serverPlayer) {
                BlockNotice.send(serverPlayer, worldPosition, Component.translatable("notice.harvestfall.transformer.repaired"));
            }
            updateActive();
        } else {
            level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 0.8F + level.random.nextFloat() * 0.4F);
        }
        sync();
        return true;
    }

    public RepairStep getRepairStep() {
        if (!isBroken()) {
            return null;
        }
        int done = 0;
        for (RepairStep step : REPAIR_STEPS) {
            if (repair < done + step.count()) {
                return step;
            }
            done += step.count();
        }
        return null;
    }

    public int getRepairStepRemaining() {
        int done = 0;
        for (RepairStep step : REPAIR_STEPS) {
            if (repair < done + step.count()) {
                return done + step.count() - repair;
            }
            done += step.count();
        }
        return 0;
    }

    public static int getRepairTotal() {
        return REPAIR_STEPS.stream().mapToInt(RepairStep::count).sum();
    }

    public int getComparatorOutput() {
        if (!isActive() || maxLoad <= 0) {
            return 0;
        }
        return Math.min(15, (int) Math.ceil(load * 15.0D / maxLoad));
    }

    public boolean isActive() {
        return getBlockState().getValue(TransformerBlock.ACTIVE);
    }

    public boolean isBroken() {
        return getBlockState().getValue(TransformerBlock.BROKEN);
    }

    public boolean isOverloaded() {
        return overloadTicks > 0;
    }

    public boolean isOvercharged() {
        return overchargeTicks > 0;
    }

    public int getLoad() {
        return load;
    }

    public int getMaxLoad() {
        return maxLoad;
    }

    public int getFieldRangeClient() {
        int range = PlatformHelper.getTransformerRange();
        return isOvercharged() ? Math.max(range, (int) Math.round(range * PlatformHelper.getTransformerOverchargeMultiplier())) : range;
    }

    public int getFieldRange() {
        return fieldRange;
    }

    public int getRepair() {
        return repair;
    }

    public float getNeedle(float partialTick) {
        return Mth.lerp(partialTick, lastNeedle, needle);
    }

    public float getShake(float partialTick) {
        return Mth.lerp(partialTick, lastShake, shake);
    }

    public float getJoltX(float partialTick) {
        return Mth.lerp(partialTick, lastJoltX, joltX);
    }

    public float getJoltZ(float partialTick) {
        return Mth.lerp(partialTick, lastJoltZ, joltZ);
    }

    public float getDanger(float partialTick) {
        return Mth.lerp(partialTick, lastDanger, danger);
    }

    public float getHeartbeat(float partialTick) {
        return Mth.lerp(partialTick, lastHeartbeat, heartbeat);
    }

    private float needleTarget(long gameTime) {
        if (!isActive()) {
            return 0.0F;
        }
        if (isOvercharged() || isOverloaded()) {
            return 1.2F;
        }
        float share = Math.min(1.0F, load / (float) Math.max(1, maxLoad));
        return NEEDLE_IDLE + (NEEDLE_FULL - NEEDLE_IDLE) * share + 0.03F * (float) Math.sin(gameTime * 0.35F);
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        if (level != null && !level.isClientSide) {
            maxLoad = PlatformHelper.getTransformerMaxLoad();
            if (isActive()) {
                fieldRange = currentRange();
                TransformerField.set(level, worldPosition, fieldRange);
            }
            alarm = isBroken() || overloadTicks > 0;
            TransformerField.setAlarm(level, worldPosition, alarm);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide) {
            TransformerField.set(level, worldPosition, 0);
            TransformerField.setAlarm(level, worldPosition, false);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        load = tag.getInt("Load");
        maxLoad = Math.max(1, tag.getInt("MaxLoad"));
        overloadTicks = tag.getInt("OverloadTicks");
        overchargeTicks = tag.getInt("OverchargeTicks");
        repair = tag.getInt("Repair");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Load", load);
        tag.putInt("MaxLoad", maxLoad);
        tag.putInt("OverloadTicks", overloadTicks);
        tag.putInt("OverchargeTicks", overchargeTicks);
        tag.putInt("Repair", repair);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    public record RepairStep(Supplier<Item> item, int count) {
    }
}
