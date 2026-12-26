package org.bukkit.block.data.type;

import org.bukkit.MinecraftExperimental;
//? if >= 1.20.6 {
import org.bukkit.MinecraftExperimental.Requires;
//?}
import org.bukkit.block.data.Lightable;
import org.bukkit.block.data.Powerable;
import org.jetbrains.annotations.ApiStatus;

//? if >= 1.20.6 {
@MinecraftExperimental(Requires.UPDATE_1_21)
//?} else {
/*@MinecraftExperimental
*///?}
@ApiStatus.Experimental
public interface CopperBulb extends Lightable, Powerable {
}
