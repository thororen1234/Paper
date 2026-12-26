package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProjectileWeaponItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ProjectileWeaponItem/shoot(ServerLevel, LivingEntity, InteractionHand, ItemStack, List<ItemStack>, float, float, boolean, LivingEntity)/use Projectile", "after ProjectileWeaponItem/shoot(ServerLevel, LivingEntity, InteractionHand, ItemStack, List<ItemStack>, float, float, boolean, LivingEntity)/call spawnProjectile", """
                        // CraftBukkit start
                        Projectile projectile = this.createProjectile(level, shooter, weapon, itemStack, isCrit);
                        this.shootProjectile(shooter, projectile, i1, velocity, inaccuracy, f4, target);

                        org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(shooter, weapon, itemStack, projectile, hand, velocity, true);
                        if (event.isCancelled()) {
                            event.getProjectile().remove();
                            return;
                        }

                        if (event.getProjectile() == projectile.getBukkitEntity()) {
                            if (Projectile.spawnProjectile(
                                projectile,
                                level,
                                itemStack
                            ).isRemoved()) {
                                if (shooter instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                                    serverPlayer.getBukkitEntity().updateInventory();
                                }
                                return;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("head ProjectileWeaponItem/draw(ItemStack, ItemStack, LivingEntity)", """
                // Paper start
                return draw(weapon, ammo, shooter, true);
            }
            protected static List<ItemStack> draw(ItemStack weapon, ItemStack ammo, LivingEntity shooter, boolean consume) {
                // Paper end
        """);
        source.replace("ProjectileWeaponItem/draw(ItemStack, ItemStack, LivingEntity)/equal_to", """
                        ItemStack itemStack1 = useAmmo(weapon, i1 == 0 ? ammo : itemStack, shooter, i1 > 0 || !consume); // Paper
        """);
    }
}
