package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityConduit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end
        """);
        source.replace("after TileEntityConduit/h()/call m", "after TileEntityConduit/h()/new MobEffect", """
                            entityhuman.addEffect(new MobEffect(MobEffects.CONDUIT_POWER, 260, 0, true, true), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONDUIT); // CraftBukkit
        """);
        source.replace("before TileEntityConduit/i()/list", "after TileEntityConduit/i()/call k", """
                    List<EntityLiving> list = this.world.a(EntityLiving.class, this.k(), (java.util.function.Predicate<EntityLiving>) (entityliving1) -> { // CraftBukkit - decompile error
        """);
        source.replace("before TileEntityConduit/i()/access locX", "after TileEntityConduit/i()/call damageEntity", """
                    // CraftBukkit start
                    CraftEventFactory.blockDamage = CraftBlock.at(this.world, this.position);
                    if (this.target.damageEntity(DamageSource.MAGIC, 4.0F)) {
                        this.world.a((EntityHuman) null, this.target.locX, this.target.locY, this.target.locZ, SoundEffects.BLOCK_CONDUIT_ATTACK_TARGET, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    }
                    CraftEventFactory.blockDamage = null;
                    // CraftBukkit end
        """);
        source.replace("before TileEntityConduit/l()/list", "after TileEntityConduit/l()/call k", """
                List<EntityLiving> list = this.world.a(EntityLiving.class, this.k(), (java.util.function.Predicate<EntityLiving>) (entityliving) -> { // CraftBukkit - decompile error
        """);
    }
}
