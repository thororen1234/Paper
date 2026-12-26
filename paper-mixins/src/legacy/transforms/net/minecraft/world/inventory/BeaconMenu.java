package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeaconMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before BeaconMenu/<init>(int, Container, ContainerData, ContainerLevelAccess)/anonymous", "after BeaconMenu/<init>(int, Container, ContainerData, ContainerLevelAccess)/use SimpleContainer",
            //?} else {
            /*"after BeaconMenu/<init>(int, Container, ContainerData, ContainerLevelAccess)/type_cast", "head BeaconMenu/<init>(int, Container, ContainerData, ContainerLevelAccess)/anonymous",
            *///?}
            """
                this.beacon = new SimpleContainer(this.createBlockHolder(context), 1) { // CraftBukkit - decompile error // Paper - Add missing InventoryHolders
        """);
        source.insert("tail BeaconMenu/<init>(int, Container, ContainerData, ContainerLevelAccess)/anonymous", """
                    // Paper start - Fix inventories returning null Locations
                    @Override
                    public org.bukkit.Location getLocation() {
                        return context.getLocation();
                    }
                    // Paper end - Fix inventories returning null Locations
        """);
        source.insert("before BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)", """
            // Paper start - Add PlayerChangeBeaconEffectEvent
            private static @Nullable org.bukkit.potion.PotionEffectType convert(Optional<Holder<MobEffect>> optionalEffect) {
                return optionalEffect.map(org.bukkit.craftbukkit.potion.CraftPotionEffectType::minecraftHolderToBukkit).orElse(null);
            }
            // Paper end - Add PlayerChangeBeaconEffectEvent

        """);
        source.insert("head BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)", """
                // Paper start - fix MC-174630 - validate secondary power
                if (secondary.isPresent() && secondary.get() != net.minecraft.world.effect.MobEffects.REGENERATION && (primary.isPresent() && secondary.get() != primary.get())) {
                    secondary = Optional.empty();
                }
                // Paper end
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)/use primary", "after BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)/use secondary",
            //?} else {
            /*"after BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)/call hasItem", "before BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)/call remove",
            *///?}
            """
                    // Paper start - Add PlayerChangeBeaconEffectEvent
                    io.papermc.paper.event.player.PlayerChangeBeaconEffectEvent event = new io.papermc.paper.event.player.PlayerChangeBeaconEffectEvent((org.bukkit.entity.Player) this.player.player.getBukkitEntity(), convert(primary), convert(secondary), this.access.getLocation().getBlock());
                    if (event.callEvent()) {
                        // Paper end - Add PlayerChangeBeaconEffectEvent
                        this.beaconData.set(1, BeaconMenu.encodeEffect(event.getPrimary() == null ? null : org.bukkit.craftbukkit.potion.CraftPotionEffectType.bukkitToMinecraftHolder(event.getPrimary())));// CraftBukkit - decompile error
                        this.beaconData.set(2, BeaconMenu.encodeEffect(event.getSecondary() == null ? null : org.bukkit.craftbukkit.potion.CraftPotionEffectType.bukkitToMinecraftHolder(event.getSecondary())));// CraftBukkit - decompile error
                    if (event.willConsumeItem()) { // Paper
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)/use Level",
            //?} else {
            /*"after BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)/call remove",
            *///?}
            """
                    } // Paper
        """);
        source.insert(
            //? if >= 1.21.3 {
            "after BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)/use Level",
            //?} else {
            /*"after BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)/call execute",
            *///?}
            """
                    } // Paper end - Add PlayerChangeBeaconEffectEvent
        """);
    }
}
