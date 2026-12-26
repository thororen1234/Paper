package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProjectileWeaponItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ProjectileWeaponItem/shoot(ServerLevel, LivingEntity, InteractionHand, ItemStack, List<ItemStack>, float, float, boolean, LivingEntity)/annotation", """
                , final float drawStrength // Paper - Pass draw strength
        """);
        source.replace("ProjectileWeaponItem/shoot(ServerLevel, LivingEntity, InteractionHand, ItemStack, List<ItemStack>, float, float, boolean, LivingEntity)/call spawnProjectile", """
                        // CraftBukkit start
                        Projectile projectileEntity = this.createProjectile(level, shooter, weapon, projectile, isCrit);
                        this.shootProjectile(shooter, projectileEntity, index, power, uncertainty, angle, targetOverride);

                        org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(shooter, weapon, projectile, projectileEntity, hand, drawStrength, true);
                        if (event.isCancelled()) {
                            event.getProjectile().remove();
                            return;
                        }

                        if (event.getProjectile() == projectileEntity.getBukkitEntity()) {
                            if (Projectile.spawnProjectile(
                                projectileEntity,
                                level,
                                projectile
                            ).isRemoved()) {
                                return;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("after ProjectileWeaponItem/draw(ItemStack, ItemStack, LivingEntity)/weapon", """
                // Paper start
                return draw(weapon, projectile, shooter, true);
            }

            protected static List<ItemStack> draw(final ItemStack weapon, final ItemStack projectile, final LivingEntity shooter, final boolean consume) {
                // Paper end
        """);
        source.replace("ProjectileWeaponItem/draw(ItemStack, ItemStack, LivingEntity)/call useAmmo", """
                    ItemStack drawnStack = useAmmo(weapon, i == 0 ? projectile : projectileCopy, shooter, i > 0 || !consume); // Paper
        """);
    }
}
