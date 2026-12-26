package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SlotFurnaceResult implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SlotFurnaceResult/a", """
            private final EntityHuman a; public final EntityHuman getPlayer() { return this.a; } // Paper OBFHELPER
        """);
        source.replace("SlotFurnaceResult/c(ItemStack)/call d", """
                    ((TileEntityFurnace) this.inventory).d(this.a, itemstack, this.b); // CraftBukkit
        """);
    }
}
