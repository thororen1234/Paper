package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemSnowball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemSnowball/a(World, EntityHuman, EnumHand)/access abilities", """
                // CraftBukkit start - moved down
                /*
        """);
        source.insert("after ItemSnowball/a(World, EntityHuman, EnumHand)/plus", """
                */
        """);
        source.replace("ItemSnowball/a(World, EntityHuman, EnumHand)/call addEntity", """
                    if (world.addEntity(entitysnowball)) {
                        if (!entityhuman.abilities.canInstantlyBuild) {
                            itemstack.subtract(1);
                        }

                        world.a((EntityHuman) null, entityhuman.locX, entityhuman.locY, entityhuman.locZ, SoundEffects.go, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemSnowball.j.nextFloat() * 0.4F + 0.8F));
                    } else if (entityhuman instanceof EntityPlayer) {
                        ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                    }
        """);
        source.insert("after ItemSnowball/a(World, EntityHuman, EnumHand)/if [2/2]", """
                // CraftBukkit end
        """);
    }
}
