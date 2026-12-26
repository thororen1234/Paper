package io.papermc.paper.transforms.net.minecraft.world.item.enchantment;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Enchantment implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Enchantment/doPostPiercingAttack(ServerLevel, int, EnchantedItemInUse, Entity)/call apply", """
                    // Paper start - EntityLungeEvent
                    e -> {
                        int level = enchantmentLevel;
                        if (user instanceof LivingEntity livingEntity) {
                            final io.papermc.paper.event.entity.EntityLungeEvent event = new io.papermc.paper.event.entity.EntityLungeEvent(livingEntity.getBukkitEntity(), level);
                            if (!event.callEvent()) {
                                return;
                            }

                            level = event.getLungePower();
                        }

                        e.apply(serverLevel, level, item, user, user.position());
                    }
                    // Paper end - EntityLungeEvent
        """);
    }
}
