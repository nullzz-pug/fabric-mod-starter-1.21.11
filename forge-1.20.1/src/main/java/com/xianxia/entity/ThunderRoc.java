package com.xianxia.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public class ThunderRoc extends SpiritBeast {
	public ThunderRoc(EntityType<? extends ThunderRoc> entityType, Level level) {
		super(entityType, level, Variant.THUNDER_ROC);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 190.0D)
				.add(Attributes.ATTACK_DAMAGE, 15.0D)
				.add(Attributes.MOVEMENT_SPEED, 0.4D)
				.add(Attributes.ARMOR, 4.0D)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.2D)
				.add(Attributes.FOLLOW_RANGE, 40.0D);
	}
}
