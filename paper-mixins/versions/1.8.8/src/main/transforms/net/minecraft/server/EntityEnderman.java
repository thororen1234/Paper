package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderman implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access UUID", """

        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTeleportEvent;
        // CraftBukkit end
        """);
        source.replace("before EntityEnderman/k(double, double, double)/call enderTeleportTo", "before EntityEnderman/k(double, double, double)/call isEmpty", """
                        // CraftBukkit start - Teleport event
                        // super.enderTeleportTo(this.locX, this.locY, this.locZ);
                        EntityTeleportEvent teleport = new EntityTeleportEvent(this.getBukkitEntity(), new Location(this.world.getWorld(), d3, d4, d5), new Location(this.world.getWorld(), this.locX, this.locY, this.locZ));
                        this.world.getServer().getPluginManager().callEvent(teleport);
                        if (teleport.isCancelled()) {
                            return false;
                        }

                        Location to = teleport.getTo();
                        this.enderTeleportTo(to.getX(), to.getY(), to.getZ());
                        // CraftBukkit end
        """);
        source.insert("after EntityEnderman/dropDeathLoot(boolean, int)/if", """

                // PaperSpigot start - Drop the block the entity is holding when it dies
                Item carriedItem = Item.getItemOf(getCarried().getBlock());
                if (carriedItem != null) {
                    this.a(carriedItem, 1);
                }
                // PaperSpigot end
        """);
        source.replace("after EntityEnderman/PathfinderGoalEndermanPickupBlock/e()/parenthesized", "after EntityEnderman/PathfinderGoalEndermanPickupBlock/e()/call getBlockData", """
                        // CraftBukkit start - Pickup event
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.enderman, this.enderman.world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()), org.bukkit.Material.AIR).isCancelled()) {
                            this.enderman.setCarried(iblockdata);
                            world.setTypeUpdate(blockposition, Blocks.AIR.getBlockData());
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/call a", """
                        // CraftBukkit start - Place event
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.a, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this.a.getCarried().getBlock(), this.a.getCarried().getBlock().toLegacyData(this.a.getCarried())).isCancelled()) {
        """);
        source.insert("after EntityEnderman/PathfinderGoalEndermanPlaceBlock/e()/call setCarried", """
                        }
                        // CraftBukkit end
        """);
    }
}
