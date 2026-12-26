package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorseChestedAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityHorseChestedAbstract/die(DamageSource)", "after EntityHorseChestedAbstract/die(DamageSource)/call die", """
                // super.die(damagesource); // CraftBukkit - moved down
        """);
        source.replace("EntityHorseChestedAbstract/die(DamageSource)/boolean_literal", """
                    // this.setCarryingChest(false); // CraftBukkit - moved down
        """);
        source.insert("after EntityHorseChestedAbstract/die(DamageSource)/if [1/2]", """
                // CraftBukkit start
                super.die(damagesource);
                this.setCarryingChest(false);
                // CraftBukkit end
        """);
    }
}
