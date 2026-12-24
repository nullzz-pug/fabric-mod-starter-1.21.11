package com.xianxia.client;

import com.xianxia.XianxiaForge;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;

public class FrostApeModel<T extends LivingEntity> extends EntityModel<T> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(XianxiaForge.id("frost_ape"), "main");
	private final ModelPart rootPart;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public FrostApeModel(ModelPart root, float scale) {
		super(net.minecraft.client.renderer.RenderType::entityCutoutNoCull);
		this.rootPart = root;
		root.xScale *= scale;
		root.yScale *= scale;
		root.zScale *= scale;
		root.y -= 24.0F * (scale - 1.0F);
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
				.addBox(-9.0F, -8.0F, -5.0F, 18.0F, 15.0F, 10.0F)
				.texOffs(0, 26).addBox(-8.0F, -9.0F, -6.0F, 16.0F, 5.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.12F, 0.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 0)
				.addBox(-5.0F, -5.0F, -5.0F, 10.0F, 9.0F, 9.0F), PartPose.offset(0.0F, 4.5F, -5.0F));
		head.addOrReplaceChild("eye_left", CubeListBuilder.create().texOffs(56, 0)
				.addBox(-3.4F, -1.6F, -5.3F, 2.4F, 2.0F, 1.0F), PartPose.ZERO);
		head.addOrReplaceChild("eye_right", CubeListBuilder.create().texOffs(56, 0)
				.addBox(1.0F, -1.6F, -5.3F, 2.4F, 2.0F, 1.0F), PartPose.ZERO);
		head.addOrReplaceChild("crystal_left", CubeListBuilder.create().texOffs(56, 8)
				.addBox(-6.0F, -9.0F, -2.0F, 2.4F, 6.0F, 2.4F), PartPose.ZERO);
		head.addOrReplaceChild("crystal_right", CubeListBuilder.create().texOffs(56, 8)
				.addBox(3.6F, -9.0F, -2.0F, 2.4F, 6.0F, 2.4F), PartPose.ZERO);
		head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(40, 34)
				.addBox(-3.4F, 1.6F, -5.8F, 6.8F, 2.6F, 2.0F), PartPose.ZERO);
		root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 24)
				.addBox(-3.2F, 0.0F, -3.2F, 6.4F, 19.0F, 6.4F)
				.texOffs(24, 44).addBox(-3.8F, 16.0F, -3.8F, 7.6F, 5.0F, 7.6F),
				PartPose.offsetAndRotation(-11.0F, 5.0F, 0.0F, 0.08F, 0.0F, -0.12F));
		root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 24)
				.addBox(-3.2F, 0.0F, -3.2F, 6.4F, 19.0F, 6.4F)
				.texOffs(24, 44).addBox(-3.8F, 16.0F, -3.8F, 7.6F, 5.0F, 7.6F),
				PartPose.offsetAndRotation(11.0F, 5.0F, 0.0F, 0.08F, 0.0F, 0.12F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(40, 44)
				.addBox(-2.8F, 0.0F, -2.8F, 5.6F, 5.0F, 5.6F), PartPose.offset(-4.8F, 19.0F, 0.5F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(40, 44)
				.addBox(-2.8F, 0.0F, -2.8F, 5.6F, 5.0F, 5.6F), PartPose.offset(4.8F, 19.0F, 0.5F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		float swing = Mth.cos(limbSwing * 0.6662F) * 0.85F * limbSwingAmount;
		rightLeg.xRot = swing;
		leftLeg.xRot = -swing;
		rightArm.xRot = 0.10F - swing * 0.7F;
		leftArm.xRot = 0.10F + swing * 0.7F;
		rightArm.zRot = -0.12F - Mth.sin(ageInTicks * 0.06F) * 0.02F;
		leftArm.zRot = 0.12F + Mth.sin(ageInTicks * 0.06F) * 0.02F;
		head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.65F;
		head.xRot = headPitch * Mth.DEG_TO_RAD * 0.55F + 0.05F;
		body.xRot = 0.12F + Mth.sin(ageInTicks * 0.07F) * 0.018F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		rootPart.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

}
