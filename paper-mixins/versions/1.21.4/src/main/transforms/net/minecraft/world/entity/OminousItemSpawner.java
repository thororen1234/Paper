package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OminousItemSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("OminousItemSpawner/spawnItem()/call addFreshEntity", """
                            serverLevel.addFreshEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.OMINOUS_ITEM_SPAWNER); // Paper - fixes and addition to spawn reason API
        """);
        source.replace("before OminousItemSpawner/spawnProjectile(ServerLevel, ProjectileItem, ItemStack)/projectile", "after OminousItemSpawner/spawnProjectile(ServerLevel, ProjectileItem, ItemStack)/use Projectile", """
                Projectile projectile = Projectile.spawnProjectileUsingShootDelayed( // Paper - fixes and addition to spawn reason API
        """);
        source.replace("after OminousItemSpawner/spawnProjectile(ServerLevel, ProjectileItem, ItemStack)/call uncertainty", "after OminousItemSpawner/spawnProjectile(ServerLevel, ProjectileItem, ItemStack)/projectile", """
                ).spawn(org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.OMINOUS_ITEM_SPAWNER); // Paper - fixes and addition to spawn reason API
        """);
    }
}
