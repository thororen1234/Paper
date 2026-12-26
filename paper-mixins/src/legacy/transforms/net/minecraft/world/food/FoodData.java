package io.papermc.paper.transforms.net.minecraft.world.food;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FoodData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "FoodData/tick(ServerPlayer)/divide",
            //?} else {
            /*"FoodData/tick(Player)/divide",
            *///?}
            """
                        player.heal(f / 6.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.SATIATED, true); // CraftBukkit - added RegainReason // Paper - This is fast regen
        """);
    }
}
