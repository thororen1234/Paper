package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Containers implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access core", """

        // CraftBukkit start
        import net.minecraft.world.entity.player.PlayerInventory;
        // CraftBukkit end
        """);
        source.replace("after Containers/i", "tail Containers/block", """
                return new ContainerLectern(i, playerinventory); // CraftBukkit
        """);
        source.replace("head Containers/a(String, Containers.Supplier<T>)", "tail Containers/a(String, Containers.Supplier<T>)", """
                return (Containers) IRegistry.a(IRegistry.MENU, s, (new Containers<>(containers_supplier))); // CraftBukkit - decompile error
        """);
        source.replace("tail Containers/Supplier", "tail Containers", """
            // CraftBukkit start
            interface Supplier<T extends Container> {

                T supply(int id, PlayerInventory playerinventory);
            }
            // CraftBukkit end
        """);
    }
}
