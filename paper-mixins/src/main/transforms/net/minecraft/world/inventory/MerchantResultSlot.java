package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MerchantResultSlot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MerchantResultSlot/onTake(Player, ItemStack)/call checkTakeAchievements", """
                // this.checkTakeAchievements(carried); // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent; move to after event is called and not cancelled
        """);
        source.insert("before MerchantResultSlot/onTake(Player, ItemStack)/not_equal_to", """
                // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                io.papermc.paper.event.player.PlayerPurchaseEvent event = null;
                if (offer != null && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                    if (this.merchant instanceof net.minecraft.world.entity.npc.villager.AbstractVillager abstractVillager) {
                        event = new io.papermc.paper.event.player.PlayerTradeEvent(serverPlayer.getBukkitEntity(), (org.bukkit.entity.AbstractVillager) abstractVillager.getBukkitEntity(), offer.asBukkit(), true, true);
                    } else if (this.merchant instanceof org.bukkit.craftbukkit.inventory.CraftMerchantCustom.MinecraftMerchant minecraftMerchant) {
                        event = new io.papermc.paper.event.player.PlayerPurchaseEvent(serverPlayer.getBukkitEntity(), minecraftMerchant.getCraftMerchant(), offer.asBukkit(), false, true);
                    }
                    if (event != null) {
                        if (!event.callEvent()) {
                            carried.setCount(0);
                            player.containerMenu.sendAllDataToRemote();
                            int level = merchant instanceof net.minecraft.world.entity.npc.villager.Villager villager ? villager.getVillagerData().level() : 1;
                            serverPlayer.sendMerchantOffers(player.containerMenu.containerId, merchant.getOffers(), level, merchant.getVillagerXp(), merchant.showProgressBar(), merchant.canRestock());
                            return;
                        }
                        offer = org.bukkit.craftbukkit.inventory.CraftMerchantRecipe.fromBukkit(event.getTrade()).toMinecraft();
                    }
                }
                this.checkTakeAchievements(carried);
                // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.replace("MerchantResultSlot/onTake(Player, ItemStack)/call notifyTrade", """
                        this.merchant.processTrade(offer, event); // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
    }
}
