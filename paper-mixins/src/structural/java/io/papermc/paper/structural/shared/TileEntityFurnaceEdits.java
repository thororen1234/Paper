package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class TileEntityFurnaceEdits {

    private TileEntityFurnaceEdits() {
    }

    public static void fireSmeltEvent(final Source source, final String location) {
        source.insert(location, """
                    // CraftBukkit start - fire FurnaceSmeltEvent
                    CraftItemStack source = CraftItemStack.asCraftMirror(itemstack);
                    org.bukkit.inventory.ItemStack result = CraftItemStack.asBukkitCopy(itemstack1);

                    FurnaceSmeltEvent furnaceSmeltEvent = new FurnaceSmeltEvent(this.world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), source, result);
                    this.world.getServer().getPluginManager().callEvent(furnaceSmeltEvent);

                    if (furnaceSmeltEvent.isCancelled()) {
                        return;
                    }

                    result = furnaceSmeltEvent.getResult();
                    itemstack1 = CraftItemStack.asNMSCopy(result);

                    if (!itemstack1.isEmpty()) {
                        if (itemstack2.isEmpty()) {
                            this.items.set(2, itemstack1.cloneItemStack());
                        } else if (CraftItemStack.asCraftMirror(itemstack2).isSimilar(result)) {
                            itemstack2.add(itemstack1.getCount());
                        } else {
                            return;
                        }
                    }

                    /*
        """);
    }
}
