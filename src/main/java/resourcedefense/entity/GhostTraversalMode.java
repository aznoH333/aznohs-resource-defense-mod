package resourcedefense.entity;

public enum GhostTraversalMode {
	NORMAL(0),
	CLIMB(1),
	CHEAT(2);

	private final int id;

	GhostTraversalMode(int id) {
		this.id = id;
	}

	public int id() {
		return this.id;
	}

	public static GhostTraversalMode byId(int id) {
		for (GhostTraversalMode mode : values()) {
			if (mode.id == id) {
				return mode;
			}
		}
		return NORMAL;
	}
}
