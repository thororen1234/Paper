package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before EnchantmentMenu/<init>(int, Inventory, ContainerLevelAccess)/new SimpleContainer", "after EnchantmentMenu/<init>(int, Inventory, ContainerLevelAccess)/use SimpleContainer",
            //?} else {
            /*"after EnchantmentMenu/<init>(int, Inventory, ContainerLevelAccess)/call super", "before EnchantmentMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/setChanged()",
            *///?}
            """
                this.enchantSlots = new SimpleContainer(this.createBlockHolder(context), 2) { // Paper - Add missing InventoryHolders
        """);
        source.replace(
            //? if >= 1.21.3 {
            "EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/itemstack2",
            //?} else {
            /*"after EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/world", "before EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/list",
            *///?}
            """
                            ItemStack itemstack2 = itemstack; // Paper - diff on change
        """);
        source.replace("before EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/call is", "after EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/assignment", """
                                // Paper start
                                itemstack2 = org.bukkit.craftbukkit.inventory.CraftItemStack.getOrCloneOnMutation(item, event.getItem());
                                if (itemstack2 != itemstack) {
        """);
        source.insert("after EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/if [5/8]", """
                                if (itemstack2.is(Items.BOOK)) {
                                    itemstack2 = itemstack2.transmuteCopy(Items.ENCHANTED_BOOK);
                                    this.enchantSlots.setItem(0, itemstack2);
                                }
                                // Paper end
        """);
        source.insert("tail EnchantmentMenu", """

            // Paper start - add enchantment seed update API
            public void setEnchantmentSeed(int seed) {
                this.enchantmentSeed.set(seed);
            }
            // Paper end - add enchantment seed update API
        """);
    }
}
