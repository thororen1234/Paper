package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Phantom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Phantom/attackPhase", """
            // Paper start
            public java.util.@Nullable UUID spawningEntity;
            public boolean shouldBurnInDay = true;
            // Paper end
        """);
        if (source.version().equals("26.3")) {
            source.insert("before Phantom/checkFallDamage(double, boolean, BlockState, BlockPos)", """
                // Paper start
                @Override
                public boolean isSunBurnTick() {
                    return this.shouldBurnInDay && super.isSunBurnTick();
                }
                // Paper end

            """);
        } else {
            source.insert("before Phantom/checkFallDamage(boolean, BlockState, BlockPos)", """
                // Paper start
                @Override
                public boolean isSunBurnTick() {
                    return this.shouldBurnInDay && super.isSunBurnTick();
                }
                // Paper end

            """);
        }
        source.insert("after Phantom/readAdditionalSaveData(ValueInput)/call getIntOr", """
                // Paper start
                this.spawningEntity = input.read("Paper.SpawningEntity", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
                this.shouldBurnInDay = input.getBooleanOr("Paper.ShouldBurnInDay", true);
                // Paper end
        """);
        source.insert("after Phantom/addAdditionalSaveData(ValueOutput)/call putInt", """
                // Paper start
                output.storeNullable("Paper.SpawningEntity", net.minecraft.core.UUIDUtil.CODEC, this.spawningEntity);
                output.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay);
                // Paper end
        """);
        source.replace("Phantom/PhantomAttackPlayerTargetGoal/canUse()/call setTarget", """
                                if (!level().paperConfig().entities.behavior.phantomsOnlyAttackInsomniacs || EntitySelector.IS_INSOMNIAC.test(player)) { // Paper - Add phantom creative and insomniac controls
                                Phantom.this.setTarget(player, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER); // CraftBukkit - reason
        """);
        source.insert("after Phantom/PhantomAttackPlayerTargetGoal/canUse()/return [2/3]", """
                                } // Paper - Add phantom creative and insomniac controls
        """);
    }
}
