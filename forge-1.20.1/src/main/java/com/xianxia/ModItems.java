package com.xianxia;

import com.xianxia.item.PillItem;
import com.xianxia.item.QuestBookItem;
import com.xianxia.item.TechniqueManualItem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, XianxiaForge.MOD_ID);
	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, XianxiaForge.MOD_ID);
	public static final List<RegistryObject<? extends Item>> ALL_ITEMS = new ArrayList<>();
	public static final Map<PillType, RegistryObject<Item>> PILLS = new EnumMap<>(PillType.class);
	public static final Map<String, RegistryObject<? extends Item>> ITEM_BY_ID = new HashMap<>();

	public static final RegistryObject<Item> SPIRIT_DUST = register("spirit_dust", () -> new Item(props(64)));
	public static final RegistryObject<Item> WOLF_FANG = register("wolf_fang", () -> new Item(props(64)));
	public static final RegistryObject<Item> IRONHIDE_PLATE = register("ironhide_plate", () -> new Item(props(64)));
	public static final RegistryObject<Item> FOX_ORB = register("fox_orb", () -> new Item(props(64)));
	public static final RegistryObject<Item> DEMON_CORE = register("demon_core", () -> new Item(props(64)));
	public static final RegistryObject<Item> BLAZE_MANE = register("blaze_mane", () -> new Item(props(64)));
	public static final RegistryObject<Item> FROST_CRYSTAL = register("frost_crystal", () -> new Item(props(64)));
	public static final RegistryObject<Item> THUNDER_FEATHER = register("thunder_feather", () -> new Item(props(64)));
	public static final RegistryObject<Item> GLOOM_CLAW = register("gloom_claw", () -> new Item(props(64)));

	static {
		for (PillType type : PillType.values()) {
			PILLS.put(type, register(type.itemId(), () -> new PillItem(type, props(16))));
		}
	}

	public static final RegistryObject<Item> CHANGCHUN_MANUAL = register("changchun_manual", () -> new TechniqueManualItem(Technique.CHANGCHUN, props(1)));
	public static final RegistryObject<Item> QINGYUAN_MANUAL = register("qingyuan_manual", () -> new TechniqueManualItem(Technique.QINGYUAN, props(1)));
	public static final RegistryObject<Item> DAYAN_MANUAL = register("dayan_manual", () -> new TechniqueManualItem(Technique.DAYAN, props(1)));
	public static final RegistryObject<Item> QUEST_BOOK = register("quest_book", () -> new QuestBookItem(props(1)));

	public static final RegistryObject<CreativeModeTab> CREATIVE_TAB = TABS.register("main", () -> CreativeModeTab.builder()
			.title(Component.literal("凡尘仙途"))
			.icon(() -> new ItemStack(SPIRIT_DUST.get()))
			.displayItems((params, output) -> ALL_ITEMS.forEach(item -> output.accept(item.get())))
			.build());

	private ModItems() {
	}

	private static Item.Properties props(int stackSize) {
		return new Item.Properties().stacksTo(stackSize);
	}

	private static <T extends Item> RegistryObject<T> register(String id, Supplier<? extends T> supplier) {
		RegistryObject<T> object = ITEMS.register(id, supplier);
		ALL_ITEMS.add(object);
		ITEM_BY_ID.put(id, object);
		return object;
	}

	public static void register() {
		// Deferred registers are attached to the mod event bus by XianxiaForge.
	}

	public static Item pill(PillType type) {
		RegistryObject<Item> object = PILLS.get(type);
		return object == null ? Items.AIR : object.get();
	}

	public static Item resolve(String id) {
		if (id == null) return Items.AIR;
		RegistryObject<? extends Item> object = ITEM_BY_ID.get(id);
		return object == null ? Items.AIR : object.get();
	}

	public static Item manual(Technique technique) {
		return switch (technique) {
			case CHANGCHUN -> CHANGCHUN_MANUAL.get();
			case QINGYUAN -> QINGYUAN_MANUAL.get();
			case DAYAN -> DAYAN_MANUAL.get();
			default -> null;
		};
	}
}
