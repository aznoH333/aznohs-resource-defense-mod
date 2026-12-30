package resourcedefense.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import resourcedefense.turret.TurretTier;

public class GuardianBaseBlock extends Block {
	private final TurretTier tier;

	public GuardianBaseBlock(BlockBehaviour.Properties properties, TurretTier tier) {
		super(properties);
		this.tier = tier;
	}

	public TurretTier tier() {
		return this.tier;
	}
}
