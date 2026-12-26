package io.papermc.paper.transforms.net.minecraft.world.entity.animal.allay;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Allay implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Allay/readAdditionalSaveData(CompoundTag)/type_cast", """
                this.duplicationCooldown = nbt.getLong("DuplicationCooldown"); // Paper - Load as long
        """);
    }
}
