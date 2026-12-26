package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemStack/<init>(ItemLike)", """
            // Paper start
            private static final java.util.Comparator<? super CompoundTag> enchantSorter = java.util.Comparator.comparing(o -> o.getString("id"));
            private void processEnchantOrder(@Nullable CompoundTag tag) {
                if (tag == null || !tag.contains("Enchantments", net.minecraft.nbt.Tag.TAG_LIST)) {
                    return;
                }
                ListTag list = tag.getList("Enchantments", net.minecraft.nbt.Tag.TAG_COMPOUND);
                if (list.size() < 2) {
                    return;
                }
                try {
                    //noinspection unchecked
                    list.sort((java.util.Comparator<? super net.minecraft.nbt.Tag>) enchantSorter); // Paper
                } catch (Exception ignored) {}
            }

            private void processText() {
                CompoundTag display = getTagElement("display");
                if (display != null) {
                    if (display.contains("Name", net.minecraft.nbt.Tag.TAG_STRING)) {
                        String json = display.getString("Name");
                        if (json != null && json.contains("\\u00A7")) {
                            try {
                                display.put("Name", convert(json));
                            } catch (com.google.gson.JsonParseException jsonparseexception) {
                                display.remove("Name");
                            }
                        }
                    }
                    if (display.contains("Lore", net.minecraft.nbt.Tag.TAG_LIST)) {
                        ListTag list = display.getList("Lore", net.minecraft.nbt.Tag.TAG_STRING);
                        for (int index = 0; index < list.size(); index++) {
                            String json = list.getString(index);
                            if (json != null && json.contains("\\u00A7")) { // Only try if it has legacy in the unparsed json
                                try {
                                    list.set(index, convert(json));
                                } catch (com.google.gson.JsonParseException e) {
                                    list.set(index, net.minecraft.nbt.StringTag.valueOf(org.bukkit.craftbukkit.util.CraftChatMessage.toJSON(net.minecraft.network.chat.Component.literal(""))));
                                }
                            }
                        }
                    }
                }
            }

            private net.minecraft.nbt.StringTag convert(String json) {
                Component component = Component.Serializer.fromJson(json);
                if (component.getContents() instanceof final net.minecraft.network.chat.contents.PlainTextContents plainTextContents && plainTextContents.text().contains("\\u00A7") && component.getSiblings().isEmpty()) {
                    // Only convert if the root component is a single comp with legacy in it, don't convert already normal components
                    component = org.bukkit.craftbukkit.util.CraftChatMessage.fromString(plainTextContents.text())[0];
                }
                return net.minecraft.nbt.StringTag.valueOf(org.bukkit.craftbukkit.util.CraftChatMessage.toJSON(component));
            }
            // Paper end

        """);
        source.replace("head ItemStack/convertStack(int)", "after ItemStack/convertStack(int)/less_than", """
                if (0 < version && version < CraftMagicNumbers.INSTANCE.getDataVersion() && MinecraftServer.getServer() != null) { // Paper - skip conversion if the server doesn't exist (for tests)
        """);
        source.insert("after ItemStack/load(CompoundTag)/call copy", """
                    this.processEnchantOrder(this.tag); // Paper
                    this.processText(); // Paper - Update itemstack legacy name and lore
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
        source.replace("before ItemStack/useOn(UseOnContext)/placedPos", "after ItemStack/useOn(UseOnContext)/block [18/41]", """
                            // Paper start - Don't resync blocks
                            // BlockPos placedPos = ((CraftBlock) placeEvent.getBlock()).getPosition();
                            // for (Direction dir : Direction.values()) {
                            //     ((ServerPlayer) entityhuman).connection.send(new ClientboundBlockUpdatePacket(world, placedPos.relative(dir)));
                            // }
                            // Paper end - Don't resync blocks
        """);
        source.replace("ItemStack/useOn(UseOnContext)/call onPlace", """
                                    block.getBlock().onPlace(block, world, newblockposition, oldBlock, true, context); // Paper - pass context
        """);
        source.replace("after ItemStack/useOn(UseOnContext)/tileentityjukebox", "before ItemStack/useOn(UseOnContext)/call of", """

                                    tileentityjukebox.setTheItem(this.copy()); // Paper - Fix block place logic; sync this with record item, jukebox has now an inventory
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
        source.replace("before ItemStack/hurt(int, RandomSource, ServerPlayer)", "head ItemStack/hurt(int, RandomSource, ServerPlayer)", """
            public boolean hurt(int amount, RandomSource random, @Nullable LivingEntity player) { // Paper - Add EntityDamageItemEvent
        """);
        source.insert("before ItemStack/hurt(int, RandomSource, ServerPlayer)/minus_assignment", """
                        int originalDamage = amount; // Paper - Expand PlayerItemDamageEvent
        """);
        source.replace("before ItemStack/hurt(int, RandomSource, ServerPlayer)/if [4/8]", "after ItemStack/hurt(int, RandomSource, ServerPlayer)/event", """
                        if (player instanceof ServerPlayer serverPlayer) { // Paper - Add EntityDamageItemEvent
                            PlayerItemDamageEvent event = new PlayerItemDamageEvent(serverPlayer.getBukkitEntity(), CraftItemStack.asCraftMirror(this), amount, originalDamage); // Paper - Add EntityDamageItemEvent & Expand PlayerItemDamageEvent
        """);
        source.insert("tail ItemStack/hurt(int, RandomSource, ServerPlayer)/block [7/11]", """
                            // Paper start - Add EntityDamageItemEvent
                        } else if (player != null) {
                            io.papermc.paper.event.entity.EntityDamageItemEvent event = new io.papermc.paper.event.entity.EntityDamageItemEvent(player.getBukkitLivingEntity(), CraftItemStack.asCraftMirror(this), amount);
                            if (!event.callEvent()) {
                                return false;
                            }
                            amount = event.getDamage();
                            // Paper end - Add EntityDamageItemEvent
        """);
        source.replace("before ItemStack/hurt(int, RandomSource, ServerPlayer)/if [8/8]", "after ItemStack/hurt(int, RandomSource, ServerPlayer)/call trigger", """
                    if (player instanceof ServerPlayer serverPlayer && amount != 0) { // Paper - Add EntityDamageItemEvent
                        CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(serverPlayer, this, this.getDamageValue() + amount); // Paper - Add EntityDamageItemEvent
        """);
        source.replace("ItemStack/hurtAndBreak(int, T, Consumer<T>)/call hurt", """
                        if (this.hurt(amount, entity.getRandom(), entity /*instanceof ServerPlayer ? (ServerPlayer) entity : null*/)) { // Paper - Add EntityDamageItemEvent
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
                    ItemStack itemstack = new ItemStack(originalItem ? this.item : this.getItem(), this.count); // Paper - Perf: Optimize Hoppers
        """);
        source.insert("before ItemStack/setTag(CompoundTag)", """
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
        source.insert("after ItemStack/setTag(CompoundTag)/assignment", """
                this.processEnchantOrder(this.tag); // Paper
        """);
        source.insert("tail ItemStack/enchant(Enchantment, int)", """
                processEnchantOrder(this.tag); // Paper
        """);
        source.insert("after ItemStack/setItem(Item)/item", """
                this.bukkitStack = null; // Paper
        """);
    }
}
