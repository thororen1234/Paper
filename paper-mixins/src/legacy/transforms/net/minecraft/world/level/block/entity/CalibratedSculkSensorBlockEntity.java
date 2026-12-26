package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CalibratedSculkSensorBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CalibratedSculkSensorBlockEntity/createVibrationUser()", """
            // Paper start - Configurable sculk sensor listener range
            @Override
            protected void saveRangeOverride(final net.minecraft.nbt.CompoundTag nbt) {
                if (this.rangeOverride != null && this.rangeOverride != 16) nbt.putInt(PAPER_LISTENER_RANGE_NBT_KEY, this.rangeOverride); // only save if it's different from the default
            }
            // Paper end - Configurable sculk sensor listener range
        """);
        source.insert("head CalibratedSculkSensorBlockEntity/VibrationUser/getListenerRadius()/block", """
                    if (CalibratedSculkSensorBlockEntity.this.rangeOverride != null) return CalibratedSculkSensorBlockEntity.this.rangeOverride; // Paper - Configurable sculk sensor listener range
        """);
    }
}
