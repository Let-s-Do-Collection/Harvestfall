package net.satisfy.harvestfall.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.entity.CompletionistBannerEntity;
import net.satisfy.harvestfall.core.block.entity.MailBoxBlockEntity;

import java.util.function.Supplier;

public class EntityTypeRegistry {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.BLOCK_ENTITY_TYPE);
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<MailBoxBlockEntity>> MAILBOX = registerBlockEntity("mailbox", () -> BlockEntityType.Builder.of(MailBoxBlockEntity::new, ObjectRegistry.MAILBOX.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<CompletionistBannerEntity>> DUSTWATCH_BANNER = registerBlockEntity("dustwatch_banner", () -> BlockEntityType.Builder.of(CompletionistBannerEntity::new, ObjectRegistry.DUSTWATCH_BANNER.get(), ObjectRegistry.DUSTWATCH_WALL_BANNER.get()).build(null));

    public static <T extends EntityType<?>> RegistrySupplier<T> registerEntity(final String path, final Supplier<T> type) {
        return ENTITY_TYPES.register(Harvestfall.identifier(path), type);
    }

    private static <T extends BlockEntityType<?>> RegistrySupplier<T> registerBlockEntity(final String path, final Supplier<T> type) {
        return BLOCK_ENTITY_TYPES.register(Harvestfall.identifier(path), type);
    }

    static void registerAttributes() {
    }

    public static void init() {
        ENTITY_TYPES.register();
        BLOCK_ENTITY_TYPES.register();
        registerAttributes();
    }
}
