package com.xianxia;

public enum Realm {
	MORTAL("凡人", 1),
	QI_REFINING("炼气期", 13),
	FOUNDATION("筑基期", 4),
	CORE_FORMATION("结丹期", 4),
	NASCENT_SOUL("元婴期", 4),
	SPIRIT_DEITY("化神期", 4),
	VOID_REFINEMENT("炼虚期", 4),
	BODY_INTEGRATION("合体期", 4),
	MAHAYANA("大乘期", 4),
	TRIBULATION("渡劫期", 4),
	TRUE_IMMORTAL("真仙", 1);

	private static final String[] QI_LAYERS = {
			"一层", "二层", "三层", "四层", "五层", "六层", "七层",
			"八层", "九层", "十层", "十一层", "十二层", "十三层"
	};
	private static final String[] FOUR_STAGES = {"初期", "中期", "后期", "圆满"};
	private final String displayName;
	private final int maxLayers;

	Realm(String displayName, int maxLayers) {
		this.displayName = displayName;
		this.maxLayers = maxLayers;
	}

	public String displayName() {
		return displayName;
	}

	public int maxLayers() {
		return maxLayers;
	}

	public String layerName(int zeroBasedLayer) {
		if (this == MORTAL) {
			return "凡人";
		}
		if (this == TRUE_IMMORTAL) {
			return "真仙";
		}
		if (this == QI_REFINING) {
			return QI_LAYERS[Math.max(0, Math.min(QI_LAYERS.length - 1, zeroBasedLayer))];
		}
		return FOUR_STAGES[Math.max(0, Math.min(FOUR_STAGES.length - 1, zeroBasedLayer))];
	}

	public String fullName(int zeroBasedLayer) {
		if (this == MORTAL || this == TRUE_IMMORTAL) {
			return displayName;
		}
		return displayName + "·" + layerName(zeroBasedLayer);
	}

	public static Realm byIndex(int index) {
		Realm[] values = values();
		if (index < 0 || index >= values.length) {
			return MORTAL;
		}
		return values[index];
	}

	public static int totalStagesBefore(Realm realm) {
		int sum = 0;
		for (Realm value : values()) {
			if (value == realm) {
				break;
			}
			sum += value.maxLayers;
		}
		return sum;
	}

	public PillType requiredPill() {
		return switch (this) {
			case FOUNDATION -> PillType.ZHUJI;
			case CORE_FORMATION -> PillType.JIANGCHEN;
			case NASCENT_SOUL -> PillType.NINGYING;
			case SPIRIT_DEITY -> PillType.HUASHEN;
			case VOID_REFINEMENT -> PillType.POXU;
			case BODY_INTEGRATION -> PillType.HEDAO;
			case MAHAYANA -> PillType.DACHENG;
			case TRIBULATION -> PillType.DUJIE;
			case TRUE_IMMORTAL -> PillType.FEISHENG;
			default -> null;
		};
	}
}
