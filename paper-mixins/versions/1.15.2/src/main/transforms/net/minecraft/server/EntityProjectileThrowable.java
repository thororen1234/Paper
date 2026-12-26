package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityProjectileThrowable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityProjectileThrowable/setItem(ItemStack)/call i", "after EntityProjectileThrowable/setItem(ItemStack)/int_literal", """
                    this.getDataWatcher().set(EntityProjectileThrowable.e, SystemUtils.a(itemstack.cloneItemStack(), (itemstack1) -> { // CraftBukkit - decompile error
                        if (!itemstack1.isEmpty()) itemstack1.setCount(1); // CraftBukkit
        """);
        source.replace("before EntityProjectileThrowable/getItem()", "head EntityProjectileThrowable/getItem()", """
            // CraftBukkit start
            public Item getDefaultItem() {
                return i();
            }
            // CraftBukkit end

            public ItemStack getItem() { // PAIL protected -> public
        """);
    }
}
