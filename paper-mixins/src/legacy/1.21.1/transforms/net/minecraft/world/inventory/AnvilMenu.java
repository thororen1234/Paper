package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AnvilMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after AnvilMenu/bukkitEntity", "before AnvilMenu/<init>(int, Inventory)", """
            // CraftBukkit end
            public boolean bypassEnchantmentLevelRestriction = false; // Paper - bypass anvil level restrictions

        """);
        source.insert("before AnvilMenu/onTake(Player, ItemStack)/equal_to", """
                        // Paper start - AnvilDamageEvent
                        com.destroystokyo.paper.event.block.AnvilDamagedEvent event = new com.destroystokyo.paper.event.block.AnvilDamagedEvent(getBukkitView(), iblockdata1 != null ? org.bukkit.craftbukkit.block.data.CraftBlockData.fromData(iblockdata1) : null);
                        if (!event.callEvent()) {
                            return;
                        } else if (event.getDamageState() == com.destroystokyo.paper.event.block.AnvilDamagedEvent.DamageState.BROKEN) {
                            iblockdata1 = null;
                        } else {
                            iblockdata1 = ((org.bukkit.craftbukkit.block.data.CraftBlockData) event.getDamageState().getMaterial().createBlockData()).getState().setValue(AnvilBlock.FACING, iblockdata.getValue(AnvilBlock.FACING));
                        }
                        // Paper end - AnvilDamageEvent
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before AnvilMenu/createResult()/if [12/25]", "after AnvilMenu/createResult()/use i2 [2/5]",
            //?} else {
            /*"before AnvilMenu/createResult()/if [12/24]", "head AnvilMenu/createResult()/block [18/31]",
            *///?}
            """
                                    if (i2 > enchantment.getMaxLevel() && !this.bypassEnchantmentLevelRestriction) { // Paper - bypass anvil level restrictions
        """);
        source.insert("after AnvilMenu/setItemName(String)/call createResult", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
    }
}
