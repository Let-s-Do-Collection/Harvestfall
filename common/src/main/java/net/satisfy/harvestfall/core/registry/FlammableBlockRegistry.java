package net.satisfy.harvestfall.core.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;

import java.lang.reflect.Method;

import static net.satisfy.harvestfall.core.registry.ObjectRegistry.*;

public class FlammableBlockRegistry {
    public static void init() {
        addFlammable(5, 20,
                SUNSCORCHED_PLANKS.get(), SUNSCORCHED_SLAB.get(), SUNSCORCHED_STAIRS.get(),
                SUNSCORCHED_FENCE.get(), SUNSCORCHED_FENCE_GATE.get(), SUNSCORCHED_WINDOW_PANE.get()
        );

        addFlammable(5, 5,
                SUNSCORCHED_LOG.get(), SUNSCORCHED_WOOD.get(), STRIPPED_SUNSCORCHED_LOG.get(), STRIPPED_SUNSCORCHED_WOOD.get()
        );

        addFlammable(30, 60,
                SUNSCORCHED_LEAVES.get()
        );
    }

    @SuppressWarnings("all")
    public static void addFlammable(int burnOdd, int igniteOdd, Block... blocks) {
        FireBlock fireBlock = (FireBlock) Blocks.FIRE;
        try {
            Method setFlammableMethod = FireBlock.class.getDeclaredMethod("setFlammable", Block.class, int.class, int.class);
            setFlammableMethod.setAccessible(true);

            for (Block block : blocks) {
                setFlammableMethod.invoke(fireBlock, block, burnOdd, igniteOdd);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
