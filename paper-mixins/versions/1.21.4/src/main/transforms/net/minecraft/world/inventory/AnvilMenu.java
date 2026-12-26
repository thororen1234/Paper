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
        source.replace("head AnvilMenu/mayPickup(Player, boolean)/block", "tail AnvilMenu/mayPickup(Player, boolean)", """
                return (player.hasInfiniteMaterials() || player.experienceLevel >= this.cost.get()) && this.cost.get() > AnvilMenu.DEFAULT_DENIED_COST && hasStack; // CraftBukkit - allow cost 0 like a free item
        """);
        source.replace("AnvilMenu/onTake(Player, ItemStack)/call set", """
                this.cost.set(AnvilMenu.DEFAULT_DENIED_COST); // CraftBukkit - use a variable for set a cost for denied item
        """);
        source.insert("before AnvilMenu/onTake(Player, ItemStack)/equal_to", """
                        // Paper start - AnvilDamageEvent
                        com.destroystokyo.paper.event.block.AnvilDamagedEvent event = new com.destroystokyo.paper.event.block.AnvilDamagedEvent(getBukkitView(), blockState1 != null ? org.bukkit.craftbukkit.block.data.CraftBlockData.fromData(blockState1) : null);
                        if (!event.callEvent()) {
                            return;
                        } else if (event.getDamageState() == com.destroystokyo.paper.event.block.AnvilDamagedEvent.DamageState.BROKEN) {
                            blockState1 = null;
                        } else {
                            blockState1 = ((org.bukkit.craftbukkit.block.data.CraftBlockData) event.getDamageState().getMaterial().createBlockData()).getState().setValue(AnvilBlock.FACING, blockState.getValue(AnvilBlock.FACING));
                        }
                        // Paper end - AnvilDamageEvent
        """);
        source.replace("head AnvilMenu/createResult()/block [5/32]", "after AnvilMenu/createResult()/call set [2/10]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY); // CraftBukkit
                                this.cost.set(AnvilMenu.DEFAULT_DENIED_COST); // CraftBukkit - use a variable for set a cost for denied item
        """);
        source.replace("head AnvilMenu/createResult()/block [8/32]", "after AnvilMenu/createResult()/call set [3/10]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY); // CraftBukkit
                                this.cost.set(AnvilMenu.DEFAULT_DENIED_COST); // CraftBukkit - use a variable for set a cost for denied item
        """);
        source.replace("before AnvilMenu/createResult()/if [12/25]", "after AnvilMenu/createResult()/greater_than [2/4]", """
                                    if (intValue > enchantment.getMaxLevel() && !this.bypassEnchantmentLevelRestriction) { // Paper - bypass anvil level restrictions
        """);
        source.replace("head AnvilMenu/createResult()/block [21/32]", "after AnvilMenu/createResult()/call set [5/10]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY); // CraftBukkit
                                this.cost.set(AnvilMenu.DEFAULT_DENIED_COST); // CraftBukkit - use a variable for set a cost for denied item
        """);
        source.replace("before AnvilMenu/createResult()/if [21/25]", "tail AnvilMenu/createResult()/block [27/32]", """
                        // CraftBukkit start
                        if (this.cost.get() >= this.maximumRepairCost) {
                            this.cost.set(this.maximumRepairCost - 1);
                        // CraftBukkit end
        """);
        source.replace("before AnvilMenu/createResult()/if [22/25]", "after AnvilMenu/createResult()/call get [2/2]", """
                    if (this.cost.get() >= this.maximumRepairCost && !this.player.getAbilities().instabuild) { // CraftBukkit
        """);
        source.replace("before AnvilMenu/createResult()/use this [22/25]", "before AnvilMenu/createResult()/call broadcastChanges", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), itemStack); // CraftBukkit
        """);
        source.replace("head AnvilMenu/createResult()/block [32/32]", "tail AnvilMenu/createResult()/block [32/32]", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY); // CraftBukkit
                    this.cost.set(AnvilMenu.DEFAULT_DENIED_COST); // CraftBukkit - use a variable for set a cost for denied item
        """);
        source.insert("tail AnvilMenu/createResult()", """
                this.sendAllDataToRemote(); // CraftBukkit - SPIGOT-6686, SPIGOT-7931: Always send completed inventory to stay in sync with client
        """);
        source.insert("after AnvilMenu/setItemName(String)/call createResult", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
        source.insert("tail AnvilMenu", """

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
