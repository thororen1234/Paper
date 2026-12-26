package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ItemBlock/a(ItemStack, EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/not_equal_to", "before ItemBlock/a(ItemStack, EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/i", """
                if (itemstack.count != 0 && entityhuman.a(blockposition, enumdirection, itemstack) && world.a(this.a, blockposition, false, enumdirection, entityhuman, itemstack)) { // Paper - Pass entityhuman instead of null
        """);
        //? if >= 1.10.2 {
        source.replace("ItemBlock/a(ItemStack, EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/plus", """
                        // world.a(entityhuman, blockposition, soundeffecttype.e(), SoundCategory.BLOCKS, (soundeffecttype.a() + 1.0F) / 2.0F, soundeffecttype.b() * 0.8F); // CraftBukkit - SPIGOT-1288
        """);
        //?}
    }
}
