package resourcedefense.event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import resourcedefense.entity.DebugGhostEntity;
import resourcedefense.entity.DebugGhostProjectile;
import resourcedefense.entity.ExtractionCoreEntity;
import resourcedefense.entity.StoneGuardianEntity;
import resourcedefense.entity.StoneTurretEntity;
import resourcedefense.extractor.ExtractorTier;

public final class ExtractionEventTracker {
	private static final Map<ResourceKey<Level>, Map<BlockPos, ActiveEvent>> EVENTS = new HashMap<>();

	private ExtractionEventTracker() {
	}

	public static void start(ServerLevel level, BlockPos extractorPos, ExtractorTier tier, UUID coreId) {
		ActiveEvent event = new ActiveEvent(ExtractionZone.of(extractorPos, tier), coreId);
		events(level).put(extractorPos.immutable(), event);
		event.entityIds.add(coreId);
	}

	public static void track(Level level, BlockPos extractorPos, UUID entityId) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		ActiveEvent event = events(serverLevel).get(extractorPos);
		if (event != null) {
			event.entityIds.add(entityId);
		}
	}

	public static void stop(ServerLevel level, BlockPos extractorPos) {
		ActiveEvent event = events(level).remove(extractorPos);
		if (event == null) {
			return;
		}
		for (UUID id : event.entityIds) {
			Entity entity = level.getEntity(id);
			if (entity != null) {
				entity.discard();
			}
		}
		discardNearby(level, event.zone);
	}

	public static boolean isProtected(Level level, BlockPos pos) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return false;
		}
		for (ActiveEvent event : events(serverLevel).values()) {
			if (event.zone.contains(pos)) {
				return true;
			}
		}
		return false;
	}

	@Nullable
	public static ExtractionZone zoneAt(ServerLevel level, BlockPos extractorPos) {
		ActiveEvent event = events(level).get(extractorPos);
		return event == null ? null : event.zone;
	}

	@Nullable
	public static Entity coreAt(ServerLevel level, BlockPos extractorPos) {
		ActiveEvent event = events(level).get(extractorPos);
		if (event == null) {
			return null;
		}
		return level.getEntity(event.coreId);
	}

	public static boolean isActive(ServerLevel level, BlockPos extractorPos) {
		return events(level).containsKey(extractorPos);
	}

	private static Map<BlockPos, ActiveEvent> events(ServerLevel level) {
		return EVENTS.computeIfAbsent(level.dimension(), key -> new HashMap<>());
	}

	private static void discardNearby(ServerLevel level, ExtractionZone zone) {
		List<Entity> leftovers = new ArrayList<>();
		leftovers.addAll(level.getEntitiesOfClass(DebugGhostEntity.class, zone.aabb().inflate(16.0), ghost -> ghost.getExtractorPos().equals(zone.extractorPos())));
		leftovers.addAll(level.getEntitiesOfClass(DebugGhostProjectile.class, zone.aabb().inflate(16.0), projectile -> projectile.getExtractorPos().equals(zone.extractorPos())));
		leftovers.addAll(level.getEntitiesOfClass(ExtractionCoreEntity.class, zone.aabb().inflate(4.0), core -> core.getExtractorPos().equals(zone.extractorPos())));
		leftovers.addAll(level.getEntitiesOfClass(StoneTurretEntity.class, zone.aabb().inflate(16.0), turret -> turret.getExtractorPos().equals(zone.extractorPos())));
		leftovers.addAll(level.getEntitiesOfClass(StoneGuardianEntity.class, zone.aabb().inflate(16.0), guardian -> guardian.getExtractorPos().equals(zone.extractorPos())));
		for (Entity entity : leftovers) {
			entity.discard();
		}
	}

	private static final class ActiveEvent {
		private final ExtractionZone zone;
		private final UUID coreId;
		private final Set<UUID> entityIds = new HashSet<>();

		private ActiveEvent(ExtractionZone zone, UUID coreId) {
			this.zone = zone;
			this.coreId = coreId;
		}
	}
}
