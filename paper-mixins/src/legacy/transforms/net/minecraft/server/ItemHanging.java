package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemHanging implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.entity.Player;
        import org.bukkit.event.hanging.HangingPlaceEvent;
        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.12.2 {
            "before ItemHanging/a(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/call p",
            //?} else if >= 1.11.2 {
            /*"before ItemHanging/a(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/call o",
            *///?} else {
            /*"before ItemHanging/a(ItemStack, EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/call o",
            *///?}
            """
                            // CraftBukkit start - fire HangingPlaceEvent
                            Player who = (entityhuman == null) ? null : (Player) entityhuman.getBukkitEntity();
                            org.bukkit.block.Block blockClicked = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                            org.bukkit.block.BlockFace blockFace = org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(enumdirection);

                            HangingPlaceEvent event = new HangingPlaceEvent((org.bukkit.entity.Hanging) entityhanging.getBukkitEntity(), who, blockClicked, blockFace);
                            world.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return EnumInteractionResult.FAIL;
                            }
                            // CraftBukkit end
        """);
    }
}
