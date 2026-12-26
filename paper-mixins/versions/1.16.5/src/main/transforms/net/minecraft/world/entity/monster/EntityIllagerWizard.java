package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityIllagerWizard implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityIllagerWizard/PathfinderGoalCastSpell/e()/call j", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleEntitySpellCastEvent(EntityIllagerWizard.this, this.getCastSpell())) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
