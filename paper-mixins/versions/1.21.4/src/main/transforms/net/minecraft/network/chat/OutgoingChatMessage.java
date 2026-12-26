package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OutgoingChatMessage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before OutgoingChatMessage/create(PlayerChatMessage)", """
            // Paper start
            default void sendToPlayer(ServerPlayer sender, boolean filterMaskEnabled, ChatType.Bound params, @javax.annotation.Nullable Component unsigned) {
                this.sendToPlayer(sender, filterMaskEnabled, params);
            }
            // Paper end

        """);
        source.replace("head OutgoingChatMessage/Disguised/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)/block", "tail OutgoingChatMessage/Disguised/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)", """
                    // Paper start
                    this.sendToPlayer(player, filtered, boundType, null);
                }
                public void sendToPlayer(ServerPlayer player, boolean filtered, ChatType.Bound boundType, @javax.annotation.Nullable Component unsigned) {
                    player.connection.sendDisguisedChatMessage(unsigned != null ? unsigned : this.content, boundType);
                    // Paper end
        """);
        source.insert("before OutgoingChatMessage/Player/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)/use this", """
                    // Paper start
                    this.sendToPlayer(player, filtered, boundType, null);
                }
                public void sendToPlayer(ServerPlayer player, boolean filtered, ChatType.Bound boundType, @javax.annotation.Nullable Component unsigned) {
                    // Paper end
        """);
        source.insert("before OutgoingChatMessage/Player/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)/if", """
                    playerChatMessage = unsigned != null ? playerChatMessage.withUnsignedContent(unsigned) : playerChatMessage; // Paper
        """);
    }
}
