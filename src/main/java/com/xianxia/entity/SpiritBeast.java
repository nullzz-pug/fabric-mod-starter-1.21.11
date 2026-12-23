package com.xianxia.entity;

import com.xianxia.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public abstract class SpiritBeast extends Monster {
	public enum Variant {
		WOLF(false, false),
		RHINO(false, false),
		FOX(false, false),
		LION(true, true),
		BEAR(true, true),
		FROST_APE(true, true),
		THUNDER_ROC(true, true);

		private final boolean hostile;
		private final boolean alpha;

		Variant(boolean hostile, boolean alpha) {
			this.hostile = hostile;
			this.alpha = alpha;
		}
	}

	private final Variant variant;

	protected SpiritBeast(EntityType<? extends Monster> entityType, Level level, Variant variant) {
		super(entityType, level);
		this.variant = variant;
		this.xpReward = switch (variant) {
			case WOLF -> 6;
			case RHINO -> 12;
			case FOX -> 18;
			case LION -> 30;
			case BEAR -> 36;
			case FROST_APE -> 45;
			case THUNDER_ROC -> 42;
		};
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		if (variant.hostile) {
			this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
		}
	}

	public Variant variant() {
		return variant;
	}

	public boolean isAlphaBeast() {
		return variant.alpha;
	}

	@Override
	protected void registerGoals() {
		// Called from the super constructor before the variant field is assigned.
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));
		this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof LivingEntity living) {
			switch (variant) {
				case LION -> living.igniteForSeconds(5.0F);
				case FROST_APE -> living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1), this);
				case THUNDER_ROC -> living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0), this);
				case BEAR -> living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0), this);
				default -> {
				}
			}
		}
		return hit;
	}

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
		super.dropCustomDeathLoot(level, damageSource, recentlyHit);
		RandomSource random = this.getRandom();
		switch (variant) {
			case WOLF -> {
				this.spawnAtLocation(level, new ItemStack(ModItems.SPIRIT_DUST, 1 + random.nextInt(2)));
				this.spawnAtLocation(level, new ItemStack(ModItems.WOLF_FANG, 1 + random.nextInt(2)));
				if (random.nextFloat() < 0.15F) {
					this.spawnAtLocation(level, new ItemStack(ModItems.DEMON_CORE, 1));
				}
			}
			case RHINO -> {
				this.spawnAtLocation(level, new ItemStack(ModItems.SPIRIT_DUST, 1 + random.nextInt(2)));
				this.spawnAtLocation(level, new ItemStack(ModItems.IRONHIDE_PLATE, 1 + random.nextInt(3)));
				if (random.nextFloat() < 0.65F) {
					this.spawnAtLocation(level, new ItemStack(ModItems.DEMON_CORE, 1));
				}
			}
			case FOX -> {
				this.spawnAtLocation(level, new ItemStack(ModItems.SPIRIT_DUST, 2 + random.nextInt(3)));
				this.spawnAtLocation(level, new ItemStack(ModItems.FOX_ORB, 1 + (random.nextFloat() < 0.25F ? 1 : 0)));
				this.spawnAtLocation(level, new ItemStack(ModItems.DEMON_CORE, 1 + (random.nextFloat() < 0.35F ? 1 : 0)));
			}
			case LION -> {
				this.spawnAtLocation(level, new ItemStack(ModItems.SPIRIT_DUST, 2 + random.nextInt(3)));
				this.spawnAtLocation(level, new ItemStack(ModItems.BLAZE_MANE, 1 + random.nextInt(2)));
				this.spawnAtLocation(level, new ItemStack(ModItems.DEMON_CORE, 1 + (random.nextFloat() < 0.45F ? 1 : 0)));
				this.spawnAtLocation(level, new ItemStack(Items.BLAZE_POWDER, 1 + random.nextInt(3)));
			}
			case BEAR -> {
				this.spawnAtLocation(level, new ItemStack(ModItems.SPIRIT_DUST, 3 + random.nextInt(3)));
				this.spawnAtLocation(level, new ItemStack(ModItems.GLOOM_CLAW, 1 + random.nextInt(2)));
				this.spawnAtLocation(level, new ItemStack(ModItems.DEMON_CORE, 1 + random.nextInt(3)));
				this.spawnAtLocation(level, new ItemStack(ModItems.IRONHIDE_PLATE, random.nextInt(3)));
			}
			case FROST_APE -> {
				this.spawnAtLocation(level, new ItemStack(ModItems.SPIRIT_DUST, 3 + random.nextInt(3)));
				this.spawnAtLocation(level, new ItemStack(ModItems.FROST_CRYSTAL, 1 + random.nextInt(2)));
				this.spawnAtLocation(level, new ItemStack(ModItems.DEMON_CORE, 2 + random.nextInt(2)));
			}
			case THUNDER_ROC -> {
				this.spawnAtLocation(level, new ItemStack(ModItems.SPIRIT_DUST, 3 + random.nextInt(3)));
				this.spawnAtLocation(level, new ItemStack(ModItems.THUNDER_FEATHER, 1 + random.nextInt(3)));
				this.spawnAtLocation(level, new ItemStack(ModItems.DEMON_CORE, 1 + random.nextInt(2)));
			}
		}
	}

	public static <T extends Monster> boolean checkSpawnRules(EntityType<T> type, ServerLevelAccessor level,
			EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
	}
}
