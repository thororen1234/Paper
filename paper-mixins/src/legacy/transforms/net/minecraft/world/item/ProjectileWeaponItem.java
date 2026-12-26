package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProjectileWeaponItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ProjectileWeaponItem/draw(ItemStack, ItemStack, LivingEntity)", """
                // Paper start
                return draw(stack, projectileStack, shooter, true);
            }
            protected static List<ItemStack> draw(ItemStack stack, ItemStack projectileStack, LivingEntity shooter, boolean consume) {
                // Paper end
        """);
        source.replace(
            //? if >= 1.21.3 {
            "ProjectileWeaponItem/draw(ItemStack, ItemStack, LivingEntity)/equal_to",
            //?} else {
            /*"after ProjectileWeaponItem/draw(ItemStack, ItemStack, LivingEntity)/k", "after ProjectileWeaponItem/draw(ItemStack, ItemStack, LivingEntity)/equal_to",
            *///?}
            """
                        ItemStack itemstack3 = ProjectileWeaponItem.useAmmo(stack, k == 0 ? projectileStack : itemstack2, shooter, k > 0 || !consume); // Paper
        """);
    }
}
