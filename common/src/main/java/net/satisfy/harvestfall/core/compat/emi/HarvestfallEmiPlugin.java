package net.satisfy.harvestfall.core.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.EmiStack;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

@EmiEntrypoint
public class HarvestfallEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        registry.addWorkstation(VanillaEmiRecipeCategories.SMOKING, EmiStack.of(ObjectRegistry.WEATHERED_SMOKEHOUSE.get()));
    }
}
