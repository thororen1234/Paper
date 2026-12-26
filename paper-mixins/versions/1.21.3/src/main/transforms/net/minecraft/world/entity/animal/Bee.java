package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bee implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Bee/<init>(EntityType<? extends Bee>, Level)/boolean_literal", """
                // Paper start - Fix MC-167279
                class BeeFlyingMoveControl extends FlyingMoveControl {
                    public BeeFlyingMoveControl(final Mob entity, final int maxPitchChange, final boolean noGravity) {
                        super(entity, maxPitchChange, noGravity);
                    }

                    @Override
                    public void tick() {
                        if (this.mob.getY() <= Bee.this.level().getMinY()) {
                            this.mob.setNoGravity(false);
                        }
                        super.tick();
                    }
                }
                this.moveControl = new BeeFlyingMoveControl(this, 20, true);
                // Paper end - Fix MC-167279
        """);
        source.replace("head Bee/getBeehiveBlockEntity()/block", "tail Bee/getBeehiveBlockEntity()", """
                // Paper start - move over logic to accommodate isTooFarAway with chunk load check
                if (this.hivePos != null && !this.isTooFarAway(this.hivePos) && this.level().getChunkIfLoadedImmediately(this.hivePos.getX() >> 4, this.hivePos.getZ() >> 4) != null) {
                    return (BeehiveBlockEntity) this.level().getBlockEntity(this.hivePos, BlockEntityType.BEEHIVE).orElse(null);
                }
                return null;
                // Paper end
        """);
        source.insert("before Bee/isRolling()", """
            public net.kyori.adventure.util.TriState rollingOverride = net.kyori.adventure.util.TriState.NOT_SET; // Paper - Rolling override
        """);
        source.insert("head Bee/setRolling(boolean)", """
                nearTarget = rollingOverride.toBooleanOrElse(nearTarget); // Paper - Rolling override
        """);
        source.replace("after Bee/BeePollinateGoal/tick()/access remainingCooldownBeforeLocatingNewFlower", "before Bee/BeePollinateGoal/tick()/vec3d", """
                        } else if (Bee.this.savedFlowerPos != null) { // Paper - add null check since API can manipulate this
        """);
    }
}
