package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ItemStack/anonymous/decode(RegistryFriendlyByteBuf)/new ItemStack", "before ItemStack/anonymous/decode(RegistryFriendlyByteBuf)/call setItemMeta", """
                        if (false && !datacomponentpatch.isEmpty()) { // Paper - This is no longer needed with raw NBT being handled in metadata
        """);
        source.replace("before ItemStack/anonymous/encode(RegistryFriendlyByteBuf, ItemStack)/call copy", "after ItemStack/anonymous/encode(RegistryFriendlyByteBuf, ItemStack)/call setItemMeta", """
                        // itemstack = itemstack.copy();
                        // CraftItemStack.setItemMeta(itemstack, CraftItemStack.getItemMeta(itemstack)); // Paper - This is no longer with raw NBT being handled in metadata
        """);
        source.insert("before ItemStack/anonymous/encode(RegistryFriendlyByteBuf, ItemStack)/call asPatch", """
                        // Paper start - adventure; conditionally render translatable components
                        boolean prev = net.minecraft.network.chat.ComponentSerialization.DONT_RENDER_TRANSLATABLES.get();
                        try {
                            net.minecraft.network.chat.ComponentSerialization.DONT_RENDER_TRANSLATABLES.set(true);
        """);
        source.insert("after ItemStack/anonymous/encode(RegistryFriendlyByteBuf, ItemStack)/call asPatch", """
                        } finally {
                            net.minecraft.network.chat.ComponentSerialization.DONT_RENDER_TRANSLATABLES.set(prev);
                        }
                        // Paper end - adventure; conditionally render translatable components
        """);
        source.replace("ItemStack/useOn(UseOnContext)/use BucketItem", """
                    if (!(item instanceof BucketItem/* || item instanceof SolidBucketItem*/)) { // if not bucket // Paper - Fix cancelled powdered snow bucket placement
        """);
        source.insert("after ItemStack/useOn(UseOnContext)/call setBlockState", """
                                world.checkCapturedTreeStateForObserverNotify(blockposition, blockstate); // Paper - notify observers even if grow failed
        """);
        source.replace("after ItemStack/useOn(UseOnContext)/call callBlockMultiPlaceEvent", "before ItemStack/useOn(UseOnContext)/call callBlockPlaceEvent", """
                        } else if (blocks.size() == 1 && item != Items.POWDER_SNOW_BUCKET) { // Paper - Fix cancelled powdered snow bucket placement
        """);
        source.insert("after ItemStack/useOn(UseOnContext)/call updateInventory", """
                            world.capturedTileEntities.clear(); // Paper - Allow chests to be placed with NBT data; clear out block entities as chests and such will pop loot
        """);
        source.insert("before ItemStack/useOn(UseOnContext)/block [17/38]", """
                            world.isBlockPlaceCancelled = true; // Paper - prevent calling cleanup logic when undoing a block place upon a cancelled BlockPlaceEvent
        """);
        source.insert("after ItemStack/useOn(UseOnContext)/block [17/38]", """
                            world.isBlockPlaceCancelled = false; // Paper - prevent calling cleanup logic when undoing a block place upon a cancelled BlockPlaceEvent
        """);
        source.replace("before ItemStack/useOn(UseOnContext)/placedPos", "after ItemStack/useOn(UseOnContext)/block [18/38]", """
                            // Paper start - Don't resync blocks
                            // BlockPos placedPos = ((CraftBlock) placeEvent.getBlock()).getPosition();
                            // for (Direction dir : Direction.values()) {
                            //     ((ServerPlayer) entityhuman).connection.send(new ClientboundBlockUpdatePacket(world, placedPos.relative(dir)));
                            // }
                            // Paper end - Don't resync blocks
        """);
        source.replace("after ItemStack/useOn(UseOnContext)/blocksign", "after ItemStack/useOn(UseOnContext)/call openTextEdit", """
                                            blocksign.openTextEdit(entityhuman, tileentitysign, true, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause.PLACE); // Paper - Add PlayerOpenSignEvent
        """);
        source.replace("before ItemStack/useOn(UseOnContext)/soundeffecttype", "before ItemStack/useOn(UseOnContext)/plus", """
                                // Paper start - Fix spigot sound playing for BlockItem ItemStacks
                                BlockPos position = new net.minecraft.world.item.context.BlockPlaceContext(context).getClickedPos();
                                net.minecraft.world.level.block.state.BlockState blockData = world.getBlockState(position);
                                SoundType soundeffecttype = blockData.getSoundType();
                                // Paper end - Fix spigot sound playing for BlockItem ItemStacks
        """);
        source.replace("before ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)", "head ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)", """
            public void hurtAndBreak(int amount, ServerLevel world, @Nullable LivingEntity player, Consumer<Item> breakCallback) { // Paper - Add EntityDamageItemEvent
                // Paper start - add param to skip infinite mats check
                this.hurtAndBreak(amount, world, player, breakCallback, false);
            }
            public void hurtAndBreak(int amount, ServerLevel world, @Nullable LivingEntity player, Consumer<Item> breakCallback, boolean force) {
                // Paper end - add param to skip infinite mats check
        """);
        source.replace("before ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)/logical_complement", "before ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)/greater_than", """
                    if (player == null || !player.hasInfiniteMaterials() || force) { // Paper
        """);
        source.insert("after ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)/greater_than", """
                            int originalDamage = amount; // Paper - Expand PlayerItemDamageEvent
        """);
        source.replace("before ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)/if [4/10]", "after ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)/event", """
                            if (player instanceof ServerPlayer serverPlayer) { // Paper - Add EntityDamageItemEvent
                                PlayerItemDamageEvent event = new PlayerItemDamageEvent(serverPlayer.getBukkitEntity(), CraftItemStack.asCraftMirror(this), amount, originalDamage); // Paper - Add EntityDamageItemEvent & Expand PlayerItemDamageEvent
        """);
        source.insert("tail ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)/block [5/11]", """
                                // Paper start - Add EntityDamageItemEvent
                            } else if (player != null) {
                                io.papermc.paper.event.entity.EntityDamageItemEvent event = new io.papermc.paper.event.entity.EntityDamageItemEvent(player.getBukkitLivingEntity(), CraftItemStack.asCraftMirror(this), amount);
                                if (!event.callEvent()) {
                                    return;
                                }
                                amount = event.getDamage();
                                // Paper end - Add EntityDamageItemEvent
        """);
        source.replace("before ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)/if [8/10]", "after ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)/call trigger", """
                        if (player instanceof ServerPlayer serverPlayer && amount != 0) { // Paper - Add EntityDamageItemEvent
                            CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(serverPlayer, this, this.getDamageValue() + amount); // Paper - Add EntityDamageItemEvent
        """);
        source.replace("before ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)/access count", "after ItemStack/hurtAndBreak(int, ServerLevel, ServerPlayer, Consumer<Item>)/call callPlayerItemBreakEvent", """
                            if (this.count == 1 && player != null && player instanceof final ServerPlayer serverPlayer) { // Paper - Add EntityDamageItemEvent
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerItemBreakEvent(serverPlayer, this); // Paper - Add EntityDamageItemEvent
        """);
        source.insert("head ItemStack/hurtAndBreak(int, LivingEntity, EquipmentSlot)", """
                // Paper start - add param to skip infinite mats check
                this.hurtAndBreak(amount, entity, slot, false);
            }
            public void hurtAndBreak(int amount, LivingEntity entity, EquipmentSlot slot, boolean force) {
                // Paper end - add param to skip infinite mats check
        """);
        source.replace("before ItemStack/hurtAndBreak(int, LivingEntity, EquipmentSlot)/item", "after ItemStack/hurtAndBreak(int, LivingEntity, EquipmentSlot)/call hurtAndBreak", """
                    this.hurtAndBreak(amount, worldserver, entity, (item) -> { // Paper - Add EntityDamageItemEvent
                        if (slot != null) entity.onEquippedItemBroken(item, slot); // Paper - itemstack damage API - do not process entity related callbacks when damaging from API
                    }, force); // Paper - itemstack damage API
        """);
        source.replace("head ItemStack/copy()", "after ItemStack/copy()/call isEmpty", """
                // Paper start - Perf: Optimize Hoppers
                return this.copy(false);
            }

            public ItemStack copy(boolean originalItem) {
                if (!originalItem && this.isEmpty()) {
                    // Paper end - Perf: Optimize Hoppers
        """);
        source.replace("ItemStack/copy()/itemstack", """
                    ItemStack itemstack = new ItemStack(originalItem ? this.item : this.getItem(), this.count, this.components.copy()); // Paper - Perf: Optimize Hoppers
        """);
        source.insert("after ItemStack/applyComponentsAndValidate(DataComponentPatch)", """

            // Paper start - (this is just a good no conflict location)
            public org.bukkit.inventory.ItemStack asBukkitMirror() {
                return CraftItemStack.asCraftMirror(this);
            }
            public org.bukkit.inventory.ItemStack asBukkitCopy() {
                return CraftItemStack.asCraftMirror(this.copy());
            }
            public static ItemStack fromBukkitCopy(org.bukkit.inventory.ItemStack itemstack) {
                return CraftItemStack.asNMSCopy(itemstack);
            }
            private org.bukkit.craftbukkit.inventory.CraftItemStack bukkitStack;
            public org.bukkit.inventory.ItemStack getBukkitStack() {
                if (bukkitStack == null || bukkitStack.handle != this) {
                    bukkitStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(this);
                }
                return bukkitStack;
            }
            // Paper end
        """);
        source.insert("after ItemStack/setItem(Item)/item", """
                this.bukkitStack = null; // Paper
        """);
        source.insert("tail ItemStack/setItem(Item)", """
                // Paper start - change base component prototype
                final DataComponentPatch patch = this.getComponentsPatch();
                this.components = new PatchedDataComponentMap(this.item.components());
                this.applyComponents(patch);
                // Paper end - change base component prototype
        """);
    }
}
