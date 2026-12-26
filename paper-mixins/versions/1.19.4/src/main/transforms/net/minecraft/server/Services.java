package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Services implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Services", "after Services/string_literal", """
        // Paper start
        public record Services(MinecraftSessionService sessionService, SignatureValidator serviceSignatureValidator, GameProfileRepository profileRepository, GameProfileCache profileCache, @javax.annotation.Nullable io.papermc.paper.configuration.PaperConfigurations paperConfigurations) {
        """);
        source.replace("before Services/create(YggdrasilAuthenticationService, File)", "head Services/create(YggdrasilAuthenticationService, File)", """
            public Services(MinecraftSessionService sessionService, SignatureValidator signatureValidator, GameProfileRepository profileRepository, GameProfileCache profileCache) {
                this(sessionService, signatureValidator, profileRepository, profileCache, null);
            }

            @Override
            public io.papermc.paper.configuration.PaperConfigurations paperConfigurations() {
                return java.util.Objects.requireNonNull(this.paperConfigurations);
            }
            // Paper end
            public static final String USERID_CACHE_FILE = "usercache.json"; // Paper - private -> public

            public static Services create(YggdrasilAuthenticationService authenticationService, File rootDirectory, File userCacheFile, joptsimple.OptionSet optionSet) throws Exception { // Paper
        """);
        source.replace("Services/create(YggdrasilAuthenticationService, File)/new File", """
                GameProfileCache gameProfileCache = new GameProfileCache(gameProfileRepository, userCacheFile); // Paper
        """);
        source.replace("before Services/create(YggdrasilAuthenticationService, File)/return", "tail Services/create(YggdrasilAuthenticationService, File)", """
                // Paper start
                final java.nio.file.Path legacyConfigPath = ((File) optionSet.valueOf("paper-settings")).toPath();
                final java.nio.file.Path configDirPath = ((File) optionSet.valueOf("paper-settings-directory")).toPath();
                io.papermc.paper.configuration.PaperConfigurations paperConfigurations = io.papermc.paper.configuration.PaperConfigurations.setup(legacyConfigPath, configDirPath, rootDirectory.toPath(), (File) optionSet.valueOf("spigot-settings"));
                return new Services(minecraftSessionService, signatureValidator, gameProfileRepository, gameProfileCache, paperConfigurations);
                // Paper end
        """);
    }
}
