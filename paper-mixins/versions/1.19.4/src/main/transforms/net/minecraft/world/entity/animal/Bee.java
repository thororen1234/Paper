package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bee implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Bee/<init>(EntityType<? extends Bee>, Level)/call nextInt", "after Bee/<init>(EntityType<? extends Bee>, Level)/boolean_literal", """
                // Paper start - apply gravity to bees when they get stuck in the void, fixes MC-167279
                class BeeFlyingMoveControl extends FlyingMoveControl {
                    public BeeFlyingMoveControl(final Mob entity, final int maxPitchChange, final boolean noGravity) {
                        super(entity, maxPitchChange, noGravity);
                    }

                    @Override
                    public void tick() {
                        if (this.mob.getY() <= Bee.this.level.getMinBuildHeight()) {
                            this.mob.setNoGravity(false);
                        }
                        super.tick();
                    }
                }
                this.moveControl = new BeeFlyingMoveControl(this, 20, true);
                // Paper end
        """);
        source.insert("before Bee/isHiveNearFire()/tileentity", """
                    if (!this.level.isLoadedAndInBounds(hivePos)) return false; // Paper
        """);
        source.insert("head Bee/doesHiveHaveSpace(BlockPos)", """
                if (!this.level.isLoadedAndInBounds(pos)) return false; // Paper
        """);
        source.insert("before Bee/isHiveValid()/tileentity", """
                    if (level.getChunkIfLoadedImmediately(hivePos.getX() >> 4, hivePos.getZ() >> 4) == null) return true; // Paper - just assume the hive is still there, no need to load the chunk(s)
        """);
        source.insert("before Bee/isRolling()", """
            public net.kyori.adventure.util.TriState rollingOverride = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Rolling override
        """);
        source.insert("head Bee/setRolling(boolean)", """
                nearTarget = rollingOverride.toBooleanOrElse(nearTarget); // Paper - Rolling override
        """);
        source.replace("tail Bee/BeePollinateGoal/tick()/block [2/13]", "before Bee/BeePollinateGoal/tick()/vec3d", """
                    } else if (Bee.this.savedFlowerPos != null) { // Paper - add null check since API can manipulate this
        """);
        source.insert("before Bee/BeeEnterHiveGoal/canBeeUse()/tileentity", """
                        if (!Bee.this.level.isLoadedAndInBounds(Bee.this.hivePos)) return false; // Paper
        """);
        source.insert("after Bee/BeeEnterHiveGoal/start()/modifiers", """
                    if (!Bee.this.level.isLoadedAndInBounds(Bee.this.hivePos)) return; // Paper
        """);
        source.replace("after Bee/BeeGoToHiveGoal/<init>()/call super", "after Bee/BeeGoToHiveGoal/<init>()/int_literal", """
                    this.travellingTicks = Bee.this./* level. */random.nextInt(10); // Paper - use entity random
        """);
        source.replace("after Bee/BeeGoToKnownFlowerGoal/<init>()/call super", "before Bee/BeeGoToKnownFlowerGoal/<init>()/call of", """
                    this.travellingTicks = Bee.this./* level. */random.nextInt(10); // Paper - use entity random
        """);
    }
}
