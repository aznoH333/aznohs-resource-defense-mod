package resourcedefense.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class GhostPathfinder {
	public static final int SCAN_SIZE = 11;
	private static final int PIT_DEPTH = 2;

	private static final int[][] STEPS = {
		{1, 0}, {-1, 0}, {0, 1}, {0, -1},
		{1, 1}, {1, -1}, {-1, 1}, {-1, -1}
	};

	private GhostPathfinder() {
	}

	public static List<Vec3> findPath(Level level, LivingEntity mover, LivingEntity target) {
		return findPath(level, mover, target.position());
	}

	public static List<Vec3> findPath(Level level, LivingEntity mover, Vec3 target) {
		int originX = Mth.floor(mover.getX());
		int originZ = Mth.floor(mover.getZ());
		int minX = originX - SCAN_SIZE / 2;
		int minZ = originZ - SCAN_SIZE / 2;
		int eyeY = Mth.floor(mover.getEyeY());
		int feetY = Mth.floor(mover.getY());

		boolean[][] blocked = scanBlockers(level, minX, minZ, eyeY, feetY);
		int startX = originX - minX;
		int startZ = originZ - minZ;
		blocked[startX][startZ] = false;

		int goalWorldX = Mth.clamp(Mth.floor(target.x), minX, minX + SCAN_SIZE - 1);
		int goalWorldZ = Mth.clamp(Mth.floor(target.z), minZ, minZ + SCAN_SIZE - 1);
		int[] goal = nearestWalkable(blocked, goalWorldX - minX, goalWorldZ - minZ);
		if (goal == null) {
			return List.of();
		}

		int[][] parentX = new int[SCAN_SIZE][SCAN_SIZE];
		int[][] parentZ = new int[SCAN_SIZE][SCAN_SIZE];
		double[][] cost = new double[SCAN_SIZE][SCAN_SIZE];
		boolean[][] closed = new boolean[SCAN_SIZE][SCAN_SIZE];
		for (int x = 0; x < SCAN_SIZE; x++) {
			for (int z = 0; z < SCAN_SIZE; z++) {
				parentX[x][z] = -1;
				parentZ[x][z] = -1;
				cost[x][z] = Double.POSITIVE_INFINITY;
			}
		}

		PriorityQueue<Node> open = new PriorityQueue<>();
		cost[startX][startZ] = 0.0;
		open.add(new Node(startX, startZ, heuristic(startX, startZ, goal[0], goal[1])));

		boolean found = false;
		while (!open.isEmpty()) {
			Node current = open.poll();
			if (closed[current.x][current.z]) {
				continue;
			}
			closed[current.x][current.z] = true;
			if (current.x == goal[0] && current.z == goal[1]) {
				found = true;
				break;
			}

			for (int[] step : STEPS) {
				int nextX = current.x + step[0];
				int nextZ = current.z + step[1];
				if (!inScan(nextX, nextZ) || blocked[nextX][nextZ] || closed[nextX][nextZ]) {
					continue;
				}
				if (step[0] != 0 && step[1] != 0 && (blocked[current.x + step[0]][current.z] || blocked[current.x][current.z + step[1]])) {
					continue;
				}

				double stepCost = step[0] != 0 && step[1] != 0 ? 1.41421356237 : 1.0;
				double nextCost = cost[current.x][current.z] + stepCost;
				if (nextCost >= cost[nextX][nextZ]) {
					continue;
				}
				cost[nextX][nextZ] = nextCost;
				parentX[nextX][nextZ] = current.x;
				parentZ[nextX][nextZ] = current.z;
				open.add(new Node(nextX, nextZ, nextCost + heuristic(nextX, nextZ, goal[0], goal[1])));
			}
		}

		if (!found) {
			return List.of();
		}

		List<Vec3> path = new ArrayList<>();
		int cursorX = goal[0];
		int cursorZ = goal[1];
		while (cursorX != startX || cursorZ != startZ) {
			path.add(new Vec3(minX + cursorX + 0.5, mover.getY(), minZ + cursorZ + 0.5));
			int prevX = parentX[cursorX][cursorZ];
			int prevZ = parentZ[cursorX][cursorZ];
			if (prevX < 0) {
				return List.of();
			}
			cursorX = prevX;
			cursorZ = prevZ;
		}
		Collections.reverse(path);
		return path;
	}

	private static boolean[][] scanBlockers(Level level, int minX, int minZ, int eyeY, int feetY) {
		boolean[][] blocked = new boolean[SCAN_SIZE][SCAN_SIZE];
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int x = 0; x < SCAN_SIZE; x++) {
			for (int z = 0; z < SCAN_SIZE; z++) {
				int worldX = minX + x;
				int worldZ = minZ + z;
				cursor.set(worldX, eyeY, worldZ);
				boolean wall = hasCollision(level, cursor);
				boolean pit = true;
				for (int depth = 1; depth <= PIT_DEPTH; depth++) {
					cursor.set(worldX, feetY - depth, worldZ);
					if (hasCollision(level, cursor)) {
						pit = false;
						break;
					}
				}
				blocked[x][z] = wall || pit;
			}
		}
		return blocked;
	}

	private static int[] nearestWalkable(boolean[][] blocked, int goalX, int goalZ) {
		if (inScan(goalX, goalZ) && !blocked[goalX][goalZ]) {
			return new int[] {goalX, goalZ};
		}

		int bestX = -1;
		int bestZ = -1;
		int bestDist = Integer.MAX_VALUE;
		for (int x = 0; x < SCAN_SIZE; x++) {
			for (int z = 0; z < SCAN_SIZE; z++) {
				if (blocked[x][z]) {
					continue;
				}
				int dx = x - goalX;
				int dz = z - goalZ;
				int dist = dx * dx + dz * dz;
				if (dist < bestDist) {
					bestDist = dist;
					bestX = x;
					bestZ = z;
				}
			}
		}
		return bestX < 0 ? null : new int[] {bestX, bestZ};
	}

	private static boolean inScan(int x, int z) {
		return x >= 0 && z >= 0 && x < SCAN_SIZE && z < SCAN_SIZE;
	}

	private static double heuristic(int x, int z, int goalX, int goalZ) {
		int dx = Math.abs(goalX - x);
		int dz = Math.abs(goalZ - z);
		int diagonal = Math.min(dx, dz);
		int straight = Math.max(dx, dz) - diagonal;
		return diagonal * 1.41421356237 + straight;
	}

	private static boolean hasCollision(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return !state.getCollisionShape(level, pos).isEmpty();
	}

	private record Node(int x, int z, double f) implements Comparable<Node> {
		@Override
		public int compareTo(Node other) {
			return Double.compare(this.f, other.f);
		}
	}
}
