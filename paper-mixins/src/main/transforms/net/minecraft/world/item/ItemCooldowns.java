package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemCooldowns implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemCooldowns/addCooldown(Identifier, int)/call put", """
                // Paper start - Item cooldown events
                this.addCooldown(cooldownGroup, time, true);
            }

            public void addCooldown(Identifier cooldownGroup, int time, boolean callEvent) {
                // Event called in server override
                // Paper end - Item cooldown events
        """);
        source.insert("after ItemCooldowns/CooldownInstance", """

            // Paper start - util
            public int getRemainingCooldown(final Identifier cooldownGroup) {
                final CooldownInstance cooldown = this.cooldowns.get(cooldownGroup);
                if (cooldown == null) {
                    return 0;
                }
                return Math.max(0, cooldown.endTime() - this.tickCount);
            }
            // Paper end
        """);
    }
}
