package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerDataStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before PlayerDataStorage/save(Player)/call problemPath", """
                    if (org.spigotmc.SpigotConfig.disablePlayerDataSaving) return; // Spigot
            """);
        } else {
            source.insert("before PlayerDataStorage/save(Player)/call problemPath", """
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().players.disableSaving) return; // Spigot
            """);
        }
        source.replace("PlayerDataStorage/save(Player)/call warn", """
                    LOGGER.warn("Failed to save player data for {}", player.getPlainTextName(), ignored); // Paper - Print exception
        """);
        source.insert("before PlayerDataStorage/load(NameAndId, String)/call exists", """
                // Spigot start
                boolean usingWrongFile = false;
                if (org.bukkit.Bukkit.getOnlineMode() && !realFile.exists()) { // Paper - Check online mode first
                    realFile = new File(this.playerDir, net.minecraft.core.UUIDUtil.createOfflinePlayerUUID(nameAndId.name()) + suffix);
                    if (realFile.exists()) {
                        usingWrongFile = true;
                        LOGGER.warn("Using offline mode UUID file for player {} as it is the only copy we can find.", nameAndId.name());
                    }
                }
                // Spigot end
        """);
        source.replace("PlayerDataStorage/load(NameAndId, String)/call of", """
                        // Spigot start
                        Optional<CompoundTag> optional = Optional.of(NbtIo.readCompressed(realFile.toPath(), NbtAccounter.unlimitedHeap()));
                        if (usingWrongFile) {
                            realFile.renameTo(new File(realFile.getPath() + ".offline-read"));
                        }
                        return optional;
                        // Spigot end
        """);
        source.replace("PlayerDataStorage/load(NameAndId)/call updateToCurrentVersion", """
                    return ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.PLAYER, DataFixTypes.PLAYER, tag, version, ca.spottedleaf.dataconverter.minecraft.util.Version.getCurrentVersion());
        """);
        source.insert("after PlayerDataStorage/load(NameAndId)", """

            // CraftBukkit start
            public File getPlayerDir() {
                return this.playerDir;
            }
            // CraftBukkit end
        """);
    }
}
