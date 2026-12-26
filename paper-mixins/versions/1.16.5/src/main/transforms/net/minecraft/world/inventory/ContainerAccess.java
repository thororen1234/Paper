package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerAccess/a", """
            // CraftBukkit start
            default World getWorld() {
                throw new UnsupportedOperationException("Not supported yet.");
            }

            default BlockPosition getPosition() {
                throw new UnsupportedOperationException("Not supported yet.");
            }

            default org.bukkit.Location getLocation() {
                return new org.bukkit.Location(getWorld().getWorld(), getPosition().getX(), getPosition().getY(), getPosition().getZ());
            }
            // CraftBukkit end

        """);
        source.insert("head ContainerAccess/at(World, BlockPosition)/anonymous", """
                    // CraftBukkit start
                    @Override
                    public World getWorld() {
                        return world;
                    }

                    @Override
                    public BlockPosition getPosition() {
                        return blockposition;
                    }
                    // CraftBukkit end

        """);
    }
}
