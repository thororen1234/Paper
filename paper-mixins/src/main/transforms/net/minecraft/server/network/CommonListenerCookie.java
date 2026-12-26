package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommonListenerCookie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("CommonListenerCookie/latency", """
            public record CommonListenerCookie(GameProfile gameProfile, int latency, ClientInformation clientInformation, boolean transferred, @org.jspecify.annotations.Nullable String clientBrand, java.util.Set<String> channels, io.papermc.paper.util.KeepAlive keepAlive) { // Paper // Paper
            """);
            source.replace("CommonListenerCookie/createInitial(GameProfile, boolean)/call createDefault", """
                    return new CommonListenerCookie(gameProfile, 0, ClientInformation.createDefault(), transferred, null, new java.util.HashSet<>(), new io.papermc.paper.util.KeepAlive()); // Paper // Paper
            """);
        } else {
            source.replace("CommonListenerCookie/latency", """
            public record CommonListenerCookie(GameProfile gameProfile, int latency, ClientInformation clientInformation, boolean transferred, ClientDebugInfo debugInfo, java.util.Set<String> channels, io.papermc.paper.util.KeepAlive keepAlive) { // Paper // Paper
            """);
            source.replace("CommonListenerCookie/createInitial(GameProfile, boolean)/call createDefault", """
                    return new CommonListenerCookie(gameProfile, 0, ClientInformation.createDefault(), transferred, new ClientDebugInfo(), new java.util.HashSet<>(), new io.papermc.paper.util.KeepAlive()); // Paper // Paper
            """);
        }
    }
}
