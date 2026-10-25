package net.satisfy.harvestfall.core.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;

import java.lang.reflect.Method;

import static net.satisfy.harvestfall.core.registry.ObjectRegistry.*;

public class FlammableBlockRegistry {
    public static void init() {
        addFlammable(5, 20,
                MESQUITE_PLANKS.get(), MESQUITE_SLAB.get(), MESQUITE_STAIRS.get(),
                MESQUITE_FENCE.get(), MESQUITE_FENCE_GATE.get(), MESQUITE_WINDOW_PANE.get()
        );

        addFlammable(5, 5,
                MESQUITE_LOG.get(), MESQUITE_WOOD.get(), STRIPPED_MESQUITE_LOG.get(), STRIPPED_MESQUITE_WOOD.get()
        );

        addFlammable(30, 60,
                MESQUITE_LEAVES.get(), SAGEBRUSH.get()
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
