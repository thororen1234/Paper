package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrafterMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CrafterMenu/container", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.CraftCrafterView bukkitEntity = null;

            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftCrafterView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryCrafter inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryCrafter(this.container, this.resultContainer);
                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.view.CraftCrafterView(this.player.getBukkitEntity(), inventory, this);
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("head CrafterMenu/stillValid(Player)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
