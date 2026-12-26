package io.papermc.paper.transforms.net.minecraft.world.entity.animal.frog;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Tadpole implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Tadpole/MEMORY_TYPES", """
            public boolean ageLocked; // Paper
        """);
        source.replace("before Tadpole/aiStep()/if", "after Tadpole/aiStep()/call level", """
                if (!this.level().isClientSide && !this.ageLocked) { // Paper
        """);
        source.insert("tail Tadpole/addAdditionalSaveData(CompoundTag)", """
                compound.putBoolean("AgeLocked", this.ageLocked); // Paper
        """);
        source.insert("tail Tadpole/readAdditionalSaveData(CompoundTag)", """
                this.ageLocked = compound.getBoolean("AgeLocked"); // Paper
        """);
        source.replace("before Tadpole/saveToBucketTag(ItemStack)/call getAge", "tail Tadpole/saveToBucketTag(ItemStack)", """
                // Paper start - Save tadpole age
                CustomData.update(DataComponents.BUCKET_ENTITY_DATA, stack, compoundTag -> {
                    compoundTag.putInt("Age", this.getAge());
                    compoundTag.putBoolean("AgeLocked", this.ageLocked);
                });
                // Paper end - Save tadpole age
        """);
        source.insert("tail Tadpole/loadFromBucketTag(CompoundTag)", """
                this.ageLocked = tag.getBoolean("AgeLocked"); // Paper
        """);
        source.insert("head Tadpole/ageUp(int)", """
                if (this.ageLocked) return; // Paper
        """);
        source.replace("Tadpole/ageUp()/mob", """
                    Frog converted = this.convertTo(EntityType.FROG, ConversionParams.single(this, false, false), mob -> { // CraftBukkit
        """);
        source.replace("after Tadpole/ageUp()/float_literal", "after Tadpole/ageUp()/call convertTo", """
                    // CraftBukkit start
                    }, org.bukkit.event.entity.EntityTransformEvent.TransformReason.METAMORPHOSIS, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.METAMORPHOSIS);
                    if (converted == null) {
                        this.setAge(0); // Sets the age to 0 for avoid a loop if the event is canceled
                    }
                    // CraftBukkit end
        """);
    }
}
