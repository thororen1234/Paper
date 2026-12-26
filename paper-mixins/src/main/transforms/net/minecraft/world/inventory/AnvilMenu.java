package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AnvilMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AnvilMenu/SLOT_Y_PLACEMENT", """
            // CraftBukkit start
            public static final int DEFAULT_DENIED_COST = -1;
            public int maximumRepairCost = 40;
            private org.bukkit.craftbukkit.inventory.view.CraftAnvilView bukkitEntity;
            // CraftBukkit end
            public boolean bypassEnchantmentLevelRestriction = false; // Paper - bypass anvil level restrictions
        """);
        source.replace("AnvilMenu/mayPickup(Player, boolean)/call get", """
                return (player.hasInfiniteMaterials() || player.experienceLevel >= this.cost.get()) && this.cost.get() > AnvilMenu.DEFAULT_DENIED_COST && hasItem; // CraftBukkit - allow cost 0 like a free item
        """);
        source.replace("AnvilMenu/onTake(Player, ItemStack)/call set", """
                this.cost.set(AnvilMenu.DEFAULT_DENIED_COST); // CraftBukkit - use a variable for set a cost for denied item
        """);
        source.insert("before AnvilMenu/onTake(Player, ItemStack)/equal_to", """
                        // Paper start - AnvilDamageEvent
                        com.destroystokyo.paper.event.block.AnvilDamagedEvent event = new com.destroystokyo.paper.event.block.AnvilDamagedEvent(getBukkitView(), newBlockState != null ? newBlockState.asBlockData() : null);
                        if (!event.callEvent()) {
                            return;
                        } else if (event.getDamageState() == com.destroystokyo.paper.event.block.AnvilDamagedEvent.DamageState.BROKEN) {
                            newBlockState = null;
                        } else {
                            newBlockState = ((org.bukkit.craftbukkit.block.data.CraftBlockData) event.getDamageState().getMaterial().createBlockData()).getState().setValue(AnvilBlock.FACING, state.getValue(AnvilBlock.FACING));
                        }
                        // Paper end - AnvilDamageEvent
        """);
        source.replace("before AnvilMenu/createResult()/call setItem [1/5]", "after AnvilMenu/createResult()/call set [2/10]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY); // CraftBukkit
                                this.cost.set(AnvilMenu.DEFAULT_DENIED_COST); // CraftBukkit - use a variable for set a cost for denied item
        """);
        source.replace("before AnvilMenu/createResult()/call setItem [2/5]", "after AnvilMenu/createResult()/call set [3/10]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY); // CraftBukkit
                                this.cost.set(AnvilMenu.DEFAULT_DENIED_COST); // CraftBukkit - use a variable for set a cost for denied item
        """);
        source.replace("AnvilMenu/createResult()/call getMaxLevel [1/2]", """
                                    if (level > enchantment.getMaxLevel() && !this.bypassEnchantmentLevelRestriction) { // Paper - bypass anvil level restrictions
        """);
        source.replace("before AnvilMenu/createResult()/call setItem [3/5]", "after AnvilMenu/createResult()/call set [5/10]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY); // CraftBukkit
                                this.cost.set(AnvilMenu.DEFAULT_DENIED_COST); // CraftBukkit - use a variable for set a cost for denied item
        """);
        source.replace("before AnvilMenu/createResult()/call get [1/2]", "after AnvilMenu/createResult()/call set [8/10]", """
                        // CraftBukkit start
                        if (this.cost.get() >= this.maximumRepairCost) {
                            this.cost.set(this.maximumRepairCost - 1);
                        // CraftBukkit end
        """);
        source.replace("AnvilMenu/createResult()/call get [2/2]", """
                    if (this.cost.get() >= this.maximumRepairCost && !this.player.hasInfiniteMaterials()) { // CraftBukkit
        """);
        source.replace("AnvilMenu/createResult()/call setItem [4/5]", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), result); // CraftBukkit
        """);
        source.replace("before AnvilMenu/createResult()/call setItem [5/5]", "after AnvilMenu/createResult()/call set [10/10]", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY); // CraftBukkit
                    this.cost.set(AnvilMenu.DEFAULT_DENIED_COST); // CraftBukkit - use a variable for set a cost for denied item
        """);
        source.insert("tail AnvilMenu/createResult()", """
                this.sendAllDataToRemote(); // CraftBukkit - SPIGOT-6686, SPIGOT-7931: Always send completed inventory to stay in sync with client
        """);
        source.insert("after AnvilMenu/setItemName(String)/call createResult", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
        source.insert("after AnvilMenu/getCost()", """

            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftAnvilView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryAnvil inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryAnvil(
                        this.access.getLocation(), this.inputSlots, this.resultSlots);
                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.view.CraftAnvilView(this.player.getBukkitEntity(), inventory, this);
                this.bukkitEntity.updateFromLegacy(inventory);
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
