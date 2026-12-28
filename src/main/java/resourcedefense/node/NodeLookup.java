package resourcedefense.node;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import resourcedefense.block.ModBlocks;

public final class NodeLookup {
	private NodeLookup() {
	}

	public static List<FoundNode> findNodesNear(Level level, double x, double z, int radius) {
		List<FoundNode> found = new ArrayList<>();
		int minX = (int) Math.floor(x) - radius;
		int maxX = (int) Math.floor(x) + radius;
		int minZ = (int) Math.floor(z) - radius;
		int maxZ = (int) Math.floor(z) + radius;
		double radiusSq = (double) radius * radius;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

		for (int blockX = minX; blockX <= maxX; blockX++) {
			for (int blockZ = minZ; blockZ <= maxZ; blockZ++) {
				double dx = (blockX + 0.5) - x;
				double dz = (blockZ + 0.5) - z;
				if (dx * dx + dz * dz > radiusSq) {
					continue;
				}
				if (!level.hasChunkAt(blockX, blockZ)) {
					continue;
				}
				FoundNode node = findNodeInColumn(level, blockX, blockZ, cursor);
				if (node != null) {
					found.add(node);
				}
			}
		}
		return found;
	}

	@Nullable
	public static BlockPos findNearest(Level level, BlockPos origin, ResourceNodeType type, int radius) {
		if (!type.isPresent()) {
			return null;
		}

		BlockPos nearest = null;
		double nearestDist = Double.MAX_VALUE;
		int minChunkX = (origin.getX() - radius) >> 4;
		int maxChunkX = (origin.getX() + radius) >> 4;
		int minChunkZ = (origin.getZ() - radius) >> 4;
		int maxChunkZ = (origin.getZ() + radius) >> 4;
		int radiusSq = radius * radius;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		int minY = level.getMinBuildHeight();
		int maxY = Math.min(minY + 32, level.getMaxBuildHeight() - 1);

		for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
			for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
				if (!level.hasChunk(chunkX, chunkZ)) {
					continue;
				}
				int startX = chunkX << 4;
				int startZ = chunkZ << 4;
				for (int x = startX; x < startX + 16; x++) {
					for (int z = startZ; z < startZ + 16; z++) {
						int dx = x - origin.getX();
						int dz = z - origin.getZ();
						if (dx * dx + dz * dz > radiusSq) {
							continue;
						}
						for (int y = minY; y <= maxY; y++) {
							cursor.set(x, y, z);
							if (ResourceNodeType.fromBlock(level.getBlockState(cursor).getBlock()) == type) {
								double dist = origin.distSqr(cursor);
								if (dist < nearestDist) {
									nearestDist = dist;
									nearest = cursor.immutable();
								}
							}
						}
					}
				}
			}
		}
		return nearest;
	}

	public static boolean hasExtractorInColumn(Level level, int x, int z) {
		if (!level.hasChunkAt(x, z)) {
			return false;
		}
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int y = level.getMinBuildHeight(); y < level.getMaxBuildHeight(); y++) {
			cursor.set(x, y, z);
			if (isExtractor(level.getBlockState(cursor).getBlock())) {
				return true;
			}
		}
		return false;
	}

	public static boolean isExtractor(Block block) {
		return block == ModBlocks.BASIC_EXTRACTOR || block == ModBlocks.ADVANCED_EXTRACTOR;
	}

	@Nullable
	private static FoundNode findNodeInColumn(Level level, int x, int z, BlockPos.MutableBlockPos cursor) {
		for (int y = level.getMinBuildHeight(); y < level.getMaxBuildHeight(); y++) {
			cursor.set(x, y, z);
			BlockState state = level.getBlockState(cursor);
			ResourceNodeType type = ResourceNodeType.fromBlock(state.getBlock());
			if (type.isPresent()) {
				return new FoundNode(cursor.immutable(), type);
			}
		}
		return null;
	}

	public record FoundNode(BlockPos pos, ResourceNodeType type) {
	}
}
