package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Fireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Fireball/readAdditionalSaveData(CompoundTag)/call parse", """
                    // CraftBukkit start - SPIGOT-5474 probably came from bugged earlier versions
                    final ItemStack itemStack = ItemStack.parse(this.registryAccess(), compound.getCompound("Item")).orElse(this.getDefaultItem());
                    if (!itemStack.isEmpty()) {
                        this.setItem(itemStack);
                    }
                    // CraftBukkit end
        """);
    }
}
