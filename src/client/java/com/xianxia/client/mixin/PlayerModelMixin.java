package com.xianxia.client.mixin;

import com.xianxia.client.ClientMeditationState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
	private void xianxia$applyMeditationPose(AvatarRenderState state, CallbackInfo ci) {
		if (!ClientMeditationState.isMeditating(state.id) || state.isInvisible) {
			return;
		}
		PlayerModel model = (PlayerModel) (Object) this;
		float breath = Mth.sin(state.ageInTicks * 0.075F);
		ModelPart root = ((ModelAccessor) this).xianxia$getRoot();
		root.y += 6.3F + breath * 0.32F;
		root.xRot = 0.0F;
		root.zRot = 0.0F;

		model.body.xRot = 0.10F + breath * 0.012F;
		model.body.yRot = 0.0F;
		model.body.zRot = 0.0F;

		model.head.xRot = 0.26F + breath * 0.018F;
		model.head.yRot = 0.0F;
		model.head.zRot = 0.0F;

		model.rightArm.xRot = -0.62F + breath * 0.022F;
		model.rightArm.yRot = 0.42F;
		model.rightArm.zRot = 0.34F;
		model.leftArm.xRot = -0.62F + breath * 0.022F;
		model.leftArm.yRot = -0.42F;
		model.leftArm.zRot = -0.34F;

		model.rightLeg.xRot = -1.32F;
		model.rightLeg.yRot = -0.62F;
		model.rightLeg.zRot = -0.22F;
		model.leftLeg.xRot = -1.32F;
		model.leftLeg.yRot = 0.62F;
		model.leftLeg.zRot = 0.22F;
	}
}
