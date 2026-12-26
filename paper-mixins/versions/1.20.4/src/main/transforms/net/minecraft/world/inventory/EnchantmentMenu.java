package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EnchantmentMenu/<init>(int, Inventory, ContainerLevelAccess)/call super", "before EnchantmentMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/setChanged()", """
                this.enchantSlots = new SimpleContainer(this.createBlockHolder(context), 2) { // Paper - Add missing InventoryHolders
        """);
        source.replace("after EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/world", "before EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/list", """
                            ItemStack itemstack2 = itemstack; // Paper - diff on change
        """);
        source.replace("EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/flag", """
                                // Paper start
                                itemstack2 = org.bukkit.craftbukkit.inventory.CraftItemStack.getOrCloneOnMutation(item, event.getItem());
                                if (itemstack2 != itemstack) {
                                    this.enchantSlots.setItem(0, itemstack2);
                                }
                                boolean flag = itemstack2.is(Items.BOOK);
                                // Paper end
        """);
        source.insert("before EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/assignment", """
                                    CompoundTag nbttagcompound = itemstack2.getTag(); // Paper - move up
        """);
        source.replace("after EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/assignment", "after EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/call getTag", """
                                    // Paper - move up
        """);
        source.replace("EnchantmentMenu/clickMenuButton(net.minecraft.world.entity.player.Player, int)/call addUnsafeEnchantment", """
                                            CraftItemStack.asCraftMirror(itemstack2).addUnsafeEnchantment(entry.getKey(), entry.getValue()); // Paper
        """);
    }
}
