package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPing implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerPing/b()", """
            public ServerPingPlayerSample getPlayers() { return b(); } // Paper - OBFHELPER
        """);
        source.replace("before ServerPing/Serializer/a(JsonElement, Type, JsonDeserializationContext)", "head ServerPing/Serializer/a(JsonElement, Type, JsonDeserializationContext)", """
                // Paper - decompile fix
                public ServerPing deserialize(JsonElement jsonelement, Type type, JsonDeserializationContext jsondeserializationcontext) throws JsonParseException {
        """);
        source.replace("before ServerPing/Serializer/a(ServerPing, Type, JsonSerializationContext)", "head ServerPing/Serializer/a(ServerPing, Type, JsonSerializationContext)", """
                // Paper - decompile fix
                public JsonElement serialize(ServerPing serverping, Type type, JsonSerializationContext jsonserializationcontext) {
        """);
        source.replace("tail ServerPing/Serializer/a(ServerPing, Type, JsonSerializationContext)", "tail ServerPing/Serializer/deserialize(JsonElement, Type, JsonDeserializationContext)", "");
        source.replace("before ServerPing/ServerData/Serializer/a(JsonElement, Type, JsonDeserializationContext)", "head ServerPing/ServerData/Serializer/a(JsonElement, Type, JsonDeserializationContext)", """
                    // Paper - decompile fix
                    public ServerPing.ServerData deserialize(JsonElement jsonelement, Type type, JsonDeserializationContext jsondeserializationcontext) throws JsonParseException {
        """);
        source.replace("before ServerPing/ServerData/Serializer/a(ServerPing.ServerData, Type, JsonSerializationContext)", "head ServerPing/ServerData/Serializer/a(ServerPing.ServerData, Type, JsonSerializationContext)", """
                    // Paper - decompile fix
                    public JsonElement serialize(ServerPing.ServerData serverping_serverdata, Type type, JsonSerializationContext jsonserializationcontext) {
        """);
        source.replace("tail ServerPing/ServerData/Serializer/a(ServerPing.ServerData, Type, JsonSerializationContext)", "tail ServerPing/ServerData/Serializer/deserialize(JsonElement, Type, JsonDeserializationContext)", "");
        source.insert("before ServerPing/ServerPingPlayerSample/c()", """
                public GameProfile[] getSample() { return c(); } // Paper - OBFHELPER
        """);
        source.insert("before ServerPing/ServerPingPlayerSample/a(GameProfile[])", """
                public void setSample(GameProfile[] sample) { a(sample); } // Paper - OBFHELPER
        """);
        source.replace("before ServerPing/ServerPingPlayerSample/Serializer/a(JsonElement, Type, JsonDeserializationContext)", "head ServerPing/ServerPingPlayerSample/Serializer/a(JsonElement, Type, JsonDeserializationContext)", """
                    // Paper - decompile fix
                    public ServerPing.ServerPingPlayerSample deserialize(JsonElement jsonelement, Type type, JsonDeserializationContext jsondeserializationcontext) throws JsonParseException {
        """);
        source.replace("before ServerPing/ServerPingPlayerSample/Serializer/a(ServerPing.ServerPingPlayerSample, Type, JsonSerializationContext)", "head ServerPing/ServerPingPlayerSample/Serializer/a(ServerPing.ServerPingPlayerSample, Type, JsonSerializationContext)", """
                    // Paper - decompile fix
                    public JsonElement serialize(ServerPing.ServerPingPlayerSample serverping_serverpingplayersample, Type type, JsonSerializationContext jsonserializationcontext) {
        """);
        source.replace("after ServerPing/ServerPingPlayerSample/Serializer/a(ServerPing.ServerPingPlayerSample, Type, JsonSerializationContext)", "tail ServerPing/ServerPingPlayerSample/Serializer", "");
    }
}
