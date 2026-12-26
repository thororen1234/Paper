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
                if (tag == null || !tag.contains("Enchantments", 9)) {
                    return;
                }
                ListTag list = tag.getList("Enchantments", 10);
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
                    if (display.contains("Name", 8)) {
                        String json = display.getString("Name");
                        if (json != null && json.contains("\\u00A7")) {
                            try {
                                display.put("Name", convert(json));
                            } catch (com.google.gson.JsonParseException jsonparseexception) {
                                display.remove("Name");
                            }
                        }
                    }
                    if (display.contains("Lore", 9)) {
                        ListTag list = display.getList("Lore", 8);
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
                if (component.getContents() instanceof net.minecraft.network.chat.contents.LiteralContents literalContents && literalContents.text().contains("\\u00A7") && component.getSiblings().isEmpty()) {
                    // Only convert if the root component is a single comp with legacy in it, don't convert already normal components
                    component = org.bukkit.craftbukkit.util.CraftChatMessage.fromString(literalContents.text())[0];
                }
                return net.minecraft.nbt.StringTag.valueOf(org.bukkit.craftbukkit.util.CraftChatMessage.toJSON(component));
            }
            // Paper end

        """);
        source.insert("before ItemStack/load(CompoundTag)/call verifyTagAfterLoad", """
                    this.processEnchantOrder(this.tag); // Paper
                    this.processText(); // Paper
        """);
        source.replace("head ItemStack/isEmpty()", "tail ItemStack/isEmpty()", """
                return this == ItemStack.EMPTY || this.item == null || this.item == Items.AIR || this.count <= 0; // Paper
        """);
        source.replace("ItemStack/useOn(UseOnContext, InteractionHand)/use BucketItem", """
                    if (!(this.getItem() instanceof BucketItem/* || this.getItem() instanceof SolidBucketItem*/)) { // if not bucket // Paper - capture block states for snow buckets
        """);
        source.insert("after ItemStack/useOn(UseOnContext, InteractionHand)/call setBlock", """
                                if (blockstate instanceof org.bukkit.craftbukkit.block.CapturedBlockState capturedBlockState) capturedBlockState.checkTreeBlockHack(); // Paper
        """);
        source.replace("after ItemStack/useOn(UseOnContext, InteractionHand)/call callBlockMultiPlaceEvent", "before ItemStack/useOn(UseOnContext, InteractionHand)/call callBlockPlaceEvent", """
                        } else if (blocks.size() == 1 && item != Items.POWDER_SNOW_BUCKET) { // Paper - don't call event twice for snow buckets
        """);
        source.insert("after ItemStack/useOn(UseOnContext, InteractionHand)/call updateInventory", """
                            world.capturedTileEntities.clear(); // Paper - clear out tile entities as chests and such will pop loot
        """);
        source.replace("ItemStack/useOn(UseOnContext, InteractionHand)/call onPlace", """
                                    block.getBlock().onPlace(block, world, newblockposition, oldBlock, true, itemactioncontext); // Paper - pass itemactioncontext
        """);
        source.replace("after ItemStack/useOn(UseOnContext, InteractionHand)/tileentityjukebox", "before ItemStack/useOn(UseOnContext, InteractionHand)/call of", """

                                    tileentityjukebox.setFirstItem(this.copy()); // Paper - sync this with record item, jukebox has now an inventory
        """);
        source.replace("before ItemStack/useOn(UseOnContext, InteractionHand)/if [22/25]", "before ItemStack/useOn(UseOnContext, InteractionHand)/try", """
                            if ((this.item instanceof SignItem || this.item instanceof HangingSignItem) && SignItem.openSign != null) { // Paper - trigger the hanging sign text editor now
        """);
        source.replace("before ItemStack/hurt(int, RandomSource, ServerPlayer)", "head ItemStack/hurt(int, RandomSource, ServerPlayer)", """
            public boolean hurt(int amount, RandomSource random, @Nullable LivingEntity player) { // Paper - allow any living entity instead of only ServerPlayers
        """);
        source.insert("before ItemStack/hurt(int, RandomSource, ServerPlayer)/minus_assignment", """
                        int originalDamage = amount; // Paper
        """);
        source.replace("before ItemStack/hurt(int, RandomSource, ServerPlayer)/if [4/8]", "after ItemStack/hurt(int, RandomSource, ServerPlayer)/event", """
                        if (player instanceof ServerPlayer serverPlayer) { // Paper
                            PlayerItemDamageEvent event = new PlayerItemDamageEvent(serverPlayer.getBukkitEntity(), CraftItemStack.asCraftMirror(this), amount, originalDamage); // Paper
        """);
        source.insert("tail ItemStack/hurt(int, RandomSource, ServerPlayer)/block [7/11]", """
                            // Paper start - EntityDamageItemEvent
                        } else if (player != null) {
                            io.papermc.paper.event.entity.EntityDamageItemEvent event = new io.papermc.paper.event.entity.EntityDamageItemEvent(player.getBukkitLivingEntity(), CraftItemStack.asCraftMirror(this), amount);
                            if (!event.callEvent()) {
                                return false;
                            }
                            amount = event.getDamage();
                            // Paper end
        """);
        source.replace("before ItemStack/hurt(int, RandomSource, ServerPlayer)/if [8/8]", "after ItemStack/hurt(int, RandomSource, ServerPlayer)/call trigger", """
                    if (player instanceof ServerPlayer serverPlayer && amount != 0) { // Paper
                        CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(serverPlayer, this, this.getDamageValue() + amount); // Paper
        """);
        source.replace("ItemStack/hurtAndBreak(int, T, Consumer<T>)/call hurt", """
                        if (this.hurt(amount, entity.getRandom(), entity /*instanceof ServerPlayer ? (ServerPlayer) entity : null*/)) { // Paper - pass LivingEntity for EntityItemDamageEvent
        """);
        source.replace("head ItemStack/copy()", "after ItemStack/copy()/call isEmpty", """
                // Paper start
                return this.copy(false);
            }

            public ItemStack copy(boolean originalItem) {
                if (!originalItem && this.isEmpty()) {
                    // Paper end
        """);
        source.replace("ItemStack/copy()/itemstack", """
                    ItemStack itemstack = new ItemStack(originalItem ? this.item : this.getItem(), this.count); // Paper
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
