package resourcedefense.turret;

public final class DefenseStats {
	public static final double GUARDIAN_ATTACK_RANGE = 1.0;
	public static final double GUARDIAN_GUARD_RANGE = 10.0;

	private DefenseStats() {
	}

	public static double turretAttackRange(TurretKind kind, TurretTier tier) {
		double base = switch (kind) {
			case BOW -> 10.0;
			case MORTAR -> 16.0;
			case XBOW -> 15.0;
			case BOMB -> 8.0;
		};
		return base + tier.extraLevels();
	}

	public static double turretMinimumRange(TurretKind kind) {
		return kind == TurretKind.MORTAR ? 4.0 : 0.0;
	}
}
