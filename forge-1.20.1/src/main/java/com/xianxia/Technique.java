package com.xianxia;

public enum Technique {
	NONE("", "未习功法", 99, "尚未参悟任何功法。"),
	CHANGCHUN("changchun_manual", "长春功", 1, "木属性吐纳法门，生生不息。每层提升 8% 打坐修炼速度。"),
	QINGYUAN("qingyuan_manual", "青元剑诀", 1, "玄剑门镇派剑诀。按 R 锁定前方目标，斩出青元剑光；伤害随境界与功法层数增长。"),
	DAYAN("dayan_manual", "大衍诀", 3, "锤炼神识的奇功。每层突破成功率 +2%（最多 +18%），丹药修为 +4%。");

	public static final int MAX_LEVEL = 9;
	private final String manualId;
	private final String displayName;
	private final int requiredRealm;
	private final String description;

	Technique(String manualId, String displayName, int requiredRealm, String description) {
		this.manualId = manualId;
		this.displayName = displayName;
		this.requiredRealm = requiredRealm;
		this.description = description;
	}

	public String manualId() {
		return manualId;
	}

	public String displayName() {
		return displayName;
	}

	public int requiredRealm() {
		return requiredRealm;
	}

	public String description() {
		return description;
	}

	public int mask() {
		return ordinal() == 0 ? 0 : 1 << (ordinal() - 1);
	}

	public boolean isLearned(int learnedMask) {
		return ordinal() > 0 && (learnedMask & mask()) != 0;
	}

	public static Technique byIndex(int index) {
		Technique[] values = values();
		if (index < 0 || index >= values.length) {
			return NONE;
		}
		return values[index];
	}

	public static TechProgress progress(long xp) {
		int level = 1;
		long remaining = Math.max(0L, xp);
		while (level < MAX_LEVEL) {
			long needed = xpForNext(level);
			if (remaining < needed) {
				break;
			}
			remaining -= needed;
			level++;
		}
		long needed = level >= MAX_LEVEL ? 0L : xpForNext(level);
		return new TechProgress(level, remaining, needed);
	}

	public static long xpForNext(int currentLevel) {
		return 100L * currentLevel * currentLevel;
	}

	public static long totalXpForLevel(int level) {
		long sum = 0L;
		for (int i = 1; i < level; i++) {
			sum += xpForNext(i);
		}
		return sum;
	}

	public record TechProgress(int level, long current, long needed) {
		public boolean maxed() {
			return level >= MAX_LEVEL;
		}
	}
}
