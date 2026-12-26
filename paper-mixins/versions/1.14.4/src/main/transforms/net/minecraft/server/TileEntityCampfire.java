package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityCampfire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.block.BlockCookEvent;
        // CraftBukkit end
        """);
        source.insert("before TileEntityCampfire/h()/call getX", """
                            // CraftBukkit start - fire BlockCookEvent
                            CraftItemStack source = CraftItemStack.asCraftMirror(itemstack);
                            org.bukkit.inventory.ItemStack result = CraftItemStack.asBukkitCopy(itemstack1);

                            BlockCookEvent blockCookEvent = new BlockCookEvent(CraftBlock.at(this.world, this.position), source, result);
                            this.world.getServer().getPluginManager().callEvent(blockCookEvent);

                            if (blockCookEvent.isCancelled()) {
                                return;
                            }

                            result = blockCookEvent.getResult();
                            itemstack1 = CraftItemStack.asNMSCopy(result);
                            // CraftBukkit end
        """);
    }
}
