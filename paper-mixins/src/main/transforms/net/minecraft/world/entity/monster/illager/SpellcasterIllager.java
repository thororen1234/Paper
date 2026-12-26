package io.papermc.paper.transforms.net.minecraft.world.entity.monster.illager;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpellcasterIllager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SpellcasterIllager/SpellcasterUseSpellGoal/tick()/call performSpellCasting", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleEntitySpellCastEvent(SpellcasterIllager.this, this.getSpell())) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
