package com.xianxia.client;

import com.xianxia.client.mixin.ModelAccessor;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.model.player.PlayerModel;
import com.mojang.blaze3d.vertex.PoseStack;

public class MeditationEyelidsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private final MeditationEyelidsModel model;

	public MeditationEyelidsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, MeditationEyelidsModel model) {
		super(parent);
		this.model = model;
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState state,
			float yRot, float xRot) {
		if (!ClientMeditationState.isMeditating(state.id) || state.isInvisible) {
			return;
		}
		poseStack.pushPose();
		// The meditation pose lowers the whole model through the root part; mirror
		// that translation so the eyelid layer stays attached to the bowed head.
		ModelPart root = ((ModelAccessor) getParentModel()).xianxia$getRoot();
		poseStack.translate(0.0F, root.y / 16.0F, 0.0F);
		getParentModel().head.translateAndRotate(poseStack);
		collector.submitModel(model, state, poseStack, RenderTypes.entitySolid(MeditationEyelidsModel.TEXTURE),
				packedLight, OverlayTexture.NO_OVERLAY, 0, null);
		poseStack.popPose();
	}
}
