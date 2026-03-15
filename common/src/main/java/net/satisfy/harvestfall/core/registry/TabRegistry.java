package net.satisfy.harvestfall.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.satisfy.harvestfall.Harvestfall;

public class TabRegistry {

    public static final DeferredRegister<CreativeModeTab> HARVESTFALL_TABS = DeferredRegister.create(Harvestfall.MOD_ID, Registries.CREATIVE_MODE_TAB);

    @SuppressWarnings("unused")
    public static final RegistrySupplier<CreativeModeTab> HARVESTFALL_TAB = HARVESTFALL_TABS.register(Harvestfall.MOD_ID, () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .icon(() -> new ItemStack(ObjectRegistry.SUNBAKED_STONE.get()))
            .title(Component.translatable("itemGroup.harvestfall").withStyle(ChatFormatting.ITALIC))
            .displayItems(((itemDisplayParameters, out) -> {
                out.accept(ObjectRegistry.HAY_PILE.get());
                out.accept(ObjectRegistry.DRIED_DIRT.get());
                out.accept(ObjectRegistry.DRIED_DIRT_PATH.get());
                out.accept(ObjectRegistry.DRIED_FARMLAND.get());
                out.accept(ObjectRegistry.SPENT_FARMLAND.get());
                out.accept(ObjectRegistry.SUNBAKED_STONE.get());
                out.accept(ObjectRegistry.SUNBAKED_STONE_SLAB.get());
                out.accept(ObjectRegistry.SUNBAKED_STONE_STAIRS.get());
                out.accept(ObjectRegistry.SUNBAKED_STONE_WALL.get());
                out.accept(ObjectRegistry.MOSSY_SUNBAKED_STONE.get());
                out.accept(ObjectRegistry.MOSSY_SUNBAKED_STONE_SLAB.get());
                out.accept(ObjectRegistry.MOSSY_SUNBAKED_STONE_STAIRS.get());
                out.accept(ObjectRegistry.MOSSY_SUNBAKED_STONE_WALL.get());
                out.accept(ObjectRegistry.COBBLED_SUNBAKED_STONE.get());
                out.accept(ObjectRegistry.COBBLED_SUNBAKED_STONE_SLAB.get());
                out.accept(ObjectRegistry.COBBLED_SUNBAKED_STONE_STAIRS.get());
                out.accept(ObjectRegistry.COBBLED_SUNBAKED_STONE_WALL.get());
                out.accept(ObjectRegistry.MOSSY_COBBLED_SUNBAKED_STONE.get());
                out.accept(ObjectRegistry.MOSSY_COBBLED_SUNBAKED_STONE_SLAB.get());
                out.accept(ObjectRegistry.MOSSY_COBBLED_SUNBAKED_STONE_STAIRS.get());
                out.accept(ObjectRegistry.MOSSY_COBBLED_SUNBAKED_STONE_WALL.get());
                out.accept(ObjectRegistry.SUNBAKED_STONE_BRICKS.get());
                out.accept(ObjectRegistry.SUNBAKED_STONE_BRICK_SLAB.get());
                out.accept(ObjectRegistry.SUNBAKED_STONE_BRICK_STAIRS.get());
                out.accept(ObjectRegistry.SUNBAKED_STONE_BRICK_WALL.get());
                out.accept(ObjectRegistry.MOSSY_SUNBAKED_STONE_BRICKS.get());
                out.accept(ObjectRegistry.MOSSY_SUNBAKED_STONE_BRICK_SLAB.get());
                out.accept(ObjectRegistry.MOSSY_SUNBAKED_STONE_BRICK_STAIRS.get());
                out.accept(ObjectRegistry.MOSSY_SUNBAKED_STONE_BRICK_WALL.get());
                out.accept(ObjectRegistry.CRACKED_SUNBAKED_STONE_BRICKS.get());
                out.accept(ObjectRegistry.CHISELED_SUNBAKED_STONE.get());
                out.accept(ObjectRegistry.POLISHED_SUNBAKED_STONE.get());
                out.accept(ObjectRegistry.SUNSCORCHED_LOG.get());
                out.accept(ObjectRegistry.SUNSCORCHED_WOOD.get());
                out.accept(ObjectRegistry.STRIPPED_SUNSCORCHED_WOOD.get());
                out.accept(ObjectRegistry.STRIPPED_SUNSCORCHED_LOG.get());
                out.accept(ObjectRegistry.SUNSCORCHED_PLANKS.get());
                out.accept(ObjectRegistry.SUNSCORCHED_STAIRS.get());
                out.accept(ObjectRegistry.SUNSCORCHED_SLAB.get());
                out.accept(ObjectRegistry.SUNSCORCHED_PRESSURE_PLATE.get());
                out.accept(ObjectRegistry.SUNSCORCHED_BUTTON.get());
                out.accept(ObjectRegistry.SUNSCORCHED_TRAPDOOR.get());
                out.accept(ObjectRegistry.SUNSCORCHED_DOOR.get());
                out.accept(ObjectRegistry.SUNSCORCHED_WINDOW_PANE.get());
                out.accept(ObjectRegistry.SUNSCORCHED_FENCE.get());
                out.accept(ObjectRegistry.SUNSCORCHED_FENCE_GATE.get());
                out.accept(ObjectRegistry.SUNSCORCHED_LEAVES.get());
                out.accept(ObjectRegistry.SUNSCORCHED_SAPLING.get());
                out.accept(ObjectRegistry.SUNTHORN_BLOSSOM.get());
                out.accept(ObjectRegistry.BLUFF_GRASS.get());
                out.accept(ObjectRegistry.PRAERIE_GRASS.get());
                out.accept(ObjectRegistry.TALL_PRAERIE_GRASS.get());

                out.accept(ObjectRegistry.MAILBOX.get());

                out.accept(ObjectRegistry.DUSTWATCH_HELMET.get());
                out.accept(ObjectRegistry.DUSTWATCH_CHESTPLATE.get());
                out.accept(ObjectRegistry.DUSTWATCH_LEGGINGS.get());
                out.accept(ObjectRegistry.DUSTWATCH_BOOTS.get());


            }))
            .build());

    public static void init() {
        HARVESTFALL_TABS.register();
    }
}
