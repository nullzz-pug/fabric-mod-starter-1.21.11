package com.xianxia.client.mixin;

import com.xianxia.client.ClientMeditationState;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Forge 1.20.1 port of the seated meditation pose. Forge's PlayerModel has no root part, so all
 * top-level parts are translated together and the overlay parts are refreshed afterwards. */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void xianxia$applyMeditationPose(LivingEntity entity, float limbSwing, float limbSwingAmount,
			float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
		PlayerModel<?> model = (PlayerModel<?>) (Object) this;
		if (!ClientMeditationState.isMeditating(entity.getId()) || entity.isInvisible()) {
			xianxia$restoreStanding(model);
			return;
		}
		float breath = Mth.sin(ageInTicks * 0.075F);
		// Buttocks rest directly on the ground; four hair/overlay pixels per skin pixel -> 12 model pixels.
		model.head.y = 12.0F;
		model.head.xRot = 0.22F + breath * 0.015F;
		model.head.yRot = 0.0F;
		model.head.zRot = 0.0F;
		model.head.xScale = 1.0F;
		model.head.yScale = 1.0F;
		model.head.zScale = 1.0F;

		model.body.y = 12.0F;
		model.body.xRot = 0.08F + breath * 0.010F;
		model.body.yRot = 0.0F;
		model.body.zRot = 0.0F;
		model.body.xScale = 1.0F;
		model.body.yScale = 1.0F;
		model.body.zScale = 1.0F;

		// Hands meet in front of the chest, breathing raises them slightly.
		model.rightArm.y = 14.0F;
		model.rightArm.xRot = -1.13F + breath * 0.022F;
		model.rightArm.yRot = -0.66F + breath * 0.012F;
		model.rightArm.zRot = 0.13F;
		model.rightArm.xScale = 1.0F;
		model.rightArm.yScale = 1.0F;
		model.rightArm.zScale = 1.0F;
		model.leftArm.y = 14.0F;
		model.leftArm.xRot = -1.13F + breath * 0.022F;
		model.leftArm.yRot = 0.66F - breath * 0.012F;
		model.leftArm.zRot = -0.13F;
		model.leftArm.xScale = 1.0F;
		model.leftArm.yScale = 1.0F;
		model.leftArm.zScale = 1.0F;

		// Both legs lie flat on the ground, crossed and slightly staggered.
		model.rightLeg.y = 24.0F;
		model.rightLeg.xRot = -1.72F;
		model.rightLeg.yRot = -1.07F;
		model.rightLeg.zRot = 0.17F;
		model.rightLeg.xScale = 1.0F;
		model.rightLeg.yScale = 0.78F;
		model.rightLeg.zScale = 1.0F;
		model.leftLeg.y = 24.0F;
		model.leftLeg.xRot = -1.72F;
		model.leftLeg.yRot = 1.07F;
		model.leftLeg.zRot = -0.17F;
		model.leftLeg.xScale = 1.0F;
		model.leftLeg.yScale = 0.74F;
		model.leftLeg.zScale = 1.0F;
		xianxia$refreshOverlays(model);
	}

	private static void xianxia$refreshOverlays(PlayerModel<?> model) {
		model.hat.copyFrom(model.head);
		model.jacket.copyFrom(model.body);
		model.leftSleeve.copyFrom(model.leftArm);
		model.rightSleeve.copyFrom(model.rightArm);
		model.leftPants.copyFrom(model.leftLeg);
		model.rightPants.copyFrom(model.rightLeg);
	}

	private static void xianxia$restoreStanding(PlayerModel<?> model) {
		model.head.y = 0.0F;
		model.head.xScale = 1.0F;
		model.head.yScale = 1.0F;
		model.head.zScale = 1.0F;
		model.body.y = 0.0F;
		model.body.xScale = 1.0F;
		model.body.yScale = 1.0F;
		model.body.zScale = 1.0F;
		model.rightArm.y = 2.0F;
		model.leftArm.y = 2.0F;
		model.rightArm.xScale = 1.0F;
		model.rightArm.yScale = 1.0F;
		model.rightArm.zScale = 1.0F;
		model.leftArm.xScale = 1.0F;
		model.leftArm.yScale = 1.0F;
		model.leftArm.zScale = 1.0F;
		model.rightLeg.y = 12.0F;
		model.leftLeg.y = 12.0F;
		model.rightLeg.xScale = 1.0F;
		model.rightLeg.yScale = 1.0F;
		model.rightLeg.zScale = 1.0F;
		model.leftLeg.xScale = 1.0F;
		model.leftLeg.yScale = 1.0F;
		model.leftLeg.zScale = 1.0F;
		xianxia$refreshOverlays(model);
	}
}
