package resourcedefense.item;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import resourcedefense.node.NodeLookup;
import resourcedefense.node.ResourceNodeType;

public class ResourceNodeCompassItem extends Item {
	public static final String NODE_TYPE_KEY = "NodeType";
	public static final int SEARCH_RADIUS = 192;
	public static Consumer<InteractionHand> openScreen = hand -> {
	};

	public ResourceNodeCompassItem(Properties properties) {
		super(properties);
	}

	public static ResourceNodeType getNodeType(ItemStack stack) {
		CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
		return ResourceNodeType.byId(data.copyTag().getInt(NODE_TYPE_KEY));
	}

	public static void setNodeType(ItemStack stack, ResourceNodeType type) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(NODE_TYPE_KEY, type.id()));
		stack.remove(DataComponents.LODESTONE_TRACKER);
	}

	public static void updateTarget(ItemStack stack, ServerLevel level, BlockPos origin) {
		ResourceNodeType type = getNodeType(stack);
		BlockPos nearest = NodeLookup.findNearest(level, origin, type, SEARCH_RADIUS);
		LodestoneTracker current = stack.get(DataComponents.LODESTONE_TRACKER);
		if (nearest == null) {
			if (current != null) {
				stack.remove(DataComponents.LODESTONE_TRACKER);
			}
			return;
		}

		GlobalPos target = GlobalPos.of(level.dimension(), nearest);
		if (current != null && current.target().equals(Optional.of(target))) {
			return;
		}
		stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(target), false));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level.isClientSide) {
			openScreen.accept(hand);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof Player player)) {
			return;
		}
		if (!selected && player.getOffhandItem() != stack) {
			return;
		}
		if (player.tickCount % 20 != 0) {
			return;
		}

		updateTarget(stack, serverLevel, player.blockPosition());
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("gui.resourcedefense.compass.type", getNodeType(stack).displayName()));
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return getNodeType(stack).isPresent();
	}
}
