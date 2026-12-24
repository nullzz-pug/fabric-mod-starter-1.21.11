package com.xianxia;

import com.xianxia.entity.BlazingLion;
import com.xianxia.entity.FrostApe;
import com.xianxia.entity.GloomBear;
import com.xianxia.entity.IronhideRhino;
import com.xianxia.entity.PhantomFox;
import com.xianxia.entity.SpiritBeast;
import com.xianxia.entity.SpiritWolf;
import com.xianxia.entity.ThunderRoc;
import java.util.List;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
	public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, XianxiaForge.MOD_ID);
	public static final RegistryObject<EntityType<SpiritWolf>> SPIRIT_WOLF = ENTITIES.register("spirit_wolf", () -> EntityType.Builder.of(SpiritWolf::new, MobCategory.MONSTER).sized(0.95F, 0.95F).clientTrackingRange(10).build("xianxia:spirit_wolf"));
	public static final RegistryObject<EntityType<IronhideRhino>> IRONHIDE_RHINO = ENTITIES.register("ironhide_rhino", () -> EntityType.Builder.of(IronhideRhino::new, MobCategory.MONSTER).sized(1.8F, 1.7F).clientTrackingRange(10).build("xianxia:ironhide_rhino"));
	public static final RegistryObject<EntityType<PhantomFox>> PHANTOM_FOX = ENTITIES.register("phantom_fox", () -> EntityType.Builder.of(PhantomFox::new, MobCategory.MONSTER).sized(1.05F, 1.15F).clientTrackingRange(10).build("xianxia:phantom_fox"));
	public static final RegistryObject<EntityType<BlazingLion>> BLAZING_LION = ENTITIES.register("blazing_lion", () -> EntityType.Builder.of(BlazingLion::new, MobCategory.MONSTER).sized(1.85F, 1.65F).fireImmune().clientTrackingRange(12).build("xianxia:blazing_lion"));
	public static final RegistryObject<EntityType<GloomBear>> GLOOM_BEAR = ENTITIES.register("gloom_bear", () -> EntityType.Builder.of(GloomBear::new, MobCategory.MONSTER).sized(2.4F, 2.3F).clientTrackingRange(12).build("xianxia:gloom_bear"));
	public static final RegistryObject<EntityType<FrostApe>> FROST_APE = ENTITIES.register("frost_ape", () -> EntityType.Builder.of(FrostApe::new, MobCategory.MONSTER).sized(2.4F, 2.9F).clientTrackingRange(12).build("xianxia:frost_ape"));
	public static final RegistryObject<EntityType<ThunderRoc>> THUNDER_ROC = ENTITIES.register("thunder_roc", () -> EntityType.Builder.of(ThunderRoc::new, MobCategory.MONSTER).sized(2.6F, 2.1F).clientTrackingRange(12).build("xianxia:thunder_roc"));

	private ModEntities() {
	}

	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(SPIRIT_WOLF.get(), SpiritWolf.createAttributes().build());
		event.put(IRONHIDE_RHINO.get(), IronhideRhino.createAttributes().build());
		event.put(PHANTOM_FOX.get(), PhantomFox.createAttributes().build());
		event.put(BLAZING_LION.get(), BlazingLion.createAttributes().build());
		event.put(GLOOM_BEAR.get(), GloomBear.createAttributes().build());
		event.put(FROST_APE.get(), FrostApe.createAttributes().build());
		event.put(THUNDER_ROC.get(), ThunderRoc.createAttributes().build());
	}

	public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
		List<RegistryObject<? extends EntityType<? extends SpiritBeast>>> types = List.of(SPIRIT_WOLF, IRONHIDE_RHINO, PHANTOM_FOX, BLAZING_LION, GLOOM_BEAR, FROST_APE, THUNDER_ROC);
		for (RegistryObject<? extends EntityType<? extends SpiritBeast>> type : types) {
			event.register(type.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SpiritBeast::checkSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		}
	}
}
