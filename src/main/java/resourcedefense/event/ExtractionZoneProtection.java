package resourcedefense.event;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import resourcedefense.block.ExtractorBlock;

public final class ExtractionZoneProtection {
	private ExtractionZoneProtection() {
	}

	public static void register() {
		PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, entity) -> !ExtractionEventTracker.isProtected(world, pos));

		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			if (!(player.getItemInHand(hand).getItem() instanceof BlockItem)) {
				return InteractionResult.PASS;
			}
			if (world.getBlockState(hitResult.getBlockPos()).getBlock() instanceof ExtractorBlock) {
				return InteractionResult.PASS;
			}
			BlockPos placePos = hitResult.getBlockPos().relative(hitResult.getDirection());
			if (ExtractionEventTracker.isProtected(world, placePos) || ExtractionEventTracker.isProtected(world, hitResult.getBlockPos())) {
				return InteractionResult.FAIL;
			}
			return InteractionResult.PASS;
		});
	}
}
