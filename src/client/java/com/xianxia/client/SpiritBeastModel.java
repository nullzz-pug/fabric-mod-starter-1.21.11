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
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class SpiritBeastModel extends EntityModel<LivingEntityRenderState> {
	public static final ModelLayerLocation LAYER_WOLF = new ModelLayerLocation(XianxiaMod.id("spirit_wolf"), "main");
	public static final ModelLayerLocation LAYER_RHINO = new ModelLayerLocation(XianxiaMod.id("ironhide_rhino"), "main");
	public static final ModelLayerLocation LAYER_FOX = new ModelLayerLocation(XianxiaMod.id("phantom_fox"), "main");
	public static final ModelLayerLocation LAYER_LION = new ModelLayerLocation(XianxiaMod.id("blazing_lion"), "main");
	public static final ModelLayerLocation LAYER_BEAR = new ModelLayerLocation(XianxiaMod.id("gloom_bear"), "main");

	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart legFrontLeft;
	private final ModelPart legFrontRight;
	private final ModelPart legBackLeft;
	private final ModelPart legBackRight;

	public SpiritBeastModel(ModelPart root, float scale) {
		super(root);
		root.xScale *= scale;
		root.yScale *= scale;
		root.zScale *= scale;
		// Keep the feet on the ground while scaling around the model origin.
		root.y -= 24.0F * (scale - 1.0F);
		this.head = root.getChild("head");
		this.tail = root.getChild("tail");
		this.legFrontLeft = root.getChild("leg_front_left");
		this.legFrontRight = root.getChild("leg_front_right");
		this.legBackLeft = root.getChild("leg_back_left");
		this.legBackRight = root.getChild("leg_back_right");
	}

	public static LayerDefinition createBodyLayer(int variant) {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
				.addBox(-5.0F, -4.0F, -9.0F, 10.0F, 8.0F, 18.0F), PartPose.offset(0.0F, 15.0F, 0.0F));

		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 0)
				.addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 12.0F, -10.0F));
		head.addOrReplaceChild("eye_left", CubeListBuilder.create().texOffs(56, 0)
				.addBox(-2.7F, -1.4F, -4.8F, 2.0F, 2.0F, 1.0F), PartPose.ZERO);
		head.addOrReplaceChild("eye_right", CubeListBuilder.create().texOffs(56, 0)
				.addBox(0.7F, -1.4F, -4.8F, 2.0F, 2.0F, 1.0F), PartPose.ZERO);

		if (variant == 1) {
			head.addOrReplaceChild("horn", CubeListBuilder.create().texOffs(56, 8)
					.addBox(-1.5F, -8.0F, -4.5F, 3.0F, 5.0F, 3.0F), PartPose.ZERO);
			head.addOrReplaceChild("horn_left", CubeListBuilder.create().texOffs(56, 8)
					.addBox(-5.2F, -5.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
			head.addOrReplaceChild("horn_right", CubeListBuilder.create().texOffs(56, 8)
					.addBox(3.2F, -5.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
		} else if (variant == 2 || variant == 4) {
			head.addOrReplaceChild("ear_left", CubeListBuilder.create().texOffs(56, 8)
					.addBox(-3.8F, -7.2F, -1.0F, 2.8F, 4.2F, 2.0F), PartPose.ZERO);
			head.addOrReplaceChild("ear_right", CubeListBuilder.create().texOffs(56, 8)
					.addBox(1.0F, -7.2F, -1.0F, 2.8F, 4.2F, 2.0F), PartPose.ZERO);
		} else if (variant == 3) {
			head.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(40, 24)
					.addBox(-6.0F, -6.0F, -3.0F, 12.0F, 12.0F, 8.0F), PartPose.ZERO);
			head.addOrReplaceChild("ear_left", CubeListBuilder.create().texOffs(56, 8)
					.addBox(-4.6F, -6.2F, -2.0F, 2.2F, 2.4F, 2.0F), PartPose.ZERO);
			head.addOrReplaceChild("ear_right", CubeListBuilder.create().texOffs(56, 8)
					.addBox(2.4F, -6.2F, -2.0F, 2.2F, 2.4F, 2.0F), PartPose.ZERO);
		}

		float legHeight = variant == 1 ? 7.0F : 6.0F;
		float legPivotY = 24.0F - legHeight / 2.0F;
		root.addOrReplaceChild("leg_front_left", CubeListBuilder.create().texOffs(0, 24)
				.addBox(-1.5F, -legHeight / 2.0F, -1.5F, 3.0F, legHeight, 3.0F),
				PartPose.offset(-3.2F, legPivotY, -5.5F));
		root.addOrReplaceChild("leg_front_right", CubeListBuilder.create().texOffs(0, 24)
				.addBox(-1.5F, -legHeight / 2.0F, -1.5F, 3.0F, legHeight, 3.0F),
				PartPose.offset(3.2F, legPivotY, -5.5F));
		root.addOrReplaceChild("leg_back_left", CubeListBuilder.create().texOffs(0, 24)
				.addBox(-1.5F, -legHeight / 2.0F, -1.5F, 3.0F, legHeight, 3.0F),
				PartPose.offset(-3.2F, legPivotY, 5.5F));
		root.addOrReplaceChild("leg_back_right", CubeListBuilder.create().texOffs(0, 24)
				.addBox(-1.5F, -legHeight / 2.0F, -1.5F, 3.0F, legHeight, 3.0F),
				PartPose.offset(3.2F, legPivotY, 5.5F));

		float tailLength = variant == 2 ? 12.0F : (variant == 4 ? 4.0F : (variant == 3 ? 11.0F : 9.0F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(24, 24)
				.addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, tailLength),
				PartPose.offsetAndRotation(0.0F, 13.0F, 8.5F, -0.45F, 0.0F, 0.0F));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		super.setupAnim(state);
		float swing = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.2F * state.walkAnimationSpeed;
		legFrontLeft.xRot = swing;
		legBackRight.xRot = swing;
		legFrontRight.xRot = -swing;
		legBackLeft.xRot = -swing;
		float yaw = state.yRot * Mth.DEG_TO_RAD;
		float pitch = state.xRot * Mth.DEG_TO_RAD;
		head.yRot = yaw;
		head.xRot = pitch;
		tail.yRot = Mth.sin(state.ageInTicks * 0.13F) * 0.35F;
		tail.xRot = -0.45F + Mth.sin(state.ageInTicks * 0.17F) * 0.1F;
	}
}
