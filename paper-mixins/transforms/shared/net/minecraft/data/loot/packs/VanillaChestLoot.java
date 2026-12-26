package io.papermc.paper.transforms.net.minecraft.data.loot.packs;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VanillaChestLoot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VanillaChestLoot/run()/call setDamage [6/12]", """
                                            /*.apply(SetItemDamageFunction.setDamage(ContextFloatProviders.between(0.15F, 0.8F)))*/ // Paper - Remove set damage lootable from compasses
        """);
    }
}
