package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GrindstoneMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/call super", "before GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/setChanged()", """
                this.resultSlots = new ResultContainer(this.createBlockHolder(context)); // Paper - Add missing InventoryHolders
                this.repairSlots = new SimpleContainer(this.createBlockHolder(context), 2) { // Paper - Add missing InventoryHolders
        """);
        source.replace("GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/onTake(net.minecraft.world.entity.player.Player, ItemStack)/type_cast", """
                                ExperienceOrb.award((ServerLevel) world, Vec3.atCenterOf(blockposition), this.getExperienceAmount(world), org.bukkit.entity.ExperienceOrb.SpawnReason.GRINDSTONE, player); // Paper
        """);
        source.insert("after GrindstoneMenu/slotsChanged(Container)/call createResult", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
    }
}
