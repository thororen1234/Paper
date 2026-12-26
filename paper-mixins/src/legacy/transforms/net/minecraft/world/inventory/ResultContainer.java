package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResultContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ResultContainer/getOwner()", "tail ResultContainer/getOwner()", """
                // Paper start - Add missing InventoryHolders
                if (this.holder == null && this.holderCreator != null) {
                    this.holder = this.holderCreator.get();
                }
                return this.holder; // Result slots don't get an owner
                // Paper end - Add missing InventoryHolders
        """);
        source.replace("after ResultContainer/getLocation()", "before ResultContainer/<init>()", """
            // CraftBukkit end
            // Paper start - Add missing InventoryHolders
            private @Nullable java.util.function.Supplier<? extends org.bukkit.inventory.InventoryHolder> holderCreator;
            private @Nullable org.bukkit.inventory.InventoryHolder holder;
            public ResultContainer(java.util.function.Supplier<? extends org.bukkit.inventory.InventoryHolder> holderCreator) {
                this();
                this.holderCreator = holderCreator;
            }
            // Paper end - Add missing InventoryHolders

        """);
    }
}
