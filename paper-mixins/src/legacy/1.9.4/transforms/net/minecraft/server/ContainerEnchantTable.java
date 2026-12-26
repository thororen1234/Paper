package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerEnchantTable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerEnchantTable", """
        // CraftBukkit start
        import java.util.Map;
        import org.bukkit.Location;

        import org.bukkit.craftbukkit.inventory.CraftInventoryEnchanting;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.enchantment.EnchantItemEvent;
        import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
        import org.bukkit.entity.Player;
        // CraftBukkit end

        """);
        source.replace("before ContainerEnchantTable/anonymous", "head ContainerEnchantTable/anonymous", """
            // CraftBukkit - make type specific (changed from IInventory)
            public InventorySubcontainer enchantSlots = new InventorySubcontainer("Enchant", true, 2) {
        """);
        source.insert("tail ContainerEnchantTable/anonymous/update()", """
                }

                @Override
                public Location getLocation() {
                    return new org.bukkit.Location(world.getWorld(), position.getX(), position.getY(), position.getZ());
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
        source.replace("ContainerEnchantTable/a(IInventory)/call v", """
                    if (itemstack != null) { // CraftBukkit - relax condition
        """);
        source.insert("before ContainerEnchantTable/a(IInventory)/block [17/21]", """
                            // CraftBukkit start
                            CraftItemStack item = CraftItemStack.asCraftMirror(itemstack);
                            PrepareItemEnchantEvent event = new PrepareItemEnchantEvent(player, this.getBukkitView(), this.world.getWorld().getBlockAt(position.getX(), position.getY(), position.getZ()), item, this.costs, i);
                            event.setCancelled(!itemstack.v());
                            this.world.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                for (i = 0; i < 3; ++i) {
                                    this.costs[i] = 0;
                                }
                                return;
                            }
                            // CraftBukkit end

        """);
        source.insert("after ContainerEnchantTable/a(EntityHuman, int)/list", """
                        // CraftBukkit start - Provide an empty enchantment list
                        if (list == null) {
                            list = new java.util.ArrayList<WeightedRandomEnchant>();
                        }
                        // CraftBukkit end
        """);
        source.replace("ContainerEnchantTable/a(EntityHuman, int)/call enchantDone", """
                            // CraftBukkit start
                            Map<org.bukkit.enchantments.Enchantment, Integer> enchants = new java.util.HashMap<org.bukkit.enchantments.Enchantment, Integer>();
                            for (Object obj : list) {
                                WeightedRandomEnchant instance = (WeightedRandomEnchant) obj;
                                enchants.put(org.bukkit.enchantments.Enchantment.getById(Enchantment.getId(instance.enchantment)), instance.level);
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
                                        int enchantId = entry.getKey().getId();
                                        if (Enchantment.c(enchantId) == null) {
                                            continue;
                                        }
        """);
        source.replace("before ContainerEnchantTable/a(EntityHuman, int)/if [6/8]", "after ContainerEnchantTable/a(EntityHuman, int)/call addEnchantment", """
                                        WeightedRandomEnchant weightedrandomenchant = new WeightedRandomEnchant(Enchantment.c(enchantId), entry.getValue());
                                        Items.ENCHANTED_BOOK.a(itemstack, weightedrandomenchant);
                                    } else {
                                        item.addUnsafeEnchantment(entry.getKey(), entry.getValue());
                                    }
                                } catch (IllegalArgumentException e) {
                                    /* Just swallow invalid enchantments */
        """);
        source.insert("before ContainerEnchantTable/a(EntityHuman, int)/if [7/8]", """
                            entityhuman.enchantDone(j);
                            // CraftBukkit end

                            // CraftBukkit - TODO: let plugins change this
        """);
        source.insert("after ContainerEnchantTable/b(EntityHuman)/call b",
        //? if >= 1.10.2 {
            """
                // CraftBukkit Start - If an enchantable was opened from a null location, set the world to the player's world, preventing a crash
                if (this.world == null) {
                    this.world = entityhuman.getWorld();
                }
                // CraftBukkit end
        """);
        //?} else {
        /*    """
                // CraftBukkit Start - If an enchantable was opened from a null location, set the world to the player's world, preventing a crash
                if(this.world == null) {
                    this.world = entityhuman.getWorld();
                }
                // CraftBukkit end
        """);
        *///?}
        source.insert("head ContainerEnchantTable/a(EntityHuman)", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.replace("ContainerEnchantTable/b(EntityHuman, int)/new ItemStack", """
                            // Spigot start
                            ItemStack clone = itemstack1.cloneItemStack();
                            clone.count = 1;
                            ((Slot) this.c.get(0)).set(clone);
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
