package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerBrewingStand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.14.4 {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryBrewer;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.insert("before ContainerBrewingStand/<init>(int, PlayerInventory)",
        //?} else if >= 1.12.2 {
        /*source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryBrewer;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.insert("before ContainerBrewingStand/<init>(PlayerInventory, IInventory)",
        *///?} else {
        /*source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryBrewer;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.insert("before ContainerBrewingStand/<init>(PlayerInventory, IInventory)",
        *///?}
            """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end

        """);
        source.insert(
            //? if >= 1.14.4 {
            "after ContainerBrewingStand/<init>(int, PlayerInventory, IInventory, IContainerProperties)/call super",
            //?} else {
            /*"head ContainerBrewingStand/<init>(PlayerInventory, IInventory)",
            *///?}
            """
                player = playerinventory; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.14.4 {
            "head ContainerBrewingStand/canUse(EntityHuman)/block",
            //?} else if >= 1.12.2 {
            /*"head ContainerBrewingStand/canUse(EntityHuman)",
            *///?} else {
            /*"head ContainerBrewingStand/a(EntityHuman)",
            *///?}
            """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("tail ContainerBrewingStand", """

            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryBrewer inventory = new CraftInventoryBrewer(this.brewingStand);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
