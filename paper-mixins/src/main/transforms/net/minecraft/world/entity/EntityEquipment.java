package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEquipment implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityEquipment/clear()", """

            // Paper start - EntityDeathEvent
            // Needed to not set ItemStack.EMPTY to not existent slot.
            public boolean has(final EquipmentSlot slot) {
                return this.items.containsKey(slot);
            }
            // Paper end - EntityDeathEvent
        """);
    }
}
