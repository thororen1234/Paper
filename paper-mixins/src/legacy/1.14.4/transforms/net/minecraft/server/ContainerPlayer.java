package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryCrafting;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.15.2 {
            "after ContainerPlayer/k", "before ContainerPlayer/i",
            //?} else {
            /*"after ContainerPlayer/e", "before ContainerPlayer/c",
            *///?}
            """
            // CraftBukkit start
            private final InventoryCrafting craftInventory;
            private final InventoryCraftResult resultInventory;
            // CraftBukkit end
        """);
        source.insert("after ContainerPlayer/owner", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        source.insert("before ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/new SlotResult", """
                // CraftBukkit start
                this.resultInventory = new InventoryCraftResult(); // CraftBukkit - moved to before InventoryCrafting construction
                this.craftInventory = new InventoryCrafting(this, 2, 2, playerinventory.player); // CraftBukkit - pass player
                this.craftInventory.resultInventory = this.resultInventory; // CraftBukkit - let InventoryCrafting know about its result slot
                this.player = playerinventory; // CraftBukkit - save player
                setTitle(new ChatMessage("container.crafting")); // SPIGOT-4722: Allocate title for player inventory
                // CraftBukkit end
        """);
        source.replace("head ContainerPlayer/a(IInventory)/block", "tail ContainerPlayer/a(IInventory)", """
                ContainerWorkbench.a(this.windowId, this.owner.world, this.owner, this.craftInventory, this.resultInventory, this); // CraftBukkit
        """);
        source.insert("tail ContainerPlayer", """

            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryCrafting inventory = new CraftInventoryCrafting(this.craftInventory, this.resultInventory);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
