package resourcedefense.event;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import resourcedefense.enemy.EnemyKind;
import resourcedefense.enemy.EnemyRoster;
import resourcedefense.entity.CombatUnit;

public final class EnemySpawner {
	public static final float GROUP_SPAWN_CHANCE = 0.25F;
	public static final int GROUP_MIN = 4;
	public static final int GROUP_MAX = 7;

	private EnemySpawner() {
	}

	public static int spawn(ServerLevel level, ExtractionZone zone, EnemyRoster roster) {
		int count = 1;
		if (level.random.nextFloat() < GROUP_SPAWN_CHANCE) {
			count = GROUP_MIN + level.random.nextInt(GROUP_MAX - GROUP_MIN + 1);
		}
		BlockPos spawnPos = pickSpawnPos(level, zone);
		int spawned = 0;
		for (int i = 0; i < count; i++) {
			if (spawnOne(level, zone, roster, spawnPos, count > 1)) {
				spawned++;
			}
		}
		return spawned;
	}

	private static boolean spawnOne(ServerLevel level, ExtractionZone zone, EnemyRoster roster, BlockPos spawnPos, boolean grouped) {
		EnemyKind kind = roster.roll(level.random);
		if (kind == null) {
			return false;
		}
		CombatUnit unit = kind.create(level);
		if (unit == null) {
			return false;
		}
		double offsetX = grouped ? (level.random.nextDouble() - 0.5) * 2.0 : 0.0;
		double offsetZ = grouped ? (level.random.nextDouble() - 0.5) * 2.0 : 0.0;
		unit.bind(zone.extractorPos());
		unit.moveTo(spawnPos.getX() + 0.5 + offsetX, spawnPos.getY() + 0.1, spawnPos.getZ() + 0.5 + offsetZ, level.random.nextFloat() * 360.0F, 0.0F);
		level.addFreshEntity(unit);
		ExtractionEventTracker.track(level, zone.extractorPos(), unit.getUUID());
		return true;
	}

	private static BlockPos pickSpawnPos(ServerLevel level, ExtractionZone zone) {
		List<BlockPos> groundAir = new ArrayList<>();
		List<BlockPos> air = new ArrayList<>();
		List<BlockPos> solid = new ArrayList<>();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int x = zone.minX(); x < zone.maxX(); x++) {
			for (int y = zone.minY(); y < zone.maxY(); y++) {
				for (int z = zone.minZ(); z < zone.maxZ(); z++) {
					cursor.set(x, y, z);
					if (!zone.isOnBoundary(cursor)) {
						continue;
					}
					BlockState state = level.getBlockState(cursor);
					if (state.isAir()) {
						BlockPos spawnPos = cursor.immutable();
						air.add(spawnPos);
						if (hasGroundBelow(level, spawnPos)) {
							groundAir.add(spawnPos);
						}
					} else {
						solid.add(cursor.immutable());
					}
				}
			}
		}

		RandomSource random = level.random;
		if (!groundAir.isEmpty()) {
			return groundAir.get(random.nextInt(groundAir.size()));
		}
		if (!air.isEmpty()) {
			return air.get(random.nextInt(air.size()));
		}
		if (!solid.isEmpty()) {
			return solid.get(random.nextInt(solid.size()));
		}
		return zone.extractorPos();
	}

	private static boolean hasGroundBelow(ServerLevel level, BlockPos spawnPos) {
		BlockPos below = spawnPos.below();
		BlockState state = level.getBlockState(below);
		return !state.getCollisionShape(level, below).isEmpty();
	}
}
