package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnchantmentMenu/anonymous", "    private final Container enchantSlots; // Paper - Add missing InventoryHolders - move down\n");
        source.insert("after EnchantmentMenu/levelClue", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.@org.jspecify.annotations.Nullable CraftEnchantmentView view = null;
            private final org.bukkit.entity.Player player;
            // CraftBukkit end
        """);
        source.insert("before EnchantmentMenu/<init>(int, Inventory, ContainerLevelAccess)/use access", """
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
                this.player = (org.bukkit.entity.Player) inventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.replace("EnchantmentMenu/slotsChanged(Container)/call isEnchantable", "            if (!itemStack.isEmpty()) { // CraftBukkit - relax condition\n");
        source.replace("EnchantmentMenu/slotsChanged(Container)/call setSeed", """
                            fillEnchantmentOffers(this.random, this.enchantmentSeed.get(), bookcases, itemStack, level.registryAccess(), this.costs, this.enchantClue, this.levelClue); // Paper - extracted into net.minecraft.world.inventory.EnchantmentMenu.fillEnchantmentOffers
                            // CraftBukkit start
                            org.bukkit.inventory.ItemStack craftItemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack);
                            org.bukkit.enchantments.EnchantmentOffer[] offers = new org.bukkit.enchantments.EnchantmentOffer[3];
                            for (int j = 0; j < 3; ++j) {
                                org.bukkit.enchantments.Enchantment enchantment = (this.enchantClue[j] >= 0) ? org.bukkit.craftbukkit.enchantments.CraftEnchantment.minecraftHolderToBukkit(holders.byId(this.enchantClue[j])) : null;
                                offers[j] = (enchantment != null) ? new org.bukkit.enchantments.EnchantmentOffer(enchantment, this.levelClue[j], this.costs[j]) : null;
                            }

                            org.bukkit.event.enchantment.PrepareItemEnchantEvent event = new org.bukkit.event.enchantment.PrepareItemEnchantEvent(this.player, this.getBukkitView(), this.access.getLocation().getBlock(), craftItemStack, offers, bookcases);
                            event.setCancelled(!itemStack.isEnchantable());
                            level.getCraftServer().getPluginManager().callEvent(event);
        """);
        source.replace("before EnchantmentMenu/slotsChanged(Container)/ixx", "after EnchantmentMenu/slotsChanged(Container)/array_access [5/12]", """
                            if (event.isCancelled()) {
                                for (int j = 0; j < 3; ++j) {
                                    this.costs[j] = 0;
                                    this.enchantClue[j] = -1;
                                    this.levelClue[j] = -1;
        """);
        source.insert("after EnchantmentMenu/slotsChanged(Container)/if [4/6]", "                        return;\n");
        source.replace("before EnchantmentMenu/slotsChanged(Container)/ix", "after EnchantmentMenu/slotsChanged(Container)/if [6/6]", """
                            for (int j = 0; j < 3; j++) {
                                org.bukkit.enchantments.EnchantmentOffer offer = event.getOffers()[j];
                                if (offer != null) {
                                    this.costs[j] = offer.getCost();
                                    this.enchantClue[j] = holders.getId(org.bukkit.craftbukkit.enchantments.CraftEnchantment
                                        .bukkitToMinecraftHolder(offer.getEnchantment()));
                                    this.levelClue[j] = offer.getEnchantmentLevel();
                                } else {
                                    if (enchantClue[j] != -1) this.costs[j] = 0;
                                    this.enchantClue[j] = -1;
                                    this.levelClue[j] = -1;
        """);
        source.insert("after EnchantmentMenu/slotsChanged(Container)/for_loop [2/3]", "                    // CraftBukkit end\n");
        if (source.version().equals("26.3")) {
            source.insert("before EnchantmentMenu/clickMenuButton(Player, int)", """
                // Paper start - extract offer generation
                // Extracted over modifications in place given nearly every line has diff to account for non-instance fields for
                // cost, enchantment and level clues.
                public static void fillEnchantmentOffers(final RandomSource random, final int seed, final int bookcases, final ItemStack itemStack, final RegistryAccess registryAccess, final int[] costs, final int[] enchantClue, final int[] levelClue) {
                    random.setSeed(seed);

                    for (int ixx = 0; ixx < costs.length; ixx++) {
                        costs[ixx] = EnchantmentHelper.getEnchantmentCost(random, ixx, bookcases, itemStack);
                        enchantClue[ixx] = -1;
                        levelClue[ixx] = -1;
                        if (costs[ixx] < ixx + 1) {
                            costs[ixx] = 0;
                        }
                    }

                    final IdMap<Holder<Enchantment>> holders = registryAccess.lookupOrThrow(Registries.ENCHANTMENT).asHolderIdMap();

                    for (int ix = 0; ix < costs.length; ix++) {
                        if (costs[ix] > 0) {
                            List<EnchantmentInstance> list = getEnchantmentList(registryAccess, itemStack, ix, costs[ix], random, seed);
                            if (!list.isEmpty()) {
                                EnchantmentInstance ench = list.get(random.nextInt(list.size()));
                                enchantClue[ix] = holders.getId(ench.enchantment());
                                levelClue[ix] = ench.level();
                            }
                        }
                    }
                }
                // Paper end - extract offer generation

            """);
        } else {
            source.insert("before EnchantmentMenu/clickMenuButton(Player, int)", """
                // Paper start - extract offer generation
                // Extracted over modifications in place given nearly every line has diff to account for non-instance fields for
                // cost, enchantment and level clues.
                public static void fillEnchantmentOffers(final RandomSource random, final int seed, final int bookcases, final ItemStack itemStack, final net.minecraft.core.RegistryAccess registryAccess, final int[] costs, final int[] enchantClue, final int[] levelClue) {
                    random.setSeed(seed);

                    for (int ixx = 0; ixx < costs.length; ixx++) {
                        costs[ixx] = EnchantmentHelper.getEnchantmentCost(random, ixx, bookcases, itemStack);
                        enchantClue[ixx] = -1;
                        levelClue[ixx] = -1;
                        if (costs[ixx] < ixx + 1) {
                            costs[ixx] = 0;
                        }
                    }

                    final IdMap<Holder<Enchantment>> holders = registryAccess.lookupOrThrow(Registries.ENCHANTMENT).asHolderIdMap();

                    for (int ix = 0; ix < costs.length; ix++) {
                        if (costs[ix] > 0) {
                            List<EnchantmentInstance> list = getEnchantmentList(registryAccess, itemStack, ix, costs[ix], random, seed);
                            if (!list.isEmpty()) {
                                EnchantmentInstance ench = list.get(random.nextInt(list.size()));
                                enchantClue[ix] = holders.getId(ench.enchantment());
                                levelClue[ix] = ench.level();
                            }
                        }
                    }
                }
                // Paper end - extract offer generation

            """);
        }
        source.replace("EnchantmentMenu/clickMenuButton(Player, int)/enchantmentItem", """
                        ItemStack enchantmentItem = itemStack; // Paper - diff on change
        """);
        source.replace("after EnchantmentMenu/clickMenuButton(Player, int)/call registryAccess", "after EnchantmentMenu/clickMenuButton(Player, int)/call onEnchantmentPerformed", """
                        // CraftBukkit start
                        IdMap<Holder<Enchantment>> registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).asHolderIdMap();
                        if (true || !newEnchantment.isEmpty()) {
                            // player.onEnchantmentPerformed(enchantmentItem, enchantmentCost); // Moved down
                            java.util.Map<org.bukkit.enchantments.Enchantment, Integer> enchants = new java.util.HashMap<>();
                            for (EnchantmentInstance instance : newEnchantment) {
                                enchants.put(org.bukkit.craftbukkit.enchantments.CraftEnchantment.minecraftHolderToBukkit(instance.enchantment()), instance.level());
                            }
                            org.bukkit.inventory.ItemStack craftItemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(enchantmentItem);
                            Holder<Enchantment> holder = registry.byId(this.enchantClue[buttonId]);
                            if (holder == null) return;
                            org.bukkit.enchantments.Enchantment hintedEnchantment = org.bukkit.craftbukkit.enchantments.CraftEnchantment.minecraftHolderToBukkit(holder);
                            int hintedEnchantmentLevel = this.levelClue[buttonId];
                            org.bukkit.event.enchantment.EnchantItemEvent event = new org.bukkit.event.enchantment.EnchantItemEvent((org.bukkit.entity.Player) player.getBukkitEntity(), this.getBukkitView(), this.access.getLocation().getBlock(), craftItemStack, this.costs[buttonId], enchants, hintedEnchantment, hintedEnchantmentLevel, buttonId);
                            level.getCraftServer().getPluginManager().callEvent(event);
                            int itemLevel = event.getExpLevelCost();
                            if (event.isCancelled() || (itemLevel > player.experienceLevel && !player.getAbilities().instabuild) || event.getEnchantsToAdd().isEmpty()) {
                                return;
                            }
                            // CraftBukkit end
                            // Paper start
                            enchantmentItem = org.bukkit.craftbukkit.inventory.CraftItemStack.getOrCloneOnMutation(craftItemStack, event.getItem());
                            if (enchantmentItem != itemStack) {
                                this.enchantSlots.setItem(0, enchantmentItem);
                            }
        """);
        source.replace("EnchantmentMenu/clickMenuButton(Player, int)/call transmuteCopy", """
                                enchantmentItem = enchantmentItem.transmuteCopy(Items.ENCHANTED_BOOK);
        """);
        if (source.version().equals("26.3")) {
            source.insert("after EnchantmentMenu/clickMenuButton(Player, int)/if [5/7]", """
                                // Paper end

                                // CraftBukkit start
                                for (java.util.Map.Entry<org.bukkit.enchantments.Enchantment, Integer> entry : event.getEnchantsToAdd().entrySet()) {
                                    Holder<Enchantment> enchantment = org.bukkit.craftbukkit.enchantments.CraftEnchantment.bukkitToMinecraftHolder(entry.getKey());
                                    if (enchantment == null) {
                                        continue;
                                    }
            """);
            source.replace("before EnchantmentMenu/clickMenuButton(Player, int)/enchantment", "after EnchantmentMenu/clickMenuButton(Player, int)/call level", """
                                    enchantmentItem.enchant(enchantment, entry.getValue());
            """);
        } else {
            source.insert("after EnchantmentMenu/clickMenuButton(Player, int)/if [5/7]", "                    // Paper end\n");
            source.replace("before EnchantmentMenu/clickMenuButton(Player, int)/enchantment", "after EnchantmentMenu/clickMenuButton(Player, int)/call level", """
                                // CraftBukkit start
                                for (java.util.Map.Entry<org.bukkit.enchantments.Enchantment, Integer> entry : event.getEnchantsToAdd().entrySet()) {
                                    Holder<Enchantment> enchantment = org.bukkit.craftbukkit.enchantments.CraftEnchantment.bukkitToMinecraftHolder(entry.getKey());
                                    if (enchantment == null) {
                                        continue;
                                    }

                                    enchantmentItem.enchant(enchantment, entry.getValue());
            """);
        }
        source.insert("after EnchantmentMenu/clickMenuButton(Player, int)/enhanced_for_loop", """
                            player.onEnchantmentPerformed(enchantmentItem, enchantmentCost);
                            // CraftBukkit end
        """);
        source.insert("before EnchantmentMenu/clickMenuButton(Player, int)/call consume", "                    // CraftBukkit - TODO: let plugins change this\n");
        if (source.version().equals("26.3")) {
            source.replace("EnchantmentMenu/getEnchantmentList(RegistryAccess, ItemStack, int, int)/call setSeed", """
                    // Paper start - make static and public
                    return getEnchantmentList(access, itemStack, slot, enchantmentCost, this.random, this.enchantmentSeed.get());
                }
                public static List<EnchantmentInstance> getEnchantmentList(final RegistryAccess access, final ItemStack itemStack, final int slot, final int enchantmentCost, final RandomSource random, final int seed) {
                    random.setSeed(seed + slot);
                    // Paper end - make static and public
            """);
            source.replace("EnchantmentMenu/getEnchantmentList(RegistryAccess, ItemStack, int, int)/call stream", """
                    List<EnchantmentInstance> list = EnchantmentHelper.selectEnchantment(random, itemStack, enchantmentCost, tag.get().stream()); // Paper - make static and public
            """);
            source.replace("EnchantmentMenu/getEnchantmentList(RegistryAccess, ItemStack, int, int)/call remove", """
                        list.remove(random.nextInt(list.size())); // Paper - make static and public
            """);
        } else {
            source.replace("EnchantmentMenu/getEnchantmentList(HolderGetter.Provider, ItemStack, int, int)/call setSeed", """
                    // Paper start - make static and public
                    return getEnchantmentList(access, itemStack, slot, enchantmentCost, this.random, this.enchantmentSeed.get());
                }
                public static List<EnchantmentInstance> getEnchantmentList(
                    final HolderGetter.Provider access, final ItemStack itemStack, final int slot, final int enchantmentCost, final RandomSource random, final int seed
                ) {
                    random.setSeed(seed + slot);
                    // Paper end - make static and public
            """);
            source.replace("EnchantmentMenu/getEnchantmentList(HolderGetter.Provider, ItemStack, int, int)/call stream", """
                    List<EnchantmentInstance> list = EnchantmentHelper.selectEnchantment(random, itemStack, enchantmentCost, tag.get().stream()); // Paper - make static and public
            """);
            source.replace("EnchantmentMenu/getEnchantmentList(HolderGetter.Provider, ItemStack, int, int)/call remove", """
                        list.remove(random.nextInt(list.size())); // Paper - make static and public
            """);
        }
        source.insert("before EnchantmentMenu/getEnchantmentSeed()", """
            // Paper start - add enchantment seed update API
            public void setEnchantmentSeed(int seed) {
                this.enchantmentSeed.set(seed);
            }
            // Paper end - add enchantment seed update API

        """);
        source.insert("before EnchantmentMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
        source.insert("after EnchantmentMenu/quickMoveStack(Player, int)", """

            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftEnchantmentView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryEnchanting inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryEnchanting(this.enchantSlots);
                this.view = new org.bukkit.craftbukkit.inventory.view.CraftEnchantmentView(this.player, inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
    }
}
