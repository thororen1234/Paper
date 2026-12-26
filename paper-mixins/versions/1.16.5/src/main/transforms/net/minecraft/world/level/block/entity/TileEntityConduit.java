package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityConduit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Vec3D", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end
        """);
        source.replace("TileEntityConduit/j()/new MobEffect", """
                            entityhuman.addEffect(new MobEffect(MobEffects.CONDUIT_POWER, 260, 0, true, true), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONDUIT); // CraftBukkit
        """);
        source.replace("before TileEntityConduit/k()/list", "after TileEntityConduit/k()/call m", """
                    List<EntityLiving> list = this.world.a(EntityLiving.class, this.m(), (java.util.function.Predicate<EntityLiving>) (entityliving1) -> { // CraftBukkit - decompile error
        """);
        source.replace("before TileEntityConduit/k()/call locX", "after TileEntityConduit/k()/call damageEntity", """
                    // CraftBukkit start
                    CraftEventFactory.blockDamage = CraftBlock.at(this.world, this.position);
                    if (this.target.damageEntity(DamageSource.MAGIC, 4.0F)) {
                        this.world.playSound((EntityHuman) null, this.target.locX(), this.target.locY(), this.target.locZ(), SoundEffects.BLOCK_CONDUIT_ATTACK_TARGET, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    }
                    CraftEventFactory.blockDamage = null;
                    // CraftBukkit end
        """);
        source.replace("before TileEntityConduit/x()/list", "after TileEntityConduit/x()/call m", """
                List<EntityLiving> list = this.world.a(EntityLiving.class, this.m(), (java.util.function.Predicate<EntityLiving>) (entityliving) -> { // CraftBukkit - decompile error
        """);
    }
}
