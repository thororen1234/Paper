package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemSnowball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ItemSnowball/a(ItemStack, World, EntityHuman, EnumHand)", "before ItemSnowball/a(ItemStack, World, EntityHuman, EnumHand)/prefix_decrement", """
                // CraftBukkit start - moved down
                /*if (!entityhuman.abilities.canInstantlyBuild) {
        """);
        source.insert("after ItemSnowball/a(ItemStack, World, EntityHuman, EnumHand)/plus", """
                */
        """);
        source.replace("ItemSnowball/a(ItemStack, World, EntityHuman, EnumHand)/call addEntity", """
                    if (world.addEntity(entitysnowball)) {
                        if (!entityhuman.abilities.canInstantlyBuild) {
                            --itemstack.count;
                        }

                        world.a((EntityHuman) null, entityhuman.locX, entityhuman.locY, entityhuman.locZ, SoundEffects.fS, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemSnowball.j.nextFloat() * 0.4F + 0.8F));
                    } else if (entityhuman instanceof EntityPlayer) {
                        ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                    }
        """);
        source.insert("after ItemSnowball/a(ItemStack, World, EntityHuman, EnumHand)/if [2/2]", """
                // CraftBukkit end
        """);
    }
}
