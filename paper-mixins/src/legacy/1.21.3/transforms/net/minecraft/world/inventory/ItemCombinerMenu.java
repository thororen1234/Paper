package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemCombinerMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemCombinerMenu/anonymous", """
            protected final ResultContainer resultSlots; // Paper - Add missing InventoryHolders; delay field init
        """);
        source.insert("before ItemCombinerMenu/<init>(MenuType<?>, int, Inventory, ContainerLevelAccess, ItemCombinerMenuSlotDefinition)/access player", """
                // Paper start - Add missing InventoryHolders; delay field init
                this.resultSlots = new ResultContainer(this.createBlockHolder(this.access)) {
                    @Override
                    public void setChanged() {
                        ItemCombinerMenu.this.slotsChanged(this);
                    }
                };
                // Paper end - Add missing InventoryHolders; delay field init
        """);
        source.replace("head ItemCombinerMenu/createContainer(int)", "after ItemCombinerMenu/createContainer(int)/use size", """
                return new SimpleContainer(this.createBlockHolder(this.access), size) {
        """);
        source.insert("after ItemCombinerMenu/slotsChanged(Container)/call createResult", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, this instanceof SmithingMenu ? 3 : 2); // Paper - Add PrepareResultEvent
        """);
        //? if >= 1.21.4 {
        source.insert("head ItemCombinerMenu/stillValid(Player)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        //?}
    }
}
