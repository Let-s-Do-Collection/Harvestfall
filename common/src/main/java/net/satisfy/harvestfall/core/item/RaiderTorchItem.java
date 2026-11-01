package net.satisfy.harvestfall.core.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.satisfy.harvestfall.core.entity.ThrownRaiderTorch;
import net.satisfy.harvestfall.core.util.TorchLight;
import org.jetbrains.annotations.NotNull;

public class RaiderTorchItem extends Item {
    private static final float THROW_VELOCITY = 0.9F;
    private static final int COOLDOWN = 10;

    public RaiderTorchItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6F, 0.5F);
        if (!level.isClientSide()) {
            ThrownRaiderTorch torch = new ThrownRaiderTorch(level, player);
            torch.setItem(stack.copyWithCount(1));
            torch.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, THROW_VELOCITY, 1.0F);
            level.addFreshEntity(torch);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN);
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slot, boolean selected) {
        if (entity instanceof LivingEntity living && (selected || living.getOffhandItem() == stack)) {
            TorchLight.carry(living);
        }
    }
}
