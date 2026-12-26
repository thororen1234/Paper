package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeaconMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail BeaconMenu/<init>(int, Container, ContainerData, ContainerLevelAccess)/anonymous", """
                    // Paper start
                    @Override
                    public org.bukkit.Location getLocation() {
                        return context.getLocation();
                    }
                    // Paper end
        """);
        source.insert("after BeaconMenu/getSecondaryEffect()", """
            // Paper start
            private static @Nullable org.bukkit.potion.PotionEffectType convert(Optional<MobEffect> effect) {
                return effect.flatMap(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT::getResourceKey).map(key -> {
                    return org.bukkit.potion.PotionEffectType.getByKey(org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(key.location()));
                }).orElse(null);
            }
            // Paper end
        """);
        source.replace("after BeaconMenu/updateEffects(Optional<MobEffect>, Optional<MobEffect>)/call hasItem", "before BeaconMenu/updateEffects(Optional<MobEffect>, Optional<MobEffect>)/call remove", """
                    // Paper start
                    io.papermc.paper.event.player.PlayerChangeBeaconEffectEvent event = new io.papermc.paper.event.player.PlayerChangeBeaconEffectEvent((org.bukkit.entity.Player) this.player.player.getBukkitEntity(), convert(primary), convert(secondary), this.access.getLocation().getBlock());
                    if (event.callEvent()) {
                    this.beaconData.set(1, event.getPrimary() == null ? -1 : event.getPrimary().getId());
                    this.beaconData.set(2, event.getSecondary() == null ? -1 : event.getSecondary().getId());
                    if (event.willConsumeItem()) {
                    // Paper end
        """);
        source.insert("after BeaconMenu/updateEffects(Optional<MobEffect>, Optional<MobEffect>)/call remove", """
                    }
        """);
        source.insert("after BeaconMenu/updateEffects(Optional<MobEffect>, Optional<MobEffect>)/call execute", """
                    } // Paper end
        """);
    }
}
