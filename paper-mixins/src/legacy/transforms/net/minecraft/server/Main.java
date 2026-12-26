package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Main implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.1 {
        source.insert("after Main/main(OptionSet)/optionset", """
                io.papermc.paper.util.LogManagerShutdownThread.hook(); // Paper
        """);
        //?}
        source.insert("before Main/main(OptionSet)/call bootStrap", """
                    io.papermc.paper.plugin.PluginInitializerManager.load(optionset); // Paper
        """);
        source.insert("after Main/main(OptionSet)/eula", """
                    // Paper start - load config files early for access below if needed
                    org.bukkit.configuration.file.YamlConfiguration bukkitConfiguration = io.papermc.paper.configuration.PaperConfigurations.loadLegacyConfigFile((File) optionset.valueOf("bukkit-settings"));
                    org.bukkit.configuration.file.YamlConfiguration spigotConfiguration = io.papermc.paper.configuration.PaperConfigurations.loadLegacyConfigFile((File) optionset.valueOf("spigot-settings"));
                    // Paper end - load config files early for access below if needed
        """);
        source.replace("before Main/main(OptionSet)/file", "after Main/main(OptionSet)/services", """
                    // Paper start - Detect headless JRE
                    String awtException = io.papermc.paper.util.ServerEnvironment.awtDependencyCheck();
                    if (awtException != null) {
                        Main.LOGGER.error("You are using a headless JRE distribution.");
                        Main.LOGGER.error("This distribution is missing certain graphic libraries that the Minecraft server needs to function.");
                        Main.LOGGER.error("For instructions on how to install the non-headless JRE, see https://docs.papermc.io/misc/java-install");
                        Main.LOGGER.error("");
                        Main.LOGGER.error(awtException);
                        return;
                    }
                    // Paper end - Detect headless JRE

                    org.spigotmc.SpigotConfig.disabledAdvancements = spigotConfiguration.getStringList("advancements.disabled"); // Paper - fix SPIGOT-5885, must be set early in init
                    // Paper start - fix SPIGOT-5824
                    File file;
                    File userCacheFile = new File(Services.USERID_CACHE_FILE);
                    if (optionset.has("universe")) {
                        file = (File) optionset.valueOf("universe"); // CraftBukkit
                        userCacheFile = new File(file, Services.USERID_CACHE_FILE);
                    } else {
                        file = new File(bukkitConfiguration.getString("settings.world-container", "."));
                    }
                    // Paper end - fix SPIGOT-5824
                    Services services = Services.create(new com.destroystokyo.paper.profile.PaperAuthenticationService(Proxy.NO_PROXY), file, userCacheFile, optionset); // Paper - pass OptionSet to load paper config files; override authentication service; fix world-container
        """);
        source.insert("before Main/main(OptionSet)/thread", """
                    Class.forName(net.minecraft.world.entity.npc.VillagerTrades.class.getName()); // Paper - load this sync so it won't fail later async
        """);
        source.replace("after Main/main(OptionSet)/dedicatedserver1", "before Main/main(OptionSet)/flag2", """

                        /*
                        dedicatedserver1.setPort((Integer) optionset.valueOf(optionspec11));
                        */
                        dedicatedserver1.setDemo(optionset.has("demo")); // Paper
                        /*
                        dedicatedserver1.setId((String) optionset.valueOf(optionspec12));
                        */
        """);
        source.insert("before Main/main(OptionSet)/call isHeadless", """
                        if(!Boolean.parseBoolean(System.getenv().getOrDefault("PAPER_DISABLE_SERVER_GUI", String.valueOf(false)))) // Paper - Add environment variable to disable server gui
        """);
    }
}
