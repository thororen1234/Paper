package io.papermc.paper.transforms.com.mojang.authlib.services;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftServicesProfileRepository implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MinecraftServicesProfileRepository/findProfilesByNames(String[], ProfileLookupCallback)/call partition", """
                boolean hasRequested = false; // Paper - Don't sleep after profile lookups if not needed

        """);
        source.insert("before MinecraftServicesProfileRepository/findProfilesByNames(String[], ProfileLookupCallback)/try [2/3]", """
                            // Paper start - Don't sleep after profile lookups if not needed
                            if (!hasRequested) {
                                hasRequested = true;
                                continue;
                            }
                            // Paper end - Don't sleep after profile lookups if not needed

        """);
        source.replace("MinecraftServicesProfileRepository/findProfileByName(String)/call warn", """
                    // Paper start - only log details when debug is enabled
                    if (net.minecraft.server.MinecraftServer.getServer().isDebugging() && e instanceof com.mojang.authlib.exceptions.MinecraftClientHttpException httpException) {
                        LOGGER.warn("Couldn't find profile with name: {}. Received status {} - {}", name, httpException.getStatus(), httpException.getMessage(), e);
                    } else if (net.minecraft.server.MinecraftServer.getServer().isDebugging()) {
                        LOGGER.warn("Couldn't find profile with name: {}", name, e);
                    } else {
                        LOGGER.warn("Couldn't find profile with name: {}", name);
                    }
                    // Paper end - only log details when debug is enabled
        """);
    }
}
