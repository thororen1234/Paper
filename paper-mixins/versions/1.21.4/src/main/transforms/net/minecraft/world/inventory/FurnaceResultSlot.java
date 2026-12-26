package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FurnaceResultSlot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FurnaceResultSlot/checkTakeAchievements(ItemStack)/use serverPlayer", """
                    abstractFurnaceBlockEntity.awardUsedRecipesAndPopExperience(serverPlayer, stack, this.removeCount); // CraftBukkit
        """);
    }
}
