package io.papermc.paper.transforms.net.minecraft.world.entity.animal.nautilus;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractNautilus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractNautilus/checkNautilusSpawnRules(EntityType<? extends AbstractNautilus>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/conditional_and", """
                // Paper start - Make water animal spawn height configurable
                seaLevel = level.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.maximum.or(seaLevel - 5);
                minSpawnLevel = level.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.minimum.or(minSpawnLevel);
                // Paper end - Make water animal spawn height configurable
        """);
        source.replace("AbstractNautilus/checkNautilusSpawnRules(EntityType<? extends AbstractNautilus>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/less_than_equal", """
                    && pos.getY() <= seaLevel // Paper - Make water animal spawn height configurable
        """);
        source.replace("AbstractNautilus/applyEffects(Level)/call addEffect", """
                        player.addEffect(new MobEffectInstance(MobEffects.BREATH_OF_THE_NAUTILUS, 60, 0, true, true, true), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.NAUTILUS); // Paper - Add cause
        """);
        source.replace("AbstractNautilus/tryToTame(Player)/call nextInt", """
                if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) { // CraftBukkit - added event call
        """);
        source.replace("AbstractNautilus/createInventory()/call getInventorySize", """
                this.inventory = new SimpleContainer(this.getInventorySize(), (org.bukkit.entity.AbstractNautilus) this.getBukkitEntity()); // Paper - add owner
        """);
    }
}
