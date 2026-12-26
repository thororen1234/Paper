package org.bukkit.entity;
//? if >= 1.13.2 {
import org.jetbrains.annotations.NotNull;
//?}

/**
 * Represents an instance of a lightning strike. May or may not do damage.
 */
//? if >= 1.14.4 {
public interface LightningStrike extends Entity {
//?} else {
/*public interface LightningStrike extends Weather {
*///?}

    /**
     * Returns whether the strike is an effect that does no damage.
     *
     * @return whether the strike is an effect
     */
    public boolean isEffect();

    // Spigot start
    public class Spigot extends Entity.Spigot
    {

        /*
         * Returns whether the strike is silent.
         *
         * @return whether the strike is silent.
         */
        public boolean isSilent()
        {
            throw new UnsupportedOperationException( "Not supported yet." );
        }
    }

    //? if >= 1.13.2 {
    @NotNull
    //?}
    @Override
    Spigot spigot();
    // Spigot end
}
