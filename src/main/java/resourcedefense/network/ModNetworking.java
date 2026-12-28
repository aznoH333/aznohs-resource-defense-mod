package resourcedefense.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import resourcedefense.item.ModItems;
import resourcedefense.item.ResourceNodeCompassItem;
import resourcedefense.node.ResourceNodeType;

public final class ModNetworking {
	private ModNetworking() {
	}

	public static void register() {
		PayloadTypeRegistry.playC2S().register(SetCompassNodeTypePayload.TYPE, SetCompassNodeTypePayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(SetCompassNodeTypePayload.TYPE, (payload, context) -> {
			InteractionHand hand = payload.hand() == 1 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
			ItemStack stack = context.player().getItemInHand(hand);
			if (!stack.is(ModItems.RESOURCE_NODE_COMPASS)) {
				return;
			}
			ResourceNodeCompassItem.setNodeType(stack, ResourceNodeType.byId(payload.nodeType()));
			ResourceNodeCompassItem.updateTarget(stack, context.player().serverLevel(), context.player().blockPosition());
		});
	}
}
