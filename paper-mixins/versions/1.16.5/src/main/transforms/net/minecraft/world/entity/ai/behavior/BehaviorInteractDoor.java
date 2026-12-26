package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorInteractDoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BehaviorInteractDoor/a(WorldServer, EntityLiving, long)/block [3/5]", """
                        // CraftBukkit start - entities opening doors
                        org.bukkit.event.entity.EntityInteractEvent event = new org.bukkit.event.entity.EntityInteractEvent(entityliving.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(entityliving.world, blockposition));
                        entityliving.world.getServer().getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("head BehaviorInteractDoor/a(WorldServer, EntityLiving, long)/block [5/5]", """
                        // CraftBukkit start - entities opening doors
                        org.bukkit.event.entity.EntityInteractEvent event = new org.bukkit.event.entity.EntityInteractEvent(entityliving.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(entityliving.world, blockposition));
                        entityliving.world.getServer().getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("BehaviorInteractDoor/a(WorldServer, EntityLiving, BlockPosition)/call get", """
                return !behaviorcontroller.hasMemory(MemoryModuleType.MOBS) ? false : (behaviorcontroller.getMemory(MemoryModuleType.MOBS).get()).stream().filter((entityliving1) -> { // CraftBukkit - decompile error
        """);
        source.replace("BehaviorInteractDoor/c(WorldServer, EntityLiving, BlockPosition)/new_array", """
                    behaviorcontroller.setMemory(MemoryModuleType.DOORS_TO_CLOSE, Sets.newHashSet(new GlobalPos[]{globalpos})); // CraftBukkit - decompile error
        """);
    }
}
