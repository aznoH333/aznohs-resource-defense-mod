package resourcedefense.extractor;

import net.minecraft.util.StringRepresentable;
import resourcedefense.enemy.EnemyRoster;

public enum ExtractorTier implements StringRepresentable {
	BASIC(0, 1, 32, 16, 32, 2 * 60 * 20, 50.0F, 10, 4, new EnemyRoster(1.0F, 0.0F, 0.0F, 0.0F)),
	ADVANCED(1, 2, 48, 32, 48, 3 * 60 * 20, 70.0F, 15, 6, new EnemyRoster(0.0F, 0.0F, 0.5F, 1.0F));

	public static final int SPAWN_CUTOFF_TICKS = 15 * 20;

	private final int id;
	private final int yieldMultiplier;
	private final int zoneSizeX;
	private final int zoneSizeY;
	private final int zoneSizeZ;
	private final int waveDurationTicks;
	private final float coreHealth;
	private final int ghostsPerMinute;
	private final int maxPoweredBlocks;
	private final EnemyRoster enemyRoster;

	ExtractorTier(
		int id,
		int yieldMultiplier,
		int zoneSizeX,
		int zoneSizeY,
		int zoneSizeZ,
		int waveDurationTicks,
		float coreHealth,
		int ghostsPerMinute,
		int maxPoweredBlocks,
		EnemyRoster enemyRoster
	) {
		this.id = id;
		this.yieldMultiplier = yieldMultiplier;
		this.zoneSizeX = zoneSizeX;
		this.zoneSizeY = zoneSizeY;
		this.zoneSizeZ = zoneSizeZ;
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
		return this.zoneSizeX;
	}

	public int zoneSizeY() {
		return this.zoneSizeY;
	}

	public int zoneSizeZ() {
		return this.zoneSizeZ;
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
		return BASIC;
	}

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase();
	}
}
