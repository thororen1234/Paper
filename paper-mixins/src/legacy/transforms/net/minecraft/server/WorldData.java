package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.9.4 {
            "after use javax",
            //?} else {
            /*"after use java",
            *///?}
            """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.event.weather.ThunderChangeEvent;
        import org.bukkit.event.weather.WeatherChangeEvent;
        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.9.4 {
            "after WorldData/O",
            //?} else {
            /*"after WorldData/K",
            *///?}
            """
            public WorldServer world; // CraftBukkit
        """);
        source.insert("head WorldData/setThundering(boolean)", """
                // CraftBukkit start
                org.bukkit.World world = Bukkit.getWorld(getName());
                if (world != null) {
                    ThunderChangeEvent thunder = new ThunderChangeEvent(world, flag);
                    Bukkit.getServer().getPluginManager().callEvent(thunder);
                    if (thunder.isCancelled()) {
                        return;
                    }

                    setThunderDuration(0); // Will force a time reset
                }
                // CraftBukkit end
        """);
        source.insert("head WorldData/setStorm(boolean)", """
                // CraftBukkit start
                org.bukkit.World world = Bukkit.getWorld(getName());
                if (world != null) {
                    WeatherChangeEvent weather = new WeatherChangeEvent(world, flag);
                    Bukkit.getServer().getPluginManager().callEvent(weather);
                    if (weather.isCancelled()) {
                        return;
                    }

                    setWeatherDuration(0); // Will force a time reset
                }
                // CraftBukkit end
        """);
        source.insert("tail WorldData/setDifficulty(EnumDifficulty)", """
                // CraftBukkit start
                PacketPlayOutServerDifficulty packet = new PacketPlayOutServerDifficulty(this.getDifficulty(), this.isDifficultyLocked());
                for (EntityPlayer player : (java.util.List<EntityPlayer>) (java.util.List) world.players) {
                    player.playerConnection.sendPacket(packet);
                }
                // CraftBukkit end
        """);
        source.insert("tail WorldData",
        //? if >= 1.9.4 {
            """

            // CraftBukkit start - Check if the name stored in NBT is the correct one
            public void checkName( String name ) {
                if ( !this.levelName.equals( name ) ) {
                    this.levelName = name;
                }
            }
            // CraftBukkit end
        """);
        //?} else {
        /*    """

            // CraftBukkit start - Check if the name stored in NBT is the correct one
            public void checkName( String name ) {
                if ( !this.n.equals( name ) ) {
                    this.n = name;
                }
            }
            // CraftBukkit end
        """);
        *///?}
    }
}
