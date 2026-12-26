package io.papermc.paper.transforms.net.minecraft.network.protocol.login;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundLoginDisconnectPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ClientboundLoginDisconnectPacket/<init>(FriendlyByteBuf)", "tail ClientboundLoginDisconnectPacket/<init>(FriendlyByteBuf)", """
                this.reason = Component.Serializer.fromJsonLenient(buffer.readUtf(FriendlyByteBuf.MAX_COMPONENT_STRING_LENGTH), RegistryAccess.EMPTY); // Paper - diff on change
        """);
        source.replace("head ClientboundLoginDisconnectPacket/write(FriendlyByteBuf)", "tail ClientboundLoginDisconnectPacket/write(FriendlyByteBuf)", """
                // Paper start - Adventure
                // buffer.writeUtf(Component.Serializer.toJson(this.reason, RegistryAccess.EMPTY));
                // In the login phase, buffer.adventure$locale field is most likely null, but plugins may use internals to set it via the channel attribute
                java.util.Locale bufLocale = buffer.adventure$locale;
                buffer.writeJsonWithCodec(net.minecraft.network.chat.ComponentSerialization.localizedCodec(bufLocale == null ? java.util.Locale.US : bufLocale), this.reason, FriendlyByteBuf.MAX_COMPONENT_STRING_LENGTH);
                // Paper end - Adventure
        """);
    }
}
