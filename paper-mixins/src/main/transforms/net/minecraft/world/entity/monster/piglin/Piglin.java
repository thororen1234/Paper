package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Piglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Piglin/call provider", """
            // CraftBukkit start - Custom bartering and interest list
            public java.util.Set<Item> allowedBarterItems = new java.util.HashSet<>();
            public java.util.Set<Item> interestItems = new java.util.HashSet<>();
            private static final com.mojang.serialization.Codec<java.util.Set<net.minecraft.world.item.Item>> ITEM_SET_CODEC = net.minecraft.core.registries.BuiltInRegistries.ITEM
                .byNameCodec().listOf().xmap(java.util.HashSet::new, List::copyOf);
            // CraftBukkit end
        """);
        source.insert("after Piglin/addAdditionalSaveData(ValueOutput)/call writeInventoryToTag", """
                // CraftBukkit start
                output.store("Bukkit.BarterList", ITEM_SET_CODEC, this.allowedBarterItems);
                output.store("Bukkit.InterestList", ITEM_SET_CODEC, this.interestItems);
                // CraftBukkit end
        """);
        source.insert("after Piglin/readAdditionalSaveData(ValueInput)/call readInventoryFromTag", """
                // CraftBukkit start
                this.allowedBarterItems = input.read("Bukkit.BarterList", ITEM_SET_CODEC).orElseGet(java.util.HashSet::new);
                this.interestItems = input.read("Bukkit.InterestList", ITEM_SET_CODEC).orElseGet(java.util.HashSet::new);
                // CraftBukkit end
        """);
        source.replace("Piglin/dropCustomDeathLoot(ServerLevel, DamageSource, boolean)/call forEach", """
                this.inventory.getItems().stream().filter(item -> !item.isEmpty()).forEach(itemStack -> this.spawnAtLocation(level, itemStack)); // Paper - delay removal post event - taken from removeAllItems
                this.postDeathEventTasks.add(this.inventory::clearContent); // Paper - only clear after death event
        """);
        source.replace("Piglin/holdInOffHand(ItemStack)/call is", """
                if (!itemStack.is(PiglinAi.BARTERING_ITEM) && !this.allowedBarterItems.contains(itemStack.getItem())) { // CraftBukkit - Changes to accept custom payment items - do not mark persistence required if added to allowed bartering items
        """);
        source.replace("before Piglin/canReplaceCurrentItem(ItemStack, ItemStack, EquipmentSlot)/newItemWanted", "after Piglin/canReplaceCurrentItem(ItemStack, ItemStack, EquipmentSlot)/currentItemWanted", """
                boolean newItemWanted = PiglinAi.isLovedItem(newItemStack, this) || preferredWeaponType != null && newItemStack.is(preferredWeaponType); // CraftBukkit
                boolean currentItemWanted = PiglinAi.isLovedItem(currentItemStack, this) || preferredWeaponType != null && currentItemStack.is(preferredWeaponType); // CraftBukkit
        """);
        source.replace("Piglin/pickUpItem(ServerLevel, ItemEntity)/call onItemPickup", """
                // this.onItemPickup(entity); // Paper - EntityPickupItemEvent fixes; call in PiglinAi#pickUpItem after EntityPickupItemEvent is fired
        """);
    }
}
