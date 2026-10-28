package net.satisfy.harvestfall.core.world.weather;

import dev.architectury.event.events.common.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.platform.PlatformHelper;

public final class DustStorm {
    private static final int CHECK_INTERVAL = 20;
    private static final int CROP_SAMPLES = 8;
    private static final int CROP_RADIUS = 32;

    private DustStorm() {
    }

    public static void init() {
        TickEvent.SERVER_LEVEL_POST.register(DustStorm::tick);
    }

    public static boolean isRaging(Level level) {
        return PlatformHelper.isDustStormsEnabled() && level.isRaining();
    }

    public static boolean isRaging(Level level, BlockPos pos) {
        return isRaging(level) && level.getBiome(pos).is(HarvestfallBiomeKeys.IS_HARVESTFALL);
    }

    public static float strength(Level level, float partialTick) {
        if (!PlatformHelper.isDustStormsEnabled()) {
            return 0.0F;
        }
        return level.getRainLevel(partialTick) * Mth.lerp(level.getThunderLevel(partialTick), 0.75F, 1.0F);
    }

    public static boolean isShielded(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(ObjectRegistry.RAIDER_MASK.get());
    }

    private static void tick(ServerLevel level) {
        if (level.getGameTime() % CHECK_INTERVAL != 0 || !isRaging(level) || !PlatformHelper.isDustStormCropDamageEnabled()) {
            return;
        }
        float chance = PlatformHelper.getDustStormCropDamageChance();
        if (chance <= 0.0F) {
            return;
        }
        RandomSource random = level.getRandom();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || !isRaging(level, player.blockPosition())) {
                continue;
            }
            for (int i = 0; i < CROP_SAMPLES; i++) {
                int x = player.getBlockX() + random.nextInt(CROP_RADIUS * 2 + 1) - CROP_RADIUS;
                int z = player.getBlockZ() + random.nextInt(CROP_RADIUS * 2 + 1) - CROP_RADIUS;
                if (!level.hasChunkAt(new BlockPos(x, 0, z))) {
                    continue;
                }
                BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, 0, z));
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof CropBlock crop && crop.getAge(state) > 0 && random.nextFloat() < chance && isRaging(level, pos)) {
                    level.setBlockAndUpdate(pos, crop.getStateForAge(crop.getAge(state) - 1));
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5D, pos.getY() + 0.4D, pos.getZ() + 0.5D, 6, 0.25D, 0.2D, 0.25D, 0.05D);
                }
            }
        }
    }
}
