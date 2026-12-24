package net.satisfy.harvestfall.neoforge.client.model;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.satisfy.harvestfall.client.model.ConnectedPlaster;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

public class NeoForgeConnectedPlasterModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Long> CONNECTIONS = new ModelProperty<>();
    private final ConnectedPlaster plaster;

    public NeoForgeConnectedPlasterModel(BakedModel original, Function<Material, TextureAtlasSprite> textures) {
        super(original);
        this.plaster = new ConnectedPlaster(original, textures);
    }

    public static void wrap(ModelEvent.ModifyBakingResult event) {
        for (Block block : ConnectedPlaster.blocks()) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                event.getModels().computeIfPresent(BlockModelShaper.stateToModelLocation(state), (id, model) -> new NeoForgeConnectedPlasterModel(model, event.getTextureGetter()));
            }
        }
    }

    @Override
    public @NotNull ModelData getModelData(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ModelData data) {
        return super.getModelData(level, pos, state, data).derive().with(CONNECTIONS, ConnectedPlaster.connections(level, pos, state)).build();
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource random, @NotNull ModelData data, @Nullable RenderType renderType) {
        Long connections = data.get(CONNECTIONS);
        return side == null || connections == null ? super.getQuads(state, side, random, data, renderType) : plaster.quads(side, connections);
    }
}
