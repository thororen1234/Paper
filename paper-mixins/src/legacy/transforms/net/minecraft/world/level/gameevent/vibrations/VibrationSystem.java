package io.papermc.paper.transforms.net.minecraft.world.level.gameevent.vibrations;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VibrationSystem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VibrationSystem/Data/integer",
        //? if >= 1.20.6 {
            """
                    }), VibrationSelector.CODEC.optionalFieldOf("selector").xmap(o -> o.orElseGet(VibrationSelector::new), Optional::of).forGetter(VibrationSystem.Data::getSelectionStrategy), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("event_delay").orElse(0).forGetter(VibrationSystem.Data::getTravelTimeInTicks)).apply(instance, (optional, vibrationselector, integer) -> { // Paper - fix MapLike spam for missing "selector" in 1.19.2
        """);
        //?} else {
        /*    """
                    }), Codec.optionalField("selector", VibrationSelector.CODEC).xmap(o -> o.orElseGet(VibrationSelector::new), Optional::of).forGetter(VibrationSystem.Data::getSelectionStrategy), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("event_delay").orElse(0).forGetter(VibrationSystem.Data::getTravelTimeInTicks)).apply(instance, (optional, vibrationselector, integer) -> { // Paper - fix MapLike spam for missing "selector" in 1.19.2
        """);
        *///?}
    }
}
