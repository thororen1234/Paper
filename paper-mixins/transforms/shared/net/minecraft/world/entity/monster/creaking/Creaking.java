package io.papermc.paper.transforms.net.minecraft.world.entity.monster.creaking;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Creaking implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Creaking/push(double, double, double)/xa", """
            public void push(final double xa, final double ya, final double za, @Nullable Entity pushingEntity) { // Paper - add push source entity param
        """);
        source.replace("Creaking/push(double, double, double)/call push", """
                    super.push(xa, ya, za, pushingEntity); // Paper - add push source entity param
        """);
        source.replace("Creaking/tearDown()/call remove", "        this.remove(Entity.RemovalReason.DISCARDED, null); // CraftBukkit - add Bukkit remove cause\n");
        source.replace("Creaking/knockback(double, double, double, DamageSource, float, boolean)/xd", """
            public void knockback(final double power, final double xd, final double zd, final DamageSource source, final float damage, final boolean comesFromEffect, @Nullable final Entity attacker, final io.papermc.paper.event.entity.EntityKnockbackEvent.Cause cause) { // Paper - knockback events
        """);
        source.replace("Creaking/knockback(double, double, double, DamageSource, float, boolean)/call knockback", """
                    super.knockback(power, xd, zd, source, damage, comesFromEffect, attacker, cause); // Paper - knockback events
        """);
    }
}
