package net.satisfy.harvestfall.core.item;

import net.satisfy.harvestfall.core.network.HarvestfallNetwork;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class HarvestfallCompassItem extends Item {
    private static final int SEARCH_RADIUS = 6400;
    private static final int HORIZONTAL_STEP = 32;
    private static final int VERTICAL_STEP = 64;
    private static final int COOLDOWN = 20 * 3;

    public HarvestfallCompassItem(Properties properties) {
        super(properties);
    }

    public static @Nullable GlobalPos getTarget(ItemStack stack) {
        LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
        return tracker == null ? null : tracker.target().orElse(null);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.success(stack);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN);
        Pair<BlockPos, Holder<Biome>> found = serverLevel.findClosestBiome3d(biome -> biome.is(HarvestfallBiomeKeys.IS_HARVESTFALL), player.blockPosition(), SEARCH_RADIUS, HORIZONTAL_STEP, VERTICAL_STEP);
        if (found == null) {
            stack.remove(DataComponents.LODESTONE_TRACKER);
            if (player instanceof ServerPlayer serverPlayer) {
                HarvestfallNetwork.screenNotice(serverPlayer, Component.translatable("item.harvestfall.harvestfall_compass.not_found"), 60);
            }
            return InteractionResultHolder.fail(stack);
        }
        stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), found.getFirst())), false));
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return false;
    }
}
