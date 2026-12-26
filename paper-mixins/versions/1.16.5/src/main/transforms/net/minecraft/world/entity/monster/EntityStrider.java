package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityStrider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityStrider/tick()/call setShivering", "before EntityStrider/tick()/call tick", """
                // CraftBukkit start
                if (!flag ^ this.isShivering()) {
                    org.bukkit.craftbukkit.event.CraftEventFactory.callStriderTemperatureChangeEvent(this, !flag);
                    this.setShivering(!flag);
                }
                // CraftBukkit end
        """);
    }
}
