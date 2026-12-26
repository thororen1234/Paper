package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndCrystal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EndCrystal/time", """
            public boolean generatedByDragonFight = false; // Paper - Fix invulnerable end crystals
        """);
        source.insert(
            //? if >= 1.21.3 {
            "tail EndCrystal/tick()/block [2/4]",
            //?} else {
            /*"after EndCrystal/tick()/if [2/3]",
            *///?}
            """
                    // Paper start - Fix invulnerable end crystals
                    if (this.level().paperConfig().unsupportedSettings.fixInvulnerableEndCrystalExploit && this.generatedByDragonFight && this.isInvulnerable()) {
                        if (!java.util.Objects.equals(((ServerLevel) this.level()).uuid, this.getOriginWorld())
                            || ((ServerLevel) this.level()).getDragonFight() == null
                            || ((ServerLevel) this.level()).getDragonFight().respawnStage == null
                            || ((ServerLevel) this.level()).getDragonFight().respawnStage.ordinal() > net.minecraft.world.level.dimension.end.DragonRespawnAnimation.SUMMONING_DRAGON.ordinal()) {
                            this.setInvulnerable(false);
                            this.setBeamTarget(null);
                        }
                    }
                    // Paper end - Fix invulnerable end crystals
        """);
        source.insert("tail EndCrystal/addAdditionalSaveData(CompoundTag)", """
                if (this.generatedByDragonFight) nbt.putBoolean("Paper.GeneratedByDragonFight", this.generatedByDragonFight); // Paper - Fix invulnerable end crystals
        """);
        source.insert(
            //? if >= 1.20.6 {
            "after EndCrystal/readAdditionalSaveData(CompoundTag)/if",
            //?} else {
            /*"after EndCrystal/readAdditionalSaveData(CompoundTag)/if [2/2]",
            *///?}
            """
                if (nbt.contains("Paper.GeneratedByDragonFight", 1)) this.generatedByDragonFight = nbt.getBoolean("Paper.GeneratedByDragonFight"); // Paper - Fix invulnerable end crystals
        """);
    }
}
