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

public class ThunderRocModel<T extends LivingEntity> extends EntityModel<T> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(XianxiaForge.id("thunder_roc"), "main");
	private final ModelPart rootPart;
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart rightWing;
	private final ModelPart leftWing;
	private final ModelPart tail;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public ThunderRocModel(ModelPart root, float scale) {
		super(net.minecraft.client.renderer.RenderType::entityCutoutNoCull);
		this.rootPart = root;
		root.xScale *= scale;
		root.yScale *= scale;
		root.zScale *= scale;
		root.y -= 24.0F * (scale - 1.0F);
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.rightWing = root.getChild("right_wing");
		this.leftWing = root.getChild("left_wing");
		this.tail = root.getChild("tail");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
				.addBox(-4.5F, -5.0F, -7.0F, 9.0F, 9.0F, 14.0F), PartPose.offset(0.0F, 12.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 0)
				.addBox(-3.5F, -4.0F, -4.0F, 7.0F, 7.0F, 8.0F)
				.texOffs(48, 12).addBox(-1.8F, -1.0F, -7.0F, 3.6F, 2.6F, 4.0F),
				PartPose.offset(0.0F, 3.0F, -7.0F));
		head.addOrReplaceChild("eye_left", CubeListBuilder.create().texOffs(56, 0)
				.addBox(-2.8F, -2.2F, -4.3F, 1.9F, 1.7F, 1.0F), PartPose.ZERO);
		head.addOrReplaceChild("eye_right", CubeListBuilder.create().texOffs(56, 0)
				.addBox(0.9F, -2.2F, -4.3F, 1.9F, 1.7F, 1.0F), PartPose.ZERO);
		head.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(56, 8)
				.addBox(-1.2F, -7.0F, -1.0F, 2.4F, 4.0F, 5.0F), PartPose.ZERO);
		root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 24)
				.addBox(0.0F, -1.0F, -6.0F, 19.0F, 2.2F, 12.0F)
				.texOffs(0, 40).addBox(14.0F, -0.8F, -6.5F, 8.0F, 1.6F, 9.0F),
				PartPose.offsetAndRotation(4.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.18F));
		root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 24)
				.addBox(-19.0F, -1.0F, -6.0F, 19.0F, 2.2F, 12.0F)
				.texOffs(0, 40).addBox(-22.0F, -0.8F, -6.5F, 8.0F, 1.6F, 9.0F),
				PartPose.offsetAndRotation(-4.0F, 10.0F, 0.0F, 0.0F, 0.0F, -0.18F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 24)
				.addBox(-4.0F, -1.4F, 0.0F, 8.0F, 2.8F, 13.0F), PartPose.offsetAndRotation(0.0F, 12.0F, 6.0F, -0.2F, 0.0F, 0.0F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(48, 44)
				.addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(-2.5F, 18.0F, 0.5F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(48, 44)
				.addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offset(2.5F, 18.0F, 0.5F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		float flap = Mth.sin(ageInTicks * 0.28F) * 0.34F + 0.08F;
		rightWing.zRot = 0.08F + flap;
		leftWing.zRot = -0.08F - flap;
		head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.5F;
		head.xRot = headPitch * Mth.DEG_TO_RAD * 0.4F;
		tail.xRot = -0.2F + Mth.sin(ageInTicks * 0.15F) * 0.08F;
		float stride = Mth.cos(limbSwing * 0.6662F) * 0.5F * limbSwingAmount;
		rightLeg.xRot = stride;
		leftLeg.xRot = -stride;
		body.y = 12.0F + Mth.sin(ageInTicks * 0.2F) * 0.25F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		rootPart.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

}
