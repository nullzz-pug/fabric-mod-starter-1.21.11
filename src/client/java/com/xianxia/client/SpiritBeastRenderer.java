package com.xianxia.client;

import com.xianxia.entity.SpiritBeast;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class SpiritBeastRenderer extends MobRenderer<SpiritBeast, LivingEntityRenderState, SpiritBeastModel> {
	private final Identifier texture;

	public SpiritBeastRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, float scale,
			Identifier texture) {
		super(context, new SpiritBeastModel(context.bakeLayer(layer), scale), 0.5F * scale);
		this.texture = texture;
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return texture;
	}
}
