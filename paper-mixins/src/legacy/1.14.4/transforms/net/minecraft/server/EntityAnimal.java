package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityAnimal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.14.4 {
        source.insert("after EntityAnimal/breedCause",
        //?} else if >= 1.13.2 {
        /*source.replace("after EntityAnimal/bF", "after EntityAnimal/bC", """
            public int bC; // CraftBukkit - private -> public
        """);
        source.insert("after EntityAnimal/breedCause",
        *///?} else {
        /*source.insert("after EntityAnimal/by",
        *///?}
            """
            public ItemStack breedItem; // CraftBukkit - Add breedItem variable
        """);
        source.insert("before EntityAnimal/damageEntity(DamageSource, float)", """
            /* CraftBukkit start
            // Function disabled as it has no special function anymore after
            // setSitting is disabled.
        """);
        source.insert("after EntityAnimal/damageEntity(DamageSource, float)", """
            // CraftBukkit end */
        """);
        source.insert("after EntityAnimal/f(EntityHuman)/if", """
                this.breedItem = entityhuman.inventory.getItemInHand(); // CraftBukkit
        """);
    }
}
