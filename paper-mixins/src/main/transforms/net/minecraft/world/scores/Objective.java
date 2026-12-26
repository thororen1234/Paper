package io.papermc.paper.transforms.net.minecraft.world.scores;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Objective implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Objective/formattedDisplayName", """
            private @Nullable Component lazyFormattedDisplayName; // Paper - Lazy initialization because only used internally by commands
        """);
        source.replace("Objective/<init>(Scoreboard, String, ObjectiveCriteria, Component, ObjectiveCriteria.RenderType, boolean, NumberFormat)/call createFormattedDisplayName", "");
        source.replace("Objective/getFormattedDisplayName()/use this", """
                return this.lazyFormattedDisplayName != null ? this.lazyFormattedDisplayName : (this.lazyFormattedDisplayName = this.createFormattedDisplayName()); // Paper - Lazy initialization because only used internally by commands
        """);
        source.replace("Objective/setDisplayName(Component)/call createFormattedDisplayName", """
                this.lazyFormattedDisplayName = null; // Paper - Lazy initialization because only used internally by commands
        """);
    }
}
