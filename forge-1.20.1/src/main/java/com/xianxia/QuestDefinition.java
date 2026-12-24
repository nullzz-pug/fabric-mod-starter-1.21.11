package com.xianxia;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public enum QuestDefinition {
	FIRST_BREATH("first_breath", "初入仙途", "凡尘之子，先学吐纳。盘膝静坐，引天地灵气入体。",
			"打坐吐纳 8 次", Metric.MEDITATION, 8L, false, "huanglong_dan",
			List.of(new Reward("huanglong_dan", 2), new Reward("spirit_dust", 4))),
	QI_REFINING("qi_refining", "引气入体", "灵气贯通经脉，正式踏入炼气期。",
			"突破至 炼气期·一层", Metric.REALM, 1L, true, "changchun_manual",
			List.of(new Reward("changchun_manual", 1), new Reward("huanglong_dan", 2))),
	FIRST_HUNT("first_hunt", "猎妖试炼", "妖狼盘踞山林。猎杀魔兽，以战养战。",
			"击杀 4 只任意魔兽", Metric.BEAST_KILLS, 4L, false, "qingyuan_manual",
			List.of(new Reward("qingyuan_manual", 1), new Reward("jinsui_wan", 2))),
	FOUNDATION_DAO("foundation_dao", "筑基之志", "道基稳固，方能问鼎长生。",
			"突破至 筑基期·初期", Metric.REALM, 14L, true, "zhuji_dan",
			List.of(new Reward("zhuji_dan", 2), new Reward("heqi_dan", 2))),
	SWORD_HEART("sword_heart", "剑心初成", "青元剑诀重在以战养剑，以剑养心。",
			"将《青元剑诀》修炼至第 3 层", Metric.QINGYUAN_LEVEL, 3L, false, "qingyuan_manual",
			List.of(new Reward("jiangchen_dan", 1), new Reward("haoyuan_dan", 1), new Reward("spirit_dust", 8))),
	PILL_DAO("pill_dao", "丹道小成", "丹毒与药力皆需炼化，服丹亦是修行。",
			"服用 8 枚修为丹", Metric.PILLS_CONSUMED, 8L, false, "dayan_manual",
			List.of(new Reward("dayan_manual", 1), new Reward("heqi_dan", 2), new Reward("spirit_dust", 6))),
	CORE_FORMATION("core_formation", "金丹大道", "气态灵力凝结成丹，自此海阔天空。",
			"突破至 结丹期·初期", Metric.REALM, 18L, true, "ningying_dan",
			List.of(new Reward("ningying_dan", 1), new Reward("taiyi_dan", 2), new Reward("spirit_dust", 10))),
	ALPHA_SLAYER("alpha_slayer", "妖王克星", "炎狮、巨猿、金雕、魔熊——四大妖王盘踞各方群系。",
			"击杀 6 只大型妖王", Metric.ALPHA_KILLS, 6L, false, "ningying_dan",
			List.of(new Reward("ningying_dan", 2), new Reward("taiyi_dan", 2), new Reward("fox_orb", 4))),
	NASCENT_SOUL("nascent_soul", "元婴出世", "金丹化婴，神魂可离体遨游。",
			"突破至 元婴期·初期", Metric.REALM, 22L, true, "huashen_dan",
			List.of(new Reward("huashen_dan", 1), new Reward("taiyi_dan", 3))),
	SPIRIT_DEITY("spirit_deity", "化神之境", "元婴化神，一念可动山河灵气。",
			"突破至 化神期·初期", Metric.REALM, 26L, true, "poxu_dan",
			List.of(new Reward("poxu_dan", 1), new Reward("yansui_dan", 2), new Reward("xuanbing_dan", 2))),
	VOID_REFINEMENT("void_refinement", "炼虚合道", "炼神返虚，参悟空间法则。",
			"突破至 炼虚期·初期", Metric.REALM, 30L, true, "hedao_dan",
			List.of(new Reward("hedao_dan", 1), new Reward("jiuxiao_dan", 2), new Reward("xuanbing_dan", 2))),
	TRIBULATION("tribulation", "渡劫问仙", "大乘圆满，天劫将至，唯有勇者向前。",
			"突破至 渡劫期·初期", Metric.REALM, 42L, true, "feisheng_dan",
			List.of(new Reward("feisheng_dan", 2), new Reward("senluo_dan", 2), new Reward("daluo_dan", 2))),
	TRUE_IMMORTAL("true_immortal", "渡劫圆满", "历尽九重雷劫，只待最后一步飞升。",
			"达到 渡劫期·圆满", Metric.REALM, 45L, true, "senluo_dan",
			List.of(new Reward("feisheng_dan", 2), new Reward("senluo_dan", 3), new Reward("daluo_dan", 2)));

	public enum Metric {
		MEDITATION, BEAST_KILLS, ALPHA_KILLS, PILLS_CONSUMED, REALM, QINGYUAN_LEVEL
	}

	public record Reward(String itemId, int count) {
	}

	private final String id;
	private final String title;
	private final String description;
	private final String objective;
	private final Metric metric;
	private final long target;
	private final boolean booleanStyle;
	private final String iconItemId;
	private final List<Reward> rewards;

	QuestDefinition(String id, String title, String description, String objective, Metric metric, long target,
			boolean booleanStyle, String iconItemId, List<Reward> rewards) {
		this.id = id;
		this.title = title;
		this.description = description;
		this.objective = objective;
		this.metric = metric;
		this.target = target;
		this.booleanStyle = booleanStyle;
		this.iconItemId = iconItemId;
		this.rewards = rewards;
	}

	public String id() { return id; }
	public String title() { return title; }
	public String description() { return description; }
	public String objective() { return objective; }
	public Metric metric() { return metric; }
	public long target() { return target; }
	public boolean booleanStyle() { return booleanStyle; }
	public String iconItemId() { return iconItemId; }
	public List<Reward> rewards() { return rewards; }

	private static final java.util.Map<String, String> ITEM_NAMES_ZH = java.util.Map.ofEntries(
			java.util.Map.entry("huanglong_dan", "黄龙丹"),
			java.util.Map.entry("jinsui_wan", "金髓丸"),
			java.util.Map.entry("heqi_dan", "合气丹"),
			java.util.Map.entry("haoyuan_dan", "昊元丹"),
			java.util.Map.entry("taiyi_dan", "太乙丹"),
			java.util.Map.entry("daluo_dan", "大罗仙丹"),
			java.util.Map.entry("zhuji_dan", "筑基丹"),
			java.util.Map.entry("jiangchen_dan", "降尘丹"),
			java.util.Map.entry("ningying_dan", "凝婴丹"),
			java.util.Map.entry("huashen_dan", "化神丹"),
			java.util.Map.entry("poxu_dan", "破虚丹"),
			java.util.Map.entry("hedao_dan", "合道丹"),
			java.util.Map.entry("dacheng_dan", "大乘丹"),
			java.util.Map.entry("dujie_dan", "渡劫丹"),
			java.util.Map.entry("feisheng_dan", "飞升丹"),
			java.util.Map.entry("yansui_dan", "炎髓丹"),
			java.util.Map.entry("xuanbing_dan", "玄冰玉丹"),
			java.util.Map.entry("jiuxiao_dan", "九霄雷丹"),
			java.util.Map.entry("senluo_dan", "森罗造化丹"),
			java.util.Map.entry("spirit_dust", "灵尘"),
			java.util.Map.entry("fox_orb", "幽狐灵珠"),
			java.util.Map.entry("changchun_manual", "玉简·长春功"),
			java.util.Map.entry("qingyuan_manual", "玉简·青元剑诀"),
			java.util.Map.entry("dayan_manual", "玉简·大衍诀")
	);

	public String rewardText() {
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < rewards.size(); i++) {
			Reward reward = rewards.get(i);
			if (i > 0) builder.append("、");
			builder.append(ITEM_NAMES_ZH.getOrDefault(reward.itemId(), reward.itemId())).append("×").append(reward.count());
		}
		return builder.toString();
	}

	public Component rewardComponent() {
		return Component.literal(rewardText());
	}
}
