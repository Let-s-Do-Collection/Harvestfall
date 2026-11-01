package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.block.ClothColor;
import net.satisfy.harvestfall.core.block.WindmillBearingBlock;
import net.satisfy.harvestfall.core.block.WindmillSailBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WindmillBearingBlockEntity extends BlockEntity {
    public static final int MIN_SAILS = 8;
    public static final int MAX_SAILS = 64;
    public static final int MAX_RADIUS = 7;
    private static final float SPIN_UP = 0.015F;
    private static final float BRAKE = 0.04F;
    private static final float CRAWL = 0.4F;
    private static final float GEAR_CYCLE = 15840.0F;

    private final List<BlockPos> sails = new ArrayList<>();
    private final List<ClothColor> sailColors = new ArrayList<>();
    private boolean running;
    private boolean stopping;
    private float angle;
    private float previousAngle;
    private float gearAngle;
    private float previousGearAngle;
    private boolean settled;
    private float baseSpeed;
    private float speed = -1.0F;

    public WindmillBearingBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.WINDMILL_BEARING.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, WindmillBearingBlockEntity bearing) {
        bearing.previousAngle = bearing.angle;
        bearing.previousGearAngle = bearing.gearAngle;
        if (!bearing.running || bearing.settled) {
            return;
        }
        if (!level.isClientSide && level.getGameTime() % 40L == 0L) {
            bearing.updateSpeed();
        }
        if (bearing.speed < 0.0F) {
            bearing.speed = bearing.stopping ? CRAWL : bearing.targetSpeed();
        }
        float target = bearing.stopping ? CRAWL : bearing.targetSpeed();
        bearing.speed += (target - bearing.speed) * (bearing.stopping ? BRAKE : SPIN_UP);
        bearing.gearAngle += bearing.speed;
        if (bearing.gearAngle >= GEAR_CYCLE) {
            bearing.gearAngle -= GEAR_CYCLE;
            bearing.previousGearAngle -= GEAR_CYCLE;
        }
        float next = bearing.angle + bearing.speed;
        if (bearing.stopping && bearing.speed < CRAWL + 0.05F && Math.floor(next / 90.0F) > Math.floor(bearing.angle / 90.0F)) {
            bearing.angle = (float) (Math.floor(next / 90.0F) * 90.0F);
            bearing.settled = true;
            if (!level.isClientSide) {
                bearing.disassemble();
            }
            return;
        }
        bearing.angle = next;
        if (bearing.angle >= 360.0F) {
            bearing.angle -= 360.0F;
            bearing.previousAngle -= 360.0F;
        }
    }

    public static List<BlockPos> findSails(BlockGetter level, BlockPos bearingPos, Direction facing) {
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        visited.add(bearingPos);
        queue.add(bearingPos);
        while (!queue.isEmpty() && found.size() < MAX_SAILS) {
            BlockPos current = queue.poll();
            for (Direction direction : Direction.values()) {
                if (direction.getAxis() == facing.getAxis()) {
                    continue;
                }
                BlockPos next = current.relative(direction);
                if (!visited.add(next) || Math.abs(next.getX() - bearingPos.getX()) > MAX_RADIUS || Math.abs(next.getY() - bearingPos.getY()) > MAX_RADIUS || Math.abs(next.getZ() - bearingPos.getZ()) > MAX_RADIUS) {
                    continue;
                }
                if (level.getBlockState(next).getBlock() instanceof WindmillSailBlock && found.size() < MAX_SAILS) {
                    found.add(next);
                    queue.add(next);
                }
            }
        }
        return found;
    }

    public boolean toggle() {
        if (level == null) {
            return false;
        }
        if (running) {
            if (stopping) {
                return false;
            }
            stopping = true;
            sync();
            return true;
        }
        return assemble();
    }

    private boolean assemble() {
        List<BlockPos> found = findSails(level, worldPosition, getFacing());
        if (found.size() < MIN_SAILS) {
            return false;
        }
        sails.clear();
        sailColors.clear();
        for (BlockPos sail : found) {
            sails.add(sail.subtract(worldPosition));
            sailColors.add(level.getBlockState(sail).getValue(WindmillSailBlock.COLOR));
            level.setBlock(sail, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        running = true;
        stopping = false;
        settled = false;
        angle = 0.0F;
        previousAngle = 0.0F;
        speed = 0.0F;
        baseSpeed = sailFactor(sails.size()) * windFactor(level, worldPosition, getFacing(), sails) * (float) PlatformHelper.getWindmillSpeedMultiplier();
        level.playSound(null, worldPosition, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
        sync();
        return true;
    }

    private void disassemble() {
        Direction facing = getFacing();
        Quaternionf rotation = rotation(facing, angle);
        BlockState sailState = ObjectRegistry.WINDMILL_SAIL.get().defaultBlockState().setValue(WindmillSailBlock.FACING, facing);
        for (int i = 0; i < sails.size(); i++) {
            BlockPos target = worldPosition.offset(rotate(sails.get(i), rotation));
            if (level.getBlockState(target).canBeReplaced()) {
                level.setBlock(target, sailState.setValue(WindmillSailBlock.COLOR, getSailColor(i)), Block.UPDATE_ALL);
            } else {
                Block.popResource(level, target, new ItemStack(ObjectRegistry.WINDMILL_SAIL.get()));
            }
        }
        sails.clear();
        sailColors.clear();
        running = false;
        stopping = false;
        settled = false;
        angle = 0.0F;
        previousAngle = 0.0F;
        speed = 0.0F;
        sync();
    }

    public void rotateSails(Rotation rotation) {
        if (rotation == Rotation.NONE || sails.isEmpty()) {
            return;
        }
        sails.replaceAll(offset -> offset.rotate(rotation));
        setChanged();
    }

    public void dropSails() {
        if (level == null || level.isClientSide || sails.isEmpty()) {
            return;
        }
        for (int i = 0; i < sails.size(); i++) {
            Block.popResource(level, worldPosition, new ItemStack(ObjectRegistry.WINDMILL_SAIL.get()));
        }
        sails.clear();
        sailColors.clear();
        running = false;
    }

    public static Quaternionf rotation(Direction facing, float degrees) {
        Vector3f axis = facing.step();
        return new Quaternionf().rotationAxis((float) Math.toRadians(degrees), axis.x(), axis.y(), axis.z());
    }

    public static BlockPos rotate(BlockPos offset, Quaternionf rotation) {
        Vector3f vector = rotation.transform(new Vector3f(offset.getX(), offset.getY(), offset.getZ()));
        return new BlockPos(Math.round(vector.x()), Math.round(vector.y()), Math.round(vector.z()));
    }

    private void sync() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public Direction getFacing() {
        return getBlockState().getValue(WindmillBearingBlock.FACING);
    }

    public float getSpeed() {
        return Math.max(0.0F, speed);
    }

    private float targetSpeed() {
        float gust = level == null ? 1.0F : 1.0F + 0.15F * (float) Math.sin(level.getGameTime() * 0.013) * (float) Math.sin(level.getGameTime() * 0.0047 + 1.3);
        return Math.min(6.0F, Math.max(0.15F, baseSpeed * gust));
    }

    private void updateSpeed() {
        float next = sailFactor(sails.size()) * windFactor(level, worldPosition, getFacing(), sails) * (float) PlatformHelper.getWindmillSpeedMultiplier();
        if (Math.abs(next - baseSpeed) > 0.02F) {
            baseSpeed = next;
            sync();
        }
    }

    public static float sailFactor(int sails) {
        return Math.min(3.0F, 0.6F + sails * 0.04F);
    }

    public static float windFactor(Level level, BlockPos pos, Direction facing, List<BlockPos> sailOffsets) {
        float weather = 1.0F;
        if (PlatformHelper.isWeatherWindEnabled()) {
            if (level.isThundering()) {
                weather = 2.0F;
            } else if (level.isRaining()) {
                weather = 1.5F;
            }
        }
        float height = Math.max(0.4F, Math.min(1.6F, 0.5F + (pos.getY() - 48) / 80.0F));
        int checked = 0;
        int blocked = 0;
        List<BlockPos> samples = new ArrayList<>(sailOffsets);
        samples.add(BlockPos.ZERO);
        for (BlockPos offset : samples) {
            for (int side = -1; side <= 1; side += 2) {
                for (int distance = 1; distance <= 3; distance++) {
                    BlockPos check = pos.offset(offset).relative(facing, side * distance);
                    checked++;
                    if (!level.getBlockState(check).getCollisionShape(level, check).isEmpty()) {
                        blocked++;
                    }
                }
            }
        }
        float obstruction = checked == 0 ? 1.0F : 1.0F - 0.7F * blocked / checked;
        return weather * height * obstruction;
    }

    public float getWind() {
        return level == null ? 1.0F : windFactor(level, worldPosition, getFacing(), sails);
    }

    public float getAngle(float partialTick) {
        return previousAngle + (angle - previousAngle) * partialTick;
    }

    public float getGearAngle(float partialTick) {
        return previousGearAngle + (gearAngle - previousGearAngle) * partialTick;
    }

    public List<BlockPos> getSails() {
        return sails;
    }

    public ClothColor getSailColor(int index) {
        return index < sailColors.size() ? sailColors.get(index) : ClothColor.NONE;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isStopping() {
        return stopping;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        running = tag.getBoolean("Running");
        stopping = tag.getBoolean("Stopping");
        angle = tag.getFloat("Angle");
        baseSpeed = tag.getFloat("Speed");
        previousAngle = angle;
        settled = false;
        sails.clear();
        for (long packed : tag.getLongArray("Sails")) {
            sails.add(BlockPos.of(packed));
        }
        sailColors.clear();
        ClothColor[] colors = ClothColor.values();
        for (byte ordinal : tag.getByteArray("SailColors")) {
            sailColors.add(ordinal >= 0 && ordinal < colors.length ? colors[ordinal] : ClothColor.NONE);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Running", running);
        tag.putBoolean("Stopping", stopping);
        tag.putFloat("Angle", angle);
        tag.putFloat("Speed", baseSpeed);
        tag.put("Sails", new LongArrayTag(sails.stream().mapToLong(BlockPos::asLong).toArray()));
        byte[] colors = new byte[sailColors.size()];
        for (int i = 0; i < colors.length; i++) {
            colors[i] = (byte) sailColors.get(i).ordinal();
        }
        tag.put("SailColors", new ByteArrayTag(colors));
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
