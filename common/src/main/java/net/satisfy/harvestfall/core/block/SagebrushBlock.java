package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SagebrushBlock extends LeavesBlock {
    private static final Vec3 SLOWDOWN = new Vec3(0.8D, 0.75D, 0.8D);

    public SagebrushBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entityContext && entityContext.getEntity() instanceof Player player && player.isShiftKeyDown()) {
            return Shapes.empty();
        }
        return super.getCollisionShape(state, level, pos, context);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof Player) {
            entity.makeStuckInBlock(state, SLOWDOWN);
        }
    }

    public static boolean isHidden(Player player) {
        if (!player.isShiftKeyDown()) {
            return false;
        }
        Level level = player.level();
        return level.getBlockState(player.blockPosition()).getBlock() instanceof SagebrushBlock
                || level.getBlockState(BlockPos.containing(player.getEyePosition())).getBlock() instanceof SagebrushBlock;
    }
}
