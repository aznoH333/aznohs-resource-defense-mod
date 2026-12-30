package resourcedefense.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import resourcedefense.turret.TurretKind;
import resourcedefense.turret.TurretTier;

public class TurretBaseBlock extends Block {
	private final TurretKind kind;
	private final TurretTier tier;

	public TurretBaseBlock(BlockBehaviour.Properties properties, TurretKind kind, TurretTier tier) {
		super(properties);
		this.kind = kind;
		this.tier = tier;
	}

	public TurretKind kind() {
		return this.kind;
	}

	public TurretTier tier() {
		return this.tier;
	}
}
