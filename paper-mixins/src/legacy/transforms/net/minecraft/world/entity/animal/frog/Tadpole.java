package io.papermc.paper.transforms.net.minecraft.world.entity.animal.frog;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Tadpole implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "after Tadpole/access PATH",
            //?} else {
            /*"after Tadpole/MEMORY_TYPES",
            *///?}
            """
            public boolean ageLocked; // Paper
        """);
        //? if >= 1.21.3 {
        source.replace("before Tadpole/aiStep()/if", "after Tadpole/aiStep()/call level", """
                if (!this.level().isClientSide && !this.ageLocked) { // Paper
        """);
        //?} else if >= 1.20.4 {
        /*source.replace("before Tadpole/aiStep()/if", "before Tadpole/aiStep()/plus", """
                if (!this.level().isClientSide && !this.ageLocked) { // Paper
        """);
        *///?} else {
        /*source.replace("before Tadpole/aiStep()/if", "before Tadpole/aiStep()/plus", """
                if (!this.level.isClientSide && !this.ageLocked) { // Paper
        """);
        *///?}
        source.insert("tail Tadpole/addAdditionalSaveData(CompoundTag)", """
                nbt.putBoolean("AgeLocked", this.ageLocked); // Paper
        """);
        source.insert("tail Tadpole/readAdditionalSaveData(CompoundTag)", """
                this.ageLocked = nbt.getBoolean("AgeLocked"); // Paper
        """);
        //? if >= 1.21.3 {
        source.insert("after Tadpole/saveToBucketTag(ItemStack)/call getAge", """
                    nbttagcompound.putBoolean("AgeLocked", this.ageLocked); // Paper
        """);
        //?} else if >= 1.20.6 {
        /*source.insert("after Tadpole/saveToBucketTag(ItemStack)/call putInt", """
                    nbttagcompound.putBoolean("AgeLocked", this.ageLocked); // Paper
        """);
        *///?} else {
        /*source.insert("tail Tadpole/saveToBucketTag(ItemStack)", """
                nbttagcompound.putBoolean("AgeLocked", this.ageLocked); // Paper
        """);
        *///?}
        source.insert("tail Tadpole/loadFromBucketTag(CompoundTag)", """
                this.ageLocked = nbt.getBoolean("AgeLocked"); // Paper
        """);
        source.insert("head Tadpole/ageUp(int)", """
                if (this.ageLocked) return; // Paper
        """);
    }
}
