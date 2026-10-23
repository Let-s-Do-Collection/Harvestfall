package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class SettlersBowlBlockEntity extends BlockEntity {
    public static final TagKey<Item> FLOWERS = TagKey.create(Registries.ITEM, Harvestfall.identifier("settlers_bowl_flowers"));
    public static final TagKey<Item> GRASSES = TagKey.create(Registries.ITEM, Harvestfall.identifier("settlers_bowl_grasses"));
    public static final TagKey<Item> MEATS = TagKey.create(Registries.ITEM, Harvestfall.identifier("settlers_bowl_meats"));
    public static final int CARROT = 0;
    public static final int FLOWER = 1;
    public static final int GRASS = 2;
    public static final int MEAT = 3;
    public static final int STIRS_NEEDED = 100;
    private static final float WHISK_MAX_SPEED = 1.2F;
    private static final float WHISK_DECAY = 0.93F;
    private static final float STIR_RATE = 1.25F;
    private static final int SYNC_INTERVAL = 10;

    private final NonNullList<ItemStack> ingredients = NonNullList.withSize(4, ItemStack.EMPTY);
    private ItemStack result = ItemStack.EMPTY;
    private float stirred;
    private float whiskSpeed;
    private float fill;
    private float fillPrev;
    private float wobble;
    private float wobblePrev;

    public SettlersBowlBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.SETTLERS_BOWL.get(), pos, state);
    }

    public static boolean matches(int slot, ItemStack stack) {
        return switch (slot) {
            case CARROT -> stack.is(Items.CARROT);
            case FLOWER -> stack.is(FLOWERS);
            case GRASS -> stack.is(GRASSES);
            case MEAT -> stack.is(MEATS);
            default -> false;
        };
    }

    public boolean canAdd(ItemStack stack) {
        return !stack.isEmpty() && slotFor(stack) >= 0;
    }

    private int slotFor(ItemStack stack) {
        if (isFinished()) {
            return -1;
        }
        for (int slot = CARROT; slot <= GRASS; slot++) {
            if (ingredients.get(slot).isEmpty() && matches(slot, stack)) {
                return slot;
            }
        }
        if (hasBase() && ingredients.get(MEAT).isEmpty() && matches(MEAT, stack)) {
            return MEAT;
        }
        return -1;
    }

    public void add(ItemStack stack) {
        int slot = slotFor(stack);
        if (slot < 0) {
            return;
        }
        ingredients.set(slot, stack.copyWithCount(1));
        stirred = 0.0F;
        setChanged();
    }

    public List<ItemStack> takeIngredients() {
        List<ItemStack> taken = new ArrayList<>();
        for (int slot = 0; slot < ingredients.size(); slot++) {
            if (!ingredients.get(slot).isEmpty()) {
                taken.add(ingredients.get(slot));
                ingredients.set(slot, ItemStack.EMPTY);
            }
        }
        stirred = 0.0F;
        setChanged();
        return taken;
    }

    public ItemStack takeResult() {
        ItemStack taken = result;
        result = ItemStack.EMPTY;
        setChanged();
        return taken;
    }

    public void stir(ServerLevel level, BlockPos pos) {
        whiskSpeed = Math.min(WHISK_MAX_SPEED, whiskSpeed + 0.25F);
        ItemStack stack = ingredients.get(level.random.nextInt(ingredients.size()));
        if (!stack.isEmpty()) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack), pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, 2, 0.12, 0.02, 0.12, 0.05 + whiskSpeed * 0.08);
        }
        level.playSound(null, pos, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 0.35F + whiskSpeed * 0.3F, 0.9F + whiskSpeed * 0.5F);
        setChanged();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SettlersBowlBlockEntity bowl) {
        bowl.whiskSpeed *= WHISK_DECAY;
        if (bowl.whiskSpeed < 0.005F) {
            bowl.whiskSpeed = 0.0F;
        }
        if (bowl.whiskSpeed > 0.0F && bowl.isComplete()) {
            bowl.stirred = Math.min(STIRS_NEEDED, bowl.stirred + bowl.whiskSpeed / WHISK_MAX_SPEED * STIR_RATE);
        }
        if (level.isClientSide) {
            bowl.fillPrev = bowl.fill;
            bowl.fill += (bowl.getTargetFill() - bowl.fill) * 0.12F;
            bowl.wobblePrev = bowl.wobble;
            bowl.wobble += bowl.whiskSpeed * 0.6F;
            return;
        }
        if (bowl.stirred >= STIRS_NEEDED && bowl.isComplete()) {
            bowl.finish(level, pos);
        } else if (bowl.whiskSpeed > 0.0F && level.getGameTime() % SYNC_INTERVAL == 0L) {
            bowl.setChanged();
        }
    }

    private void finish(Level level, BlockPos pos) {
        for (int slot = 0; slot < ingredients.size(); slot++) {
            ingredients.set(slot, ItemStack.EMPTY);
        }
        stirred = 0.0F;
        result = new ItemStack(ObjectRegistry.HARVESTFALL_STEW.get());
        setChanged();
    }

    private float getTargetFill() {
        if (isFinished()) {
            return 1.0F;
        }
        return stirred / STIRS_NEEDED;
    }

    public float getFill(float partialTick) {
        return Mth.lerp(partialTick, fillPrev, fill);
    }

    public float getWobble(float partialTick) {
        return Mth.lerp(partialTick, wobblePrev, wobble);
    }

    public float getWhiskSpeed() {
        return whiskSpeed;
    }

    public int count() {
        int count = 0;
        for (ItemStack stack : ingredients) {
            if (!stack.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public boolean hasBase() {
        return !ingredients.get(CARROT).isEmpty() && !ingredients.get(FLOWER).isEmpty() && !ingredients.get(GRASS).isEmpty();
    }

    public boolean isComplete() {
        return hasBase() && !ingredients.get(MEAT).isEmpty();
    }

    public boolean isFinished() {
        return !result.isEmpty();
    }

    public boolean isEmpty() {
        return count() == 0;
    }

    public int getStirred() {
        return (int) stirred;
    }

    public ItemStack getResult() {
        return result;
    }

    public ItemStack getIngredient(int slot) {
        return ingredients.get(slot);
    }

    public NonNullList<ItemStack> getIngredients() {
        return ingredients;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int slot = 0; slot < ingredients.size(); slot++) {
            ingredients.set(slot, ItemStack.EMPTY);
        }
        ContainerHelper.loadAllItems(tag, ingredients, registries);
        result = tag.contains("Result") ? ItemStack.parseOptional(registries, tag.getCompound("Result")) : ItemStack.EMPTY;
        stirred = tag.getFloat("Stirred");
        whiskSpeed = tag.getFloat("WhiskSpeed");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, ingredients, true, registries);
        if (!result.isEmpty()) {
            tag.put("Result", result.save(registries));
        }
        tag.putFloat("Stirred", stirred);
        tag.putFloat("WhiskSpeed", whiskSpeed);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
