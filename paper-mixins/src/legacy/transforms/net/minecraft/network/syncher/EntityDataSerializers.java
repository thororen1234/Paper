package io.papermc.paper.transforms.net.minecraft.network.syncher;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityDataSerializers implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityDataSerializers/anonymous/write(FriendlyByteBuf, ItemStack)/buf", "tail EntityDataSerializers/anonymous/write(FriendlyByteBuf, ItemStack)",
        //? if >= 1.20.4 {
            """
                    buf.writeItem(net.minecraft.world.entity.LivingEntity.sanitizeItemStack(value, true)); // Paper - prevent oversized data
        """);
        //?} else {
        /*    """
                    buf.writeItem(net.minecraft.world.entity.LivingEntity.sanitizeItemStack(value, false)); // Paper - prevent oversized data
        """);
        *///?}
    }
}
