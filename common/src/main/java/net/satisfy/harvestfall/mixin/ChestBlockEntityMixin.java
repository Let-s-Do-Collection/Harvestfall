package net.satisfy.harvestfall.mixin;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.satisfy.harvestfall.core.util.ChestTrap;
import net.satisfy.harvestfall.core.util.PersonalLoot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChestBlockEntity.class)
public class ChestBlockEntityMixin implements PersonalLoot.Holder {
    @Unique
    private PersonalLoot harvestfall$personalLoot;

    @Override
    public PersonalLoot harvestfall$personalLoot() {
        if (harvestfall$personalLoot == null) {
            harvestfall$personalLoot = new PersonalLoot((ChestBlockEntity) (Object) this);
        }
        return harvestfall$personalLoot;
    }

    @Inject(method = "startOpen", at = @At("HEAD"))
    private void harvestfall$springTrap(Player player, CallbackInfo ci) {
        ChestBlockEntity chest = (ChestBlockEntity) (Object) this;
        if (chest.getLevel() != null && !chest.getLevel().isClientSide && !player.isSpectator() && !player.isCreative()) {
            ChestTrap.spring(chest.getLevel(), chest.getBlockPos());
        }
    }

    @Inject(method = "createMenu", at = @At("HEAD"), cancellable = true)
    private void harvestfall$personalMenu(int containerId, Inventory inventory, CallbackInfoReturnable<AbstractContainerMenu> cir) {
        PersonalLoot loot = harvestfall$personalLoot();
        if (loot.isActive()) {
            cir.setReturnValue(ChestMenu.threeRows(containerId, inventory, loot.containerFor(inventory.player)));
        }
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void harvestfall$savePersonal(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        harvestfall$personalLoot().save(tag, registries);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void harvestfall$loadPersonal(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        harvestfall$personalLoot().load(tag, registries);
    }
}
