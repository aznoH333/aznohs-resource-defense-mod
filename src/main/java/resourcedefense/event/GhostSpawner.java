package resourcedefense.event;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import resourcedefense.entity.DebugGhostEntity;
import resourcedefense.entity.ModEntities;

public final class GhostSpawner {
	private GhostSpawner() {
	}

	public static void spawn(ServerLevel level, ExtractionZone zone) {
		BlockPos spawnPos = pickSpawnPos(level, zone);
		DebugGhostEntity ghost = ModEntities.DEBUG_GHOST.create(level);
		if (ghost == null) {
			return;
		}
		ghost.bind(zone.extractorPos());
		ghost.moveTo(spawnPos.getX() + 0.5, spawnPos.getY() + 0.1, spawnPos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
		level.addFreshEntity(ghost);
		ExtractionEventTracker.track(level, zone.extractorPos(), ghost.getUUID());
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
