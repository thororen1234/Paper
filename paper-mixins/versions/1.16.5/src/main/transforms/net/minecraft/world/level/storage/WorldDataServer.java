package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldDataServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldDataServer", """
        // CraftBukkit start
        import net.minecraft.network.protocol.game.PacketPlayOutServerDifficulty;
        import net.minecraft.server.level.EntityPlayer;
        import net.minecraft.server.level.WorldServer;
        import org.bukkit.Bukkit;
        import org.bukkit.event.weather.ThunderChangeEvent;
        import org.bukkit.event.weather.WeatherChangeEvent;
        // CraftBukkit end

        """);
        source.replace("WorldDataServer/b", """
            public WorldSettings b;
        """);
        source.insert("after WorldDataServer/E", """
            public WorldServer world; // CraftBukkit
        """);
        source.replace("WorldDataServer/a(Dynamic<NBTBase>, DataFixer, int, NBTTagCompound, WorldSettings, LevelVersion, GeneratorSettings, Lifecycle)/dynamic1", """
                // CraftBukkit - decompile error
                return new WorldDataServer(datafixer, i, nbttagcompound, dynamic.get("WasModded").asBoolean(false), dynamic.get("SpawnX").asInt(0), dynamic.get("SpawnY").asInt(0), dynamic.get("SpawnZ").asInt(0), dynamic.get("SpawnAngle").asFloat(0.0F), j, dynamic.get("DayTime").asLong(j), levelversion.a(), dynamic.get("clearWeatherTime").asInt(0), dynamic.get("rainTime").asInt(0), dynamic.get("raining").asBoolean(false), dynamic.get("thunderTime").asInt(0), dynamic.get("thundering").asBoolean(false), dynamic.get("initialized").asBoolean(true), dynamic.get("DifficultyLocked").asBoolean(false), WorldBorder.c.a(dynamic, WorldBorder.c), dynamic.get("WanderingTraderSpawnDelay").asInt(0), dynamic.get("WanderingTraderSpawnChance").asInt(0), (UUID) dynamic.get("WanderingTraderId").read(MinecraftSerializableUUID.a).result().orElse(null), (LinkedHashSet) dynamic.get("ServerBrands").asStream().flatMap((dynamic1) -> {
        """);
        source.replace("before WorldDataServer/a(IRegistryCustom, NBTTagCompound, NBTTagCompound)/dataresult", "before WorldDataServer/a(IRegistryCustom, NBTTagCompound, NBTTagCompound)/logger", """
                DataResult<NBTBase> dataresult = GeneratorSettings.a.encodeStart(registrywriteops, this.c); // CraftBukkit - decompile error
        """);
        source.insert("tail WorldDataServer/a(IRegistryCustom, NBTTagCompound, NBTTagCompound)", """
                nbttagcompound.setString("Bukkit.Version", Bukkit.getName() + "/" + Bukkit.getVersion() + "/" + Bukkit.getBukkitVersion()); // CraftBukkit
        """);
        source.insert("after WorldDataServer/setThundering(boolean)/flag", """
                // Paper start
                this.setThundering(flag, org.bukkit.event.weather.ThunderChangeEvent.Cause.UNKNOWN);
            }
            public void setThundering(boolean flag, org.bukkit.event.weather.ThunderChangeEvent.Cause cause) {
                // Paper end
                // CraftBukkit start
                if (this.thundering == flag) {
                    return;
                }

                org.bukkit.World world = Bukkit.getWorld(getName());
                if (world != null) {
                    ThunderChangeEvent thunder = new ThunderChangeEvent(world, flag, cause); // Paper
                    Bukkit.getServer().getPluginManager().callEvent(thunder);
                    if (thunder.isCancelled()) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("after WorldDataServer/setStorm(boolean)/flag", """
                // Paper start
                this.setStorm(flag, org.bukkit.event.weather.WeatherChangeEvent.Cause.UNKNOWN);
            }

            public void setStorm(boolean flag, org.bukkit.event.weather.WeatherChangeEvent.Cause cause) {
                // Paper end
                // CraftBukkit start
                if (this.raining == flag) {
                    return;
                }

                org.bukkit.World world = Bukkit.getWorld(getName());
                if (world != null) {
                    WeatherChangeEvent weather = new WeatherChangeEvent(world, flag, cause); // Paper
                    Bukkit.getServer().getPluginManager().callEvent(weather);
                    if (weather.isCancelled()) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("tail WorldDataServer/setDifficulty(EnumDifficulty)", """
                // CraftBukkit start
                PacketPlayOutServerDifficulty packet = new PacketPlayOutServerDifficulty(this.getDifficulty(), this.isDifficultyLocked());
                for (EntityPlayer player : (java.util.List<EntityPlayer>) (java.util.List) world.getPlayers()) {
                    player.playerConnection.sendPacket(packet);
                }
                // CraftBukkit end
        """);
        source.insert("tail WorldDataServer", """

            // CraftBukkit start - Check if the name stored in NBT is the correct one
            public void checkName(String name) {
                if (!this.b.levelName.equals(name)) {
                    this.b.levelName = name;
                }
            }
            // CraftBukkit end
        """);
    }
}
