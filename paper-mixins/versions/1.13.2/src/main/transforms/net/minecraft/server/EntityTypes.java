package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTypes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Type", """

        import java.util.List; // Paper
        import java.util.Map;
        import java.util.Set;
        """);
        source.replace("before EntityTypes/a(String, EntityTypes.a<T>)/type_cast", "before EntityTypes/a(String, EntityTypes.a<T>)/return", """
                // Paper start
                if (clsToKeyMap == null ) clsToKeyMap = new java.util.HashMap<>();
                if (clsToTypeMap == null ) clsToTypeMap = new java.util.HashMap<>();

                MinecraftKey key = new MinecraftKey(s);
                Class<? extends T> entityClass = entitytypes_a.getEntityClass();
                IRegistry.ENTITY_TYPE.a(new MinecraftKey(s), entitytypes); // CraftBukkit - decompile error
                clsToKeyMap.put(entityClass, key);
                clsToTypeMap.put(entityClass, org.bukkit.entity.EntityType.fromName(s));
        """);
        source.insert("after EntityTypes/a(String, EntityTypes.a<T>)", """
            public static Map<Class<? extends Entity>, MinecraftKey> clsToKeyMap;
            public static Map<Class<? extends Entity>, org.bukkit.entity.EntityType> clsToTypeMap;
            // Paper end
        """);
        source.insert("before EntityTypes/a(World, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, boolean, boolean)/t0", """
                // CraftBukkit start
                return spawnCreature(world, nbttagcompound, ichatbasecomponent, entityhuman, blockposition, flag, flag1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG);
            }

            @Nullable
            public T spawnCreature(World world, @Nullable NBTTagCompound nbttagcompound, @Nullable IChatBaseComponent ichatbasecomponent, @Nullable EntityHuman entityhuman, BlockPosition blockposition, boolean flag, boolean flag1, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason) {
        """);
        source.replace("before EntityTypes/a(World, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, boolean, boolean)/call addEntity", "tail EntityTypes/a(World, NBTTagCompound, IChatBaseComponent, EntityHuman, BlockPosition, boolean, boolean)", """
                return world.addEntity(t0, spawnReason) ? t0 : null; // Don't return an entity when CreatureSpawnEvent is canceled
                // CraftBukkit end
        """);
        source.replace("EntityTypes/a(IWorldReader, BlockPosition, boolean, AxisAlignedBB)/stream", """
                List<VoxelShape> shapes = iworldreader.b_list(null, axisalignedbb1); // Paper - Use list impl
        """);
        source.replace("before EntityTypes/a(IWorldReader, BlockPosition, boolean, AxisAlignedBB)/plus", "tail EntityTypes/a(IWorldReader, BlockPosition, boolean, AxisAlignedBB)", """
                return 1.0D + VoxelShapes.a(EnumDirection.EnumAxis.Y, axisalignedbb, shapes, flag ? -2.0D : -1.0D); // Paper - Use list impl
        """);
        source.insert("before EntityTypes/a()", """
            public boolean isPersistable() { return a(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTypes/a(World)", """
            @Nullable public T create(World world) { return a(world); } // Paper - OBFHELPER
        """);
        source.replace("head EntityTypes/a(World)/block", "tail EntityTypes/a(World)", """
                return this.aT.apply(world); // CraftBukkit - decompile error
        """);
        source.replace("EntityTypes/a/a", """
                private final Class<? extends T> a; public Class<? extends T> getEntityClass() { return a; } // Paper - OBFHELPER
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
