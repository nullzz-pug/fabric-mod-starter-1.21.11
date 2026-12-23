package com.xianxia;

import com.xianxia.item.PillItem;
import com.xianxia.item.TechniqueManualItem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ModItems {
	public static final List<Item> ALL_ITEMS = new ArrayList<>();
	public static final Map<PillType, Item> PILLS = new EnumMap<>(PillType.class);
	public static final Map<String, Item> PILLS_BY_ID = new HashMap<>();
	public static final Map<String, Item> ITEM_BY_ID = new HashMap<>();

	public static final Item SPIRIT_DUST = register("spirit_dust", new Item(properties("spirit_dust", 64)));
	public static final Item WOLF_FANG = register("wolf_fang", new Item(properties("wolf_fang", 64)));
	public static final Item IRONHIDE_PLATE = register("ironhide_plate", new Item(properties("ironhide_plate", 64)));
	public static final Item FOX_ORB = register("fox_orb", new Item(properties("fox_orb", 64)));
	public static final Item DEMON_CORE = register("demon_core", new Item(properties("demon_core", 64)));
	public static final Item BLAZE_MANE = register("blaze_mane", new Item(properties("blaze_mane", 64)));
	public static final Item FROST_CRYSTAL = register("frost_crystal", new Item(properties("frost_crystal", 64)));
	public static final Item THUNDER_FEATHER = register("thunder_feather", new Item(properties("thunder_feather", 64)));
	public static final Item GLOOM_CLAW = register("gloom_claw", new Item(properties("gloom_claw", 64)));

	static {
		for (PillType type : PillType.values()) {
			PillItem pill = register(type.itemId(), new PillItem(type, properties(type.itemId(), 16)));
			PILLS.put(type, pill);
			PILLS_BY_ID.put(type.itemId(), pill);
		}
	}

	public static final Item CHANGCHUN_MANUAL = register("changchun_manual",
			new TechniqueManualItem(Technique.CHANGCHUN, properties("changchun_manual", 1)));
	public static final Item QINGYUAN_MANUAL = register("qingyuan_manual",
			new TechniqueManualItem(Technique.QINGYUAN, properties("qingyuan_manual", 1)));
	public static final Item DAYAN_MANUAL = register("dayan_manual",
			new TechniqueManualItem(Technique.DAYAN, properties("dayan_manual", 1)));
	public static final Item QUEST_BOOK = register("quest_book",
			new com.xianxia.item.QuestBookItem(properties("quest_book", 1)));

	public static final CreativeModeTab CREATIVE_TAB = Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			XianxiaMod.id("main"),
			FabricItemGroup.builder()
					.title(Component.literal("凡尘仙途"))
					.icon(() -> new ItemStack(ModItems.SPIRIT_DUST))
					.displayItems((parameters, output) -> ALL_ITEMS.forEach(output::accept))
					.build()
	);

	private ModItems() {
	}

	private static Item.Properties properties(String id, int maxStackSize) {
		return new Item.Properties()
				.setId(ResourceKey.create(Registries.ITEM, XianxiaMod.id(id)))
				.stacksTo(maxStackSize);
	}

	private static <T extends Item> T register(String name, T item) {
		Registry.register(BuiltInRegistries.ITEM, XianxiaMod.id(name), item);
		ALL_ITEMS.add(item);
		ITEM_BY_ID.put(name, item);
		return item;
	}

	public static void register() {
		// 模组物品只进入独立的「凡尘仙途」创造标签页，不混入原版标签页。
		// CREATIVE_TAB 的 displayItems 已按 ALL_ITEMS 顺序输出全部丹药、玉简、灵材与任务书。
	}

	public static Item pill(PillType type) {
		return PILLS.get(type);
	}

	public static Item resolve(String id) {
		if (id == null) {
			return Items.AIR;
		}
		return ITEM_BY_ID.getOrDefault(id, Items.AIR);
	}

	public static Item manual(Technique technique) {
		return switch (technique) {
			case CHANGCHUN -> CHANGCHUN_MANUAL;
			case QINGYUAN -> QINGYUAN_MANUAL;
			case DAYAN -> DAYAN_MANUAL;
			default -> null;
		};
	}
}
