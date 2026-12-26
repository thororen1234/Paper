package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GrindstoneMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/new ResultContainer", "after GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/use SimpleContainer",
            //?} else {
            /*"after GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/call super", "before GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/setChanged()",
            *///?}
            """
                this.resultSlots = new ResultContainer(this.createBlockHolder(context)); // Paper - Add missing InventoryHolders
                this.repairSlots = new SimpleContainer(this.createBlockHolder(context), 2) { // Paper - Add missing InventoryHolders
        """);
        source.replace(
            //? if >= 1.21.3 {
            "GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/onTake(net.minecraft.world.entity.player.Player, ItemStack)/use Vec3",
            //?} else {
            /*"GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/onTake(net.minecraft.world.entity.player.Player, ItemStack)/type_cast",
            *///?}
            """
                                // Paper start - Fire BlockExpEvent on grindstone use
                                org.bukkit.event.block.BlockExpEvent event = new org.bukkit.event.block.BlockExpEvent(org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition), this.getExperienceAmount(world));
                                event.callEvent();
                                ExperienceOrb.award((ServerLevel) world, Vec3.atCenterOf(blockposition), event.getExpToDrop(), org.bukkit.entity.ExperienceOrb.SpawnReason.GRINDSTONE, player);
                                // Paper end - Fire BlockExpEvent on grindstone use
        """);
        source.insert("after GrindstoneMenu/slotsChanged(Container)/call createResult", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
    }
}
