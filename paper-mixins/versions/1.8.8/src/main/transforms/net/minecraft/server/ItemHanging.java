package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemHanging implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.entity.Player;
        import org.bukkit.event.hanging.HangingPlaceEvent;
        import org.bukkit.event.painting.PaintingPlaceEvent;
        // CraftBukkit end
        """);
        source.insert("before ItemHanging/interactWith(ItemStack, EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/call addEntity", """
                                // CraftBukkit start - fire HangingPlaceEvent
                                Player who = (entityhuman == null) ? null : (Player) entityhuman.getBukkitEntity();
                                org.bukkit.block.Block blockClicked = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                                org.bukkit.block.BlockFace blockFace = org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(enumdirection);

                                HangingPlaceEvent event = new HangingPlaceEvent((org.bukkit.entity.Hanging) entityhanging.getBukkitEntity(), who, blockClicked, blockFace);
                                world.getServer().getPluginManager().callEvent(event);

                                PaintingPlaceEvent paintingEvent = null;
                                if (entityhanging instanceof EntityPainting) {
                                    // Fire old painting event until it can be removed
                                    paintingEvent = new PaintingPlaceEvent((org.bukkit.entity.Painting) entityhanging.getBukkitEntity(), who, blockClicked, blockFace);
                                    paintingEvent.setCancelled(event.isCancelled());
                                    world.getServer().getPluginManager().callEvent(paintingEvent);
                                }

                                if (event.isCancelled() || (paintingEvent != null && paintingEvent.isCancelled())) {
                                    return false;
                                }
                                // CraftBukkit end
        """);
    }
}
