package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmallFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail SmallFireball/<init>(Level, LivingEntity, Vec3)", """
                // CraftBukkit start
                if (this.getOwner() != null && this.getOwner() instanceof Mob) {
                    this.isIncendiary = (level instanceof ServerLevel serverLevel) && serverLevel.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
                }
                // CraftBukkit end
        """);
        source.replace("SmallFireball/onHitEntity(EntityHitResult)/call igniteForSeconds", """
                    // CraftBukkit start - Entity damage by entity event + combust event
                    org.bukkit.event.entity.EntityCombustByEntityEvent event = new org.bukkit.event.entity.EntityCombustByEntityEvent(this.getBukkitEntity(), var7.getBukkitEntity(), 5.0F);
                    var7.level().getCraftServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        var7.igniteForSeconds(event.getDuration(), false);
                    }
                    // CraftBukkit end
        """);
        source.replace("SmallFireball/onHitBlock(BlockHitResult)/use Mob", """
                    if (this.isIncendiary) { // CraftBukkit
        """);
        source.replace("SmallFireball/onHitBlock(BlockHitResult)/call isEmptyBlock", """
                        if (this.level().isEmptyBlock(blockPos) && !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(this.level(), blockPos, this).isCancelled()) { // CraftBukkit
        """);
        source.replace("SmallFireball/onHit(HitResult)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
