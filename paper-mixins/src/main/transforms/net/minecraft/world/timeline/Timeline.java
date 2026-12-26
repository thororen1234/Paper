package io.papermc.paper.transforms.net.minecraft.world.timeline;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Timeline implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Timeline/attributes()", """
            // Paper start - clock API - value equality for registry builder round-trips
            @Override
            public boolean equals(final Object o) {
                if (this == o) return true;
                if (!(o instanceof final Timeline other)) return false;
                return this.clock.equals(other.clock)
                    && this.periodTicks.equals(other.periodTicks)
                    && this.tracks.equals(other.tracks)
                    && this.timeMarkers.equals(other.timeMarkers);
            }

            @Override
            public int hashCode() {
                return java.util.Objects.hash(this.clock, this.periodTicks, this.tracks, this.timeMarkers);
            }
            // Paper end - clock API - value equality for registry builder round-trips

        """);
        source.insert("before Timeline/Builder/addTrack(EnvironmentAttribute<Value>, Consumer<KeyframeTrack.Builder<Value>>)", """
                // Paper start - clock API
                public Timeline.Builder addTracks(final Map<EnvironmentAttribute<?>, AttributeTrack<?, ?>> tracks) {
                    this.tracks.putAll(tracks);
                    return this;
                }
                // Paper end - clock API

        """);
    }
}
