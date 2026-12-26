package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GrindstoneMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/onTake(net.minecraft.world.entity.player.Player, ItemStack)/type_cast",
        //? if >= 1.18.2 {
            """
                                ExperienceOrb.award((ServerLevel) world, Vec3.atCenterOf(blockposition), this.getExperienceAmount(world), org.bukkit.entity.ExperienceOrb.SpawnReason.GRINDSTONE, player); // Paper
        """);
        //?} else {
        /*    """
                                ExperienceOrb.award((ServerLevel) world, Vec3.atCenterOf((Vec3i) blockposition), this.getExperienceAmount(world), org.bukkit.entity.ExperienceOrb.SpawnReason.GRINDSTONE, player); // Paper
        """);
        *///?}
        source.insert("after GrindstoneMenu/slotsChanged(Container)/call createResult", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 2); // Paper
        """);
        source.replace("GrindstoneMenu/createResult()/call matches", """
                            if (!ItemStack.matches(itemstack, itemstack1) || itemstack2.getMaxStackSize() == 1) { // Paper - add max stack size check
        """);
        source.replace("before GrindstoneMenu/createResult()/assignment [3/5]", "tail GrindstoneMenu/createResult()/block [6/9]", """
                            b0 = 2; // Paper - the problem line for above change, causing over-stacking
        """);
    }
}
