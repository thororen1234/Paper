package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorInteractDoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BehaviorInteractDoor/a(WorldServer, List<BlockPosition>, Set<BlockPosition>, int, EntityLiving, BehaviorController<?>)/call setDoor", """
                        // CraftBukkit start - entities opening doors
                        org.bukkit.event.entity.EntityInteractEvent event = new org.bukkit.event.entity.EntityInteractEvent(entityliving.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(entityliving.world, blockposition));
                        entityliving.world.getServer().getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            return;
                        }
                        // CaftBukkit end
        """);
        source.replace("BehaviorInteractDoor/a(WorldServer, List<BlockPosition>, Set<BlockPosition>, int, EntityLiving, BehaviorController<?>)/new_array", """
                            behaviorcontroller.setMemory(MemoryModuleType.OPENED_DOORS, Sets.newHashSet(new GlobalPos[]{globalpos})); // CraftBukkit - decompile error
        """);
    }
}
