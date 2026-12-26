package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerLevelAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ContainerLevelAccess/anonymous", """
                // Paper start - fix menus with empty level accesses
                @Override
                public org.bukkit.Location getLocation() {
                    return null;
                }
                // Paper end - fix menus with empty level accesses
        """);
        source.insert("tail ContainerLevelAccess/create(Level, BlockPos)/anonymous", """
                    // CraftBukkit start
                    @Override
                    public Level getWorld() {
                        return level;
                    }

                    @Override
                    public BlockPos getPosition() {
                        return pos;
                    }
                    // CraftBukkit end
                    // Paper start - Add missing InventoryHolders
                    @Override
                    public boolean isBlock() {
                        return true;
                    }
                    // Paper end - Add missing InventoryHolders
        """);
        source.insert("tail ContainerLevelAccess", """
            // CraftBukkit start
            default Level getWorld() {
                throw new UnsupportedOperationException("Not supported yet.");
            }

            default BlockPos getPosition() {
                throw new UnsupportedOperationException("Not supported yet.");
            }

            default org.bukkit.Location getLocation() {
                return new org.bukkit.Location(this.getWorld().getWorld(), this.getPosition().getX(), this.getPosition().getY(), this.getPosition().getZ());
            }
            // CraftBukkit end
            // Paper start - Add missing InventoryHolders
            default boolean isBlock() {
                return false;
            }

            default org.bukkit.inventory.@org.jetbrains.annotations.Nullable BlockInventoryHolder createBlockHolder(AbstractContainerMenu menu) {
                if (!this.isBlock()) {
                    return null;
                }
                return new org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder(this, menu.getBukkitView().getTopInventory());
            }
            // Paper end - Add missing InventoryHolders
        """);
    }
}
