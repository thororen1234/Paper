package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkSensorBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.19.4 {
            "after SculkSensorBlockEntity/load(CompoundTag)/if",
            //?} else {
            /*"tail SculkSensorBlockEntity/load(CompoundTag)",
            *///?}
            """
                if (nbt.contains(PAPER_LISTENER_RANGE_NBT_KEY)) this.listener.listenerRange = nbt.getInt(PAPER_LISTENER_RANGE_NBT_KEY); // Paper
        """);
        source.insert("before SculkSensorBlockEntity/saveAdditional(CompoundTag)", """
            private static final String PAPER_LISTENER_RANGE_NBT_KEY = "Paper.ListenerRange"; // Paper
        """);
        source.insert("tail SculkSensorBlockEntity/saveAdditional(CompoundTag)", """
                if (this.listener.listenerRange != ((SculkSensorBlock) net.minecraft.world.level.block.Blocks.SCULK_SENSOR).getListenerRange()) nbt.putInt(PAPER_LISTENER_RANGE_NBT_KEY, this.listener.listenerRange); // Paper - only save if it's different from the default
        """);
    }
}
