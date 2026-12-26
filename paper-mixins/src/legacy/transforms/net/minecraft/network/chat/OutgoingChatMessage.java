package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OutgoingChatMessage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.20.4 {
        source.insert("head OutgoingChatMessage/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)", """

            // Paper start
            default void sendToPlayer(ServerPlayer sender, boolean filterMaskEnabled, ChatType.Bound params, @javax.annotation.Nullable Component unsigned) {
                this.sendToPlayer(sender, filterMaskEnabled, params);
            }
            // Paper end
        """);
        //?} else {
        /*source.insert("before OutgoingChatMessage/create(PlayerChatMessage)", """
            // Paper start
            default void sendToPlayer(ServerPlayer sender, boolean filterMaskEnabled, ChatType.Bound params, @javax.annotation.Nullable Component unsigned) {
                this.sendToPlayer(sender, filterMaskEnabled, params);
            }
            // Paper end

        """);
        *///?}
        source.replace("head OutgoingChatMessage/Disguised/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)/block", "tail OutgoingChatMessage/Disguised/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)", """
                   // Paper start
                    this.sendToPlayer(sender, filterMaskEnabled, params, null);
                }
                public void sendToPlayer(ServerPlayer sender, boolean filterMaskEnabled, ChatType.Bound params, @javax.annotation.Nullable Component unsigned) {
                    sender.connection.sendDisguisedChatMessage(unsigned != null ? unsigned : this.content, params);
                    // Paper end
        """);
        source.insert("after OutgoingChatMessage/Player/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)/sender", """
                    // Paper start
                    this.sendToPlayer(sender, filterMaskEnabled, params, null);
                }
                public void sendToPlayer(ServerPlayer sender, boolean filterMaskEnabled, ChatType.Bound params, @javax.annotation.Nullable Component unsigned) {
                    // Paper end
        """);
        source.insert("before OutgoingChatMessage/Player/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)/if", """
                    playerChatMessage = unsigned != null ? playerChatMessage.withUnsignedContent(unsigned) : playerChatMessage; // Paper
        """);
    }
}
