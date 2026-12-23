package com.xianxia.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public class SpiritWolf extends SpiritBeast {
	public SpiritWolf(EntityType<? extends SpiritWolf> entityType, Level level) {
		super(entityType, level, Variant.WOLF);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 28.0D)
				.add(Attributes.ATTACK_DAMAGE, 4.5D)
				.add(Attributes.MOVEMENT_SPEED, 0.32D)
				.add(Attributes.FOLLOW_RANGE, 24.0D);
	}
}
