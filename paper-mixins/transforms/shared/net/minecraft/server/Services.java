package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Services implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Services/profileResolver", "    , @Nullable PaperServices paper // Paper\n");
        source.replace("Services/create(MinecraftServicesDiscoveryService, File)/nameCacheDir", """
            // Paper start - add paper configuration files
            public record PaperServices(
                io.papermc.paper.configuration.PaperConfigurations configurations,
                io.papermc.paper.profile.PaperFilledProfileCache filledProfileCache
            ) {}

            public Services(SessionService sessionService, ServicesKeySet servicesKeySet, GameProfileRepository profileRepository, UserNameToIdResolver nameToIdCache, ProfileResolver profileResolver) {
                this(sessionService, servicesKeySet, profileRepository, nameToIdCache, profileResolver, null);
            }

            @Override
            public PaperServices paper() {
                return java.util.Objects.requireNonNull(this.paper);
            }
            // Paper end - add paper configuration files


            public static Services create(final MinecraftServicesDiscoveryService serviceAccess, final File nameCacheDir, final File userCacheFile, final joptsimple.OptionSet options) throws Exception { // Paper - add options to load paper config files; add userCacheFile parameter
        """);
        if (source.version().equals("26.3")) {
            source.replace("before Services/create(MinecraftServicesDiscoveryService, File)/new File", "after Services/create(MinecraftServicesDiscoveryService, File)/call getServicesKeySet", """
                    UserNameToIdResolver profileCache = new CachedUserNameToIdResolver(profileRepository, userCacheFile); // Paper
                    // Paper start - load paper config files from cli options
                    final java.nio.file.Path legacyConfigPath = ((File) options.valueOf("paper-settings")).toPath();
                    final java.nio.file.Path configDirPath = ((File) options.valueOf("paper-settings-directory")).toPath();
                    io.papermc.paper.configuration.PaperConfigurations paperConfigurations = io.papermc.paper.configuration.PaperConfigurations.setup(legacyConfigPath, configDirPath, nameCacheDir.toPath(), (File) options.valueOf("spigot-settings"));
                    PaperServices paperServices = new PaperServices(
                        paperConfigurations,
                        new io.papermc.paper.profile.PaperFilledProfileCache()
                    );
                    ProfileResolver profileResolver = new ProfileResolver.Cached(sessionService, profileCache, paperServices.filledProfileCache());
                    return new Services(sessionService, serviceAccess.getServicesKeySet(), profileRepository, profileCache, profileResolver, paperServices);
                    // Paper end - load paper config files from cli options
            """);
        } else {
            source.replace("before Services/create(MinecraftServicesDiscoveryService, File)/new File", "after Services/create(MinecraftServicesDiscoveryService, File)/call getServicesKeySet", """
                    UserNameToIdResolver profileCache = new CachedUserNameToIdResolver(profileRepository, userCacheFile); // Paper
                    // Paper start - load paper config files from cli options
                    io.papermc.paper.configuration.PaperConfigurations paperConfigurations = io.papermc.paper.configuration.PaperConfigurationsInitializer.create(options);
                    PaperServices paperServices = new PaperServices(
                        paperConfigurations,
                        new io.papermc.paper.profile.PaperFilledProfileCache()
                    );
                    ProfileResolver profileResolver = new ProfileResolver.Cached(sessionService, profileCache, paperServices.filledProfileCache());
                    return new Services(sessionService, serviceAccess.getServicesKeySet(), profileRepository, profileCache, profileResolver, paperServices);
                    // Paper end - load paper config files from cli options
            """);
        }
    }
}
