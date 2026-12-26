package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkSensorBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SculkSensorBlockEntity/primitive_type", """
            @Nullable public Integer rangeOverride = null; // Paper - Configurable sculk sensor listener range
        """);
        source.insert("tail SculkSensorBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)", """
                // Paper start - Configurable sculk sensor listener range
                if (tag.contains(PAPER_LISTENER_RANGE_NBT_KEY)) {
                    this.rangeOverride = tag.getInt(PAPER_LISTENER_RANGE_NBT_KEY);
                } else {
                    this.rangeOverride = null;
                }
                // Paper end - Configurable sculk sensor listener range
        """);
        source.insert("before SculkSensorBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)", """
            protected static final String PAPER_LISTENER_RANGE_NBT_KEY = "Paper.ListenerRange"; // Paper - Configurable sculk sensor listener range
        """);
        source.insert("tail SculkSensorBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)", """
                this.saveRangeOverride(tag); // Paper - Configurable sculk sensor listener range
            }
            // Paper start - Configurable sculk sensor listener range
            protected void saveRangeOverride(CompoundTag tag) {
                if (this.rangeOverride != null && this.rangeOverride != VibrationUser.LISTENER_RANGE) tag.putInt(PAPER_LISTENER_RANGE_NBT_KEY, this.rangeOverride); // only save if it's different from the default
        """);
        source.insert("after SculkSensorBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)", """
            // Paper end - Configurable sculk sensor listener range
        """);
        source.insert("head SculkSensorBlockEntity/VibrationUser/getListenerRadius()/block", """
                    if (SculkSensorBlockEntity.this.rangeOverride != null) return SculkSensorBlockEntity.this.rangeOverride; // Paper - Configurable sculk sensor listener range
        """);
    }
}
