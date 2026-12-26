package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderSignal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityEnderSignal/setItem(ItemStack)", "after EntityEnderSignal/setItem(ItemStack)/type_cast", """
                if (true || itemstack.getItem() != Items.ENDER_EYE || itemstack.hasTag()) { // CraftBukkit - always allow item changing
                    this.getDataWatcher().set(EntityEnderSignal.b, SystemUtils.a(itemstack.cloneItemStack(), (itemstack1) -> { // CraftBukkit - decompile error
        """);
        source.replace("before EntityEnderSignal/loadData(NBTTagCompound)/call setItem", "tail EntityEnderSignal/loadData(NBTTagCompound)", """
                if (!itemstack.isEmpty()) this.setItem(itemstack); // CraftBukkit - SPIGOT-6103 summon, see also SPIGOT-5474
        """);
    }
}
