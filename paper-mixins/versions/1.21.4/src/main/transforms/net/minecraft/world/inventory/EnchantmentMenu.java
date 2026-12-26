package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnchantmentMenu/anonymous", """
            private final Container enchantSlots; // Paper - Add missing InventoryHolders - move down
        """);
        source.insert("after EnchantmentMenu/levelClue", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.CraftEnchantmentView bukkitEntity = null;
            private final org.bukkit.entity.Player player;
            // CraftBukkit end
        """);
        source.insert("before EnchantmentMenu/<init>(int, Inventory, ContainerLevelAccess)/assignment", """
                // Paper start - Add missing InventoryHolders
                this.enchantSlots = new SimpleContainer(this.createBlockHolder(access), 2) { // Paper - Add missing InventoryHolders
                    @Override
                    public void setChanged() {
                        super.setChanged();
                        EnchantmentMenu.this.slotsChanged(this);
                    }

                    // CraftBukkit start
                    @Override
                    public org.bukkit.Location getLocation() {
                        return access.getLocation();
                    }
                    // CraftBukkit end
                };
                // Paper end - Add missing InventoryHolders
        """);
        source.insert("tail EnchantmentMenu/<init>(int, Inventory, ContainerLevelAccess)", """
                this.player = (org.bukkit.entity.Player) playerInventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.replace("EnchantmentMenu/slotsChanged(Container)/call isEnchantable", """
                    if (!item.isEmpty()) { // CraftBukkit - relax condition
        """);
        source.insert("before EnchantmentMenu/slotsChanged(Container)/call broadcastChanges", """
                            // CraftBukkit start
                            org.bukkit.craftbukkit.inventory.CraftItemStack craftItemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(item);
                            org.bukkit.enchantments.EnchantmentOffer[] offers = new org.bukkit.enchantments.EnchantmentOffer[3];
                            for (int j = 0; j < 3; ++j) {
                                org.bukkit.enchantments.Enchantment enchantment = (this.enchantClue[j] >= 0) ? org.bukkit.craftbukkit.enchantments.CraftEnchantment.minecraftHolderToBukkit(holderIdMap.byId(this.enchantClue[j])) : null;
                                offers[j] = (enchantment != null) ? new org.bukkit.enchantments.EnchantmentOffer(enchantment, this.levelClue[j], this.costs[j]) : null;
                            }

                            org.bukkit.event.enchantment.PrepareItemEnchantEvent event = new org.bukkit.event.enchantment.PrepareItemEnchantEvent(this.player, this.getBukkitView(), this.access.getLocation().getBlock(), craftItemStack, offers, i1);
                            event.setCancelled(!item.isEnchantable());
                            level.getCraftServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                for (int j = 0; j < 3; ++j) {
                                    this.costs[j] = 0;
                                    this.enchantClue[j] = -1;
                                    this.levelClue[j] = -1;
                                }
                                return;
                            }

                            for (int j = 0; j < 3; j++) {
                                org.bukkit.enchantments.EnchantmentOffer offer = event.getOffers()[j];
                                if (offer != null) {
                                    this.costs[j] = offer.getCost();
                                    this.enchantClue[j] = holderIdMap.getId(org.bukkit.craftbukkit.enchantments.CraftEnchantment
                                        .bukkitToMinecraftHolder(offer.getEnchantment()));
                                    this.levelClue[j] = offer.getEnchantmentLevel();
                                } else {
                                    this.costs[j] = 0;
                                    this.enchantClue[j] = -1;
                                    this.levelClue[j] = -1;
                                }
                            }
                            // CraftBukkit end

        """);
        source.replace("EnchantmentMenu/clickMenuButton(Player, int)/itemStack", """
                            ItemStack itemStack = item; // Paper - diff on change
        """);
        source.replace("after EnchantmentMenu/clickMenuButton(Player, int)/use List", "after EnchantmentMenu/clickMenuButton(Player, int)/assignment", """
                            // CraftBukkit start
                            IdMap<Holder<Enchantment>> registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).asHolderIdMap();
                            if (true || !enchantmentList.isEmpty()) {
                                // player.onEnchantmentPerformed(item, i); // Moved down
                                java.util.Map<org.bukkit.enchantments.Enchantment, Integer> enchants = new java.util.HashMap<>();
                                for (EnchantmentInstance instance : enchantmentList) {
                                    enchants.put(org.bukkit.craftbukkit.enchantments.CraftEnchantment.minecraftHolderToBukkit(instance.enchantment), instance.level);
                                }
                                org.bukkit.craftbukkit.inventory.CraftItemStack craftItemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack);
                                org.bukkit.enchantments.Enchantment hintedEnchantment = org.bukkit.craftbukkit.enchantments.CraftEnchantment.minecraftHolderToBukkit(registry.byId(this.enchantClue[id]));
                                int hintedEnchantmentLevel = this.levelClue[id];
                                org.bukkit.event.enchantment.EnchantItemEvent event = new org.bukkit.event.enchantment.EnchantItemEvent((org.bukkit.entity.Player) player.getBukkitEntity(), this.getBukkitView(), this.access.getLocation().getBlock(), craftItemStack, this.costs[id], enchants, hintedEnchantment, hintedEnchantmentLevel, id);
                                level.getCraftServer().getPluginManager().callEvent(event);
                                int itemLevel = event.getExpLevelCost();
                                if (event.isCancelled() || (itemLevel > player.experienceLevel && !player.getAbilities().instabuild) || event.getEnchantsToAdd().isEmpty()) {
                                    return;
                                }
                                // CraftBukkit end
                                // Paper start
                                itemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.getOrCloneOnMutation(craftItemStack, event.getItem());
                                if (itemStack != item) {
                                    this.enchantSlots.setItem(0, itemStack);
                                }
                                if (itemStack.is(Items.BOOK)) {
                                    itemStack = itemStack.transmuteCopy(Items.ENCHANTED_BOOK);
        """);
        source.insert("after EnchantmentMenu/clickMenuButton(Player, int)/if [4/6]", """
                                // Paper end

                                // CraftBukkit start
                                for (java.util.Map.Entry<org.bukkit.enchantments.Enchantment, Integer> entry : event.getEnchantsToAdd().entrySet()) {
                                    Holder<Enchantment> nms = org.bukkit.craftbukkit.enchantments.CraftEnchantment.bukkitToMinecraftHolder(entry.getKey());
                                    if (nms == null) {
                                        continue;
                                    }
        """);
        source.replace("before EnchantmentMenu/clickMenuButton(Player, int)/enhanced_for_loop", "after EnchantmentMenu/clickMenuButton(Player, int)/access level", """
                                    EnchantmentInstance weightedrandomenchant = new EnchantmentInstance(nms, entry.getValue());
                                    itemStack.enchant(weightedrandomenchant.enchantment, weightedrandomenchant.level);
        """);
        source.insert("after EnchantmentMenu/clickMenuButton(Player, int)/enhanced_for_loop", """
                                player.onEnchantmentPerformed(item, i);
                                // CraftBukkit end
        """);
        source.insert("before EnchantmentMenu/clickMenuButton(Player, int)/call consume", """
                                // CraftBukkit - TODO: let plugins change this
        """);
        source.insert("head EnchantmentMenu/stillValid(Player)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("tail EnchantmentMenu", """

            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftEnchantmentView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryEnchanting inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryEnchanting(this.enchantSlots);
                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.view.CraftEnchantmentView(this.player, inventory, this);
                return this.bukkitEntity;
            }
            // CraftBukkit end

            // Paper start - add enchantment seed update API
            public void setEnchantmentSeed(int seed) {
                this.enchantmentSeed.set(seed);
            }
            // Paper end - add enchantment seed update API
        """);
    }
}
