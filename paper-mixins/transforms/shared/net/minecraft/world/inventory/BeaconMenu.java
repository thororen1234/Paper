package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeaconMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BeaconMenu/beacon", "    private final Container beacon; // Paper - Add missing InventoryHolders Move down\n");
        source.insert("after BeaconMenu/beaconData", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.@Nullable CraftBeaconView view = null;
            private final net.minecraft.world.entity.player.Inventory inventory;
            // CraftBukkit end
        """);
        source.insert("before BeaconMenu/<init>(int, Container, ContainerData, ContainerLevelAccess)/call checkContainerDataCount", """
                this.inventory = (net.minecraft.world.entity.player.Inventory) inventory; // CraftBukkit - TODO: check this
                // Paper - Add missing InventoryHolders
                this.beacon = new SimpleContainer(this.createBlockHolder(access), 1) {
                    @Override
                    public boolean canPlaceItem(final int slot, final ItemStack itemStack) {
                        return itemStack.is(ItemTags.BEACON_PAYMENT_ITEMS);
                    }

                    @Override
                    public int getMaxStackSize() {
                        return 1;
                    }

                    @Override
                    public org.bukkit.Location getLocation() {
                        return access.getLocation();
                    }
                };
                // Paper end
        """);
        source.insert("before BeaconMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
        source.insert("after BeaconMenu/getSecondaryEffect()", """
            // Paper start - Add PlayerChangeBeaconEffectEvent
            private static org.bukkit.potion.@Nullable PotionEffectType convert(Optional<Holder<MobEffect>> optionalEffect) {
                return optionalEffect.map(org.bukkit.craftbukkit.potion.CraftPotionEffectType::minecraftHolderToBukkit).orElse(null);
            }
            // Paper end - Add PlayerChangeBeaconEffectEvent
        """);
        source.replace("before BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)/call set [1/2]", "before BeaconMenu/updateEffects(Optional<Holder<MobEffect>>, Optional<Holder<MobEffect>>)/call remove", """
                    // Paper start - Add PlayerChangeBeaconEffectEvent
                    io.papermc.paper.event.player.PlayerChangeBeaconEffectEvent event = new io.papermc.paper.event.player.PlayerChangeBeaconEffectEvent((org.bukkit.entity.Player) this.inventory.player.getBukkitEntity(), convert(primary), convert(secondary), this.access.getLocation().getBlock());
                    if (!event.callEvent()) {
                        return true; // don't disconnect player when the event is cancelled
                    }

                    this.beaconData.set(1, encodeEffect(event.getPrimary() == null ? null : org.bukkit.craftbukkit.potion.CraftPotionEffectType.bukkitToMinecraftHolder(event.getPrimary())));
                    this.beaconData.set(2, encodeEffect(event.getSecondary() == null ? null : org.bukkit.craftbukkit.potion.CraftPotionEffectType.bukkitToMinecraftHolder(event.getSecondary())));
                    if (event.willConsumeItem())
                    // Paper end - Add PlayerChangeBeaconEffectEvent
        """);
        source.insert("after BeaconMenu/PaymentSlot", """

            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftBeaconView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryBeacon inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryBeacon(this.beacon);
                this.view = new org.bukkit.craftbukkit.inventory.view.CraftBeaconView(this.inventory.player.getBukkitEntity(), inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
    }
}
