package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.event.weather.ThunderChangeEvent;
        import org.bukkit.event.weather.WeatherChangeEvent;
        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.15.2 {
            "after WorldData/aa",
            //?} else {
            /*"after WorldData/Y",
            *///?}
            """
            public WorldServer world; // CraftBukkit
        """);
        source.replace("WorldData/<init>(NBTTagCompound, DataFixer, int, NBTTagCompound)/access e", """
                this.e = com.destroystokyo.paper.PaperConfig.seedOverride.getOrDefault(nbttagcompound.getString("LevelName"), nbttagcompound.getLong("RandomSeed")); // Paper
        """);
        source.insert("tail WorldData/a(NBTTagCompound, NBTTagCompound)", """
                nbttagcompound.setString("Bukkit.Version", Bukkit.getName() + "/" + Bukkit.getVersion() + "/" + Bukkit.getBukkitVersion()); // CraftBukkit
        """);
        source.insert("head WorldData/setThundering(boolean)", """
                // CraftBukkit start
                if (this.thundering == flag) {
                    return;
                }

                org.bukkit.World world = Bukkit.getWorld(getName());
                if (world != null) {
                    ThunderChangeEvent thunder = new ThunderChangeEvent(world, flag);
                    Bukkit.getServer().getPluginManager().callEvent(thunder);
                    if (thunder.isCancelled()) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("head WorldData/setStorm(boolean)", """
                // CraftBukkit start
                if (this.raining == flag) {
                    return;
                }

                org.bukkit.World world = Bukkit.getWorld(getName());
                if (world != null) {
                    WeatherChangeEvent weather = new WeatherChangeEvent(world, flag);
                    Bukkit.getServer().getPluginManager().callEvent(weather);
                    if (weather.isCancelled()) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("tail WorldData/setDifficulty(EnumDifficulty)", """
                // CraftBukkit start
                PacketPlayOutServerDifficulty packet = new PacketPlayOutServerDifficulty(this.getDifficulty(), this.isDifficultyLocked());
                for (EntityPlayer player : (java.util.List<EntityPlayer>) (java.util.List) world.getPlayers()) {
                    player.playerConnection.sendPacket(packet);
                }
                // CraftBukkit end
        """);
        source.insert("tail WorldData",
        //? if >= 1.15.2 {
            """

            // CraftBukkit start - Check if the name stored in NBT is the correct one
            public void checkName(String name) {
                if (!this.levelName.equals(name)) {
                    this.levelName = name;
                }
            }
            // CraftBukkit end
        """);
        //?} else {
        /*    """

            // CraftBukkit start - Check if the name stored in NBT is the correct one
            public void checkName( String name ) {
                if ( !this.levelName.equals( name ) ) {
                    this.levelName = name;
                }
            }
            // CraftBukkit end
        """);
        *///?}
    }
}
