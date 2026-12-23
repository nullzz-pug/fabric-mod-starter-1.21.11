package com.xianxia.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public class FrostApe extends SpiritBeast {
	public FrostApe(EntityType<? extends FrostApe> entityType, Level level) {
		super(entityType, level, Variant.FROST_APE);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 260.0D)
				.add(Attributes.ATTACK_DAMAGE, 18.0D)
				.add(Attributes.MOVEMENT_SPEED, 0.3D)
				.add(Attributes.ARMOR, 10.0D)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
				.add(Attributes.FOLLOW_RANGE, 36.0D);
	}
}
