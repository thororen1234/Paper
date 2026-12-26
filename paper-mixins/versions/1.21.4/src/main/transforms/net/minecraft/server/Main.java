package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Main implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Main/main(String[])/args", """
            public static void main(final OptionSet optionSet) { // CraftBukkit - replaces main(String[] args)
                io.papermc.paper.util.LogManagerShutdownThread.hook(); // Paper - Improved watchdog support
        """);
        source.insert("before Main/main(String[])/optionParser", """
                /* CraftBukkit start - Replace everything
        """);
        source.insert("after Main/main(String[])/if [1/13]", """
                    */ // CraftBukkit end
                try {
        """);
        source.replace("Main/main(String[])/path", """
                    Path path = (Path) optionSet.valueOf("pidFile"); // CraftBukkit
        """);
        source.replace("Main/main(String[])/use optionSpec13", """
                    if (optionSet.has("jfrProfile")) { // CraftBukkit
        """);
        source.insert("before Main/main(String[])/call bootStrap", """
                    io.papermc.paper.plugin.PluginInitializerManager.load(optionSet); // Paper
        """);
        source.replace("Main/main(String[])/dedicatedServerSettings", """
                    DedicatedServerSettings dedicatedServerSettings = new DedicatedServerSettings(optionSet); // CraftBukkit - CLI argument support
        """);
        source.replace("Main/main(String[])/use optionSpec1", """
                    // Paper start - load config files early for access below if needed
                    org.bukkit.configuration.file.YamlConfiguration bukkitConfiguration = io.papermc.paper.configuration.PaperConfigurations.loadLegacyConfigFile((File) optionSet.valueOf("bukkit-settings"));
                    org.bukkit.configuration.file.YamlConfiguration spigotConfiguration = io.papermc.paper.configuration.PaperConfigurations.loadLegacyConfigFile((File) optionSet.valueOf("spigot-settings"));
                    // Paper end - load config files early for access below if needed
                    if (optionSet.has("initSettings")) { // CraftBukkit
                        // CraftBukkit start - SPIGOT-5761: Create bukkit.yml and commands.yml if not present
                        File configFile = (File) optionSet.valueOf("bukkit-settings");
                        org.bukkit.configuration.file.YamlConfiguration configuration = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(configFile);
                        configuration.options().copyDefaults(true);
                        configuration.setDefaults(org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(new java.io.InputStreamReader(Main.class.getClassLoader().getResourceAsStream("configurations/bukkit.yml"), com.google.common.base.Charsets.UTF_8)));
                        configuration.save(configFile);

                        File commandFile = (File) optionSet.valueOf("commands-settings");
                        org.bukkit.configuration.file.YamlConfiguration commandsConfiguration = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(commandFile);
                        commandsConfiguration.options().copyDefaults(true);
                        commandsConfiguration.setDefaults(org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(new java.io.InputStreamReader(Main.class.getClassLoader().getResourceAsStream("configurations/commands.yml"), com.google.common.base.Charsets.UTF_8)));
                        commandsConfiguration.save(commandFile);
                        // CraftBukkit end
        """);
        source.replace("Main/main(String[])/use eula", """
                    // Spigot start
                    boolean eulaAgreed = Boolean.getBoolean("com.mojang.eula.agree");
                    if (eulaAgreed) {
                        LOGGER.error("You have used the Spigot command line EULA agreement flag.");
                        LOGGER.error("By using this setting you are indicating your agreement to Mojang's EULA (https://aka.ms/MinecraftEULA).");
                        LOGGER.error("If you do not agree to the above EULA please stop your server and remove this flag immediately.");
                    }
                    if (!eula.hasAgreedToEULA() && !eulaAgreed) {
                        // Spigot end
        """);
        source.replace("before Main/main(String[])/file", "after Main/main(String[])/string", """
                    // Paper start - Detect headless JRE
                    String awtException = io.papermc.paper.util.ServerEnvironment.awtDependencyCheck();
                    if (awtException != null) {
                        LOGGER.error("You are using a headless JRE distribution.");
                        LOGGER.error("This distribution is missing certain graphic libraries that the Minecraft server needs to function.");
                        LOGGER.error("For instructions on how to install the non-headless JRE, see https://docs.papermc.io/misc/java-install");
                        LOGGER.error("");
                        LOGGER.error(awtException);
                        return;
                    }
                    // Paper end - Detect headless JRE

                    org.spigotmc.SpigotConfig.disabledAdvancements = spigotConfiguration.getStringList("advancements.disabled"); // Paper - fix SPIGOT-5885, must be set early in init

                    // Paper start - fix SPIGOT-5824
                    File file;
                    File userCacheFile = new File(Services.USERID_CACHE_FILE);
                    if (optionSet.has("universe")) {
                        file = (File) optionSet.valueOf("universe"); // CraftBukkit
                        userCacheFile = new File(file, Services.USERID_CACHE_FILE);
                    } else {
                        file = new File(bukkitConfiguration.getString("settings.world-container", "."));
                    }
                    // Paper end - fix SPIGOT-5824
                    Services services = Services.create(new com.destroystokyo.paper.profile.PaperAuthenticationService(Proxy.NO_PROXY), file, userCacheFile, optionSet); // Paper - pass OptionSet to load paper config files; override authentication service; fix world-container
                    // CraftBukkit start
                    String string = Optional.ofNullable((String) optionSet.valueOf("world")).orElse(dedicatedServerSettings.getProperties().levelName);
        """);
        source.replace("Main/main(String[])/use string", """
                    LevelStorageSource.LevelStorageAccess levelStorageAccess = levelStorageSource.validateAndCreateAccess(string, LevelStem.OVERWORLD);
                    // CraftBukkit end
        """);
        source.replace("Main/main(String[])/hasOptionSpec", """
                    boolean hasOptionSpec = optionSet.has("safeMode"); // CraftBukkit
        """);
        source.insert("after Main/main(String[])/packRepository", """
                    // CraftBukkit start
                    File bukkitDataPackFolder = new File(levelStorageAccess.getLevelPath(net.minecraft.world.level.storage.LevelResource.DATAPACK_DIR).toFile(), "bukkit");
                    if (!bukkitDataPackFolder.exists()) {
                        bukkitDataPackFolder.mkdirs();
                    }
                    File mcMeta = new File(bukkitDataPackFolder, "pack.mcmeta");
                    try {
                        com.google.common.io.Files.write("{\\n"
                                + "    \\"pack\\": {\\n"
                                + "        \\"description\\": \\"Data pack for resources provided by Bukkit plugins\\",\\n"
                                + "        \\"pack_format\\": " + SharedConstants.getCurrentVersion().getPackVersion(net.minecraft.server.packs.PackType.SERVER_DATA) + "\\n"
                                + "    }\\n"
                                + "}\\n", mcMeta, com.google.common.base.Charsets.UTF_8);
                    } catch (java.io.IOException ex) {
                        throw new RuntimeException("Could not initialize Bukkit datapack", ex);
                    }
                    java.util.concurrent.atomic.AtomicReference<WorldLoader.DataLoadContext> worldLoader = new java.util.concurrent.atomic.AtomicReference<>();
                    // CraftBukkit end
        """);
        source.insert("before Main/main(String[])/registry", """
                                        worldLoader.set(context); // CraftBukkit
        """);
        source.replace("after Main/main(String[])/worldDimensions", "before Main/main(String[])/access DEMO_SETTINGS", """
                                            if (optionSet.has("demo")) { // CraftBukkit
        """);
        source.replace("Main/main(String[])/use optionSpec3", """
                                                worldOptions = optionSet.has("bonusChest") ? properties.worldOptions.withBonusChest(true) : properties.worldOptions; // CraftBukkit
        """);
        source.insert("before Main/main(String[])/frozen", """
                    /*
        """);
        source.insert("before Main/main(String[])/call spin", """
                    */
                    Class.forName(net.minecraft.world.entity.npc.VillagerTrades.class.getName()); // Paper - load this sync so it won't fail later async
        """);
        source.insert("before Main/main(String[])/use thread1", """
                                // CraftBukkit start
                                optionSet,
                                worldLoader.get(),
        """);
        source.insert("before Main/main(String[])/call setPort", """
                            /*
        """);
        source.replace("Main/main(String[])/call setDemo", """
                             */
                            // Paper start
                            if (optionSet.has("serverId")) {
                                dedicatedServer1.setId((String) optionSet.valueOf("serverId"));
                            }
                            dedicatedServer1.setDemo(optionSet.has("demo"));
                            // Paper end
                            /*
        """);
        source.replace("Main/main(String[])/flag", """
                             */
                            boolean flag = !optionSet.has("nogui") && !optionSet.nonOptionArguments().contains("nogui");
        """);
        source.insert("before Main/main(String[])/return [10/10]", """
                            if (optionSet.has("port")) {
                                int port = (Integer) optionSet.valueOf("port");
                                if (port > 0) {
                                    dedicatedServer1.setPort(port);
                                }
                            }

        """);
        source.insert("before Main/main(String[])/thread", """
                    /* CraftBukkit start
        """);
        source.insert("before Main/main(String[])/var42", """
                    */ // CraftBukkit end
        """);
        source.replace("head Main/forceUpgrade(LevelStorageSource.LevelStorageAccess, DataFixer, boolean, BooleanSupplier, RegistryAccess, boolean)/block [1/9]", "after Main/forceUpgrade(LevelStorageSource.LevelStorageAccess, DataFixer, boolean, BooleanSupplier, RegistryAccess, boolean)/call info [1/3]", """
                LOGGER.info("Forcing world upgrade! {}", levelStorage.getLevelId()); // CraftBukkit
        """);
    }
}
