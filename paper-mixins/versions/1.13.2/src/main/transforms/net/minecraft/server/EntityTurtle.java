package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTurtle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityTurtle/g(BlockPosition)", """
            public void setHome(BlockPosition pos) { g(pos); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/dA()", """
            public BlockPosition getHome() { return dA(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/h(BlockPosition)", """
            public void setTravelPos(BlockPosition pos) { h(pos); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/dB()", """
            public BlockPosition getTravelPos() { return dB(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/dy()", """
            public boolean hasEgg() { return dy(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/s(boolean)", """
            public void setHasEgg(boolean hasEgg) { s(hasEgg); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/dz()", """
            public boolean isDigging() { return dz(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/t(boolean)", """
            public void setDigging(boolean digging) { t(digging); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/dC()", """
            public boolean isGoingHome() { return dC(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/u(boolean)", """
            public void setGoingHome(boolean goingHome) { u(goingHome); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/dH()", """
            public boolean isTravelling() { return dH(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityTurtle/v(boolean)", """
            public void setTravelling(boolean travelling) { v(travelling); } // Paper - OBFHELPER
        """);
        source.replace("head EntityTurtle/createChild(EntityAgeable)/block", "tail EntityTurtle/createChild(EntityAgeable)", """
                return EntityTypes.TURTLE.create(world); // Paper
        """);
        source.insert("before EntityTurtle/l()/call a", """
                    this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after EntityTurtle/l()/call a", """
                    this.forceDrops = false; // CraftBukkit
        """);
        source.insert("head EntityTurtle/onLightningStrike(EntityLightning)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.entityDamage = entitylightning; // CraftBukkit
        """);
        source.insert("tail EntityTurtle/onLightningStrike(EntityLightning)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.replace("after EntityTurtle/d/e()/less_than", "before EntityTurtle/d/e()/greater_than", """
                            this.f.setDigging(new com.destroystokyo.paper.event.entity.TurtleStartDiggingEvent((org.bukkit.entity.Turtle) this.f.getBukkitEntity(), MCUtil.toLocation(this.f.world, this.d)).callEvent()); // Paper
        """);
        source.insert("before EntityTurtle/d/e()/call a", """
                            // CraftBukkit start
                            // Paper start
                            int eggCount = this.f.random.nextInt(4) + 1;
                            com.destroystokyo.paper.event.entity.TurtleLayEggEvent layEggEvent = new com.destroystokyo.paper.event.entity.TurtleLayEggEvent((org.bukkit.entity.Turtle) this.f.getBukkitEntity(), MCUtil.toLocation(this.f.world, this.d.up()), eggCount);
                            if (layEggEvent.callEvent() && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.f, this.d.up(), Blocks.TURTLE_EGG.getBlockData().set(BlockTurtleEgg.b, layEggEvent.getEggCount())).isCancelled()) {
        """);
        source.replace("after EntityTurtle/d/e()/call a", "after EntityTurtle/d/e()/call up", """
                            world.setTypeAndData(this.d.up(), (IBlockData) Blocks.TURTLE_EGG.getBlockData().set(BlockTurtleEgg.b, layEggEvent.getEggCount()), 3);
                            }
                            // CraftBukkit end
        """);
        source.replace("head EntityTurtle/b/a()", "tail EntityTurtle/b/a()", """
                    return this.a.isBaby() ? false : (this.a.dy() ? true : (this.a.getRandom().nextInt(700) != 0 ? false : this.a.c(this.a.dA()) >= 4096.0D)) && new com.destroystokyo.paper.event.entity.TurtleGoHomeEvent((org.bukkit.entity.Turtle) this.a.getBukkitEntity()).callEvent(); // Paper;
        """);
    }
}
