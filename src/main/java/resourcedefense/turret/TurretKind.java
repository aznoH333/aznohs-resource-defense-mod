package resourcedefense.turret;

public enum TurretKind {
	BOW("bow"),
	MORTAR("mortar"),
	XBOW("xbow"),
	BOMB("bomb");

	private final String id;

	TurretKind(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public static TurretKind byId(int id) {
		TurretKind[] values = values();
		if (id < 0 || id >= values.length) {
			return BOW;
		}
		return values[id];
	}
}
