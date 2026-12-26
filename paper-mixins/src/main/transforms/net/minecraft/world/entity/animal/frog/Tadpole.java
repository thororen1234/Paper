package io.papermc.paper.transforms.net.minecraft.world.entity.animal.frog;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Tadpole implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Tadpole/setAgeLocked(boolean)/locked", "    public void setAgeLocked(final boolean locked) { // Paper - public\n");
        source.insert("before Tadpole/mobInteract(Player, InteractionHand)/call setAgeLocked", """
                    // Paper start - call PlayerToggleEntityAgeLockEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerToggleEntityAgeLockEvent(player, this, itemStack, hand, !this.isAgeLocked(), AGE_LOCKED)) {
                        return InteractionResult.SUCCESS;
                    }
                    // Paper end - call PlayerToggleEntityAgeLockEvent
        """);
        source.replace("Tadpole/ageUp()/call single", """
                    Frog converted = this.convertTo(EntityTypes.FROG, ConversionParams.single(this, false, false), frog -> { // CraftBukkit
        """);
        source.replace("after Tadpole/ageUp()/call playSound", "after Tadpole/ageUp()/call convertTo", """
                    // CraftBukkit start
                    }, org.bukkit.event.entity.EntityTransformEvent.TransformReason.METAMORPHOSIS, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.METAMORPHOSIS);
                    if (converted == null) {
                        this.setAge(0); // Sets the age to 0 for avoid a loop if the event is canceled
                    }
                    // CraftBukkit end
        """);
    }
}
