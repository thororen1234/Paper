package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemHanging implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access World", """

        // CraftBukkit start
        import org.bukkit.entity.Player;
        import org.bukkit.event.hanging.HangingPlaceEvent;
        // CraftBukkit end
        """);
        source.insert("before ItemHanging/a(ItemActionContext)/call playPlaceSound", """
                            // CraftBukkit start - fire HangingPlaceEvent
                            Player who = (itemactioncontext.getEntity() == null) ? null : (Player) itemactioncontext.getEntity().getBukkitEntity();
                            org.bukkit.block.Block blockClicked = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                            org.bukkit.block.BlockFace blockFace = org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(enumdirection);

                            HangingPlaceEvent event = new HangingPlaceEvent((org.bukkit.entity.Hanging) ((EntityHanging) object).getBukkitEntity(), who, blockClicked, blockFace);
                            world.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return EnumInteractionResult.FAIL;
                            }
                            // CraftBukkit end
        """);
    }
}
