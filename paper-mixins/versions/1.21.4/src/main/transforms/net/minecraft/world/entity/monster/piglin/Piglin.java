package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Piglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access state", """
        // CraftBukkit start
        import java.util.stream.Collectors;
        import java.util.HashSet;
        import java.util.Set;
        import net.minecraft.core.BlockPos;
        import net.minecraft.core.registries.BuiltInRegistries;
        import net.minecraft.nbt.CompoundTag;
        import net.minecraft.nbt.ListTag;
        import net.minecraft.nbt.StringTag;
        import net.minecraft.nbt.Tag;
        import net.minecraft.network.syncher.EntityDataAccessor;
        import net.minecraft.network.syncher.EntityDataSerializers;
        import net.minecraft.network.syncher.SynchedEntityData;
        import net.minecraft.resources.ResourceLocation;
        import net.minecraft.server.level.ServerLevel;
        import net.minecraft.sounds.SoundEvent;
        import net.minecraft.sounds.SoundEvents;
        import net.minecraft.world.item.Item;
        // CraftBukkit end
        """);
        source.insert("after Piglin/MEMORY_TYPES", """
            // CraftBukkit start - Custom bartering and interest list
            public Set<Item> allowedBarterItems = new HashSet<>();
            public Set<Item> interestItems = new HashSet<>();
            // CraftBukkit end
        """);
        source.insert("tail Piglin/addAdditionalSaveData(CompoundTag)", """
                // CraftBukkit start
                ListTag barterList = new ListTag();
                this.allowedBarterItems.stream().map(BuiltInRegistries.ITEM::getKey).map(ResourceLocation::toString).map(StringTag::valueOf).forEach(barterList::add);
                compound.put("Bukkit.BarterList", barterList);
                ListTag interestList = new ListTag();
                this.interestItems.stream().map(BuiltInRegistries.ITEM::getKey).map(ResourceLocation::toString).map(StringTag::valueOf).forEach(interestList::add);
                compound.put("Bukkit.InterestList", interestList);
                // CraftBukkit end
        """);
        source.insert("tail Piglin/readAdditionalSaveData(CompoundTag)", """
                // CraftBukkit start
                this.allowedBarterItems = compound.getList("Bukkit.BarterList", 8).stream().map(Tag::getAsString).map(ResourceLocation::tryParse).map(BuiltInRegistries.ITEM::getValue).collect(Collectors.toCollection(HashSet::new));
                this.interestItems = compound.getList("Bukkit.InterestList", 8).stream().map(Tag::getAsString).map(ResourceLocation::tryParse).map(BuiltInRegistries.ITEM::getValue).collect(Collectors.toCollection(HashSet::new));
                // CraftBukkit end
        """);
        source.insert("before Piglin/finishConversion(ServerLevel)/itemStack", """
                this.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("before Piglin/finishConversion(ServerLevel)/use super", """
                this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.replace("head Piglin/holdInOffHand(ItemStack)", "after Piglin/holdInOffHand(ItemStack)/call is", """
                if (stack.is(PiglinAi.BARTERING_ITEM) || this.allowedBarterItems.contains(stack.getItem())) { // CraftBukkit - Changes to accept custom payment items
        """);
        source.replace("before Piglin/canReplaceCurrentItem(ItemStack, ItemStack, EquipmentSlot)/flag", "after Piglin/canReplaceCurrentItem(ItemStack, ItemStack, EquipmentSlot)/flag1", """
                    boolean flag = PiglinAi.isLovedItem(newItem, this) || preferredWeaponType != null && newItem.is(preferredWeaponType); // CraftBukkit
                    boolean flag1 = PiglinAi.isLovedItem(currentItem, this) || preferredWeaponType != null && currentItem.is(preferredWeaponType); // CraftBukkit
        """);
        source.replace("head Piglin/pickUpItem(ServerLevel, ItemEntity)/block", "after Piglin/pickUpItem(ServerLevel, ItemEntity)/call onItemPickup", """
                // this.onItemPickup(entity); // Paper - EntityPickupItemEvent fixes; call in PiglinAi#pickUpItem after EntityPickupItemEvent is fired
        """);
    }
}
