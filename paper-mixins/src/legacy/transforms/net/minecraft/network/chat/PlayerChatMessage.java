package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChatMessage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlayerChatMessage/MAP_CODEC", """
            // Paper start - adventure; support signed messages
            public final class AdventureView implements net.kyori.adventure.chat.SignedMessage {
                private AdventureView() {
                }
                @Override
                public @org.jetbrains.annotations.NotNull Instant timestamp() {
                    return PlayerChatMessage.this.timeStamp();
                }
                @Override
                public long salt() {
                    return PlayerChatMessage.this.salt();
                }
                @Override
                public @org.jetbrains.annotations.Nullable Signature signature() {
                    return PlayerChatMessage.this.signature == null ? null : PlayerChatMessage.this.signature.adventure();
                }
                @Override
                public net.kyori.adventure.text.@org.jetbrains.annotations.Nullable Component unsignedContent() {
                    return PlayerChatMessage.this.unsignedContent() == null ? null : io.papermc.paper.adventure.PaperAdventure.asAdventure(PlayerChatMessage.this.unsignedContent());
                }
                @Override
                public @org.jetbrains.annotations.NotNull String message() {
                    return PlayerChatMessage.this.signedContent();
                }
                @Override
                public @org.jetbrains.annotations.NotNull net.kyori.adventure.identity.Identity identity() {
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
        source.replace(
            //? if >= 1.21.3 {
            "head PlayerChatMessage/withUnsignedContent(Component)", "after PlayerChatMessage/withUnsignedContent(Component)/component",
            //?} else {
            /*"head PlayerChatMessage/withUnsignedContent(Component)", "before PlayerChatMessage/withUnsignedContent(Component)/return",
            *///?}
            """
                // Paper start - adventure
                final Component component;
                if (unsignedContent instanceof io.papermc.paper.adventure.AdventureComponent advComponent) {
                    component = this.signedContent().equals(io.papermc.paper.adventure.AdventureCodecs.tryCollapseToString(advComponent.adventure$component())) ? null : unsignedContent;
                } else {
                    component = !unsignedContent.equals(Component.literal(this.signedContent())) ? unsignedContent : null;
                }
                // Paper end - adventure
        """);
    }
}
