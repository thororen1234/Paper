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
        source.insert("tail ContainerEnchantTable/anonymous", """

                // CraftBukkit start
                @Override
                public Location getLocation() {
                    return new org.bukkit.Location(world.getWorld(), position.getX(), position.getY(), position.getZ());
                }
                // CraftBukkit end
        """);
        source.insert("after ContainerEnchantTable/i", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private Player player;
            // CraftBukkit end
        """);
        source.insert("tail ContainerEnchantTable/<init>(PlayerInventory, World, BlockPosition)", """
                // CraftBukkit start
                player = (Player) playerinventory.player.getBukkitEntity();
                // CraftBukkit end
        """);
        source.replace("ContainerEnchantTable/a(IInventory)/call canEnchant", """
                    if (!itemstack.isEmpty()) { // CraftBukkit - relax condition
        """);
        source.replace("ContainerEnchantTable/a(IInventory)/use Object", """
                                        this.h[j] = IRegistry.ENCHANTMENT.a(weightedrandomenchant.enchantment); // CraftBukkit - decompile error
        """);
        source.insert("after ContainerEnchantTable/a(IInventory)/block [17/21]", """

                            // CraftBukkit start
                            CraftItemStack item = CraftItemStack.asCraftMirror(itemstack);
                            org.bukkit.enchantments.EnchantmentOffer[] offers = new EnchantmentOffer[3];
                            for (j = 0; j < 3; ++j) {
                                org.bukkit.enchantments.Enchantment enchantment = (this.h[j] >= 0) ? org.bukkit.enchantments.Enchantment.getByKey(CraftNamespacedKey.fromMinecraft(IRegistry.ENCHANTMENT.getKey(IRegistry.ENCHANTMENT.fromId(this.h[j])))) : null;
                                offers[j] = (enchantment != null) ? new EnchantmentOffer(enchantment, this.i[j], this.costs[j]) : null;
                            }

                            PrepareItemEnchantEvent event = new PrepareItemEnchantEvent(player, this.getBukkitView(), this.world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), item, offers, i);
                            event.setCancelled(!itemstack.canEnchant());
                            this.world.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                for (j = 0; j < 3; ++j) {
                                    this.costs[j] = 0;
                                    this.h[j] = -1;
                                    this.i[j] = -1;
                                }
                                return;
                            }

                            for (j = 0; j < 3; j++) {
                                EnchantmentOffer offer = event.getOffers()[j];
                                if (offer != null) {
                                    this.costs[j] = offer.getCost();
                                    this.h[j] = IRegistry.ENCHANTMENT.a(IRegistry.ENCHANTMENT.get(CraftNamespacedKey.toMinecraft(offer.getEnchantment().getKey())));
                                    this.i[j] = offer.getEnchantmentLevel();
                                } else {
                                    this.costs[j] = 0;
                                    this.h[j] = -1;
                                    this.i[j] = -1;
                                }
                            }
                            // CraftBukkit end
        """);
        source.replace("before ContainerEnchantTable/a(EntityHuman, int)/if [4/9]", "before ContainerEnchantTable/a(EntityHuman, int)/flag", """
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
                            CraftItemStack item = CraftItemStack.asCraftMirror(itemstack);

                            EnchantItemEvent event = new EnchantItemEvent((Player) entityhuman.getBukkitEntity(), this.getBukkitView(), this.world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), item, this.costs[i], enchants, i);
                            this.world.getServer().getPluginManager().callEvent(event);

                            int level = event.getExpLevelCost();
                            if (event.isCancelled() || (level > entityhuman.expLevel && !entityhuman.abilities.canInstantlyBuild) || event.getEnchantsToAdd().isEmpty()) {
                                return false;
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
        source.replace("before ContainerEnchantTable/a(EntityHuman, int)/if [6/9]", "after ContainerEnchantTable/a(EntityHuman, int)/call addEnchantment", """
                                        WeightedRandomEnchant weightedrandomenchant = new WeightedRandomEnchant(nms, entry.getValue());
                                        ItemEnchantedBook.a(itemstack, weightedrandomenchant);
                                    } else {
                                        item.addUnsafeEnchantment(entry.getKey(), entry.getValue());
                                    }
                                } catch (IllegalArgumentException e) {
                                    /* Just swallow invalid enchantments */
        """);
        source.insert("before ContainerEnchantTable/a(EntityHuman, int)/if [7/9]", """
                            entityhuman.enchantDone(itemstack, j);
                            // CraftBukkit end

                            // CraftBukkit - TODO: let plugins change this
        """);
        source.insert("before ContainerEnchantTable/b(EntityHuman)/if", """
                // CraftBukkit Start - If an enchantable was opened from a null location, set the world to the player's world, preventing a crash
                if (this.world == null) {
                    this.world = entityhuman.getWorld();
                }
                // CraftBukkit end
        """);
        source.insert("head ContainerEnchantTable/canUse(EntityHuman)", """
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
