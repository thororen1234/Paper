package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NavigationAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head NavigationAbstract/a(Entity, double)", """
                // PaperSpigot start - Pathfinding optimizations
                if (this.pathfindFailures > 10 && this.d == null && MinecraftServer.currentTick < this.lastFailure + 40) {
                    return false;
                }
        """);
        source.replace("before NavigationAbstract/a(Entity, double)/return", "tail NavigationAbstract/a(Entity, double)", """
                if (pathentity != null && this.a(pathentity, d0)) {
                    this.lastFailure = 0;
                    this.pathfindFailures = 0;
                    return true;
                } else {
                    this.pathfindFailures++;
                    this.lastFailure = MinecraftServer.currentTick;
                    return false;
                }
        """);
        source.insert("after NavigationAbstract/a(Entity, double)", """
            private int lastFailure = 0;
            private int pathfindFailures = 0;
            // PaperSpigot end
        """);
        source.insert("head NavigationAbstract/n()", """
                this.pathfindFailures = 0; this.lastFailure = 0; // PaperSpigot - Pathfinding optimizations
        """);
    }
}
