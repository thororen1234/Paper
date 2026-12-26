package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "after Raid/use Optional",
            //?} else {
            /*"after Raid/waveSpawnPos",
            *///?}
            """
            // Paper start
            private static final String PDC_NBT_KEY = "BukkitValues";
            private static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry PDC_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry();
            public final org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer persistentDataContainer = new org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer(PDC_TYPE_REGISTRY);
            // Paper end
        """);
        source.insert("after Raid/<init>(ServerLevel, CompoundTag)/if", """
                // Paper start
                if (nbt.contains(PDC_NBT_KEY, net.minecraft.nbt.Tag.TAG_COMPOUND)) {
                    this.persistentDataContainer.putAll(nbt.getCompound(PDC_NBT_KEY));
                }
                // Paper end
        """);
        source.insert("before Raid/save(CompoundTag)/return", """
                // Paper start
                if (!this.persistentDataContainer.isEmpty()) {
                    nbt.put(PDC_NBT_KEY, this.persistentDataContainer.toTagCompound());
                }
                // Paper end
        """);
    }
}
