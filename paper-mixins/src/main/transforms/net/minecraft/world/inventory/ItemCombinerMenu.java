package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemCombinerMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemCombinerMenu/anonymous", "    protected final ResultContainer resultSlots; // Paper - Add missing InventoryHolders; delay field init\n");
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
        if (source.version().equals("26.3")) {
            source.replace("before ItemCombinerMenu/createInputSlots(ItemCombinerMenuSlotDefinition)/call getSlots", "after ItemCombinerMenu/createInputSlots(ItemCombinerMenuSlotDefinition)/call x", """
                    for (final ItemCombinerMenuSlotDefinition.SlotDefinition slotDefinition : itemInputSlots.getSlots()) { // Paper - fix conflicting variable name
                        this.addSlot(new Slot(this.inputSlots, slotDefinition.slotIndex(), slotDefinition.x(), slotDefinition.y()) { // Paper - fix conflicting variable name
            """);
        } else {
            source.replace("before ItemCombinerMenu/createInputSlots(ItemCombinerMenuSlotDefinition)/call getSlots", "after ItemCombinerMenu/createInputSlots(ItemCombinerMenuSlotDefinition)/call x", """
                    for (final ItemCombinerMenuSlotDefinition.SlotDefinition slotDefinition : itemInputSlots.getSlots()) { // Paper - fix conflicting variable name
                        this.addSlot(new Slot(this.inputSlots, slotDefinition.slotIndex(), slotDefinition.x(), slotDefinition.y(), slotDefinition.section()) { // Paper - fix conflicting variable name
            """);
        }
        source.replace("ItemCombinerMenu/createInputSlots(ItemCombinerMenuSlotDefinition)/anonymous/mayPlace(ItemStack)/call test", """
                            return slotDefinition.mayPlace().test(itemStack); // Paper - fix conflicting variable name
        """);
        source.replace("ItemCombinerMenu/createContainer(int)/use size", """
                return new SimpleContainer(this.createBlockHolder(this.access), size) { // Paper - pass block holder
        """);
        source.insert("after ItemCombinerMenu/slotsChanged(Container)/call createResult", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, this instanceof SmithingMenu ? 3 : 2); // Paper - Add PrepareResultEvent
        """);
        source.insert("before ItemCombinerMenu/stillValid(Player)/call evaluate", "        if (!this.checkReachable) return true; // CraftBukkit\n");
    }
}
