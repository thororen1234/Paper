package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Services implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Services", """

        """);
        source.replace("head Services", "after Services/profileCache", """
            MinecraftSessionService sessionService, ServicesKeySet servicesKeySet, GameProfileRepository profileRepository, GameProfileCache profileCache, @javax.annotation.Nullable io.papermc.paper.configuration.PaperConfigurations paperConfigurations // Paper - add paper configuration files
        """);
        source.replace("Services/string_literal", """
            // Paper start - add paper configuration files
            public Services(MinecraftSessionService sessionService, ServicesKeySet servicesKeySet, GameProfileRepository profileRepository, GameProfileCache profileCache) {
                this(sessionService, servicesKeySet, profileRepository, profileCache, null);
            }
        """);
        source.replace("before Services/create(YggdrasilAuthenticationService, File)", "head Services/create(YggdrasilAuthenticationService, File)", """
            @Override
            public io.papermc.paper.configuration.PaperConfigurations paperConfigurations() {
                return java.util.Objects.requireNonNull(this.paperConfigurations);
            }
            // Paper end - add paper configuration files
            public static final String USERID_CACHE_FILE = "usercache.json"; // Paper - private -> public

            public static Services create(YggdrasilAuthenticationService authenticationService, File rootDirectory, File userCacheFile, joptsimple.OptionSet optionSet) throws Exception { // Paper - add optionset to load paper config files; add userCacheFile parameter
        """);
        source.replace("before Services/create(YggdrasilAuthenticationService, File)/new File", "tail Services/create(YggdrasilAuthenticationService, File)", """
                GameProfileCache gameProfileCache = new GameProfileCache(gameProfileRepository, userCacheFile); // Paper - use specified user cache file
                // Paper start - load paper config files from cli options
                final java.nio.file.Path legacyConfigPath = ((File) optionSet.valueOf("paper-settings")).toPath();
                final java.nio.file.Path configDirPath = ((File) optionSet.valueOf("paper-settings-directory")).toPath();
                io.papermc.paper.configuration.PaperConfigurations paperConfigurations = io.papermc.paper.configuration.PaperConfigurations.setup(legacyConfigPath, configDirPath, rootDirectory.toPath(), (File) optionSet.valueOf("spigot-settings"));
                return new Services(minecraftSessionService, authenticationService.getServicesKeySet(), gameProfileRepository, gameProfileCache, paperConfigurations);
                // Paper end - load paper config files from cli options
        """);
    }
}
