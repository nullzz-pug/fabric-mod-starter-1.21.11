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
		// 臀部与躯干下沿直接坐在地面：根节点整体下沉 12 像素。
		// 呼吸只带动上身与双手，不再抬动根节点，避免整个人离开地面。
		root.y += 12.0F;
		root.xRot = 0.0F;
		root.zRot = 0.0F;

		model.body.xRot = 0.08F + breath * 0.010F;
		model.body.yRot = 0.0F;
		model.body.zRot = 0.0F;

		model.head.xRot = 0.22F + breath * 0.015F;
		model.head.yRot = 0.0F;
		model.head.zRot = 0.0F;

		// 双臂向身体中线内收，双手在胸腹前（丹田处）叠合，随呼吸轻微起伏。
		model.rightArm.xRot = -1.13F + breath * 0.022F;
		model.rightArm.yRot = -0.66F + breath * 0.012F;
		model.rightArm.zRot = 0.13F;
		model.leftArm.xRot = -1.13F + breath * 0.022F;
		model.leftArm.yRot = 0.66F - breath * 0.012F;
		model.leftArm.zRot = -0.13F;

		// 双腿向两侧铺开后交叉平放：旋转到完全水平（竖直分量为 0），膝盖与脚掌
		// 向身体两侧伸出，整条腿的下沿贴着地面；腿的转轴略上移以补偿方块厚度。
		// 右腿稍长、略高，左腿稍短、略低，在身前形成自然的上下交叠。
		model.rightLeg.xRot = -1.72F;
		model.rightLeg.yRot = -1.07F;
		model.rightLeg.zRot = 0.17F;
		model.rightLeg.yScale = 0.78F;
		model.rightLeg.y = 9.72F;
		model.leftLeg.xRot = -1.72F;
		model.leftLeg.yRot = 1.07F;
		model.leftLeg.zRot = -0.17F;
		model.leftLeg.yScale = 0.74F;
		model.leftLeg.y = 9.98F;
	}
}
