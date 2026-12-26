package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerHopper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.12.2 {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        //?} else {
        /*source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        *///?}
        source.insert("before ContainerHopper/<init>(PlayerInventory, IInventory, EntityHuman)", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventory inventory = new CraftInventory(this.hopper);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end

        """);
        source.insert("before ContainerHopper/<init>(PlayerInventory, IInventory, EntityHuman)/call startOpen", """
                this.player = playerinventory; // CraftBukkit - save player
        """);
        source.insert(
            //? if >= 1.12.2 {
            "head ContainerHopper/canUse(EntityHuman)",
            //?} else {
            /*"head ContainerHopper/a(EntityHuman)",
            *///?}
            """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
