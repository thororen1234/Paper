package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemMonsterEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemMonsterEgg/a(World, EntityHuman, ItemStack, Entity)/call getCompound", """
                        // Paper start - Filter out position and motion information
                        final NBTTagCompound entityTag = nbttagcompound.getCompound("EntityTag");
                        if (world.paperConfig.filterNBTFromSpawnEgg) {
                            entityTag.remove("Pos");
                            entityTag.remove("Motion");
                        }
                        nbttagcompound1.a(entityTag);
                        // Paper end
        """);
        //? if >= 1.11.2 {
        source.insert("after ItemMonsterEgg/a(World, MinecraftKey, double, double, double)/d0", """
                return spawnCreature(world, minecraftkey, d0, d1, d2, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG);
            }

            @Nullable
            public static Entity spawnCreature(World world, @Nullable MinecraftKey minecraftkey, double d0, double d1, double d2, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason) {
        """);
        source.replace("after ItemMonsterEgg/a(World, MinecraftKey, double, double, double)/call prepare", "tail ItemMonsterEgg/a(World, MinecraftKey, double, double, double)/block [4/5]",
        //?} else {
        /*source.insert("after ItemMonsterEgg/a(World, String, double, double, double)/s", """
                return spawnCreature(world, s, d0, d1, d2, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG);
            }

            public static Entity spawnCreature(World world, String s, double d0, double d1, double d2, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason) {
        """);
        source.replace("after ItemMonsterEgg/a(World, String, double, double, double)/call prepare", "tail ItemMonsterEgg/a(World, String, double, double, double)/block [4/5]",
        *///?}
            """
                            // CraftBukkit start - don't return an entity when CreatureSpawnEvent is canceled
                            if (!world.addEntity(entity, spawnReason)) {
                                entity = null;
                            } else {
                                entityinsentient.D();
                            }
                            // CraftBukkit end
        """);
    }
}
