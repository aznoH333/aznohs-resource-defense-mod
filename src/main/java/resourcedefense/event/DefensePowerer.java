package resourcedefense.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import resourcedefense.block.GuardianBaseBlock;
import resourcedefense.block.ModBlocks;
import resourcedefense.block.TurretBaseBlock;
import resourcedefense.entity.ModEntities;
import resourcedefense.entity.StoneGuardianEntity;
import resourcedefense.entity.StoneTurretEntity;
import resourcedefense.extractor.ExtractorTier;

public final class DefensePowerer {
	private DefensePowerer() {
	}

	public static void powerBases(ServerLevel level, BlockPos extractorPos, ExtractorTier tier) {
		ExtractionZone zone = ExtractionZone.of(extractorPos, tier);
		List<BlockPos> bases = new ArrayList<>();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int x = zone.minX(); x < zone.maxX(); x++) {
			for (int y = zone.minY(); y < zone.maxY(); y++) {
				for (int z = zone.minZ(); z < zone.maxZ(); z++) {
					cursor.set(x, y, z);
					Block block = level.getBlockState(cursor).getBlock();
					if (ModBlocks.isTurretBase(block) || ModBlocks.isGuardianBase(block)) {
						bases.add(cursor.immutable());
					}
				}
			}
		}

		Collections.shuffle(bases, new java.util.Random(level.random.nextLong()));
		int powered = 0;
		for (BlockPos base : bases) {
			if (powered >= tier.maxPoweredBlocks()) {
				break;
			}
			if (spawnDefender(level, extractorPos, base)) {
				powered++;
			}
		}
	}

	private static boolean spawnDefender(ServerLevel level, BlockPos extractorPos, BlockPos base) {
		Vec3 spawnPos = new Vec3(base.getX() + 0.5, base.getY() + 1.0, base.getZ() + 0.5);
		Block block = level.getBlockState(base).getBlock();
		if (block instanceof TurretBaseBlock turretBase) {
			StoneTurretEntity turret = ModEntities.STONE_TURRET.create(level);
			if (turret == null) {
				return false;
			}
			turret.configure(turretBase.kind(), turretBase.tier());
			turret.bind(extractorPos);
			turret.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, 0.0F, 0.0F);
			level.addFreshEntity(turret);
			ExtractionEventTracker.track(level, extractorPos, turret.getUUID());
			return true;
		}
		if (block instanceof GuardianBaseBlock guardianBase) {
			StoneGuardianEntity guardian = ModEntities.STONE_GUARDIAN.create(level);
			if (guardian == null) {
				return false;
			}
			guardian.configure(guardianBase.tier());
			guardian.bind(extractorPos, spawnPos);
			guardian.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, 0.0F, 0.0F);
			level.addFreshEntity(guardian);
			ExtractionEventTracker.track(level, extractorPos, guardian.getUUID());
			return true;
		}
		return false;
	}
}
