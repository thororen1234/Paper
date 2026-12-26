package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Phantom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Phantom/attackPhase", """
            // Paper start
            @Nullable
            public java.util.UUID spawningEntity;
            public boolean shouldBurnInDay = true;
            // Paper end
        """);
        source.replace("before Phantom/aiStep()/if", "after Phantom/aiStep()/call isAlive", """
                if (this.isAlive() && this.shouldBurnInDay && this.isSunBurnTick()) { // Paper - shouldBurnInDay API
        """);
        source.insert("tail Phantom/readAdditionalSaveData(CompoundTag)", """

                // Paper start
                if (compound.hasUUID("Paper.SpawningEntity")) {
                    this.spawningEntity = compound.getUUID("Paper.SpawningEntity");
                }
                if (compound.contains("Paper.ShouldBurnInDay")) {
                    this.shouldBurnInDay = compound.getBoolean("Paper.ShouldBurnInDay");
                }
                // Paper end
        """);
        source.insert("tail Phantom/addAdditionalSaveData(CompoundTag)", """
                // Paper start
                if (this.spawningEntity != null) {
                    compound.putUUID("Paper.SpawningEntity", this.spawningEntity);
                }
                compound.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay);
                // Paper end
        """);
        source.replace("Phantom/PhantomAttackPlayerTargetGoal/canUse()/call setTarget", """
                                    if (!level().paperConfig().entities.behavior.phantomsOnlyAttackInsomniacs || EntitySelector.IS_INSOMNIAC.test(player)) // Paper - Add phantom creative and insomniac controls
                                    Phantom.this.setTarget(player, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER, true); // CraftBukkit - reason
        """);
    }
}
