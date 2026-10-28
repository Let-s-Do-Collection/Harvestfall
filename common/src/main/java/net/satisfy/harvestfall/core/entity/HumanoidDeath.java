package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class HumanoidDeath {
    private static final int REST = 20;
    private static final double DRAG = 0.6D;
    private static final Style[] RAIDER = {Style.BACKWARD, Style.FORWARD, Style.SIDEWAYS, Style.SPIN};
    private static final Style[] IRONWARDEN = {Style.KNEEL, Style.FORWARD, Style.BACKWARD};
    private static final Style[] CINDERRAIDER = {Style.SLUMP, Style.SPIN, Style.BACKWARD};
    private static final Style[] COURIER = {Style.SIDEWAYS, Style.SLUMP, Style.FORWARD};
    private static final Style[] HARROWER = {Style.KNEEL, Style.SLUMP, Style.SIDEWAYS};

    public enum Style {
        BACKWARD(14), FORWARD(14), SIDEWAYS(15), SPIN(20), KNEEL(26), SLUMP(24);

        public final int impact;

        Style(int impact) {
            this.impact = impact;
        }
    }

    private HumanoidDeath() {
    }

    public static Style style(LivingEntity entity) {
        Style[] styles = entity instanceof Ironwarden ? IRONWARDEN
                : entity instanceof Cinderraider ? CINDERRAIDER
                : entity instanceof Courier ? COURIER
                : entity instanceof Harrower ? HARROWER
                : RAIDER;
        return styles[Math.floorMod(entity.getUUID().getLeastSignificantBits(), styles.length)];
    }

    public static float pace(LivingEntity entity) {
        return entity instanceof Ironwarden ? 1.3F : 1.0F;
    }

    public static void tick(LivingEntity entity) {
        entity.deathTime++;
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(DRAG, 1.0D, DRAG));
        if (entity.level().isClientSide()) {
            return;
        }
        int impact = Math.round(style(entity).impact * pace(entity));
        if (entity.deathTime == impact && entity.level() instanceof ServerLevel level) {
            BlockState ground = level.getBlockState(entity.getOnPos());
            if (!ground.isAir()) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), entity.getX(), entity.getY() + 0.1D, entity.getZ(), 16, 0.5D, 0.05D, 0.5D, 0.05D);
            }
            entity.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.8F, entity instanceof Ironwarden ? 0.45F : 0.6F);
        }
        if (entity.deathTime >= impact + REST && !entity.isRemoved()) {
            entity.level().broadcastEntityEvent(entity, (byte) 60);
            entity.remove(Entity.RemovalReason.KILLED);
        }
    }
}
