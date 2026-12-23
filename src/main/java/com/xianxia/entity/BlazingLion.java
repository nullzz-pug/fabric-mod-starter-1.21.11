package com.xianxia.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public class BlazingLion extends SpiritBeast {
	public BlazingLion(EntityType<? extends BlazingLion> entityType, Level level) {
		super(entityType, level, Variant.LION);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 180.0D)
				.add(Attributes.ATTACK_DAMAGE, 14.0D)
				.add(Attributes.MOVEMENT_SPEED, 0.3D)
				.add(Attributes.ARMOR, 6.0D)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.3D)
				.add(Attributes.FOLLOW_RANGE, 32.0D);
	}
}
