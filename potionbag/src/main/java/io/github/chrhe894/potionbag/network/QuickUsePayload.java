package io.github.chrhe894.potionbag.network;

import io.github.chrhe894.potionbag.PotionBag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: a quick key was pressed. The server finds the bag and the potion by itself. */
public record QuickUsePayload(int action) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<QuickUsePayload> TYPE = new CustomPacketPayload.Type<>(PotionBag.id("quick_use"));
	public static final StreamCodec<RegistryFriendlyByteBuf, QuickUsePayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, QuickUsePayload::action,
		QuickUsePayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
