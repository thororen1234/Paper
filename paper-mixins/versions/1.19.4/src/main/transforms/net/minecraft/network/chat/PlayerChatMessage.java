package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChatMessage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PlayerChatMessage", "head PlayerChatMessage", """
        // Paper start
        public record PlayerChatMessage(SignedMessageLink link, @Nullable MessageSignature signature, SignedMessageBody signedBody, @Nullable Component unsignedContent, FilterMask filterMask, @Nullable net.minecraft.network.chat.ChatDecorator.Result result) {
            public PlayerChatMessage(SignedMessageLink link, @Nullable MessageSignature signature, SignedMessageBody signedBody, @Nullable Component unsignedContent, FilterMask filterMask) {
                this(link, signature, signedBody, unsignedContent, filterMask, null);
            }
            public PlayerChatMessage withResult(net.minecraft.network.chat.ChatDecorator.Result result) {
                final PlayerChatMessage msg = this.withUnsignedContent(result.component());
                return new PlayerChatMessage(msg.link, msg.signature, msg.signedBody, msg.unsignedContent, msg.filterMask, result);
            }
            public net.minecraft.network.chat.ChatDecorator.Result requireResult() {
                return Objects.requireNonNull(this.result, "Requires a decoration result to be set here");
            }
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
            // Paper end
        """);
        source.replace("head PlayerChatMessage/withUnsignedContent(Component)", "before PlayerChatMessage/withUnsignedContent(Component)/return", """
                Component component = !(unsignedContent instanceof io.papermc.paper.adventure.AdventureComponent advComponent ? advComponent.deepConverted() : unsignedContent).equals(Component.literal(this.signedContent())) ? unsignedContent : null; // Paper
        """);
    }
}
