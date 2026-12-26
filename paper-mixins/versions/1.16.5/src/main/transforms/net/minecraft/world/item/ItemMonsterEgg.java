package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemMonsterEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ItemMonsterEgg/a(ItemActionContext)/use Blocks", "before ItemMonsterEgg/a(ItemActionContext)/tileentity", """
                    if (!world.paperConfig.disableMobSpawnerSpawnEggTransformation && iblockdata.a(Blocks.SPAWNER)) { // Paper
        """);
        source.replace("after ItemMonsterEgg/a(EntityHuman, EntityInsentient, EntityTypes<? extends EntityInsentient>, WorldServer, Vec3D, ItemStack)/call getX", "before ItemMonsterEgg/a(EntityHuman, EntityInsentient, EntityTypes<? extends EntityInsentient>, WorldServer, Vec3D, ItemStack)/call hasName", """
                            worldserver.addAllEntities((Entity) object, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SPAWNER_EGG); // CraftBukkit
        """);
        source.replace("ItemMonsterEgg/a(EntityHuman, EntityInsentient, EntityTypes<? extends EntityInsentient>, WorldServer, Vec3D, ItemStack)/call of", """
                            return Optional.of((EntityInsentient) object); // CraftBukkit - decompile error
        """);
    }
}
