package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerEnchantTable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """

        // CraftBukkit start
        import java.util.Collections;
        import java.util.Map;
        import org.bukkit.Location;
        import org.bukkit.NamespacedKey;
        import org.bukkit.craftbukkit.inventory.CraftInventoryEnchanting;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.util.CraftNamespacedKey;
        import org.bukkit.enchantments.EnchantmentOffer;
        import org.bukkit.event.enchantment.EnchantItemEvent;
        import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
        import org.bukkit.entity.Player;
        // CraftBukkit end
        """);
        source.insert("after ContainerEnchantTable/levels", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private Player player;
            // CraftBukkit end
        """);
        source.insert("after ContainerEnchantTable/<init>(int, PlayerInventory, ContainerAccess)/anonymous/update()", """

                    // CraftBukkit start
                    @Override
                    public Location getLocation() {
                        return containeraccess.getLocation();
                    }
                    // CraftBukkit end
        """);
        source.insert("tail ContainerEnchantTable/<init>(int, PlayerInventory, ContainerAccess)", """
                // CraftBukkit start
                player = (Player) playerinventory.player.getBukkitEntity();
                // CraftBukkit end
        """);
        source.replace("before ContainerEnchantTable/a(IInventory)/call canEnchant", "before ContainerEnchantTable/a(IInventory)/world", """
                    if (!itemstack.isEmpty()) { // CraftBukkit - relax condition
        """);
        source.replace("ContainerEnchantTable/a(IInventory)/use Object", """
                                        this.enchantments[j] = IRegistry.ENCHANTMENT.a(weightedrandomenchant.enchantment); // CraftBukkit - decompile error
        """);
        source.insert("after ContainerEnchantTable/a(IInventory)/block [17/21]", """

                            // CraftBukkit start
                            CraftItemStack item = CraftItemStack.asCraftMirror(itemstack);
                            org.bukkit.enchantments.EnchantmentOffer[] offers = new EnchantmentOffer[3];
                            for (j = 0; j < 3; ++j) {
                                org.bukkit.enchantments.Enchantment enchantment = (this.enchantments[j] >= 0) ? org.bukkit.enchantments.Enchantment.getByKey(CraftNamespacedKey.fromMinecraft(IRegistry.ENCHANTMENT.getKey(IRegistry.ENCHANTMENT.fromId(this.enchantments[j])))) : null;
                                offers[j] = (enchantment != null) ? new EnchantmentOffer(enchantment, this.levels[j], this.costs[j]) : null;
                            }

                            PrepareItemEnchantEvent event = new PrepareItemEnchantEvent(player, this.getBukkitView(), containerAccess.getLocation().getBlock(), item, offers, i);
                            event.setCancelled(!itemstack.canEnchant());
                            world.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                for (j = 0; j < 3; ++j) {
                                    this.costs[j] = 0;
                                    this.enchantments[j] = -1;
                                    this.levels[j] = -1;
                                }
                                return;
                            }

                            for (j = 0; j < 3; j++) {
                                EnchantmentOffer offer = event.getOffers()[j];
                                if (offer != null) {
                                    this.costs[j] = offer.getCost();
                                    this.enchantments[j] = IRegistry.ENCHANTMENT.a(IRegistry.ENCHANTMENT.get(CraftNamespacedKey.toMinecraft(offer.getEnchantment().getKey())));
                                    this.levels[j] = offer.getEnchantmentLevel();
                                } else {
                                    this.costs[j] = 0;
                                    this.enchantments[j] = -1;
                                    this.levels[j] = -1;
                                }
                            }
                            // CraftBukkit end
        """);
        source.replace("before ContainerEnchantTable/a(EntityHuman, int)/if [3/8]", "before ContainerEnchantTable/a(EntityHuman, int)/flag", """
                        // CraftBukkit start
                        if (true || !list.isEmpty()) {
                            // entityhuman.enchantDone(itemstack, j); // Moved down
        """);
        source.insert("after ContainerEnchantTable/a(EntityHuman, int)/flag", """
                            Map<org.bukkit.enchantments.Enchantment, Integer> enchants = new java.util.HashMap<org.bukkit.enchantments.Enchantment, Integer>();
                            for (Object obj : list) {
                                WeightedRandomEnchant instance = (WeightedRandomEnchant) obj;
                                enchants.put(org.bukkit.enchantments.Enchantment.getByKey(CraftNamespacedKey.fromMinecraft(IRegistry.ENCHANTMENT.getKey(instance.enchantment))), instance.level);
                            }
                            CraftItemStack item = CraftItemStack.asCraftMirror(itemstack2);

                            EnchantItemEvent event = new EnchantItemEvent((Player) entityhuman.getBukkitEntity(), this.getBukkitView(), containerAccess.getLocation().getBlock(), item, this.costs[i], enchants, i);
                            world.getServer().getPluginManager().callEvent(event);

                            int level = event.getExpLevelCost();
                            if (event.isCancelled() || (level > entityhuman.expLevel && !entityhuman.abilities.canInstantlyBuild) || event.getEnchantsToAdd().isEmpty()) {
                                return;
                            }
        """);
        source.replace("before ContainerEnchantTable/a(EntityHuman, int)/k", "after ContainerEnchantTable/a(EntityHuman, int)/call get", """
                            for (Map.Entry<org.bukkit.enchantments.Enchantment, Integer> entry : event.getEnchantsToAdd().entrySet()) {
                                try {
                                    if (flag) {
                                        NamespacedKey enchantId = entry.getKey().getKey();
                                        Enchantment nms = IRegistry.ENCHANTMENT.get(CraftNamespacedKey.toMinecraft(enchantId));
                                        if (nms == null) {
                                            continue;
                                        }
        """);
        source.replace("before ContainerEnchantTable/a(EntityHuman, int)/if [5/8]", "after ContainerEnchantTable/a(EntityHuman, int)/call addEnchantment", """
                                        WeightedRandomEnchant weightedrandomenchant = new WeightedRandomEnchant(nms, entry.getValue());
                                        ItemEnchantedBook.a(itemstack2, weightedrandomenchant);
                                    } else {
                                        item.addUnsafeEnchantment(entry.getKey(), entry.getValue());
                                    }
                                } catch (IllegalArgumentException e) {
                                    /* Just swallow invalid enchantments */
        """);
        source.insert("before ContainerEnchantTable/a(EntityHuman, int)/if [6/8]", """
                            entityhuman.enchantDone(itemstack, j);
                            // CraftBukkit end

                            // CraftBukkit - TODO: let plugins change this
        """);
        source.insert("head ContainerEnchantTable/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.replace("ContainerEnchantTable/shiftClick(EntityHuman, int)/new ItemStack", """
                            // Spigot start
                            ItemStack clone = itemstack1.cloneItemStack();
                            clone.setCount(1);
                            ((Slot) this.slots.get(0)).set(clone);
                            // Spigot end
        """);
        source.insert("tail ContainerEnchantTable", """

            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryEnchanting inventory = new CraftInventoryEnchanting(this.enchantSlots);
                bukkitEntity = new CraftInventoryView(this.player, inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
