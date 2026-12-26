package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle.minecart;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartHopper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MinecartHopper/activateMinecart(ServerLevel, int, int, int, boolean)/if", "        this.immunize(); // Paper\n");
        source.insert("after MinecartHopper/suckInItems()/call suckInItems", "            this.immunize(); // Paper\n");
        source.insert("after MinecartHopper/suckInItems()/call addItem", "                this.immunize(); // Paper\n");
        source.insert("after MinecartHopper/createMenu(int, Inventory)", """

            // Paper start
            public void immunize() {
                this.activatedImmunityTick = Math.max(this.activatedImmunityTick, net.minecraft.server.MinecraftServer.currentTick + 20);
            }
            // Paper end

        """);
    }
}
