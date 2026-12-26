package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragonBattle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EnderDragonBattle/j", "after EnderDragonBattle/k", """
            private boolean k; private void setDragonKilled(boolean dragonKilled) { this.k = dragonKilled; } // Paper - OBFHELPER
        """);
        source.replace("after EnderDragonBattle/m", "after EnderDragonBattle/n", """
            private boolean n;  private void setScanForLegacyFight(boolean scanForLegacyFight) { this.n = scanForLegacyFight; } private boolean scanForLegacyFight() { return this.n; } // Paper - OBFHELPER
        """);
        source.insert("after EnderDragonBattle/<init>(WorldServer, NBTTagCompound)/access n", """
                // Paper start
                setScanForLegacyFight(worldserver.paperConfig.scanForLegacyEnderDragon);
                if (!scanForLegacyFight()) setDragonKilled(true);
                // Paper end
        """);
        //? if < 1.14.4 {
        /*source.replace("after EnderDragonBattle/n()/int_literal", "after EnderDragonBattle/n()/entityenderdragon", """
                EntityEnderDragon entityenderdragon = EntityTypes.ENDER_DRAGON.create(this.d); // Paper
        """);
        *///?}
    }
}
