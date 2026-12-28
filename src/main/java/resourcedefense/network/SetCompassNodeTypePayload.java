package resourcedefense.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import resourcedefense.ResourceDefense;

public record SetCompassNodeTypePayload(int hand, int nodeType) implements CustomPacketPayload {
	public static final Type<SetCompassNodeTypePayload> TYPE = new Type<>(ResourceDefense.id("set_compass_node_type"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SetCompassNodeTypePayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT,
		SetCompassNodeTypePayload::hand,
		ByteBufCodecs.VAR_INT,
		SetCompassNodeTypePayload::nodeType,
		SetCompassNodeTypePayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
