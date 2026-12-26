package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkSensorBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SculkSensorBlockEntity/lastVibrationFrequency", """
            @Nullable public Integer rangeOverride = null; // Paper - Configurable sculk sensor listener range
        """);
        source.insert("after SculkSensorBlockEntity/loadAdditional(ValueInput)/call read", """
                this.rangeOverride = input.getInt(PAPER_LISTENER_RANGE_NBT_KEY).orElse(null); // Paper start - Configurable sculk sensor listener range
        """);
        source.insert("before SculkSensorBlockEntity/saveAdditional(ValueOutput)", """
            protected static final String PAPER_LISTENER_RANGE_NBT_KEY = "Paper.ListenerRange"; // Paper - Configurable sculk sensor listener range
        """);
        source.insert("after SculkSensorBlockEntity/saveAdditional(ValueOutput)/call store", """
                this.saveRangeOverride(output); // Paper - Configurable sculk sensor listener range
        """);
        source.insert("after SculkSensorBlockEntity/saveAdditional(ValueOutput)", """
            // Paper start - Configurable sculk sensor listener range
            protected void saveRangeOverride(ValueOutput output) {
                if (this.rangeOverride != null && this.rangeOverride != VibrationUser.LISTENER_RANGE) output.putInt(PAPER_LISTENER_RANGE_NBT_KEY, this.rangeOverride); // only save if it's different from the default
            }
            // Paper end - Configurable sculk sensor listener range
        """);
        source.insert("before SculkSensorBlockEntity/VibrationUser/getListenerRadius()/return", """
                    if (SculkSensorBlockEntity.this.rangeOverride != null) return SculkSensorBlockEntity.this.rangeOverride; // Paper - Configurable sculk sensor listener range
        """);
    }
}
