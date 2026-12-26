package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractChestedHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractChestedHorse/dropEquipment(ServerLevel)/call setChest", """
                    // Paper start - moved to post death logic
                }
            }
            protected void postDeathDropItems(org.bukkit.event.entity.EntityDeathEvent event) {
                if (this.hasChest() && !event.isCancelled()) {
                    // Paper end - moved to post death logic
        """);
    }
}
