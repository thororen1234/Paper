package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLlamaTrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityLlamaTrader/a/c()/modifiers", "before EntityLlamaTrader/a/c()/entity", """
                    this.e.setGoalTarget(this.c, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_OWNER, true); // CraftBukkit
        """);
    }
}
