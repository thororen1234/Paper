package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySilverfish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntitySilverfish/initPathfinder()/new_array", """
                this.targetSelector.a(1, (new PathfinderGoalHurtByTarget(this, new Class[0])).a(new Class[0])); // CraftBukkit - decompile error
        """);
        source.replace("EntitySilverfish/b(EntityTypes<EntitySilverfish>, GeneratorAccess, EnumMobSpawn, BlockPosition, Random)/equal_to", """
                    return !(entityhuman != null && !entityhuman.affectsSpawning) && entityhuman == null; // Paper - Affects Spawning API
        """);
        source.insert("after EntitySilverfish/PathfinderGoalSilverfishHideInBlock/c()/call h", """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.a, blockposition, BlockMonsterEggs.c(iblockdata.getBlock())).isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.insert("after EntitySilverfish/PathfinderGoalSilverfishWakeOthers/e()/instance_of", """
                                        // CraftBukkit start
                                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.silverfish, blockposition1, net.minecraft.world.level.block.Blocks.AIR.getBlockData()).isCancelled()) {
                                            continue;
                                        }
                                        // CraftBukkit end
        """);
    }
}
