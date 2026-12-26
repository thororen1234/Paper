package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTypes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access UUID", """
        import java.util.Set; // Paper
        import java.util.Map; // Paper
        """);
        source.insert("after access resources", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("after EntityTypes/LOGGER", "before EntityTypes/ARMOR_STAND", """
            public static final EntityTypes<EntityAreaEffectCloud> AREA_EFFECT_CLOUD = a("area_effect_cloud", EntityTypes.Builder.a(EntityAreaEffectCloud::new, EnumCreatureType.MISC).c().a(6.0F, 0.5F).trackingRange(10).updateInterval(10)); // CraftBukkit - SPIGOT-3729: track area effect clouds
        """);
        source.replace("before EntityTypes/a(String, EntityTypes.Builder<T>)", "head EntityTypes/a(String, EntityTypes.Builder<T>)", """
            private static <T extends Entity> EntityTypes<T> a(String s, EntityTypes.Builder entitytypes_builder) { // CraftBukkit - decompile error
        """);
        source.insert("before EntityTypes/a(String)", """
            public static Optional<EntityTypes<?>> getByName(String name) { return a(name); } // Paper - OBFHELPER
        """);
        source.replace("before EntityTypes/<init>(EntityTypes.b<T>, EnumCreatureType, boolean, boolean, boolean, boolean, ImmutableSet<Block>, EntitySize, int, int)", "head EntityTypes/<init>(EntityTypes.b<T>, EnumCreatureType, boolean, boolean, boolean, boolean, ImmutableSet<Block>, EntitySize, int, int)", """
            public final String id;
            public EntityTypes(EntityTypes.b<T> entitytypes_b, EnumCreatureType enumcreaturetype, boolean flag, boolean flag1, boolean flag2, boolean flag3, ImmutableSet<Block> immutableset, EntitySize entitysize, int i, int j) { this(entitytypes_b, enumcreaturetype, flag, flag1, flag2, flag3, immutableset, entitysize, i, j, "custom"); } // Paper - old signature
            public EntityTypes(EntityTypes.b<T> entitytypes_b, EnumCreatureType enumcreaturetype, boolean flag, boolean flag1, boolean flag2, boolean flag3, ImmutableSet<Block> immutableset, EntitySize entitysize, int i, int j, String id) { // Paper - add id
        """);
        source.insert("tail EntityTypes/<init>(EntityTypes.b<T>, EnumCreatureType, boolean, boolean, boolean, boolean, ImmutableSet<Block>, EntitySize, int, int)", """

                // Paper start - timings
                this.id = id;
                this.tickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "tick");
                this.inactiveTickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "inactiveTick");
                this.passengerTickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "passengerTick");
                this.passengerInactiveTickTimer = co.aikar.timings.MinecraftTimings.getEntityTimings(id, "passengerInactiveTick");
                // Paper end
        """);
        source.insert("before EntityTypes/spawnCreature(WorldServer, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, EnumMobSpawn, boolean, boolean)/t0", """
                // CraftBukkit start
                return this.spawnCreature(worldserver, nbttagcompound, ichatbasecomponent, entityhuman, blockposition, enummobspawn, flag, flag1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG);
            }

            @Nullable
            public T spawnCreature(WorldServer worldserver, @Nullable NBTTagCompound nbttagcompound, @Nullable IChatBaseComponent ichatbasecomponent, @Nullable EntityHuman entityhuman, BlockPosition blockposition, EnumMobSpawn enummobspawn, boolean flag, boolean flag1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason) {
                // Paper start - add consumer to modify entity before spawn
                return this.spawnCreature(worldserver, nbttagcompound, ichatbasecomponent, entityhuman, blockposition, enummobspawn, flag, flag1, spawnReason, null);
            }
            @Nullable
            public T spawnCreature(WorldServer worldserver, @Nullable NBTTagCompound nbttagcompound, @Nullable IChatBaseComponent ichatbasecomponent, @Nullable EntityHuman entityhuman, BlockPosition blockposition, EnumMobSpawn enummobspawn, boolean flag, boolean flag1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason, @Nullable java.util.function.Consumer<T> op) {
                // Paper end
                // Paper start - Call PreCreatureSpawnEvent
                org.bukkit.entity.EntityType type = org.bukkit.entity.EntityType.fromName(EntityTypes.getName(this).getKey());
                if (type != null) {
                    com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent event;
                    event = new com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent(
                        MCUtil.toLocation(worldserver, blockposition),
                        type,
                        spawnReason
                    );
                    if (!event.callEvent()) {
                        return null;
                    }
                }
                // Paper end
        """);
        source.insert("after EntityTypes/spawnCreature(WorldServer, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, EnumMobSpawn, boolean, boolean)/t0", """
                if (t0 != null && op != null) op.accept(t0); // Paper
        """);
        source.replace("after EntityTypes/spawnCreature(WorldServer, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, EnumMobSpawn, boolean, boolean)/not_equal_to", "after EntityTypes/spawnCreature(WorldServer, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, EnumMobSpawn, boolean, boolean)/call addAllEntities", """
                    worldserver.addAllEntities(t0, spawnReason);
                    return !t0.dead ? t0 : null; // Don't return an entity when CreatureSpawnEvent is canceled
                    // CraftBukkit end
        """);
        source.replace("EntityTypes/createCreature(WorldServer, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, EnumMobSpawn, boolean, boolean)/use entityhuman", """
                    try { a((World) worldserver, entityhuman, t0, nbttagcompound); } catch (Throwable t) { LOGGER.warn("Error loading spawn egg NBT", t); } // CraftBukkit - SPIGOT-5665
        """);
        source.insert("before EntityTypes/a()", """
            public boolean isPersistable() { return a(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTypes/e()", """
            public final EnumCreatureType getEnumCreatureType() { return this.e(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTypes/f()", """
            public String getDescriptionId() { return f(); } // Paper - OBFHELPER
        """);
        source.replace("before EntityTypes/a(World)", "head EntityTypes/a(World)/block", """
            public T create(World world) { return this.a(world); } // Paper - OBFHELPER
            @Nullable public T a(World world) { // Paper - OBFHELPER
        """);
        source.replace("before EntityTypes/a(NBTTagCompound, World, Function<Entity, Entity>)/use Object", "tail EntityTypes/a(NBTTagCompound, World, Function<Entity, Entity>)", """
                }).orElse(null); // CraftBukkit - decompile error
        """);
        source.insert("before EntityTypes/isDeltaTracking()", """
            // Paper start - timings
            public final co.aikar.timings.Timing tickTimer;
            public final co.aikar.timings.Timing inactiveTickTimer;
            public final co.aikar.timings.Timing passengerTickTimer;
            public final co.aikar.timings.Timing passengerInactiveTickTimer;
            // Paper end
        """);
        source.replace("before EntityTypes/Builder/a(EntityTypes.b<T>, EnumCreatureType)", "head EntityTypes/Builder/a(EntityTypes.b<T>, EnumCreatureType)", """
                public static <T extends Entity> EntityTypes.Builder<T> a(EntityTypes.b entitytypes_b, EnumCreatureType enumcreaturetype) { // CraftBukkit - decompile error
        """);
        source.replace("before EntityTypes/Builder/a(String)/return", "tail EntityTypes/Builder/a(String)", """
                    return new EntityTypes<>(this.a, this.b, this.d, this.e, this.f, this.g, this.c, this.j, this.h, this.i, s); // Paper - add id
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
