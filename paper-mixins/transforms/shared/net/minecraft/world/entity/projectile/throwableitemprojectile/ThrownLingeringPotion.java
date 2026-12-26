package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.throwableitemprojectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownLingeringPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrownLingeringPotion/onHitAsPotion(ServerLevel, ItemStack, HitResult)/level", """
            public boolean onHitAsPotion(final ServerLevel level, final ItemStack potionItem, final @org.jspecify.annotations.Nullable HitResult hitResult) { // Paper - More projectile API
        """);
        source.insert("before ThrownLingeringPotion/onHitAsPotion(ServerLevel, ItemStack, HitResult)/call addFreshEntity", """
                boolean noEffects = !this.getItem().getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY).hasEffects(); // Paper - Fix potions splash events
                // CraftBukkit start
                org.bukkit.event.entity.LingeringPotionSplashEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callLingeringPotionSplashEvent(this, hitResult, cloud);
                if (!(event.isCancelled() || cloud.isRemoved() || (!event.allowsEmptyCreation() && (noEffects && !cloud.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS).hasEffects())))) { // Paper - don't spawn area effect cloud if the effects were empty and not changed during the event handling
        """);
        source.insert("after ThrownLingeringPotion/onHitAsPotion(ServerLevel, ItemStack, HitResult)/call addFreshEntity", """
                } else {
                    cloud.discard(null);
                }
                // CraftBukkit end
                return !event.isCancelled(); // Paper - Fix potions splash events
        """);
    }
}
