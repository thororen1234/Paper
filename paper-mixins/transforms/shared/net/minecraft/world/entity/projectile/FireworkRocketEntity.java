package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireworkRocketEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FireworkRocketEntity/annotation", "    public java.util.@Nullable UUID spawningEntity; // Paper\n");
        source.insert("before FireworkRocketEntity/tick()", """
            // Paper start - EAR 2
            @Override
            public void inactiveTick() {
                this.life++;
                if (this.life > this.lifetime && this.level() instanceof ServerLevel serverLevel) {
                    // Paper start - Call FireworkExplodeEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this)) {
                        this.explode(serverLevel);
                    }
                    // Paper end - Call FireworkExplodeEvent
                }
                super.inactiveTick();
            }
            // Paper end - EAR 2

        """);
        source.replace("FireworkRocketEntity/tick()/call hitTargetOrDeflectSelf", """
                    this.preHitTargetOrDeflectSelf(hitResult); // CraftBukkit - projectile hit event
        """);
        source.replace("FireworkRocketEntity/tick()/call explode", """
                    // Paper start - Call FireworkExplodeEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this)) {
                        this.explode(level);
                    }
                    // Paper end - Call FireworkExplodeEvent
        """);
        source.replace("FireworkRocketEntity/explode(ServerLevel)/call discard", """
                this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.EXPLODE); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("FireworkRocketEntity/onHitEntity(EntityHitResult)/call explode", """
                    // Paper start - Call FireworkExplodeEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this)) {
                        this.explode(level);
                    }
                    // Paper end - Call FireworkExplodeEvent
        """);
        source.replace("FireworkRocketEntity/onHitBlock(BlockHitResult)/call explode", """
                    // Paper start - Call FireworkExplodeEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this)) {
                        this.explode(level);
                    }
                    // Paper end - Call FireworkExplodeEvent
        """);
        source.insert("after FireworkRocketEntity/addAdditionalSaveData(ValueOutput)/call get", """
                output.storeNullable("SpawningEntity", net.minecraft.core.UUIDUtil.CODEC, this.spawningEntity); // Paper
        """);
        source.insert("after FireworkRocketEntity/readAdditionalSaveData(ValueInput)/call getBooleanOr", """
                this.spawningEntity = input.read("SpawningEntity", net.minecraft.core.UUIDUtil.CODEC).orElse(null); // Paper
        """);
    }
}
