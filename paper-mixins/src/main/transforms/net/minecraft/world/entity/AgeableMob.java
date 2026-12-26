package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AgeableMob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AgeableMob/mobInteract(Player, InteractionHand)/call setAgeLocked", """
                    // Paper start - call PlayerToggleEntityAgeLockEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerToggleEntityAgeLockEvent(player, this, itemInHand, hand, !this.isAgeLocked(), AGE_LOCKED)) {
                        return InteractionResult.SUCCESS;
                    }
                    // Paper end - call PlayerToggleEntityAgeLockEvent
        """);
        source.insert("before AgeableMob/aiStep()", """
            // Paper start - EAR 2
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                if (this.isAlive()) {
                    int age = this.getAge();
                    if (this.canAgeUp()) {
                        this.setAge(++age);
                    } else if (age > 0) {
                        this.setAge(--age);
                    }
                }
            }
            // Paper end - EAR 2

        """);
    }
}
