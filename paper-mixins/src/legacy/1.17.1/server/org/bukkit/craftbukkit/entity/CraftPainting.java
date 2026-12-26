package org.bukkit.craftbukkit.entity;

//? if >= 1.19.4 {
import net.minecraft.core.Holder;
import net.minecraft.world.entity.decoration.PaintingVariant;
//?} else {
/*import net.minecraft.world.entity.decoration.Motive;
*///?}
import org.bukkit.Art;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.CraftArt;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Painting;

public class CraftPainting extends CraftHanging implements Painting {

    public CraftPainting(CraftServer server, net.minecraft.world.entity.decoration.Painting entity) {
        super(server, entity);
    }

    @Override
    public Art getArt() {
        //? if >= 1.19.4 {
        Holder<PaintingVariant> art = this.getHandle().getVariant();
        //?} else {
        /*Motive art = this.getHandle().motive;
        *///?}
        return CraftArt.NotchToBukkit(art);
    }

    @Override
    public boolean setArt(Art art) {
        return this.setArt(art, false);
    }

    @Override
    public boolean setArt(Art art, boolean force) {
        net.minecraft.world.entity.decoration.Painting painting = this.getHandle();
        //? if >= 1.19.4 {
        Holder<PaintingVariant> oldArt = painting.getVariant();
        painting.setVariant(CraftArt.BukkitToNotch(art));
        //?} else {
        /*Motive oldArt = painting.motive;
        painting.motive = CraftArt.BukkitToNotch(art);
        *///?}
        painting.setDirection(painting.getDirection());
        if (!force && !this.getHandle().generation && !painting.survives()) {
            // Revert painting since it doesn't fit
            //? if >= 1.19.4 {
            painting.setVariant(oldArt);
            //?} else {
            /*painting.motive = oldArt;
            *///?}
            painting.setDirection(painting.getDirection());
            return false;
        }
        //? if >= 1.19.4 {
        //this.update(); Paper - Don't resent entity on art update
        return true;
        //?} else {
        /*this.update();
        return true;
        *///?}
    }

    @Override
    public boolean setFacingDirection(BlockFace face, boolean force) {
        if (super.setFacingDirection(face, force)) {
            update();
            return true;
        }

        return false;
    }

    @Override
    public net.minecraft.world.entity.decoration.Painting getHandle() {
        return (net.minecraft.world.entity.decoration.Painting) entity;
    }

    @Override
    public String toString() {
        return "CraftPainting{art=" + this.getArt() + "}";
    }

    @Override
    public EntityType getType() {
        return EntityType.PAINTING;
    }
}
