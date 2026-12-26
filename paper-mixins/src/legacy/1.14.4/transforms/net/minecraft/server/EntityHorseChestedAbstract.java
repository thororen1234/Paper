package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorseChestedAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.15.2 {
            "EntityHorseChestedAbstract/dropInventory()/boolean_literal",
            //?} else {
            /*"EntityHorseChestedAbstract/cF()/boolean_literal",
            *///?}
            """
                    //this.setCarryingChest(false); // Paper - moved to post death logic
        """);
        source.insert(
            //? if >= 1.15.2 {
            "after EntityHorseChestedAbstract/dropInventory()",
            //?} else {
            /*"after EntityHorseChestedAbstract/cF()",
            *///?}
            """

            // Paper start
            protected void postDeathDropItems(org.bukkit.event.entity.EntityDeathEvent event) {
                if (this.isCarryingChest() && (event == null || !event.isCancelled())) {
                    this.setCarryingChest(false);
                }
            }
            // Paper end
        """);
    }
}
