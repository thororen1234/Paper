package io.papermc.paper.transforms.net.minecraft.network.protocol.status;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundStatusResponsePacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ClientboundStatusResponsePacket", "after ClientboundStatusResponsePacket/GSON", """
            private static final Gson GSON = (new GsonBuilder()).registerTypeAdapter(ServerStatus.Version.class, new ServerStatus.Version.Serializer()).registerTypeAdapter(ServerStatus.Players.class, new ServerStatus.Players.Serializer()).registerTypeAdapter(ServerStatus.class, new ServerStatus.Serializer()).registerTypeHierarchyAdapter(Component.class, new Component.Serializer()).registerTypeHierarchyAdapter(Style.class, new Style.Serializer()).registerTypeAdapterFactory(new LowerCaseEnumTypeAdapterFactory())
                .registerTypeAdapter(io.papermc.paper.adventure.AdventureComponent.class, new io.papermc.paper.adventure.AdventureComponent.Serializer())
                .create();
        """);
    }
}
