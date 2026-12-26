package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTripwire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapeCollision", """

        import org.bukkit.event.entity.EntityInteractEvent; // CraftBukkit
        """);
        source.insert("after BlockTripwire/a(IBlockData, World, BlockPosition, Entity)/world", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
        """);
        source.insert("after BlockTripwire/a(World, BlockPosition)/if [1/4]", """

                // CraftBukkit start - Call interact even when triggering connected tripwire
                if (flag != flag1 && flag1 && (Boolean)iblockdata.get(ATTACHED)) {
                    org.bukkit.World bworld = world.getWorld();
                    org.bukkit.plugin.PluginManager manager = world.getServer().getPluginManager();
                    org.bukkit.block.Block block = bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    boolean allowed = false;

                    // If all of the events are cancelled block the tripwire trigger, else allow
                    for (Object object : list) {
                        if (object != null) {
                            org.bukkit.event.Cancellable cancellable;

                            if (object instanceof EntityHuman) {
                                cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((EntityHuman) object, org.bukkit.event.block.Action.PHYSICAL, blockposition, null, null, null);
                            } else if (object instanceof Entity) {
                                cancellable = new EntityInteractEvent(((Entity) object).getBukkitEntity(), block);
                                manager.callEvent((EntityInteractEvent) cancellable);
                            } else {
                                continue;
                            }

                            if (!cancellable.isCancelled()) {
                                allowed = true;
                                break;
                            }
                        }
                    }

                    if (!allowed) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
    }
}
