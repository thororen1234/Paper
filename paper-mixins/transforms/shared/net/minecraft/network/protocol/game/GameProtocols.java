package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameProtocols implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GameProtocols/call contextServerboundProtocol", """
            // Paper start - check if game master
            public static final CodecModifier<RegistryFriendlyByteBuf, ServerboundTestInstanceBlockActionPacket, GameProtocols.Context> IS_GAME_MASTER = (original, context) -> new StreamCodec<>(
            ) {
                @Override
                public ServerboundTestInstanceBlockActionPacket decode(final RegistryFriendlyByteBuf input) {
                    if (!context.canUseCommandBlocks()) {
                        throw new SkipPacketDecoderException("Not a game master");
                    } else {
                        return original.decode(input);
                    }
                }

                @Override
                public void encode(final RegistryFriendlyByteBuf output, final ServerboundTestInstanceBlockActionPacket value) {
                    if (!context.canUseCommandBlocks()) {
                        throw new SkipPacketEncoderException("Not a game master");
                    }
                    original.encode(output, value);
                }
            };
            // Paper end - check if game master
        """);
        source.replace("GameProtocols/use ServerboundTestInstanceBlockActionPacket", """
                    .addPacket(GamePacketTypes.SERVERBOUND_TEST_INSTANCE_BLOCK_ACTION, ServerboundTestInstanceBlockActionPacket.STREAM_CODEC, IS_GAME_MASTER) // Paper - check if game master
        """);
    }
}
