package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFireballFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityFireballFireball/setItem(ItemStack)/call a", "after EntityFireballFireball/setItem(ItemStack)/type_cast", """
                    this.getDataWatcher().set(EntityFireballFireball.e, SystemUtils.a(itemstack.cloneItemStack(), (itemstack1) -> { // CraftBukkit - decompile error
        """);
        source.replace("before EntityFireballFireball/loadData(NBTTagCompound)/call setItem", "tail EntityFireballFireball/loadData(NBTTagCompound)", """
                if (!itemstack.isEmpty()) this.setItem(itemstack); // CraftBukkit - SPIGOT-5474 probably came from bugged earlier versions
        """);
    }
}
