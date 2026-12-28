package resourcedefense.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import resourcedefense.block.ModBlocks;

public class OakPlankNodeFeature extends Feature<NoneFeatureConfiguration> {
	public OakPlankNodeFeature(Codec<NoneFeatureConfiguration> codec) {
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
		if (existing.is(Blocks.BEDROCK) || existing.is(ModBlocks.OAK_PLANK_NODE)) {
			return false;
		}

		level.setBlock(cursor, ModBlocks.OAK_PLANK_NODE.defaultBlockState(), 3);
		return true;
	}
}
