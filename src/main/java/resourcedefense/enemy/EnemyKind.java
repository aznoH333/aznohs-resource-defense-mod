package resourcedefense.enemy;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import resourcedefense.entity.CombatUnit;
import resourcedefense.entity.ModEntities;

public enum EnemyKind {
	SMALL_ZOMBIE("smallZombie"),
	SKELETON("skeleton"),
	GIANT_ZOMBIE("giantZombie"),
	WIZARD("wizard");

	private final String id;

	EnemyKind(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public CombatUnit create(ServerLevel level) {
		EntityType<? extends CombatUnit> type = switch (this) {
			case SMALL_ZOMBIE -> ModEntities.SMALL_ZOMBIE;
			case SKELETON -> ModEntities.SMALL_SKELETON;
			case GIANT_ZOMBIE -> ModEntities.GIANT_ZOMBIE;
			case WIZARD -> ModEntities.WIZARD;
		};
		return type.create(level);
	}
}
