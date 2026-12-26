package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityThrownTrident implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.14.4 {
            "EntityThrownTrident/a(MovingObjectPositionEntity)/call strikeLightning",
            //?} else {
            /*"after EntityThrownTrident/b(MovingObjectPosition)/call d", "after EntityThrownTrident/b(MovingObjectPosition)/call strikeLightning",
            *///?}
            """
                        ((WorldServer) this.world).strikeLightning(entitylightning, org.bukkit.event.weather.LightningStrikeEvent.Cause.TRIDENT); // CraftBukkit
        """);
    }
}
