package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTippedArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityTippedArrow/n()", """
            // CraftBukkit start accessor methods
            public void refreshEffects() {
                this.getDataWatcher().set(EntityTippedArrow.f, Integer.valueOf(PotionUtil.a((Collection) PotionUtil.a(this.potionRegistry, (Collection) this.effects))));
            }

            public String getType() {
                return ((MinecraftKey) PotionRegistry.a.b(this.potionRegistry)).toString();
            }

            public void setType(String string) {
                this.potionRegistry = PotionRegistry.a.get(new MinecraftKey(string));
                this.datawatcher.set(EntityTippedArrow.f, Integer.valueOf(PotionUtil.a((Collection) PotionUtil.a(this.potionRegistry, (Collection) this.effects))));
            }

            public boolean isTipped() {
                return !(this.effects.isEmpty() && this.potionRegistry == Potions.a); // PAIL: rename
            }
            // CraftBukkit end

        """);
    }
}
