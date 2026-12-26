package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ocelot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Ocelot/removeWhenFarAway(double)/block", "tail Ocelot/removeWhenFarAway(double)", """
                return !this.isTrusting() && this.tickCount > 2400 && !this.hasCustomName() && !this.isLeashed(); // Paper - honor name and leash
        """);
        //? if >= 1.21.3 {
        source.replace("Ocelot/mobInteract(Player, InteractionHand)/call nextInt", """
                        if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) { // CraftBukkit - added event call and isCancelled check
        """);
        //?}
    }
}
