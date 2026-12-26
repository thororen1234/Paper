package io.papermc.paper.transforms.net.minecraft.world.entity.animal.feline;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ocelot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 26.4.1 {
        /*source.replace("Ocelot/removeWhenFarAway(double)/call isTrusting", """
                return !this.isTrusting() && this.tickCount > 2400 && !this.hasCustomName() && !this.isLeashed(); // Paper - honor name and leash
        """);
        *///?}
        source.replace("Ocelot/mobInteract(Player, InteractionHand)/call nextInt", """
                        if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) { // CraftBukkit - added event call and isCancelled check
        """);
    }
}
