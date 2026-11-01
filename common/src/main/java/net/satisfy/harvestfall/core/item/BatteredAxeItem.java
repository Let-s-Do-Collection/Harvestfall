package net.satisfy.harvestfall.core.item;

import net.satisfy.harvestfall.platform.PlatformHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;
import net.satisfy.harvestfall.core.effect.BleedingEffect;
import net.satisfy.harvestfall.core.entity.Raider;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class BatteredAxeItem extends AxeItem {
    public static final Tier TIER = new Tier() {
        @Override
        public int getUses() {
            return 900;
        }

        @Override
        public float getSpeed() {
            return 7.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 2.5F;
        }

        @Override
        public @NotNull TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_IRON_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 12;
        }

        @Override
        public @NotNull Ingredient getRepairIngredient() {
            return Ingredient.of(ObjectRegistry.RUSTY_PLATES.get());
        }
    };

    public BatteredAxeItem(Properties properties) {
        super(TIER, properties.attributes(AxeItem.createAttributes(TIER, 6.0F, -3.05F)));
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        if (attacker instanceof Player player && isCritical(player) && target.isAlive() && !BleedingEffect.isProtected(target)) {
            target.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.BLEEDING), PlatformHelper.getBleedingEffectDuration(), 0, false, false, true), player);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.harvestfall.battered_axe").withStyle(ChatFormatting.GRAY));
    }

    private static boolean isCritical(Player player) {
        return player.fallDistance > 0.0F && !player.onGround() && !player.onClimbable() && !player.isInWater()
                && !player.hasEffect(MobEffects.BLINDNESS) && !player.isPassenger() && !player.isSprinting();
    }
}
