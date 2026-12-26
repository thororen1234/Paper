package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractChestedHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractChestedHorse/dropEquipment()/call setChest", """
                    //this.setCarryingChest(false); // Paper - moved to post death logic
        """);
        source.insert("after AbstractChestedHorse/dropEquipment()", """

            // Paper start
            protected void postDeathDropItems(org.bukkit.event.entity.EntityDeathEvent event) {
                if (this.hasChest() && (event == null || !event.isCancelled())) {
                    this.setChest(false);
                }
            }
            // Paper end
        """);
    }
}
