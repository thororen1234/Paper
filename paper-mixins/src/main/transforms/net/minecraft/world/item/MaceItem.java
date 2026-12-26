package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MaceItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MaceItem/hurtEnemy(ItemStack, LivingEntity, LivingEntity)/call canSmashAttack", """
                // Paper start - Add EntityAttemptSmashAttackEvent
                final boolean canSmashAttack = canSmashAttack(attacker);
                io.papermc.paper.event.entity.EntityAttemptSmashAttackEvent event = new io.papermc.paper.event.entity.EntityAttemptSmashAttackEvent(attacker.getBukkitEntity(), mob.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemStack), canSmashAttack);
                event.callEvent();
                final org.bukkit.event.Event.Result result = event.getResult();
                if (result == org.bukkit.event.Event.Result.ALLOW || (canSmashAttack && result == org.bukkit.event.Event.Result.DEFAULT)) {
                // Paper end - Add EntityAttemptSmashAttackEvent
        """);
        source.replace("MaceItem/knockback(Level, Entity, Entity)/call push", """
                        nearby.push(knockbackVector.x, 0.7F, knockbackVector.z, attacker); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
    }
}
