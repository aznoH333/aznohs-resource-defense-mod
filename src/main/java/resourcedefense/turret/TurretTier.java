package resourcedefense.turret;

public enum TurretTier {
	COPPER(0, "copper"),
	IRON(1, "iron"),
	GOLD(2, "gold"),
	DIAMOND(3, "diamond");

	private final int extraLevels;
	private final String id;

	TurretTier(int extraLevels, String id) {
		this.extraLevels = extraLevels;
		this.id = id;
	}

	public int extraLevels() {
		return this.extraLevels;
	}

	public String id() {
		return this.id;
	}

	public static TurretTier byId(int id) {
		TurretTier[] values = values();
		if (id < 0 || id >= values.length) {
			return COPPER;
		}
		return values[id];
	}
}
