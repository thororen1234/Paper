package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AnvilMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.18.2 {
        /*source.replace("head AnvilMenu/mayPickup(Player, boolean)/block", "tail AnvilMenu/mayPickup(Player, boolean)", """
                return (player.getAbilities().instabuild || player.experienceLevel >= this.cost.get()) && this.cost.get() >= 0; // Paper - fix anvil prepare event not working with 0 xp
        """);
        *///?}
        source.insert("before AnvilMenu/onTake(Player, ItemStack)/equal_to", """
                        // Paper start
                        com.destroystokyo.paper.event.block.AnvilDamagedEvent event = new com.destroystokyo.paper.event.block.AnvilDamagedEvent(getBukkitView(), iblockdata1 != null ? org.bukkit.craftbukkit.block.data.CraftBlockData.fromData(iblockdata1) : null);
                        if (!event.callEvent()) {
                            return;
                        } else if (event.getDamageState() == com.destroystokyo.paper.event.block.AnvilDamagedEvent.DamageState.BROKEN) {
                            iblockdata1 = null;
                        } else {
                            iblockdata1 = ((org.bukkit.craftbukkit.block.data.CraftBlockData) event.getDamageState().getMaterial().createBlockData()).getState().setValue(AnvilBlock.FACING, iblockdata.getValue(AnvilBlock.FACING));
                        }
                        // Paper end
        """);
        source.insert("tail AnvilMenu/setItemName(String)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 2); // Paper
        """);
    }
}
