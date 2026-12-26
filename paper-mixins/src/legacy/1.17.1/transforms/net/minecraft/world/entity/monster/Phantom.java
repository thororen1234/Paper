package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Phantom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Phantom/aiStep()/if", "after Phantom/aiStep()/call isAlive", """
                if (this.isAlive() && shouldBurnInDay && this.isSunBurnTick()) { // Paper - Configurable Burning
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
        source.insert("before Phantom/AttackPhase", """
            // Paper start
            java.util.UUID spawningEntity;

            public java.util.UUID getSpawningEntity() {
                return spawningEntity;
            }
            public void setSpawningEntity(java.util.UUID entity) { this.spawningEntity = entity; }

            private boolean shouldBurnInDay = true;
            public boolean shouldBurnInDay() { return shouldBurnInDay; }
            public void setShouldBurnInDay(boolean shouldBurnInDay) { this.shouldBurnInDay = shouldBurnInDay; }
            // Paper end
        """);
        //? if < 1.18.2 {
        /*source.replace("Phantom/PhantomAttackPlayerTargetGoal/canUse()/call sort", """
                            list.sort(Comparator.<Player, Double>comparing(Entity::getY).reversed()); // Paper - remap fix
        """);
        *///?}
        source.insert("after Phantom/PhantomAttackPlayerTargetGoal/canUse()/call canAttack",
        //? if >= 1.19.4 {
            """
                                    if (!level.paperConfig().entities.behavior.phantomsOnlyAttackInsomniacs || EntitySelector.isInsomniac.test(entityhuman)) // Paper
        """);
        //?} else {
        /*    """
                                    if (!level.paperConfig.phantomOnlyAttackInsomniacs || EntitySelector.isInsomniac.test(entityhuman)) // Paper
        """);
        *///?}
    }
}
