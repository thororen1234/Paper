package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerEnderChestContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PlayerEnderChestContainer/activeChest", """
            // CraftBukkit start
            private final Player owner;
        """);
        source.replace("before PlayerEnderChestContainer/<init>()", "after PlayerEnderChestContainer/<init>()/modifiers", """
            public org.bukkit.inventory.InventoryHolder getBukkitOwner() {
                return this.owner.getBukkitEntity();
            }

            @Override
            public org.bukkit.Location getLocation() {
                return this.activeChest != null ? org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.activeChest.getBlockPos(), this.activeChest.getLevel().getWorld()) : null;
            }

            public PlayerEnderChestContainer(Player owner) {
        """);
        source.insert("tail PlayerEnderChestContainer/<init>()", """
                this.owner = owner;
                // CraftBukkit end
        """);
    }
}
