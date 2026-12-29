package net.colezy.create_drugs;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CrackheadRenderer extends MobRenderer<CrackheadEntity, CrackheadPlayerModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Create_drugs.MODID, "textures/entity/crackhead.png");

    public CrackheadRenderer(EntityRendererProvider.Context context) {
        super(context, new CrackheadPlayerModel(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
        addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(CrackheadEntity entity) {
        return TEXTURE;
    }
}
