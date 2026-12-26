package io.papermc.paper.transforms.net.minecraft.network.protocol.status;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketStatusOutServerInfo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use java", """
        import io.papermc.paper.adventure.AdventureComponent; // Paper
        """);
        source.replace("PacketStatusOutServerInfo/a", """
            private static final Gson a = (new GsonBuilder()).registerTypeAdapter(ServerPing.ServerData.class, new ServerPing.ServerData.Serializer()).registerTypeAdapter(ServerPing.ServerPingPlayerSample.class, new ServerPing.ServerPingPlayerSample.Serializer()).registerTypeAdapter(ServerPing.class, new ServerPing.Serializer()).registerTypeHierarchyAdapter(IChatBaseComponent.class, new IChatBaseComponent.ChatSerializer()).registerTypeHierarchyAdapter(ChatModifier.class, new ChatModifier.ChatModifierSerializer()).registerTypeAdapterFactory(new ChatTypeAdapterFactory())
                .registerTypeAdapter(AdventureComponent.class, new AdventureComponent.Serializer())
                .create();
        """);
    }
}
