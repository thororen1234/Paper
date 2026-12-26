package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Monster;

//? if >= 1.19.4 {
public class CraftMonster extends CraftCreature implements Monster, CraftEnemy {
//?} else {
/*public class CraftMonster extends CraftCreature implements Monster {
*///?}

    public CraftMonster(CraftServer server, net.minecraft.world.entity.monster.Monster entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.monster.Monster getHandle() {
        return (net.minecraft.world.entity.monster.Monster) entity;
    }

    @Override
    public String toString() {
        return "CraftMonster";
    }
}
