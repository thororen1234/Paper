package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChatMessage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlayerChatMessage/call mapCodec", """
            // Paper start - adventure; support signed messages
            public final class AdventureView implements net.kyori.adventure.chat.SignedMessage {
                private AdventureView() {
                }
                @Override
                public Instant timestamp() {
                    return PlayerChatMessage.this.timeStamp();
                }
                @Override
                public long salt() {
                    return PlayerChatMessage.this.salt();
                }
                @Override
                public @Nullable Signature signature() {
                    return PlayerChatMessage.this.signature == null ? null : PlayerChatMessage.this.signature.adventure();
                }
                @Override
                public net.kyori.adventure.text.@Nullable Component unsignedContent() {
                    return PlayerChatMessage.this.unsignedContent() == null ? null : io.papermc.paper.adventure.PaperAdventure.asAdventure(PlayerChatMessage.this.unsignedContent());
                }
                @Override
                public String message() {
                    return PlayerChatMessage.this.signedContent();
                }
                @Override
                public net.kyori.adventure.identity.Identity identity() {
                    return net.kyori.adventure.identity.Identity.identity(PlayerChatMessage.this.sender());
                }
                public PlayerChatMessage playerChatMessage() {
                    return PlayerChatMessage.this;
                }
            }
            public AdventureView adventureView() {
                return new AdventureView();
            }
            // Paper end - adventure; support signed messages

        """);
        source.replace("PlayerChatMessage/withUnsignedContent(Component)/call equals", """
                // Paper start - adventure
                final Component unsignedContent;
                if (content instanceof io.papermc.paper.adventure.AdventureComponent advComponent) {
                    unsignedContent = this.signedContent().equals(io.papermc.paper.adventure.AdventureCodecs.tryCollapseToString(advComponent.adventure$component())) ? null : content;
                } else {
                    unsignedContent = !content.equals(Component.literal(this.signedContent())) ? content : null;
                }
                // Paper end - adventure
        """);
    }
}
