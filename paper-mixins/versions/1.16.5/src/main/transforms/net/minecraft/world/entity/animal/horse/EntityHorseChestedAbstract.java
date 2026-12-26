package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorseChestedAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityHorseChestedAbstract/dropInventory()/boolean_literal", """
                    //this.setCarryingChest(false); // Paper - moved to post death logic
        """);
        source.insert("after EntityHorseChestedAbstract/dropInventory()", """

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
