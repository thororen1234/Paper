package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Phantom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Phantom/aiStep()/if", "after Phantom/aiStep()/call isAlive", """
                if (this.isAlive() && this.shouldBurnInDay && this.isSunBurnTick()) { // Paper - shouldBurnInDay API
        """);
        source.insert("tail Phantom/readAdditionalSaveData(CompoundTag)", """
                // Paper start
                if (nbt.hasUUID("Paper.SpawningEntity")) {
                    this.spawningEntity = nbt.getUUID("Paper.SpawningEntity");
                }
                if (nbt.contains("Paper.ShouldBurnInDay")) {
                    this.shouldBurnInDay = nbt.getBoolean("Paper.ShouldBurnInDay");
                }
                // Paper end
        """);
        source.insert("tail Phantom/addAdditionalSaveData(CompoundTag)", """
                // Paper start
                if (this.spawningEntity != null) {
                    nbt.putUUID("Paper.SpawningEntity", this.spawningEntity);
                }
                nbt.putBoolean("Paper.ShouldBurnInDay", shouldBurnInDay);
                // Paper end
        """);
        source.insert("after Phantom/getDefaultDimensions(Pose)", """

            // Paper start
            @Nullable
            java.util.UUID spawningEntity;

            @Nullable
            public java.util.UUID getSpawningEntity() {
                return this.spawningEntity;
            }
            public void setSpawningEntity(java.util.UUID entity) { this.spawningEntity = entity; }
            private boolean shouldBurnInDay = true;
            public boolean shouldBurnInDay() { return shouldBurnInDay; }
            public void setShouldBurnInDay(boolean shouldBurnInDay) { this.shouldBurnInDay = shouldBurnInDay; }
            // Paper end
        """);
        source.insert("after Phantom/PhantomAttackPlayerTargetGoal/canUse()/call canAttack", """
                                    if (!level().paperConfig().entities.behavior.phantomsOnlyAttackInsomniacs || EntitySelector.IS_INSOMNIAC.test(entityhuman)) // Paper - Add phantom creative and insomniac controls
        """);
    }
}
