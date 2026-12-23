package com.xianxia;

import com.xianxia.entity.BlazingLion;
import com.xianxia.entity.FrostApe;
import com.xianxia.entity.GloomBear;
import com.xianxia.entity.IronhideRhino;
import com.xianxia.entity.PhantomFox;
import com.xianxia.entity.SpiritBeast;
import com.xianxia.entity.SpiritWolf;
import com.xianxia.entity.ThunderRoc;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntities {
	public static final ResourceKey<EntityType<?>> SPIRIT_WOLF_KEY = key("spirit_wolf");
	public static final ResourceKey<EntityType<?>> IRONHIDE_RHINO_KEY = key("ironhide_rhino");
	public static final ResourceKey<EntityType<?>> PHANTOM_FOX_KEY = key("phantom_fox");
	public static final ResourceKey<EntityType<?>> BLAZING_LION_KEY = key("blazing_lion");
	public static final ResourceKey<EntityType<?>> GLOOM_BEAR_KEY = key("gloom_bear");
	public static final ResourceKey<EntityType<?>> FROST_APE_KEY = key("frost_ape");
	public static final ResourceKey<EntityType<?>> THUNDER_ROC_KEY = key("thunder_roc");

	public static final EntityType<SpiritWolf> SPIRIT_WOLF = Registry.register(BuiltInRegistries.ENTITY_TYPE, SPIRIT_WOLF_KEY,
			EntityType.Builder.of(SpiritWolf::new, MobCategory.MONSTER).sized(0.95F, 0.95F).eyeHeight(0.7F).clientTrackingRange(10).build(SPIRIT_WOLF_KEY));
	public static final EntityType<IronhideRhino> IRONHIDE_RHINO = Registry.register(BuiltInRegistries.ENTITY_TYPE, IRONHIDE_RHINO_KEY,
			EntityType.Builder.of(IronhideRhino::new, MobCategory.MONSTER).sized(1.8F, 1.7F).eyeHeight(1.25F).clientTrackingRange(10).build(IRONHIDE_RHINO_KEY));
	public static final EntityType<PhantomFox> PHANTOM_FOX = Registry.register(BuiltInRegistries.ENTITY_TYPE, PHANTOM_FOX_KEY,
			EntityType.Builder.of(PhantomFox::new, MobCategory.MONSTER).sized(1.05F, 1.15F).eyeHeight(0.85F).clientTrackingRange(10).build(PHANTOM_FOX_KEY));
	public static final EntityType<BlazingLion> BLAZING_LION = Registry.register(BuiltInRegistries.ENTITY_TYPE, BLAZING_LION_KEY,
			EntityType.Builder.of(BlazingLion::new, MobCategory.MONSTER).sized(1.85F, 1.65F).eyeHeight(1.2F).fireImmune().clientTrackingRange(12).build(BLAZING_LION_KEY));
	public static final EntityType<GloomBear> GLOOM_BEAR = Registry.register(BuiltInRegistries.ENTITY_TYPE, GLOOM_BEAR_KEY,
			EntityType.Builder.of(GloomBear::new, MobCategory.MONSTER).sized(2.4F, 2.3F).eyeHeight(1.8F).clientTrackingRange(12).build(GLOOM_BEAR_KEY));
	public static final EntityType<FrostApe> FROST_APE = Registry.register(BuiltInRegistries.ENTITY_TYPE, FROST_APE_KEY,
			EntityType.Builder.of(FrostApe::new, MobCategory.MONSTER).sized(2.4F, 2.9F).eyeHeight(2.45F).clientTrackingRange(12).build(FROST_APE_KEY));
	public static final EntityType<ThunderRoc> THUNDER_ROC = Registry.register(BuiltInRegistries.ENTITY_TYPE, THUNDER_ROC_KEY,
			EntityType.Builder.of(ThunderRoc::new, MobCategory.MONSTER).sized(2.6F, 2.1F).eyeHeight(1.7F).clientTrackingRange(12).build(THUNDER_ROC_KEY));

	private ModEntities() {
	}

	private static ResourceKey<EntityType<?>> key(String id) {
		return ResourceKey.create(Registries.ENTITY_TYPE, XianxiaMod.id(id));
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(SPIRIT_WOLF, SpiritWolf.createAttributes());
		FabricDefaultAttributeRegistry.register(IRONHIDE_RHINO, IronhideRhino.createAttributes());
		FabricDefaultAttributeRegistry.register(PHANTOM_FOX, PhantomFox.createAttributes());
		FabricDefaultAttributeRegistry.register(BLAZING_LION, BlazingLion.createAttributes());
		FabricDefaultAttributeRegistry.register(GLOOM_BEAR, GloomBear.createAttributes());
		FabricDefaultAttributeRegistry.register(FROST_APE, FrostApe.createAttributes());
		FabricDefaultAttributeRegistry.register(THUNDER_ROC, ThunderRoc.createAttributes());

		for (EntityType<? extends SpiritBeast> type : java.util.List.of(SPIRIT_WOLF, IRONHIDE_RHINO, PHANTOM_FOX, BLAZING_LION, GLOOM_BEAR, FROST_APE, THUNDER_ROC)) {
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SpiritBeast::checkSpawnRules);
		}

		// 山林与平原：入门魔兽
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.TAIGA, Biomes.SNOWY_TAIGA, Biomes.PLAINS),
				MobCategory.MONSTER, SPIRIT_WOLF, 12, 1, 2);
		// 热带草原与草甸：玄甲妖犀
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA, Biomes.MEADOW),
				MobCategory.MONSTER, IRONHIDE_RHINO, 5, 1, 1);
		// 密林与针叶林：幽焰妖狐
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.DARK_FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.CHERRY_GROVE, Biomes.GROVE, Biomes.FLOWER_FOREST),
				MobCategory.MONSTER, PHANTOM_FOX, 3, 1, 1);
		// 沙漠、恶地与热带：赤焰炎狮
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.DESERT, Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE),
				MobCategory.MONSTER, BLAZING_LION, 4, 1, 2);
		// 古林与深色森林：幽林魔熊
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.DARK_FOREST, Biomes.PALE_GARDEN, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.FLOWER_FOREST),
				MobCategory.MONSTER, GLOOM_BEAR, 3, 1, 1);
		// 雪原、冰峰与雪林：玄冰巨猿
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.ICE_SPIKES, Biomes.FROZEN_PEAKS, Biomes.JAGGED_PEAKS, Biomes.SNOWY_SLOPES, Biomes.GROVE),
				MobCategory.MONSTER, FROST_APE, 2, 1, 1);
		// 风袭丘陵、草甸与石峰：雷霆金雕
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.MEADOW, Biomes.STONY_PEAKS, Biomes.JAGGED_PEAKS, Biomes.CHERRY_GROVE),
				MobCategory.MONSTER, THUNDER_ROC, 2, 1, 1);
	}
}
