package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PrimaryLevelData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PrimaryLevelData/gameTime", """
            public static final String PAPER_RESPAWN_DIMENSION = "paperSpawnDimension"; // Paper
            public net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> respawnDimension = net.minecraft.world.level.Level.OVERWORLD; // Paper
        """);
        source.replace("PrimaryLevelData/parse(Dynamic<T>, LevelSettings, PrimaryLevelData.SpecialWorldProperty, Lifecycle)/use PrimaryLevelData [3/3]", """
                PrimaryLevelData data = new PrimaryLevelData( // Paper
        """);
        source.insert("after PrimaryLevelData/parse(Dynamic<T>, LevelSettings, PrimaryLevelData.SpecialWorldProperty, Lifecycle)/new PrimaryLevelData", """
                // Paper start
                data.respawnDimension = input.get(PAPER_RESPAWN_DIMENSION)
                    .read(net.minecraft.world.level.Level.RESOURCE_KEY_CODEC)
                    .result()
                    .orElse(data.respawnData.dimension());
                return data;
                // Paper end
        """);
        source.replace("before PrimaryLevelData/setTagData(CompoundTag, UUID)/call getId", "after PrimaryLevelData/setTagData(CompoundTag, UUID)/call putLong", """
                tag.putInt("GameType", this.settings.gameType().getId()); // Paper - diff on change - PaperLevelOverrides.createFromRawLevelData
                tag.store("spawn", LevelData.RespawnData.CODEC, this.respawnData); // Paper - diff on change - PaperLevelOverrides.createFromRawLevelData
                tag.store(PAPER_RESPAWN_DIMENSION, net.minecraft.world.level.Level.RESOURCE_KEY_CODEC, this.respawnDimension); // Paper
                tag.putLong("Time", this.gameTime); // Paper - diff on change - PaperLevelOverrides.createFromRawLevelData
        """);
        source.replace("before PrimaryLevelData/setTagData(CompoundTag, UUID)/access initialized", "after PrimaryLevelData/setTagData(CompoundTag, UUID)/call difficultySettings", """
                tag.putBoolean("initialized", this.initialized); // Paper - diff on change - PaperLevelOverrides.createFromRawLevelData
                tag.store("difficulty_settings", LevelSettings.DifficultySettings.CODEC, this.settings.difficultySettings()); // Paper - diff on change - PaperLevelOverrides.createFromRawLevelData
        """);
        if (source.version().equals("26.3")) {
            source.insert("after PrimaryLevelData/setTagData(CompoundTag, UUID)/call dataConfiguration", """
                    tag.putString("Bukkit.Version", org.bukkit.Bukkit.getName() + "/" + org.bukkit.Bukkit.getVersion() + "/" + org.bukkit.Bukkit.getBukkitVersion()); // CraftBukkit
            """);
        } else {
            source.insert("after PrimaryLevelData/setTagData(CompoundTag, UUID)/call dataConfiguration", """
                    // Paper start - store the bukkit version in the level data
                    org.bukkit.Server server = org.bukkit.Bukkit.getServer(); // can be null during a crash immediately after startup
                    if (server != null) tag.putString("Bukkit.Version", server.getName() + "/" + server.getVersion() + "/" + server.getBukkitVersion());
                    // Paper end
            """);
        }
        source.insert("before PrimaryLevelData/SpecialWorldProperty", """
            // CraftBukkit start - Check if the name stored in NBT is the correct one
            public void checkName(String name) {
                if (!this.settings.levelName().equals(name)) {
                    this.settings = this.settings.withLevelName(name);
                }
            }
            // CraftBukkit end

        """);
    }
}
