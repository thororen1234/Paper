package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityProjectileThrowable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityProjectileThrowable/setItem(ItemStack)/call a", "after EntityProjectileThrowable/setItem(ItemStack)/int_literal", """
                    this.getDataWatcher().set(EntityProjectileThrowable.b, SystemUtils.a(itemstack.cloneItemStack(), (itemstack1) -> { // CraftBukkit - decompile error
                        if (!itemstack1.isEmpty()) itemstack1.setCount(1); // CraftBukkit
        """);
        source.insert("head EntityProjectileThrowable/getDefaultItem()", """

            // CraftBukkit start
            public Item getDefaultItemPublic() {
                return getDefaultItem();
            }
            // CraftBukkit end
        """);
    }
}
