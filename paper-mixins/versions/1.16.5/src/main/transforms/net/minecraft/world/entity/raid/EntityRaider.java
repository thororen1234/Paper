package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityRaider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityRaider/die(DamageSource)/call getBoolean", "after EntityRaider/die(DamageSource)/call addEffect", """
                                entityhuman.addEffect(mobeffect1, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.PATROL_CAPTAIN); // CraftBukkit
        """);
        source.replace("EntityRaider/a/c()/call setGoalTarget", """
                        entityraider.setGoalTarget(this.c.getGoalTarget(), org.bukkit.event.entity.EntityTargetEvent.TargetReason.FOLLOW_LEADER, true); // CraftBukkit
        """);
        source.replace("EntityRaider/a/d()/call setGoalTarget", """
                            entityraider.setGoalTarget(this.c.getGoalTarget(), org.bukkit.event.entity.EntityTargetEvent.TargetReason.FOLLOW_LEADER, true); // CraftBukkit
        """);
        source.replace("EntityRaider/b/b", """
                private final T b; private T getRaider() { return b; } // Paper - obfhelper
        """);
        source.replace("before EntityRaider/b/<init>(EntityRaider)", "head EntityRaider/b/<init>(EntityRaider)", """
                public b(T entityraider) { // CraftBukkit - decompile error
        """);
        source.insert("before EntityRaider/b/a()/raid", """
                    if (!getRaider().world.getGameRules().getBoolean(GameRules.MOB_GRIEFING) || !getRaider().canPickupLoot()) return false; // Paper - respect game and entity rules for picking up items
        """);
    }
}
