package net.satisfy.harvestfall.core.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.satisfy.harvestfall.core.ward.WardCode;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ClueItem extends Item {
    private static final String CODE_KEY = "Code";
    private final int start;
    private final int digits;

    public ClueItem(int start, int digits, Properties properties) {
        super(properties);
        this.start = start;
        this.digits = digits;
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slot, boolean selected) {
        if (level instanceof ServerLevel serverLevel && fragment(stack).length() != this.digits) {
            String digits = WardCode.of(serverLevel).substring(this.start, this.start + this.digits);
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(CODE_KEY, digits));
        }
    }

    private static String fragment(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getString(CODE_KEY);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        String digits = fragment(stack);
        if (digits.length() != this.digits) {
            return;
        }
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < WardCode.LENGTH; i++) {
            if (i > 0) {
                code.append(' ');
            }
            code.append(i >= this.start && i < this.start + this.digits ? digits.charAt(i - this.start) : '_');
        }
        tooltip.add(Component.translatable("tooltip.harvestfall.clue", code.toString()).withStyle(ChatFormatting.GRAY));
    }
}
