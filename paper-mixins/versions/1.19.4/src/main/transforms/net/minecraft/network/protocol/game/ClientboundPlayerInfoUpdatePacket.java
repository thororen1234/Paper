package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundPlayerInfoUpdatePacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ClientboundPlayerInfoUpdatePacket/Action/buf [4/12]", "tail ClientboundPlayerInfoUpdatePacket/Action/block [4/12]", """
                    // Paper start
                    RemoteChatSession.Data chatSession = entry.chatSession;
                    if (chatSession != null && chatSession.profilePublicKey().hasExpired()) {
                        chatSession = null;
                    }
                    buf.writeNullable(chatSession, RemoteChatSession.Data::write);
                    // Paper end
        """);
    }
}
