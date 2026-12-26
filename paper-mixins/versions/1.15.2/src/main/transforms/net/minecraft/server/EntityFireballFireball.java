package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFireballFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityFireballFireball/b(ItemStack)/call a", "after EntityFireballFireball/b(ItemStack)/type_cast", """
                    this.getDataWatcher().set(EntityFireballFireball.f, SystemUtils.a(itemstack.cloneItemStack(), (itemstack1) -> { // CraftBukkit - decompile error
        """);
        source.replace("before EntityFireballFireball/l()", "head EntityFireballFireball/l()", """
            public ItemStack l() { // PAIL protected -> public
        """);
        source.replace("before EntityFireballFireball/a(NBTTagCompound)/call b", "tail EntityFireballFireball/a(NBTTagCompound)", """
                if (!itemstack.isEmpty()) this.b(itemstack); // CraftBukkit - SPIGOT-5474 probably came from bugged earlier versions
        """);
    }
}
