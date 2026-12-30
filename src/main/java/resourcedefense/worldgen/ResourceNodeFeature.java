package resourcedefense.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import resourcedefense.block.ModBlocks;
import resourcedefense.node.ResourceNodeType;

public class ResourceNodeFeature extends Feature<NoneFeatureConfiguration> {
	public ResourceNodeFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		BlockPos origin = context.origin();
		int x = origin.getX();
		int z = origin.getZ();
		int minY = level.getMinBuildHeight();
		int scanMaxY = Math.min(minY + 16, level.getMaxBuildHeight() - 1);

		int highestBedrockY = Integer.MIN_VALUE;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int y = minY; y <= scanMaxY; y++) {
			cursor.set(x, y, z);
			if (level.getBlockState(cursor).is(Blocks.BEDROCK)) {
				highestBedrockY = y;
			}
		}

		if (highestBedrockY == Integer.MIN_VALUE) {
			return false;
		}

		int placeY = highestBedrockY + 1;
		if (placeY >= level.getMaxBuildHeight()) {
			return false;
		}

		cursor.set(x, placeY, z);
		BlockState existing = level.getBlockState(cursor);
		if (existing.is(Blocks.BEDROCK) || ModBlocks.isNode(existing.getBlock())) {
			return false;
		}

		boolean nether = level.getLevel().dimension() == Level.NETHER;
		ResourceNodeType type = ResourceNodeType.randomPresent(context.random(), nether);
		if (type.nodeBlock() == null) {
			return false;
		}
		level.setBlock(cursor, type.nodeBlock().defaultBlockState(), 3);
		return true;
	}
}
