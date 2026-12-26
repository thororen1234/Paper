package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantResultSlot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MerchantResultSlot/onTake(Player, ItemStack)/use stack", """
                // this.checkTakeAchievements(stack); // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent; move to after event is called and not cancelled
        """);
        source.insert("before MerchantResultSlot/onTake(Player, ItemStack)/not_equal_to", """
                // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                io.papermc.paper.event.player.PlayerPurchaseEvent event = null;
                if (activeOffer != null && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                    if (this.merchant instanceof net.minecraft.world.entity.npc.AbstractVillager abstractVillager) {
                        event = new io.papermc.paper.event.player.PlayerTradeEvent(serverPlayer.getBukkitEntity(), (org.bukkit.entity.AbstractVillager) abstractVillager.getBukkitEntity(), activeOffer.asBukkit(), true, true);
                    } else if (this.merchant instanceof org.bukkit.craftbukkit.inventory.CraftMerchantCustom.MinecraftMerchant) {
                        event = new io.papermc.paper.event.player.PlayerPurchaseEvent(serverPlayer.getBukkitEntity(), activeOffer.asBukkit(), false, true);
                    }
                    if (event != null) {
                        if (!event.callEvent()) {
                            stack.setCount(0);
                            event.getPlayer().updateInventory();
                            int level = merchant instanceof net.minecraft.world.entity.npc.Villager villager ? villager.getVillagerData().getLevel() : 1;
                            serverPlayer.sendMerchantOffers(player.containerMenu.containerId, merchant.getOffers(), level, merchant.getVillagerXp(), merchant.showProgressBar(), merchant.canRestock());
                            return;
                        }
                        activeOffer = org.bukkit.craftbukkit.inventory.CraftMerchantRecipe.fromBukkit(event.getTrade()).toMinecraft();
                    }
                }
                this.checkTakeAchievements(stack);
                // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.replace("MerchantResultSlot/onTake(Player, ItemStack)/call notifyTrade", """
                        this.merchant.processTrade(activeOffer, event); // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
    }
}
