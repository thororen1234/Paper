package io.papermc.paper.transforms.net.minecraft.world.entity.monster.breeze;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Breeze implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Breeze/canAttackType(EntityType<?>)/block", """
                if (this.getTarget() != null) return this.getTarget().getType() == type; // SPIGOT-7957: Allow attack if target from brain was set
        """);
    }
}
