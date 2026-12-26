package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class ServerPlayerEdits {

    private ServerPlayerEdits() {
    }

    public static void closeUnloadedInventory(final Source source) {
        source.insert("after ServerPlayer/closeContainer()", """
            // Paper start - special close for unloaded inventory
            @Override
            public void closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason reason) {
                // copied from above
                CraftEventFactory.handleInventoryCloseEvent(this, reason); // CraftBukkit
                // Paper end
                // copied from below
                this.connection.send(new ClientboundContainerClosePacket(this.containerMenu.containerId));
                this.containerMenu = this.inventoryMenu;
                // do not run close logic
            }
            // Paper end - special close for unloaded inventory
        """);
    }

    public static void processDeathInventory(final Source source) {
        source.insert("before ServerPlayer/die(DamageSource)", """
            // Paper start - process inventory
            private static void processKeep(org.bukkit.event.entity.PlayerDeathEvent event, NonNullList<ItemStack> inv) {
                List<org.bukkit.inventory.ItemStack> itemsToKeep = event.getItemsToKeep();
                if (inv == null) {
                    // remainder of items left in toKeep - plugin added stuff on death that wasn't in the initial loot?
                    if (!itemsToKeep.isEmpty()) {
                        for (org.bukkit.inventory.ItemStack itemStack : itemsToKeep) {
                            event.getEntity().getInventory().addItem(itemStack);
                        }
                    }

                    return;
                }

                for (int i = 0; i < inv.size(); ++i) {
                    ItemStack item = inv.get(i);
                    if (EnchantmentHelper.hasVanishingCurse(item) || itemsToKeep.isEmpty() || item.isEmpty()) {
                        inv.set(i, ItemStack.EMPTY);
                        continue;
                    }

                    final org.bukkit.inventory.ItemStack bukkitStack = item.getBukkitStack();
                    boolean keep = false;
                    final Iterator<org.bukkit.inventory.ItemStack> iterator = itemsToKeep.iterator();
                    while (iterator.hasNext()) {
                        final org.bukkit.inventory.ItemStack itemStack = iterator.next();
                        if (bukkitStack.equals(itemStack)) {
                            iterator.remove();
                            keep = true;
                            break;
                        }
                    }

                    if (!keep) {
                        inv.set(i, ItemStack.EMPTY);
                    }
                }
            }
            // Paper end

        """);
    }
}
