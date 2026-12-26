package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTurtle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityTurtle/g(BlockPosition)", """
            public final void setHome(BlockPosition pos) { g(pos); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/dX()", """
            public final BlockPosition getHome() { return this.dX(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/h(BlockPosition)", """
            public final void setTravelPos(BlockPosition pos) { this.h(pos); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/dY()", """
            public final BlockPosition getTravelPos() { return this.dY(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/dV()", """
            public final boolean hasEgg() { return this.dV(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/r(boolean)", """
            public final void setHasEgg(boolean hasEgg) { this.r(hasEgg); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/dW()", """
            public final boolean isDigging() { return this.dW(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/s(boolean)", """
            public final void setDigging(boolean digging) { this.s(digging); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/dZ()", """
            public final boolean isGoingHome() { return this.dZ(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/t(boolean)", """
            public final void setGoingHome(boolean goingHome) { this.t(goingHome); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/ee()", """
            public final boolean isTravelling() { return this.ee(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/u(boolean)", """
            public final void setTravelling(boolean travelling) { this.u(travelling); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/l()/call a", """
                    this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after EntityTurtle/l()/call a", """
                    this.forceDrops = false; // CraftBukkit
        """);
        source.insert("head EntityTurtle/onLightningStrike(EntityLightning)/block", """
                org.bukkit.craftbukkit.event.CraftEventFactory.entityDamage = entitylightning; // CraftBukkit
        """);
        source.insert("tail EntityTurtle/onLightningStrike(EntityLightning)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.replace("after EntityTurtle/d/e()/less_than", "before EntityTurtle/d/e()/greater_than", """
                            this.g.setDigging(new com.destroystokyo.paper.event.entity.TurtleStartDiggingEvent((org.bukkit.entity.Turtle) this.g.getBukkitEntity(), MCUtil.toLocation(this.g.world, this.e)).callEvent()); // Paper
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
                        this.b.addEntity(new EntityExperienceOrb(this.b, this.animal.locX, this.animal.locY, this.animal.locZ, random.nextInt(7) + 1, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer)); // Paper;
        """);
        source.replace("EntityTurtle/i/a()/type_cast", """
                        this.d = this.b.world.a(this.a, (EntityLiving) this.b); // CraftBukkit - decompile error
        """);
        source.replace("head EntityTurtle/b/a()/block", "tail EntityTurtle/b/a()", """
                    return this.a.isBaby() ? false : (this.a.dW() ? true : (this.a.getRandom().nextInt(700) != 0 ? false : !this.a.dY().a((IPosition) this.a.getPositionVector(), 64.0D))) && new com.destroystokyo.paper.event.entity.TurtleGoHomeEvent((org.bukkit.entity.Turtle) this.a.getBukkitEntity()).callEvent(); // Paper
        """);
    }
}
