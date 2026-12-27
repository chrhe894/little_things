package io.github.chrhe894.potionbag.network;

import io.github.chrhe894.potionbag.PotionBag;
import io.github.chrhe894.potionbag.component.PotionBagContents;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStackTemplate;

/** Server to client: the bag contents and the held pile shown in the open screen. */
public record BagContentsPayload(int containerId, PotionBagContents contents, Optional<ItemStackTemplate> held) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<BagContentsPayload> TYPE = new CustomPacketPayload.Type<>(PotionBag.id("bag_contents"));
	public static final StreamCodec<RegistryFriendlyByteBuf, BagContentsPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, BagContentsPayload::containerId,
		PotionBagContents.STREAM_CODEC, BagContentsPayload::contents,
		ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), BagContentsPayload::held,
		BagContentsPayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
