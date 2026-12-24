package net.satisfy.harvestfall.fabric.client.model;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.client.model.ConnectedPlaster;

import java.util.function.Function;
import java.util.function.Supplier;

public class FabricConnectedPlasterModel extends ForwardingBakedModel {
    private final ConnectedPlaster plaster;

    public FabricConnectedPlasterModel(BakedModel wrapped, Function<Material, TextureAtlasSprite> textures) {
        this.wrapped = wrapped;
        this.plaster = new ConnectedPlaster(wrapped, textures);
    }

    public static void register(ModelLoadingPlugin.Context plugin) {
        plugin.modifyModelAfterBake().register((model, context) -> {
            ModelResourceLocation id = context.topLevelId();
            if (model == null || id == null || ModelResourceLocation.INVENTORY_VARIANT.equals(id.variant())) {
                return model;
            }
            return ConnectedPlaster.blocks().contains(BuiltInRegistries.BLOCK.get(id.id())) ? new FabricConnectedPlasterModel(model, context.textureGetter()) : model;
        });
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> random, RenderContext context) {
        long connections = ConnectedPlaster.connections(level, pos, state);
        QuadEmitter emitter = context.getEmitter();
        RenderMaterial material = emitter.material();
        for (Direction face : Direction.values()) {
            for (BakedQuad quad : plaster.quads(face, connections)) {
                emitter.fromVanilla(quad, material, face);
                emitter.emit();
            }
        }
    }
}
