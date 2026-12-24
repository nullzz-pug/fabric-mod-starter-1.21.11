package com.xianxia.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xianxia.XianxiaForge;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class MeditationEyelidsModel extends EntityModel<LivingEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(XianxiaForge.id("meditation_eyelids"), "main");
	public static final ResourceLocation TEXTURE = XianxiaForge.id("textures/entity/meditation_eyelids.png");
	private final ModelPart rootPart;

	public MeditationEyelidsModel(ModelPart root) {
		super(RenderType::entityCutoutNoCull);
		this.rootPart = root;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("eye_left", CubeListBuilder.create().texOffs(0, 0)
				.addBox(-3.05F, -4.05F, -4.48F, 2.1F, 0.9F, 0.35F), PartPose.ZERO);
		root.addOrReplaceChild("eye_right", CubeListBuilder.create().texOffs(0, 0)
				.addBox(0.95F, -4.05F, -4.48F, 2.1F, 0.9F, 0.35F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 16, 16);
	}

	@Override
	public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
			float netHeadYaw, float headPitch) {
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
			int packedOverlay, float red, float green, float blue, float alpha) {
		rootPart.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}
