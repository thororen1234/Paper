package io.papermc.paper.transforms.net.minecraft.world.entity.animal.armadillo;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Armadillo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Armadillo/actuallyHurt(ServerLevel, DamageSource, float)/dmg", "after Armadillo/actuallyHurt(ServerLevel, DamageSource, float)/call actuallyHurt", """
            // CraftBukkit start - void -> boolean
            public boolean actuallyHurt(final ServerLevel level, final DamageSource source, final float dmg, org.bukkit.event.entity.EntityDamageEvent event) {
                boolean damageResult = super.actuallyHurt(level, source, dmg, event);
                if (!damageResult) return false;
                // CraftBukkit end
        """);
        source.insert("tail Armadillo/actuallyHurt(ServerLevel, DamageSource, float)", "        return true; // CraftBukkit\n");
        if (source.version().equals("26.4.1")) {
            source.replace("Armadillo/brushOffScute(Entity, ItemStack)/tool", """
                // Paper start - block dispense events - expose if armadillo is eligible for brushing
                public boolean probeBrushOffScute(final @Nullable Entity interactingEntity, final ItemStack tool) {
            """);
            source.insert("after Armadillo/brushOffScute(Entity, ItemStack)/if [1/2]", """
                    return true;
                }
                // Paper end - block dispense events - expose if armadillo is eligible for brushing

                public boolean brushOffScute(final @Nullable Entity interactingEntity, final ItemStack tool) {
                    if (!probeBrushOffScute(interactingEntity, tool)) return false; // Paper - block dispense events - expose if armadillo is eligible for brushing - move up
            """);
        }
    }
}
