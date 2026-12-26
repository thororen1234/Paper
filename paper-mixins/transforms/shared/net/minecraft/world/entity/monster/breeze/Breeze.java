package io.papermc.paper.transforms.net.minecraft.world.entity.monster.breeze;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Breeze implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Breeze/canAttack(LivingEntity)/call is", """
                // TODO - snapshot - reimplement but without reintroducing MC-199589
                // CraftBukkit start - SPIGOT-7957: Allow attack if target from brain was set
                // LivingEntity targetFromBrain = this.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
                // if (targetFromBrain != null) return target.is(targetFromBrain);
                // CraftBukkit end
        """);
    }
}
