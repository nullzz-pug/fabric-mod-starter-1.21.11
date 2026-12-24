package com.xianxia;

public enum PillType {
	HUANGLONG("huanglong_dan", "黄龙丹", Category.CULTIVATION, 75L, 0, 1, 0, null,
			"凡人亦可炼化，温养经脉，增长修为。"),
	JINSUI("jinsui_wan", "金髓丸", Category.CULTIVATION, 160L, 0, 1, 0, null,
			"炼气期增进功力之丹，并可疗伤、解毒。"),
	HEQI("heqi_dan", "合气丹", Category.CULTIVATION, 900L, 2, 3, 0, null,
			"筑基修士固本培元之丹，药力温和而绵长。"),
	HAOYUAN("haoyuan_dan", "昊元丹", Category.CULTIVATION, 5200L, 3, 4, 0, null,
			"结丹期突破瓶颈、增进修为的灵丹。"),
	TAIYI("taiyi_dan", "太乙丹", Category.CULTIVATION, 30000L, 4, 7, 0, null,
			"元婴之后方可炼化的上乘灵丹，蕴含精纯灵气。"),
	DALUO("daluo_dan", "大罗仙丹", Category.CULTIVATION, 180000L, 5, 10, 0, null,
			"化神以上才能承受的仙家丹药，一粒抵数年苦修。"),
	YANSUI("yansui_dan", "炎髓丹", Category.CULTIVATION, 50000L, 4, 8, 0, null,
			"以炎狮鬃毛为主药炼成的烈性灵丹，助元婴、化神修士精进修为。"),
	XUANBING("xuanbing_dan", "玄冰玉丹", Category.CULTIVATION, 140000L, 5, 9, 0, null,
			"玄冰巨猿守护的冰魄寒晶所炼灵丹，药力清冽绵长。"),
	JIUXIAO("jiuxiao_dan", "九霄雷丹", Category.CULTIVATION, 360000L, 6, 10, 0, null,
			"纳九霄雷鹏翎羽中的天雷之意，助炼虚以上修士突破瓶颈。"),
	SENLUO("senluo_dan", "森罗造化丹", Category.CULTIVATION, 750000L, 7, 10, 0, null,
			"以幽林魔熊的魔爪为主药，蕴含生死造化的顶级灵丹。"),
	ZHUJI("zhuji_dan", "筑基丹", Category.BREAKTHROUGH, 0L, 2, 2, 22, Realm.FOUNDATION,
			"炼气十三层圆满时自动服用，突破至筑基期成功率 +22%。"),
	JIANGCHEN("jiangchen_dan", "降尘丹", Category.BREAKTHROUGH, 0L, 3, 3, 20, Realm.CORE_FORMATION,
			"突破至结丹期时自动服用，成功率 +20%。"),
	NINGYING("ningying_dan", "凝婴丹", Category.BREAKTHROUGH, 0L, 4, 4, 18, Realm.NASCENT_SOUL,
			"突破至元婴期时自动服用，成功率 +18%。"),
	HUASHEN("huashen_dan", "化神丹", Category.BREAKTHROUGH, 0L, 5, 5, 16, Realm.SPIRIT_DEITY,
			"突破至化神期时自动服用，成功率 +16%。"),
	POXU("poxu_dan", "破虚丹", Category.BREAKTHROUGH, 0L, 6, 6, 15, Realm.VOID_REFINEMENT,
			"突破至炼虚期时自动服用，成功率 +15%。"),
	HEDAO("hedao_dan", "合道丹", Category.BREAKTHROUGH, 0L, 7, 7, 14, Realm.BODY_INTEGRATION,
			"突破至合体期时自动服用，成功率 +14%。"),
	DACHENG("dacheng_dan", "大乘丹", Category.BREAKTHROUGH, 0L, 8, 8, 13, Realm.MAHAYANA,
			"突破至大乘期时自动服用，成功率 +13%。"),
	DUJIE("dujie_dan", "渡劫丹", Category.BREAKTHROUGH, 0L, 9, 9, 12, Realm.TRIBULATION,
			"突破至渡劫期时自动服用，成功率 +12%。"),
	FEISHENG("feisheng_dan", "飞升丹", Category.BREAKTHROUGH, 0L, 10, 10, 10, Realm.TRUE_IMMORTAL,
			"渡劫圆满时自动服用，助你踏出最后一步，成功率 +10%。");

	public enum Category {
		CULTIVATION, BREAKTHROUGH
	}

	private final String itemId;
	private final String displayName;
	private final Category category;
	private final long cultivationGain;
	private final int minRealm;
	private final int maxRealm;
	private final int breakthroughBonus;
	private final Realm targetRealm;
	private final String description;

	PillType(String itemId, String displayName, Category category, long cultivationGain, int minRealm, int maxRealm,
			int breakthroughBonus, Realm targetRealm, String description) {
		this.itemId = itemId;
		this.displayName = displayName;
		this.category = category;
		this.cultivationGain = cultivationGain;
		this.minRealm = minRealm;
		this.maxRealm = maxRealm;
		this.breakthroughBonus = breakthroughBonus;
		this.targetRealm = targetRealm;
		this.description = description;
	}

	public String itemId() {
		return itemId;
	}

	public String displayName() {
		return displayName;
	}

	public Category category() {
		return category;
	}

	public long cultivationGain() {
		return cultivationGain;
	}

	public int minRealm() {
		return minRealm;
	}

	public int maxRealm() {
		return maxRealm;
	}

	public int breakthroughBonus() {
		return breakthroughBonus;
	}

	public Realm targetRealm() {
		return targetRealm;
	}

	public String description() {
		return description;
	}

	public boolean applicableAt(int realmIndex) {
		return realmIndex >= minRealm && realmIndex <= maxRealm;
	}

	public static PillType forTargetRealm(Realm realm) {
		for (PillType type : values()) {
			if (type.targetRealm == realm) {
				return type;
			}
		}
		return null;
	}
}
