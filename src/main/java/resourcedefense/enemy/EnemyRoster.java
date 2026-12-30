package resourcedefense.enemy;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

public final class EnemyRoster {
	private final EnumMap<EnemyKind, Float> weights;

	public EnemyRoster() {
		this.weights = new EnumMap<>(EnemyKind.class);
		for (EnemyKind kind : EnemyKind.values()) {
			this.weights.put(kind, 0.0F);
		}
	}

	public EnemyRoster(float smallZombie, float skeleton, float giantZombie, float wizard) {
		this();
		this.weights.put(EnemyKind.SMALL_ZOMBIE, smallZombie);
		this.weights.put(EnemyKind.SKELETON, skeleton);
		this.weights.put(EnemyKind.GIANT_ZOMBIE, giantZombie);
		this.weights.put(EnemyKind.WIZARD, wizard);
	}

	public EnemyRoster with(EnemyKind kind, float weight) {
		EnemyRoster copy = new EnemyRoster();
		copy.weights.putAll(this.weights);
		copy.weights.put(kind, weight);
		return copy;
	}

	public float weight(EnemyKind kind) {
		return this.weights.getOrDefault(kind, 0.0F);
	}

	public EnemyRoster combine(EnemyRoster other) {
		EnemyRoster combined = new EnemyRoster();
		for (EnemyKind kind : EnemyKind.values()) {
			combined.weights.put(kind, this.weight(kind) + other.weight(kind));
		}
		return combined;
	}

	public List<EnemyKind> presentKinds() {
		List<EnemyKind> kinds = new ArrayList<>();
		for (EnemyKind kind : EnemyKind.values()) {
			if (this.weight(kind) > 0.0F) {
				kinds.add(kind);
			}
		}
		return kinds;
	}

	public float totalWeight() {
		float total = 0.0F;
		for (float weight : this.weights.values()) {
			total += weight;
		}
		return total;
	}

	@Nullable
	public EnemyKind roll(RandomSource random) {
		float total = this.totalWeight();
		if (total <= 0.0F) {
			return null;
		}
		float rolled = random.nextFloat() * total;
		for (EnemyKind kind : EnemyKind.values()) {
			rolled -= this.weight(kind);
			if (rolled < 0.0F) {
				return kind;
			}
		}
		return EnemyKind.values()[EnemyKind.values().length - 1];
	}

	public void save(CompoundTag tag) {
		for (Map.Entry<EnemyKind, Float> entry : this.weights.entrySet()) {
			tag.putFloat(entry.getKey().id(), entry.getValue());
		}
	}

	public static EnemyRoster load(CompoundTag tag) {
		EnemyRoster roster = new EnemyRoster();
		for (EnemyKind kind : EnemyKind.values()) {
			if (tag.contains(kind.id())) {
				roster.weights.put(kind, tag.getFloat(kind.id()));
			}
		}
		return roster;
	}
}
