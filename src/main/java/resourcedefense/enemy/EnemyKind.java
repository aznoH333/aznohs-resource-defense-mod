package resourcedefense.enemy;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import resourcedefense.entity.CombatUnit;
import resourcedefense.entity.ModEntities;

public enum EnemyKind {
	SMALL_ZOMBIE("smallZombie"),
	SKELETON("skeleton"),
	GIANT_ZOMBIE("giantZombie"),
	WIZARD("wizard"),
	SPIDER("spider"),
	GIANT_SPIDER("giantSpider"),
	SKELETON_KNIGHT("skeletonKnight"),
	GIANT_ARCHER("giantArcher"),
	MORTAR_CREEPER("mortarCreeper");

	private final String id;

	EnemyKind(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public Component displayName() {
		return Component.translatable(switch (this) {
			case SMALL_ZOMBIE -> "entity.resourcedefense.small_zombie";
			case SKELETON -> "entity.resourcedefense.small_skeleton";
			case GIANT_ZOMBIE -> "entity.resourcedefense.giant_zombie";
			case WIZARD -> "entity.resourcedefense.wizard";
			case SPIDER -> "entity.resourcedefense.spider";
			case GIANT_SPIDER -> "entity.resourcedefense.giant_spider";
			case SKELETON_KNIGHT -> "entity.resourcedefense.skeleton_knight";
			case GIANT_ARCHER -> "entity.resourcedefense.giant_archer";
			case MORTAR_CREEPER -> "entity.resourcedefense.mortar_creeper";
		});
	}

	public CombatUnit create(ServerLevel level) {
		EntityType<? extends CombatUnit> type = switch (this) {
			case SMALL_ZOMBIE -> ModEntities.SMALL_ZOMBIE;
			case SKELETON -> ModEntities.SMALL_SKELETON;
			case GIANT_ZOMBIE -> ModEntities.GIANT_ZOMBIE;
			case WIZARD -> ModEntities.WIZARD;
			case SPIDER -> ModEntities.SPIDER;
			case GIANT_SPIDER -> ModEntities.GIANT_SPIDER;
			case SKELETON_KNIGHT -> ModEntities.SKELETON_KNIGHT;
			case GIANT_ARCHER -> ModEntities.GIANT_ARCHER;
			case MORTAR_CREEPER -> ModEntities.MORTAR_CREEPER;
		};
		return type.create(level);
	}
}
