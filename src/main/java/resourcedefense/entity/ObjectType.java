package resourcedefense.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public enum ObjectType {
	ENEMY,
	GUARDIAN,
	TURRET,
	EXTRACTOR,
	PLAYER;

	@Nullable
	public static ObjectType of(LivingEntity entity) {
		if (entity instanceof Player) {
			return PLAYER;
		}
		if (entity instanceof CombatUnit unit) {
			return unit.getObjectType();
		}
		return null;
	}
}
