package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTippedArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityTippedArrow/g", "after EntityTippedArrow/h", """
            public final Set<MobEffect> h; // CraftBukkit private -> public
        """);
        source.insert("before EntityTippedArrow/n()", """
            // CraftBukkit start accessor methods
            public void refreshEffects() {
                this.getDataWatcher().set(EntityTippedArrow.f, Integer.valueOf(PotionUtil.a((Collection) PotionUtil.a(this.g, (Collection) this.h)))); // PAIL: rename
            }

            public String getType() {
                return ((MinecraftKey) PotionRegistry.a.b(this.g)).toString();
            }

            public void setType(String string) {
                this.g = PotionRegistry.a.get(new MinecraftKey(string));
                this.datawatcher.set(EntityTippedArrow.f, Integer.valueOf(PotionUtil.a((Collection) PotionUtil.a(this.g, (Collection) this.h)))); // PAIL: rename
            }

            public boolean isTipped() {
                return !(this.h.isEmpty() && this.g == Potions.a); // PAIL: rename
            }
            // CraftBukkit end

        """);
    }
}
