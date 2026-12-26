package io.papermc.paper.transforms.net.minecraft.world.entity.monster.creaking;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Creaking implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Creaking/push(double, double, double)", "after Creaking/push(double, double, double)/x", """
            public void push(double x, double y, double z, @Nullable Entity pushingEntity) { // Paper - add push source entity param
        """);
        source.replace("Creaking/push(double, double, double)/use x", """
                    super.push(x, y, z, pushingEntity); // Paper - add push source entity param
        """);
        source.replace("before Creaking/tearDown()/use Entity", "tail Creaking/tearDown()", """
                this.remove(Entity.RemovalReason.DISCARDED, null); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head Creaking/knockback(double, double, double)", "after Creaking/knockback(double, double, double)/x", """
            public void knockback(double strength, double x, double z, @Nullable Entity attacker, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause cause) { // Paper - knockback events
        """);
        source.replace("Creaking/knockback(double, double, double)/use x", """
                    super.knockback(strength, x, z, attacker, cause); // Paper - knockback events
        """);
    }
}
