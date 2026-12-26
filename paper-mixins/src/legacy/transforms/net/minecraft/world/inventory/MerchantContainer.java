package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head MerchantContainer/getLocation()/block", "tail MerchantContainer/getLocation()",
        //? if >= 1.20.4 {
            """
                return (this.merchant instanceof AbstractVillager) ? ((AbstractVillager) this.merchant).getBukkitEntity().getLocation() : null; // Paper - Fix inventories returning null Locations
        """);
        //?} else {
        /*    """
                return (this.merchant instanceof AbstractVillager) ? ((AbstractVillager) this.merchant).getBukkitEntity().getLocation() : null; // Paper
        """);
        *///?}
    }
}
