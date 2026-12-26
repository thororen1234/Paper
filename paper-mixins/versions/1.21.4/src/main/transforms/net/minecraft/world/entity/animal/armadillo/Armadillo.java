package io.papermc.paper.transforms.net.minecraft.world.entity.animal.armadillo;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Armadillo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Armadillo/customServerAiStep(ServerLevel)/member_reference", """
                    this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after Armadillo/customServerAiStep(ServerLevel)/if [2/2]", """
                    this.forceDrops = false; // CraftBukkit
        """);
        source.replace("head Armadillo/actuallyHurt(ServerLevel, DamageSource, float)", "after Armadillo/actuallyHurt(ServerLevel, DamageSource, float)/use level", """
            // CraftBukkit start - void -> boolean
            public boolean actuallyHurt(ServerLevel level, DamageSource damageSource, float amount, org.bukkit.event.entity.EntityDamageEvent event) {
                boolean damageResult = super.actuallyHurt(level, damageSource, amount, event);
                if (!damageResult) return false;
                // CraftBukkit end
        """);
        source.insert("tail Armadillo/actuallyHurt(ServerLevel, DamageSource, float)", """
                return true; // CraftBukkit
        """);
        source.insert("before Armadillo/brushOffScute()/use Items", """
                        this.forceDrops = true; // CraftBukkit
        """);
        source.insert("before Armadillo/brushOffScute()/use GameEvent", """
                        this.forceDrops = false; // CraftBukkit
        """);
    }
}
