package com.xianxia.client;

import com.xianxia.entity.SpiritBeast;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SpiritBeastRenderer extends MobRenderer<SpiritBeast, SpiritBeastModel<SpiritBeast>> {
	private final ResourceLocation texture;

	public SpiritBeastRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, float scale, ResourceLocation texture) {
		super(context, new SpiritBeastModel<>(context.bakeLayer(layer), scale), 0.5F * scale);
		this.texture = texture;
	}

	@Override
	public ResourceLocation getTextureLocation(SpiritBeast entity) {
		return texture;
	}
}
