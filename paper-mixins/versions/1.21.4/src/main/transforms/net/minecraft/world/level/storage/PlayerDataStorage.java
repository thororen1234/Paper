package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerDataStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access datafix", """
        import net.minecraft.server.level.ServerPlayer;
        """);
        source.insert("before use org", """
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        """);
        source.insert("head PlayerDataStorage/save(Player)", """
                if (org.spigotmc.SpigotConfig.disablePlayerDataSaving) return; // Spigot
        """);
        source.replace("PlayerDataStorage/save(Player)/call warn", """
                    LOGGER.warn("Failed to save player data for {}", player.getScoreboardName(), var7); // Paper - Print exception
        """);
        source.replace("before PlayerDataStorage/backup(Player, String)", "after PlayerDataStorage/backup(Player, String)/player", """
            private void backup(String name, String stringUuid, String suffix) { // CraftBukkit
        """);
        source.replace("before PlayerDataStorage/backup(Player, String)/path1", "after PlayerDataStorage/backup(Player, String)/path2", """
                Path path1 = path.resolve(stringUuid + suffix); // CraftBukkit
                Path path2 = path.resolve(stringUuid + "_corrupted_" + LocalDateTime.now().format(FORMATTER) + suffix); // CraftBukkit
        """);
        source.replace("PlayerDataStorage/backup(Player, String)/use var7", """
                        LOGGER.warn("Failed to copy the player.dat file for {}", name, var7); // CraftBukkit
        """);
        source.replace("before PlayerDataStorage/load(Player, String)", "after PlayerDataStorage/load(Player, String)/file", """
            private Optional<CompoundTag> load(String name, String stringUuid, String suffix) { // CraftBukkit
                File file = new File(this.playerDir, stringUuid + suffix); // CraftBukkit
                // Spigot start
                boolean usingWrongFile = false;
                if (org.bukkit.Bukkit.getOnlineMode() && !file.exists()) { // Paper - Check online mode first
                    file = new File(this.playerDir, java.util.UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString() + suffix);
                    if (file.exists()) {
                        usingWrongFile = true;
                        LOGGER.warn("Using offline mode UUID file for player {} as it is the only copy we can find.", name);
                    }
                }
                // Spigot end
        """);
        source.replace("PlayerDataStorage/load(Player, String)/call of", """
                        // Spigot start
                        Optional<CompoundTag> optional = Optional.of(NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap()));
                        if (usingWrongFile) {
                            file.renameTo(new File(file.getPath() + ".offline-read"));
                        }
                        return optional;
                        // Spigot end
        """);
        source.replace("PlayerDataStorage/load(Player, String)/call warn", """
                        LOGGER.warn("Failed to load player data for {}", name); // CraftBukkit
        """);
        source.replace("head PlayerDataStorage/load(Player)", "after PlayerDataStorage/load(Player)/optional", """
                // CraftBukkit start
                return this.load(player.getName().getString(), player.getStringUUID()).map((tag) -> {
                    if (player instanceof ServerPlayer) {
                        CraftPlayer player1 = (CraftPlayer) player.getBukkitEntity();
                        // Only update first played if it is older than the one we have
                        long modified = new File(this.playerDir, player.getStringUUID() + ".dat").lastModified();
                        if (modified < player1.getFirstPlayed()) {
                            player1.setFirstPlayed(modified);
                        }
                    }

                    player.load(tag); // From below
                    return tag;
                });
            }

            public Optional<CompoundTag> load(String name, String uuid) {
                // CraftBukkit end
                Optional<CompoundTag> optional = this.load(name, uuid, ".dat"); // CraftBukkit
        """);
        source.replace("PlayerDataStorage/load(Player)/call backup", """
                    this.backup(name, uuid, ".dat"); // CraftBukkit
        """);
        source.replace("PlayerDataStorage/load(Player)/call or", """
                return optional.or(() -> this.load(name, uuid, ".dat_old")).map(compoundTag -> { // CraftBukkit
        """);
        source.replace("before PlayerDataStorage/load(Player)/assignment", "after PlayerDataStorage/load(Player)/call load [3/3]", """
                    compoundTag = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.PLAYER, compoundTag, dataVersion, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()); // Paper - rewrite data conversion system
                    // player.load(compoundTag); // CraftBukkit - handled above
        """);
        source.insert("tail PlayerDataStorage", """

            // CraftBukkit start
            public File getPlayerDir() {
                return this.playerDir;
            }
            // CraftBukkit end
        """);
    }
}
