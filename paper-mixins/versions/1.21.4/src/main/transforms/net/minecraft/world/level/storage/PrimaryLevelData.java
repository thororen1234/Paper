package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PrimaryLevelData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PrimaryLevelData/<init>(CompoundTag, boolean, BlockPos, float, long, long, int, int, int, boolean, int, boolean, boolean, boolean, WorldBorder.Settings, int, int, UUID, Set<String>, Set<String>, TimerQueue<MinecraftServer>, CompoundTag, EndDragonFight.Data, LevelSettings, WorldOptions, PrimaryLevelData.SpecialWorldProperty, Lifecycle)", """
            // CraftBukkit start - Add world and pdc
            public net.minecraft.core.Registry<net.minecraft.world.level.dimension.LevelStem> customDimensions;
            private net.minecraft.server.level.ServerLevel world;
            protected net.minecraft.nbt.Tag pdc;

            public void setWorld(net.minecraft.server.level.ServerLevel world) {
                if (this.world != null) {
                    return;
                }
                this.world = world;
                world.getWorld().readBukkitValues(this.pdc);
                this.pdc = null;
            }
            // CraftBukkit end

        """);
        source.replace("PrimaryLevelData/setTagData(RegistryAccess, CompoundTag, CompoundTag)/call encode", """
                WorldGenSettings.encode(dynamicOps, this.worldOptions, new net.minecraft.world.level.levelgen.WorldDimensions(this.customDimensions != null ? this.customDimensions : registry.lookupOrThrow(net.minecraft.core.registries.Registries.LEVEL_STEM))) // CraftBukkit
        """);
        source.insert("tail PrimaryLevelData/setTagData(RegistryAccess, CompoundTag, CompoundTag)", """
                nbt.putString("Bukkit.Version", org.bukkit.Bukkit.getName() + "/" + org.bukkit.Bukkit.getVersion() + "/" + org.bukkit.Bukkit.getBukkitVersion()); // CraftBukkit
                this.world.getWorld().storeBukkitValues(nbt); // CraftBukkit - add pdc
        """);
        source.insert("head PrimaryLevelData/setThundering(boolean)/block", """
                // Paper start - Add cause to Weather/ThunderChangeEvents
                this.setThundering(thundering, org.bukkit.event.weather.ThunderChangeEvent.Cause.UNKNOWN);
            }
            public void setThundering(boolean thundering, org.bukkit.event.weather.ThunderChangeEvent.Cause cause) {
                // Paper end - Add cause to Weather/ThunderChangeEvents
                // CraftBukkit start
                if (this.thundering == thundering) {
                    return;
                }

                org.bukkit.World world = org.bukkit.Bukkit.getWorld(this.getLevelName());
                if (world != null) {
                    org.bukkit.event.weather.ThunderChangeEvent thunder = new org.bukkit.event.weather.ThunderChangeEvent(world, thundering, cause); // Paper - Add cause to Weather/ThunderChangeEvents
                    org.bukkit.Bukkit.getServer().getPluginManager().callEvent(thunder);
                    if (thunder.isCancelled()) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("head PrimaryLevelData/setRaining(boolean)/block", """
                // Paper start - Add cause to Weather/ThunderChangeEvents
                this.setRaining(isRaining, org.bukkit.event.weather.WeatherChangeEvent.Cause.UNKNOWN);
            }

            public void setRaining(boolean isRaining, org.bukkit.event.weather.WeatherChangeEvent.Cause cause) {
                // Paper end - Add cause to Weather/ThunderChangeEvents
                // CraftBukkit start
                if (this.raining == isRaining) {
                    return;
                }

                org.bukkit.World world = org.bukkit.Bukkit.getWorld(this.getLevelName());
                if (world != null) {
                    org.bukkit.event.weather.WeatherChangeEvent weather = new org.bukkit.event.weather.WeatherChangeEvent(world, isRaining, cause); // Paper - Add cause to Weather/ThunderChangeEvents
                    org.bukkit.Bukkit.getServer().getPluginManager().callEvent(weather);
                    if (weather.isCancelled()) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("tail PrimaryLevelData/setDifficulty(Difficulty)", """
                // CraftBukkit start
                net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket packet = new net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket(this.getDifficulty(), this.isDifficultyLocked());
                for (net.minecraft.server.level.ServerPlayer player : (java.util.List<net.minecraft.server.level.ServerPlayer>) (java.util.List) this.world.players()) {
                    player.connection.send(packet);
                }
                // CraftBukkit end
        """);
        source.insert("before PrimaryLevelData/SpecialWorldProperty", """
            // CraftBukkit start - Check if the name stored in NBT is the correct one
            public void checkName(String name) {
                if (!this.settings.levelName.equals(name)) {
                    this.settings.levelName = name;
                }
            }
            // CraftBukkit end

        """);
    }
}
