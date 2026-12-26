package io.papermc.paper.transforms.net.minecraft.world.entity.animal.sniffer;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Sniffer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Sniffer/mobInteract(Player, InteractionHand)/itemstack", """
                boolean wasFood = this.isFood(itemstack); // Paper - Fix MC-260219
        """);
        source.replace("before Sniffer/mobInteract(Player, InteractionHand)/if", "before Sniffer/mobInteract(Player, InteractionHand)/type_cast", """
                if (enuminteractionresult.consumesAction() && wasFood) { // Paper - Fix MC-260219
        """);
    }
}
