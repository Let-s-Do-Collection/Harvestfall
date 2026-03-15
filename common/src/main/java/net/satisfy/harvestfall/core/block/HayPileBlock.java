package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class HayPileBlock extends SlabBlock {
    public HayPileBlock(BlockBehaviour.Properties properties) {
        super(properties.sound(SoundType.GRASS).noOcclusion());
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(BlockState blockState, BlockGetter level, BlockPos blockPos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public @NotNull VoxelShape getVisualShape(BlockState blockState, BlockGetter level, BlockPos blockPos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
        entity.causeFallDamage(distance, 0.0F, level.damageSources().fall());
        if (!level.isClientSide) {
            for (int i = 0; i < 140; i++) {
                double px = entity.getX() + (level.random.nextDouble() - 0.5) * 1.6;
                double py = pos.getY() + 0.6 + level.random.nextDouble();
                double pz = entity.getZ() + (level.random.nextDouble() - 0.5) * 1.6;
                double vy = 0.02 + level.random.nextDouble() * 0.08;
                level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), px, py, pz, 0.0, vy, 0.0);
            }
            level.playSound(null, pos, SoundEvents.GRASS_STEP, SoundSource.BLOCKS, 0.8F, 0.8F + level.random.nextFloat() * 0.2F);
        }
    }

    @Override
    public void entityInside(BlockState blockState, Level level, BlockPos blockPos, Entity entity) {
        entity.makeStuckInBlock(blockState, new Vec3(0.2D, 1.0D, 0.2D));
        if (entity instanceof Player player) {
            if (!level.isClientSide) {
                if (player.tickCount % 5 == 0) {
                    AABB area = new AABB(blockPos).inflate(12.0);
                    List<Mob> mobs = level.getEntitiesOfClass(Mob.class, area, Mob::isAlive);
                    for (Mob mob : mobs) {
                        if (mob.getTarget() == player) mob.setTarget(null);
                        if (mob.getLastHurtByMob() == player) mob.setLastHurtByMob(null);
                        if (mob.getLastHurtMob() == player) mob.setLastHurtMob(null);
                        mob.setAggressive(false);
                        mob.getNavigation().stop();
                    }
                }
                if (player.tickCount % 12 == 0) {
                    level.playSound(null, blockPos, SoundEvents.GRASS_STEP, SoundSource.BLOCKS, 0.6F, 0.9F + level.random.nextFloat() * 0.2F);
                }
            } else {
                if (player.tickCount % 6 == 0) {
                    double px = player.getX() + (level.random.nextDouble() - 0.5) * 0.8;
                    double py = player.getY() + 0.2 + level.random.nextDouble() * 0.6;
                    double pz = player.getZ() + (level.random.nextDouble() - 0.5) * 0.8;
                    level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), px, py, pz, 0.0, 0.01, 0.0);
                }
            }
        }
    }
}
