package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySkeletonAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntitySkeletonAbstract/movementTick()", """
            // Paper start
            private boolean shouldBurnInDay = true;
            public boolean shouldBurnInDay() { return shouldBurnInDay; }
            public void setShouldBurnInDay(boolean shouldBurnInDay) { this.shouldBurnInDay = shouldBurnInDay; }
            // Paper end

        """);
        source.replace("EntitySkeletonAbstract/movementTick()/flag", """
                boolean flag = shouldBurnInDay && this.eG(); // Paper - Configurable Burning
        """);
        source.replace("after EntitySkeletonAbstract/prepare(WorldAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/call eL", "after EntitySkeletonAbstract/prepare(WorldAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/call d", """
                this.setCanPickupLoot(this.world.paperConfig.skeletonsAlwaysCanPickUpLoot || this.random.nextFloat() < 0.55F * difficultydamagescaler.d()); // Paper
        """);
        source.insert("before EntitySkeletonAbstract/a(EntityLiving, float)/divide", """
                // CraftBukkit start
                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.getItemInMainHand(), entityarrow.getOriginalItemStack(), entityarrow, net.minecraft.world.EnumHand.MAIN_HAND, 0.8F, true); // Paper
                if (event.isCancelled()) {
                    event.getProjectile().remove();
                    return;
                }

                if (event.getProjectile() == entityarrow.getBukkitEntity()) {
                    world.addEntity(entityarrow);
                }
                // CraftBukkit end
        """);
        source.replace("after EntitySkeletonAbstract/a(EntityLiving, float)/divide", "tail EntitySkeletonAbstract/a(EntityLiving, float)", """
                // this.world.addEntity(entityarrow); // CraftBukkit - moved up
        """);
        source.insert("tail EntitySkeletonAbstract/loadData(NBTTagCompound)", """
                this.shouldBurnInDay = nbttagcompound.getBoolean("Paper.ShouldBurnInDay"); // Paper
        """);
        source.insert("after EntitySkeletonAbstract/loadData(NBTTagCompound)", """

            // Paper start
            @Override
            public void saveData(NBTTagCompound nbttagcompound) {
                super.saveData(nbttagcompound);
                nbttagcompound.setBoolean("Paper.ShouldBurnInDay", shouldBurnInDay);
            }
            // Paper end
        """);
    }
}
