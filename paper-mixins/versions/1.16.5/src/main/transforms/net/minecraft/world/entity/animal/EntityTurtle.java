package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTurtle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access EntityPlayer", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("head EntityTurtle/setHomePos(BlockPosition)", "tail EntityTurtle/setHomePos(BlockPosition)", """
                this.datawatcher.set(EntityTurtle.bp, blockposition.immutableCopy()); // Paper - called with mutablepos...
        """);
        source.replace("before EntityTurtle/getHomePos()", "head EntityTurtle/getHomePos()", """
            public BlockPosition getHomePos() { // Paper - public
        """);
        source.replace("before EntityTurtle/setHasEgg(boolean)", "head EntityTurtle/setHasEgg(boolean)", """
            public void setHasEgg(boolean flag) { // Paper
        """);
        source.insert("before EntityTurtle/eL()", """
            public final boolean isDigging() { return this.eL(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/u(boolean)", """
            public final void setDigging(boolean digging) { this.u(digging); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/eU()", """
            public final boolean isGoingHome() { return this.eU(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/v(boolean)", """
            public final void setGoingHome(boolean goingHome) { this.v(goingHome); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/eV()", """
            public final boolean isTravelling() { return this.eV(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/w(boolean)", """
            public final void setTravelling(boolean travelling) { this.w(travelling); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/m()/call a", """
                    this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after EntityTurtle/m()/call a", """
                    this.forceDrops = false; // CraftBukkit
        """);
        source.insert("head EntityTurtle/onLightningStrike(WorldServer, EntityLightning)/block", """
                org.bukkit.craftbukkit.event.CraftEventFactory.entityDamage = entitylightning; // CraftBukkit
        """);
        source.insert("tail EntityTurtle/onLightningStrike(WorldServer, EntityLightning)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.replace("after EntityTurtle/d/e()/less_than", "before EntityTurtle/d/e()/greater_than", """
                            this.g.setDigging(new com.destroystokyo.paper.event.entity.TurtleStartDiggingEvent((org.bukkit.entity.Turtle) this.g.getBukkitEntity(), MCUtil.toLocation(this.g.world, this.getTargetPosition())).callEvent()); // Paper
        """);
        source.insert("before EntityTurtle/d/e()/multiply", """
                            // CraftBukkit start
                            // Paper start
                            int eggCount = this.g.random.nextInt(4) + 1;
                            com.destroystokyo.paper.event.entity.TurtleLayEggEvent layEggEvent = new com.destroystokyo.paper.event.entity.TurtleLayEggEvent((org.bukkit.entity.Turtle) this.g.getBukkitEntity(), MCUtil.toLocation(this.g.world, this.e.up()), eggCount);
                            if (layEggEvent.callEvent() && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.g, this.e.up(), Blocks.TURTLE_EGG.getBlockData().set(BlockTurtleEgg.b, layEggEvent.getEggCount())).isCancelled()) {
        """);
        source.replace("after EntityTurtle/d/e()/multiply", "after EntityTurtle/d/e()/call up", """
                            world.setTypeAndData(this.e.up(), (IBlockData) Blocks.TURTLE_EGG.getBlockData().set(BlockTurtleEgg.b, layEggEvent.getEggCount()), 3);
                            }
                            // CraftBukkit end
        """);
        source.replace("EntityTurtle/a/g()/plus", """
                        this.b.addEntity(new EntityExperienceOrb(this.b, this.animal.locX(), this.animal.locY(), this.animal.locZ(), random.nextInt(7) + 1, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer)); // Paper;
        """);
        source.replace("EntityTurtle/i/a()/type_cast", """
                        this.d = this.b.world.a(this.a, (EntityLiving) this.b); // CraftBukkit - decompile error
        """);
        source.replace("head EntityTurtle/b/a()/block", "tail EntityTurtle/b/a()", """
                    return this.a.isBaby() ? false : (this.a.hasEgg() ? true : (this.a.getRandom().nextInt(700) != 0 ? false : !this.a.getHomePos().a((IPosition) this.a.getPositionVector(), 64.0D))) && new com.destroystokyo.paper.event.entity.TurtleGoHomeEvent((org.bukkit.entity.Turtle) this.a.getBukkitEntity()).callEvent(); // Paper
        """);
    }
}
