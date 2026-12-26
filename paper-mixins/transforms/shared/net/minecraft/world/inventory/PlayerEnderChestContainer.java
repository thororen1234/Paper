package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerEnderChestContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PlayerEnderChestContainer/annotation", """
            // CraftBukkit start
            private final Player owner;
        """);
        source.replace("PlayerEnderChestContainer/<init>()/modifiers", """
            @Override
            public org.bukkit.inventory.InventoryHolder getOwner() {
                return this.owner.getBukkitEntity();
            }

            @Override
            public org.bukkit.@Nullable Location getLocation() {
                return this.activeChest != null ? org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.activeChest.getBlockPos(), this.activeChest.getLevel()) : null;
            }

            public PlayerEnderChestContainer(Player owner) {
        """);
        source.insert("after PlayerEnderChestContainer/<init>()/call super", """
                this.owner = owner;
                // CraftBukkit end
        """);
    }
}
