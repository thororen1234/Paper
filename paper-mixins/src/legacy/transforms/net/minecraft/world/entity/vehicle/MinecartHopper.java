package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartHopper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.20.4 {
            "tail MinecartHopper/activateMinecart(int, int, int, boolean)",
            //?} else {
            /*"after MinecartHopper/activateMinecart(int, int, int, boolean)/if",
            *///?}
            """
                this.immunize();  // Paper
        """);
        source.insert("after MinecartHopper/suckInItems()/call suckInItems", """
                    this.immunize();  // Paper
        """);
        source.insert("after MinecartHopper/suckInItems()/call addItem", """
                            this.immunize();  // Paper
        """);
        source.insert("tail MinecartHopper", """

            // Paper start
            public void immunize() {
                this.activatedImmunityTick = Math.max(this.activatedImmunityTick, net.minecraft.server.MinecraftServer.currentTick + 20);
            }
            // Paper end

        """);
    }
}
