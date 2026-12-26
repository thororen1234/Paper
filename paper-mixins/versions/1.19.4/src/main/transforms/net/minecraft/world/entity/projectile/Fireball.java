package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Fireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Fireball/setItem(ItemStack)", "after Fireball/setItem(ItemStack)/call is", """
                if (true || !stack.is(Items.FIRE_CHARGE) || stack.hasTag()) { // Paper - always allow item changing
        """);
    }
}
