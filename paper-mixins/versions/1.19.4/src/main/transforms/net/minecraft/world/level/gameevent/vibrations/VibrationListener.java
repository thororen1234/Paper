package io.papermc.paper.transforms.net.minecraft.world.level.gameevent.vibrations;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VibrationListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after VibrationListener/codec(VibrationListener.VibrationListenerConfig)/call ofNullable", "after VibrationListener/codec(VibrationListener.VibrationListenerConfig)/use VibrationSelector", """
                    }), Codec.optionalField("selector", VibrationSelector.CODEC).xmap(o -> o.orElseGet(VibrationSelector::new), Optional::of).forGetter((vibrationlistener) -> { // Paper - fix MapLike spam for missing "selector" in 1.19.2
        """);
    }
}
