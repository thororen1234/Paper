package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProjectileWeaponItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ProjectileWeaponItem/draw(ItemStack, ItemStack, LivingEntity)", """
            // Paper start
                return draw(weaponStack, projectileStack, shooter, true);
            }
            protected static List<ItemStack> draw(ItemStack weaponStack, ItemStack projectileStack, LivingEntity shooter, boolean consume) {
            // Paper end
        """);
        source.replace("after ProjectileWeaponItem/draw(ItemStack, ItemStack, LivingEntity)/k", "after ProjectileWeaponItem/draw(ItemStack, ItemStack, LivingEntity)/call add", """
                        list.add(ProjectileWeaponItem.useAmmo(weaponStack, k == 0 ? projectileStack : itemstack2, shooter, k > 0 || !consume)); // Paper
        """);
    }
}
