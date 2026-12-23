package com.xianxia.client;

import com.xianxia.XianxiaMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

public class MeditationEyelidsModel extends EntityModel<AvatarRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(XianxiaMod.id("meditation_eyelids"), "main");
	public static final Identifier TEXTURE = XianxiaMod.id("textures/entity/meditation_eyelids.png");

	public MeditationEyelidsModel(ModelPart root) {
		super(root);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// Humanoid head pivot sits at the neck: the face occupies y [-8,0], and the
		// vanilla eye row maps to local x [-3,-1] / [1,3], y [-4,-3].
		root.addOrReplaceChild("eye_left", CubeListBuilder.create().texOffs(0, 0)
				.addBox(-3.05F, -4.05F, -4.48F, 2.1F, 0.9F, 0.35F), PartPose.ZERO);
		root.addOrReplaceChild("eye_right", CubeListBuilder.create().texOffs(0, 0)
				.addBox(0.95F, -4.05F, -4.48F, 2.1F, 0.9F, 0.35F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 16, 16);
	}
}
