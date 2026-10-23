package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.entity.SettlersBowlBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SettlersBowlInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showSettlersBowlInfo() || !(level.getBlockEntity(pos) instanceof SettlersBowlBlockEntity bowl)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (bowl.isFinished()) {
            sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.settlers_bowl.ready").withStyle(ChatFormatting.GREEN), List.of(bowl.getResult()), InfoSection.ROW_COLUMNS));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.settlers_bowl.hint_take").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        if (bowl.isEmpty()) {
            sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.settlers_bowl.start_with"), missingBase(bowl), InfoSection.GRID_COLUMNS));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.settlers_bowl.hint_add").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        List<ItemStack> inside = new ArrayList<>();
        for (int slot = 0; slot < 4; slot++) {
            if (!bowl.getIngredient(slot).isEmpty()) {
                inside.add(bowl.getIngredient(slot));
            }
        }
        sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.settlers_bowl.in_bowl"), inside, InfoSection.ROW_COLUMNS).withDecorations());
        if (bowl.isComplete()) {
            sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.settlers_bowl.result").withStyle(ChatFormatting.GREEN), List.of(new ItemStack(ObjectRegistry.HARVESTFALL_STEW.get())), InfoSection.ROW_COLUMNS));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.settlers_bowl.stirred", bowl.getStirred(), SettlersBowlBlockEntity.STIRS_NEEDED).withStyle(ChatFormatting.GRAY)));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.settlers_bowl.hint_stir").withStyle(ChatFormatting.GRAY)));
        } else if (bowl.hasBase()) {
            sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.settlers_bowl.finish_with"), tagged(SettlersBowlBlockEntity.MEATS), InfoSection.GRID_COLUMNS));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.settlers_bowl.hint_add").withStyle(ChatFormatting.GRAY)));
        } else {
            sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.settlers_bowl.add"), missingBase(bowl), InfoSection.GRID_COLUMNS));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.settlers_bowl.hint_add").withStyle(ChatFormatting.GRAY)));
        }
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.settlers_bowl.hint_take_out").withStyle(ChatFormatting.GRAY)));
        return sections;
    }

    private static List<ItemStack> missingBase(SettlersBowlBlockEntity bowl) {
        List<ItemStack> missing = new ArrayList<>();
        if (bowl.getIngredient(SettlersBowlBlockEntity.CARROT).isEmpty()) {
            missing.add(new ItemStack(Items.CARROT));
        }
        if (bowl.getIngredient(SettlersBowlBlockEntity.FLOWER).isEmpty()) {
            missing.addAll(tagged(SettlersBowlBlockEntity.FLOWERS));
        }
        if (bowl.getIngredient(SettlersBowlBlockEntity.GRASS).isEmpty()) {
            missing.addAll(tagged(SettlersBowlBlockEntity.GRASSES));
        }
        return missing;
    }

    private static List<ItemStack> tagged(TagKey<Item> tag) {
        List<ItemStack> stacks = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(tag).forEach(holder -> stacks.add(new ItemStack(holder)));
        return stacks;
    }
}
