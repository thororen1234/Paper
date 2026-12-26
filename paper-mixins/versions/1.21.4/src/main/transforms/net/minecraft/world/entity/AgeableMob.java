package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AgeableMob implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AgeableMob/forcedAgeTimer", """
            public boolean ageLocked; // CraftBukkit
        """);
        source.insert("head AgeableMob/ageUp(int, boolean)", """
                if (this.ageLocked) return; // Paper - Honor ageLock
        """);
        source.insert("tail AgeableMob/addAdditionalSaveData(CompoundTag)", """
                compound.putBoolean("AgeLocked", this.ageLocked); // CraftBukkit
        """);
        source.insert("tail AgeableMob/readAdditionalSaveData(CompoundTag)", """
                this.ageLocked = compound.getBoolean("AgeLocked"); // CraftBukkit
        """);
        source.insert("before AgeableMob/aiStep()", """
            // Paper start - EAR 2
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                if (this.level().isClientSide || this.ageLocked) { // CraftBukkit
                    this.refreshDimensions();
                } else {
                    int age = this.getAge();
                    if (age < 0) {
                        this.setAge(++age);
                    } else if (age > 0) {
                        this.setAge(--age);
                    }
                }
            }
            // Paper end - EAR 2

        """);
        source.replace("AgeableMob/aiStep()/access isClientSide", """
                if (this.level().isClientSide || this.ageLocked) { // CraftBukkit
        """);
    }
}
