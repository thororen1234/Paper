package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PotionItem/finishUsingItem(ItemStack, Level, LivingEntity)/use world", """
                List<net.minecraft.world.effect.MobEffectInstance> instantLater = new java.util.ArrayList<>(); // Paper - Fix harming potion dupe
        """);
        source.replace("PotionItem/finishUsingItem(ItemStack, Level, LivingEntity)/double_literal", """
                            instantLater.add(mobeffect); // Paper
        """);
        source.insert("before PotionItem/finishUsingItem(ItemStack, Level, LivingEntity)/equal_to", """
                // Paper start - Fix harming potion dupe
                for (net.minecraft.world.effect.MobEffectInstance mobeffect : instantLater) {
                    mobeffect.getEffect().value().applyInstantenousEffect(entityhuman, entityhuman, user, mobeffect.getAmplifier(), 1.0D);
                }
                // Paper end - Fix harming potion dupe
        """);
        source.insert("after PotionItem/finishUsingItem(ItemStack, Level, LivingEntity)/equal_to", """
                    // Paper start - Fix harming potion dupe
                    if (user.getHealth() <= 0 && !user.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY)) {
                        user.spawnAtLocation(new ItemStack(Items.GLASS_BOTTLE), 0);
                        return ItemStack.EMPTY;
                    }
                    // Paper end - Fix harming potion dupe
        """);
        source.insert("after PotionItem/useOn(UseOnContext)/call is", """
                    // Paper start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityhuman, blockposition, Blocks.MUD.defaultBlockState())) {
                        entityhuman.containerMenu.sendAllDataToRemote();
                        return InteractionResult.PASS;
                    }
                    // Paper end
        """);
    }
}
