package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CartographyTableMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CartographyTableMenu/<init>(int, Inventory, ContainerLevelAccess)/new SimpleContainer", "after CartographyTableMenu/<init>(int, Inventory, ContainerLevelAccess)/use SimpleContainer", """
                this.container = new SimpleContainer(this.createBlockHolder(context), 2) { // Paper - Add missing InventoryHolders
        """);
        source.replace("before CartographyTableMenu/<init>(int, Inventory, ContainerLevelAccess)/new ResultContainer", "after CartographyTableMenu/<init>(int, Inventory, ContainerLevelAccess)/use ResultContainer", """
                this.resultContainer = new ResultContainer(this.createBlockHolder(context)) { // Paper - Add missing InventoryHolders
        """);
        source.replace("head CartographyTableMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/setChanged()/block [2/2]", "after CartographyTableMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/setChanged()/use this [2/2]", """
                        // CartographyTableMenu.this.slotsChanged(this); // Paper - Add CatographyItemEvent - do not recompute results if the result slot changes - allows to set the result slot via api
        """);
        source.insert("tail CartographyTableMenu/slotsChanged(Container)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
    }
}
