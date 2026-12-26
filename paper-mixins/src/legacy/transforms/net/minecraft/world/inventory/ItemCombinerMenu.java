package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemCombinerMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemCombinerMenu/resultSlots", """
            protected final ResultContainer resultSlots; // Paper - Add missing InventoryHolders; delay field init
        """);
        source.insert("after ItemCombinerMenu/<init>(MenuType<?>, int, Inventory, ContainerLevelAccess)/use context", """
                this.resultSlots = new ResultContainer(this.createBlockHolder(this.access)); // Paper - Add missing InventoryHolders; delay field init
        """);
        source.replace("head ItemCombinerMenu/createContainer(int)", "head ItemCombinerMenu/createContainer(int)/anonymous", """
                return new SimpleContainer(this.createBlockHolder(this.access), size) { // Paper - Add missing InventoryHolders
        """);
        source.insert("after ItemCombinerMenu/slotsChanged(Container)/call createResult", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, this instanceof SmithingMenu ? 3 : 2); // Paper - Add PrepareResultEvent
        """);
    }
}
