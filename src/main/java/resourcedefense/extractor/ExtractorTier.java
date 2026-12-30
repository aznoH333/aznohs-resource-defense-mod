package resourcedefense.extractor;

import net.minecraft.util.StringRepresentable;
import resourcedefense.enemy.EnemyRoster;

public enum ExtractorTier implements StringRepresentable {
	COPPER(0, 1, 16, 8, 16, 90 * 20, 50.0F, 10, 4, new EnemyRoster(1.0F, 0.0F, 0.0F, 0.0F)),
	IRON(1, 2, 20, 9, 20, 2 * 60 * 20, 70.0F, 15, 6, new EnemyRoster(2.0F, 0.0F, 1.0F, 0.0F)),
	GOLD(2, 4, 32, 12, 32, 3 * 60 * 20, 90.0F, 20, 8, new EnemyRoster(0.0F, 0.0F, 3.0F, 2.0F)),
	DIAMOND(3, 8, 40, 16, 40, 4 * 60 * 20, 110.0F, 30, 10, new EnemyRoster(0.0F, 0.0F, 10.0F, 10.0F));

	public static final int SPAWN_CUTOFF_TICKS = 15 * 20;

	private final int id;
	private final int yieldMultiplier;
	private final int zoneRadiusX;
	private final int zoneRadiusY;
	private final int zoneRadiusZ;
	private final int waveDurationTicks;
	private final float coreHealth;
	private final int ghostsPerMinute;
	private final int maxPoweredBlocks;
	private final EnemyRoster enemyRoster;

	ExtractorTier(
		int id,
		int yieldMultiplier,
		int zoneRadiusX,
		int zoneRadiusY,
		int zoneRadiusZ,
		int waveDurationTicks,
		float coreHealth,
		int ghostsPerMinute,
		int maxPoweredBlocks,
		EnemyRoster enemyRoster
	) {
		this.id = id;
		this.yieldMultiplier = yieldMultiplier;
		this.zoneRadiusX = zoneRadiusX;
		this.zoneRadiusY = zoneRadiusY;
		this.zoneRadiusZ = zoneRadiusZ;
		this.waveDurationTicks = waveDurationTicks;
		this.coreHealth = coreHealth;
		this.ghostsPerMinute = ghostsPerMinute;
		this.maxPoweredBlocks = maxPoweredBlocks;
		this.enemyRoster = enemyRoster;
	}

	public int id() {
		return this.id;
	}

	public int yieldMultiplier() {
		return this.yieldMultiplier;
	}

	public int zoneSizeX() {
		return this.zoneRadiusX * 2 + 1;
	}

	public int zoneSizeY() {
		return this.zoneRadiusY * 2 + 1;
	}

	public int zoneSizeZ() {
		return this.zoneRadiusZ * 2 + 1;
	}

	public int waveDurationTicks() {
		return this.waveDurationTicks;
	}

	public float coreHealth() {
		return this.coreHealth;
	}

	public int ghostsPerMinute() {
		return this.ghostsPerMinute;
	}

	public int maxPoweredBlocks() {
		return this.maxPoweredBlocks;
	}

	public EnemyRoster enemyRoster() {
		return this.enemyRoster;
	}

	public int spawnIntervalTicks() {
		return Math.max(1, (60 * 20) / this.ghostsPerMinute);
	}

	public static ExtractorTier byId(int id) {
		for (ExtractorTier tier : values()) {
			if (tier.id == id) {
				return tier;
			}
		}
		return COPPER;
	}

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase();
	}
}
