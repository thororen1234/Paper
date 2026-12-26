package io.papermc.paper.transforms.net.minecraft.world.entity.animal.frog;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Tadpole implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Tadpole/MEMORY_TYPES", """
            public boolean ageLocked; // Paper
        """);
        source.replace("before Tadpole/aiStep()/if", "before Tadpole/aiStep()/plus", """
                if (!this.level().isClientSide && !this.ageLocked) { // Paper
        """);
        source.insert("tail Tadpole/addAdditionalSaveData(CompoundTag)", """
                nbt.putBoolean("AgeLocked", this.ageLocked); // Paper
        """);
        source.insert("tail Tadpole/readAdditionalSaveData(CompoundTag)", """
                this.ageLocked = nbt.getBoolean("AgeLocked"); // Paper
        """);
        source.insert("after Tadpole/saveToBucketTag(ItemStack)/call putInt", """
                    nbttagcompound.putBoolean("AgeLocked", this.ageLocked); // Paper
        """);
        source.insert("tail Tadpole/loadFromBucketTag(CompoundTag)", """
                this.ageLocked = nbt.getBoolean("AgeLocked"); // Paper
        """);
        source.insert("head Tadpole/ageUp(int)", """
                if (this.ageLocked) return; // Paper
        """);
    }
}
