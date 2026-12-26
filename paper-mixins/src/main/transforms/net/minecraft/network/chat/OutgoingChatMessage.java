package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OutgoingChatMessage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before OutgoingChatMessage/create(PlayerChatMessage)", """
            // Paper start
            default void sendToPlayer(final ServerPlayer player, final boolean filtered, final ChatType.Bound chatType, final @org.jspecify.annotations.Nullable Component unsigned) {
                this.sendToPlayer(player, filtered, chatType);
            }
            // Paper end

        """);
        source.replace("OutgoingChatMessage/Disguised/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)/call sendDisguisedChatMessage", """
                    // Paper start
                    this.sendToPlayer(player, filtered, chatType, null);
                }
                @Override
                public void sendToPlayer(final ServerPlayer player, final boolean filtered, final ChatType.Bound chatType, final @org.jspecify.annotations.Nullable Component unsigned) {
                    player.connection.sendDisguisedChatMessage(unsigned != null ? unsigned : this.content, chatType);
                    // Paper end
        """);
        source.insert("before OutgoingChatMessage/Player/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)/call filter", """
                    // Paper start
                    this.sendToPlayer(player, filtered, chatType, null);
                }
                @Override
                public void sendToPlayer(final ServerPlayer player, final boolean filtered, final ChatType.Bound chatType, final @org.jspecify.annotations.Nullable Component unsigned) {
                    // Paper end
        """);
        source.insert("before OutgoingChatMessage/Player/sendToPlayer(ServerPlayer, boolean, ChatType.Bound)/call isFullyFiltered", """
                    filteredMessage = unsigned != null ? filteredMessage.withUnsignedContent(unsigned) : filteredMessage; // Paper
        """);
    }
}
