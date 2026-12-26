package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.19.4 {
            "before PotionItem/finishUsingItem(ItemStack, Level, LivingEntity)/use world",
            //?} else {
            /*"before PotionItem/finishUsingItem(ItemStack, Level, LivingEntity)/access isClientSide",
            *///?}
            """
                List<MobEffectInstance> instantLater = new java.util.ArrayList<>(); // Paper - Fix harming potion dupe
        """);
        source.replace("PotionItem/finishUsingItem(ItemStack, Level, LivingEntity)/double_literal", """
                            instantLater.add(mobeffect); // Paper - Fix harming potion dupe
        """);
        source.insert("before PotionItem/finishUsingItem(ItemStack, Level, LivingEntity)/equal_to", """
                // Paper start - Fix harming potion dupe
                for (MobEffectInstance mobeffect : instantLater) {
                    mobeffect.getEffect().applyInstantenousEffect(entityhuman, entityhuman, user, mobeffect.getAmplifier(), 1.0D);
                }
                // Paper end
        """);
        source.insert("after PotionItem/finishUsingItem(ItemStack, Level, LivingEntity)/equal_to", """
                    // Paper start - Fix harming potion dupe
                    if (user.getHealth() <= 0 && !user.level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY)) {
                        user.spawnAtLocation(new ItemStack(Items.GLASS_BOTTLE), 0);
                        return ItemStack.EMPTY;
                    }
                    // Paper end
        """);
        //? if >= 1.19.4 {
        source.insert("after PotionItem/useOn(UseOnContext)/call is", """
                    // Paper start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityhuman, blockposition, Blocks.MUD.defaultBlockState()).isCancelled()) {
                        entityhuman.containerMenu.sendAllDataToRemote();
                        return InteractionResult.PASS;
                    }
                    // Paper end
        """);
        //?}
    }
}
