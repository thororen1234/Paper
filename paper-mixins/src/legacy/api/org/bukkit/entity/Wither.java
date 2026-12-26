package org.bukkit.entity;

import com.destroystokyo.paper.entity.RangedEntity;

/**
 * Represents a Wither boss
 */
//? if >= 1.13.2 {
public interface Wither extends Monster, Boss, RangedEntity { // Paper
//?} else {
/*public interface Wither extends Monster, RangedEntity { // Paper
*///?}
}
