package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class ContainerEnchantTableEdits {

    private ContainerEnchantTableEdits() {
    }

    public static void addBukkitView(final Source source) {
        source.insert("tail ContainerEnchantTable", """

            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryEnchanting inventory = new CraftInventoryEnchanting(this.enchantSlots);
                bukkitEntity = new CraftInventoryView(this.player, inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
