package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityParrot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityParrot/anonymous/a(EntityInsentient)", "tail EntityParrot/anonymous/a(EntityInsentient)", """
                    return entityinsentient != null && EntityParrot.bK.containsKey(EntityTypes.b.a(entityinsentient.getClass())); // CraftBukkit - decompile error
        """);
        source.replace("EntityParrot/b(World, Entity)/soundeffect", """
                            SoundEffect soundeffect = g(EntityTypes.b.a(entityinsentient.getClass())); // CraftBukkit - decompile error
        """);
        source.replace("before EntityParrot/a(EntityHuman, EnumHand)/call nextInt", "before EntityParrot/a(EntityHuman, EnumHand)/call c", """
                        if (this.random.nextInt(10) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) { // CraftBukkit
        """);
        source.replace("after EntityParrot/damageEntity(DamageSource, float)/not_equal_to", "after EntityParrot/damageEntity(DamageSource, float)/call setSitting", """
                        // CraftBukkit - moved into EntityLiving.d(DamageSource, float)
                        // this.goalSit.setSitting(false);
        """);
        source.replace("head EntityParrot/block", "tail EntityParrot/block", """
                // CraftBukkit start
                EntityParrot.bK.put(EntityTypes.b.a(EntityBlaze.class), SoundEffects.eM);
                EntityParrot.bK.put(EntityTypes.b.a(EntityCaveSpider.class), SoundEffects.fc);
                EntityParrot.bK.put(EntityTypes.b.a(EntityCreeper.class), SoundEffects.eN);
                EntityParrot.bK.put(EntityTypes.b.a(EntityGuardianElder.class), SoundEffects.eO);
                EntityParrot.bK.put(EntityTypes.b.a(EntityEnderDragon.class), SoundEffects.eP);
                EntityParrot.bK.put(EntityTypes.b.a(EntityEnderman.class), SoundEffects.eQ);
                EntityParrot.bK.put(EntityTypes.b.a(EntityEndermite.class), SoundEffects.eR);
                EntityParrot.bK.put(EntityTypes.b.a(EntityEvoker.class), SoundEffects.eS);
                EntityParrot.bK.put(EntityTypes.b.a(EntityGhast.class), SoundEffects.eT);
                EntityParrot.bK.put(EntityTypes.b.a(EntityZombieHusk.class), SoundEffects.eU);
                EntityParrot.bK.put(EntityTypes.b.a(EntityIllagerIllusioner.class), SoundEffects.eV);
                EntityParrot.bK.put(EntityTypes.b.a(EntityMagmaCube.class), SoundEffects.eW);
                EntityParrot.bK.put(EntityTypes.b.a(EntityPigZombie.class), SoundEffects.fl);
                EntityParrot.bK.put(EntityTypes.b.a(EntityPolarBear.class), SoundEffects.eX);
                EntityParrot.bK.put(EntityTypes.b.a(EntityShulker.class), SoundEffects.eY);
                EntityParrot.bK.put(EntityTypes.b.a(EntitySilverfish.class), SoundEffects.eZ);
                EntityParrot.bK.put(EntityTypes.b.a(EntitySkeleton.class), SoundEffects.fa);
                EntityParrot.bK.put(EntityTypes.b.a(EntitySlime.class), SoundEffects.fb);
                EntityParrot.bK.put(EntityTypes.b.a(EntitySpider.class), SoundEffects.fc);
                EntityParrot.bK.put(EntityTypes.b.a(EntitySkeletonStray.class), SoundEffects.fd);
                EntityParrot.bK.put(EntityTypes.b.a(EntityVex.class), SoundEffects.fe);
                EntityParrot.bK.put(EntityTypes.b.a(EntityVindicator.class), SoundEffects.ff);
                EntityParrot.bK.put(EntityTypes.b.a(EntityWitch.class), SoundEffects.fg);
                EntityParrot.bK.put(EntityTypes.b.a(EntityWither.class), SoundEffects.fh);
                EntityParrot.bK.put(EntityTypes.b.a(EntitySkeletonWither.class), SoundEffects.fi);
                EntityParrot.bK.put(EntityTypes.b.a(EntityWolf.class), SoundEffects.fj);
                EntityParrot.bK.put(EntityTypes.b.a(EntityZombie.class), SoundEffects.fk);
                EntityParrot.bK.put(EntityTypes.b.a(EntityZombieVillager.class), SoundEffects.fm);
                // CraftBukkit end
        """);
    }
}
