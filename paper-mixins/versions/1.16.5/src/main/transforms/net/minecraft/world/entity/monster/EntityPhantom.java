package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPhantom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityPhantom/movementTick()/if", "after EntityPhantom/movementTick()/call eG", """
                if (this.isAlive() && shouldBurnInDay && this.eG()) { // Paper - Configurable Burning
        """);
        source.insert("tail EntityPhantom/loadData(NBTTagCompound)", """
                // Paper start
                if (nbttagcompound.hasUUID("Paper.SpawningEntity")) {
                    this.spawningEntity = nbttagcompound.getUUID("Paper.SpawningEntity");
                }
                this.shouldBurnInDay = nbttagcompound.getBoolean("Paper.ShouldBurnInDay");
                // Paper end
        """);
        source.insert("tail EntityPhantom/saveData(NBTTagCompound)", """
                // Paper start
                if (this.spawningEntity != null) {
                    nbttagcompound.setUUID("Paper.SpawningEntity", this.spawningEntity);
                }
                nbttagcompound.setBoolean("Paper.ShouldBurnInDay", shouldBurnInDay);
                // Paper end
        """);
        source.insert("before EntityPhantom/b/use PathfinderGoal", """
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
        source.replace("EntityPhantom/b/a()/call setGoalTarget", """
                                    if (!world.paperConfig.phantomOnlyAttackInsomniacs || IEntitySelector.isInsomniac.test(entityhuman)) // Paper
                                    EntityPhantom.this.setGoalTarget(entityhuman, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER, true); // CraftBukkit - reason
        """);
    }
}
