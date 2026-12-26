package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTypes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access UUID", """
        import java.util.Set; // Paper
        import java.util.Map; // Paper
        """);
        source.replace("before EntityTypes/a(String, EntityTypes.a<T>)", "head EntityTypes/a(String, EntityTypes.a<T>)", """
            private static <T extends Entity> EntityTypes<T> a(String s, EntityTypes.a entitytypes_a) { // CraftBukkit - decompile error
        """);
        source.insert("before EntityTypes/spawnCreature(World, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, EnumMobSpawn, boolean, boolean)/t0", """
                // CraftBukkit start
                return this.spawnCreature(world, nbttagcompound, ichatbasecomponent, entityhuman, blockposition, enummobspawn, flag, flag1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG);
            }

            @Nullable
            public T spawnCreature(World world, @Nullable NBTTagCompound nbttagcompound, @Nullable IChatBaseComponent ichatbasecomponent, @Nullable EntityHuman entityhuman, BlockPosition blockposition, EnumMobSpawn enummobspawn, boolean flag, boolean flag1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason) {
        """);
        source.replace("before EntityTypes/spawnCreature(World, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, EnumMobSpawn, boolean, boolean)/call addEntity", "tail EntityTypes/spawnCreature(World, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, EnumMobSpawn, boolean, boolean)", """
                return world.addEntity(t0, spawnReason) ? t0 : null; // Don't return an entity when CreatureSpawnEvent is canceled
                // CraftBukkit end
        """);
        //? if >= 1.15.2 {
        source.replace("EntityTypes/createCreature(World, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, EnumMobSpawn, boolean, boolean)/use entityhuman", """
                    try { a(world, entityhuman, t0, nbttagcompound); } catch (Throwable t) { LOGGER.warn("Error loading spawn egg NBT", t); } // CraftBukkit - SPIGOT-5665
        """);
        //?}
        source.insert("before EntityTypes/a()", """
            public boolean isPersistable() { return a(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTypes/e()", """
            public EnumCreatureType getEnumCreatureType() { return this.e(); } // Paper - OBFHELPER
        """);
        source.replace("before EntityTypes/a(World)", "head EntityTypes/a(World)/block", """
            public T create(World world) { return this.a(world); } // Paper - OBFHELPER
            @Nullable public T a(World world) { // Paper - OBFHELPER
        """);
        source.replace("before EntityTypes/a(NBTTagCompound, World, Function<Entity, Entity>)/use Object", "tail EntityTypes/a(NBTTagCompound, World, Function<Entity, Entity>)", """
                }).orElse(null); // CraftBukkit - decompile error
        """);
        source.replace("head EntityTypes/getUpdateInterval()", "tail EntityTypes/getUpdateInterval()", """
                // CraftBukkit - SPIGOT-3729: track area effect clouds
                return this != EntityTypes.PLAYER && this != EntityTypes.EVOKER_FANGS ? (this == EntityTypes.EYE_OF_ENDER ? 4 : (this == EntityTypes.FISHING_BOBBER ? 5 : (this != EntityTypes.SMALL_FIREBALL && this != EntityTypes.DRAGON_FIREBALL && this != EntityTypes.FIREBALL && this != EntityTypes.WITHER_SKULL && this != EntityTypes.SNOWBALL && this != EntityTypes.LLAMA_SPIT && this != EntityTypes.ENDER_PEARL && this != EntityTypes.EGG && this != EntityTypes.POTION && this != EntityTypes.EXPERIENCE_BOTTLE && this != EntityTypes.FIREWORK_ROCKET && this != EntityTypes.TNT ? (this != EntityTypes.ARROW && this != EntityTypes.SPECTRAL_ARROW && this != EntityTypes.TRIDENT && this != EntityTypes.ITEM && this != EntityTypes.FALLING_BLOCK && this != EntityTypes.EXPERIENCE_ORB ? (this != EntityTypes.ITEM_FRAME && this != EntityTypes.LEASH_KNOT && this != EntityTypes.PAINTING && this != EntityTypes.END_CRYSTAL ? 3 : Integer.MAX_VALUE) : 20) : 10))) : 2;
        """);
        source.replace("before EntityTypes/a/a(EntityTypes.b<T>, EnumCreatureType)", "head EntityTypes/a/a(EntityTypes.b<T>, EnumCreatureType)", """
                public static <T extends Entity> EntityTypes.a<T> a(EntityTypes.b entitytypes_b, EnumCreatureType enumcreaturetype) { // CraftBukkit - decompile error
        """);
        source.insert("tail EntityTypes", """

            // Paper start
            public static Set<MinecraftKey> getEntityNameList() {
                return IRegistry.ENTITY_TYPE.keySet();
            }
            // Paper end
        """);
    }
}
