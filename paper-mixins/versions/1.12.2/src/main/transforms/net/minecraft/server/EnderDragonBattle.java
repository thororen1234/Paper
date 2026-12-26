package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragonBattle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EnderDragonBattle/j", """
            private void setDragonKilled(boolean dragonKilled) { this.k = dragonKilled; } // Paper - OBFHELPER
        """);
        source.insert("after EnderDragonBattle/m", """
            private void setScanForLegacyFight(boolean scanForLegacyFight) { this.n = scanForLegacyFight; } // Paper - OBFHELPER
            private boolean scanForLegacyFight() { return this.n; } // Paper - OBFHELPER
        """);
        source.replace("after EnderDragonBattle/<init>(WorldServer, NBTTagCompound)/call newArrayList", "after EnderDragonBattle/<init>(WorldServer, NBTTagCompound)/access n", """
                // Paper start
                setScanForLegacyFight(worldserver.paperConfig.scanForLegacyEnderDragon);
                if (!scanForLegacyFight()) setDragonKilled(true);
                // Paper end
        """);
    }
}
