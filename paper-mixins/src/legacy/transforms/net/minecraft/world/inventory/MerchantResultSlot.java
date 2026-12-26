package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantResultSlot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MerchantResultSlot/onTake(Player, ItemStack)/stack", """
                // this.checkTakeAchievements(stack); // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent; move to after event is called and not cancelled
                MerchantOffer merchantOffer = this.slots.getActiveOffer();
                // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                io.papermc.paper.event.player.PlayerPurchaseEvent event = null;
                if (merchantOffer != null && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                    if (this.merchant instanceof net.minecraft.world.entity.npc.AbstractVillager abstractVillager) {
                        event = new io.papermc.paper.event.player.PlayerTradeEvent(serverPlayer.getBukkitEntity(), (org.bukkit.entity.AbstractVillager) abstractVillager.getBukkitEntity(), merchantOffer.asBukkit(), true, true);
                    } else if (this.merchant instanceof org.bukkit.craftbukkit.inventory.CraftMerchantCustom.MinecraftMerchant) {
                        event = new io.papermc.paper.event.player.PlayerPurchaseEvent(serverPlayer.getBukkitEntity(), merchantOffer.asBukkit(), false, true);
                    }
                    if (event != null) {
                        if (!event.callEvent()) {
                            stack.setCount(0);
                            event.getPlayer().updateInventory();
                            return;
                        }
                        merchantOffer = org.bukkit.craftbukkit.inventory.CraftMerchantRecipe.fromBukkit(event.getTrade()).toMinecraft();
                    }
                }
        """);
        source.replace("MerchantResultSlot/onTake(Player, ItemStack)/merchantOffer", """
                // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.replace("after MerchantResultSlot/onTake(Player, ItemStack)/call take", "before MerchantResultSlot/onTake(Player, ItemStack)/call awardStat", """
                        this.merchant.processTrade(merchantOffer, event); // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
    }
}
