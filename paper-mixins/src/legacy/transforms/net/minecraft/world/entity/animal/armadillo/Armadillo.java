package io.papermc.paper.transforms.net.minecraft.world.entity.animal.armadillo;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Armadillo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Armadillo/setInLove(Player)", "after Armadillo/setInLove(Player)/call setInLove", """
            public void setInLove(@Nullable Player player, @Nullable ItemStack breedItemCopy) { // Paper
                super.setInLove(player, breedItemCopy); // Paper
        """);
    }
}
