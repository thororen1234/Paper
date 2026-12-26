package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientSideMerchant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ClientSideMerchant/getVillagerXp()", """
            // Paper start
            @Override
            public org.bukkit.craftbukkit.inventory.CraftMerchant getCraftMerchant() {
                throw new UnsupportedOperationException();
            }
            // Paper end

        """);
    }
}
