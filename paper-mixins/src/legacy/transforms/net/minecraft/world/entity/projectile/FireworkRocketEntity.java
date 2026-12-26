package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireworkRocketEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FireworkRocketEntity/attachedToEntity",
        //? if >= 1.20.4 {
            """
            @Nullable public java.util.UUID spawningEntity; // Paper
        """);
        //?} else {
        /*    """
            public java.util.UUID spawningEntity; // Paper
        """);
        *///?}
        source.insert("tail FireworkRocketEntity/addAdditionalSaveData(CompoundTag)", """
                // Paper start
                if (this.spawningEntity != null) {
                    nbt.putUUID("SpawningEntity", this.spawningEntity);
                }
                // Paper end
        """);
        source.replace("after FireworkRocketEntity/readAdditionalSaveData(CompoundTag)/if [2/2]", "tail FireworkRocketEntity/readAdditionalSaveData(CompoundTag)", """
                // Paper start
                if (nbt.hasUUID("SpawningEntity")) {
                    this.spawningEntity = nbt.getUUID("SpawningEntity");
                }
                // Paper end
        """);
    }
}
