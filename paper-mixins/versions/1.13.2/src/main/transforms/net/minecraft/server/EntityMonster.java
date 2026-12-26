package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMonster implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityMonster/<init>(EntityTypes<?>, World)", """
            public org.bukkit.craftbukkit.entity.CraftMonster getBukkitMonster() { return (org.bukkit.craftbukkit.entity.CraftMonster) super.getBukkitEntity(); } // Paper
        """);
        source.insert("before EntityMonster/bV()", """
            public SoundCategory getSoundCategory() { return bV(); } // Paper - OBFHELPER
        """);
        source.replace("before EntityMonster/K_()/i", "after EntityMonster/K_()/less_than_equal", """
                    // Paper start - optimized light check, returns faster
                    boolean passes;
                    if (this.world.Y()) {
                        final int orig = world.getSkylightSubtracted();
                        world.setSkylightSubtracted(10);
                        passes = !this.world.isLightLevel(blockposition, this.random.nextInt(8));
                        world.setSkylightSubtracted(orig);
                    } else {
                        passes = !this.world.isLightLevel(blockposition, this.random.nextInt(8));
                    }
                    return passes;
                    // Paper end
        """);
    }
}
