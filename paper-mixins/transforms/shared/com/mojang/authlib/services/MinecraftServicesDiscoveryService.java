package io.papermc.paper.transforms.com.mojang.authlib.services;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServicesDiscoveryService implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("MinecraftServicesDiscoveryService/<init>(Proxy, boolean, Supplier<DiscoveryResponse>)/modifiers [1/4]", """
                protected MinecraftServicesDiscoveryService( // Paper - private->protected
            """);
            source.replace("MinecraftServicesDiscoveryService/createDiscoverySupplier(Proxy, Environment)/proxy", """
                protected static Supplier<DiscoveryResponse> createDiscoverySupplier(final Proxy proxy, final Environment environment) { // Paper - private->protected
            """);
        } else {
            source.replace("MinecraftServicesDiscoveryService/<init>(Proxy, boolean, Supplier<DiscoveryResponse>, String)/modifiers [1/5]", """
                protected MinecraftServicesDiscoveryService( // Paper - private->protected
            """);
            source.replace("MinecraftServicesDiscoveryService/createDiscoverySupplier(Proxy, Environment, String)/proxy", """
                protected static Supplier<DiscoveryResponse> createDiscoverySupplier(final Proxy proxy, final Environment environment, final String clientVersion) { // Paper - private->protected
            """);
        }
        source.replace("MinecraftServicesDiscoveryService/determineEnvironment()/use Environment", """
            protected static Environment determineEnvironment() { // Paper - private->protected
        """);
    }
}
