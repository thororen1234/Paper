package org.bukkit.craftbukkit.generator.structure;

//? if >= 1.21.1 {
import com.google.common.base.Suppliers;
import java.util.function.Supplier;
//?}
import net.minecraft.core.registries.Registries;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.util.Handleable;
import org.bukkit.generator.structure.Structure;
import org.bukkit.generator.structure.StructureType;

public class CraftStructure extends Structure implements Handleable<net.minecraft.world.level.levelgen.structure.Structure> {

    public static Structure minecraftToBukkit(net.minecraft.world.level.levelgen.structure.Structure minecraft) {
        return CraftRegistry.minecraftToBukkit(minecraft, Registries.STRUCTURE, Registry.STRUCTURE);
    }

    public static net.minecraft.world.level.levelgen.structure.Structure bukkitToMinecraft(Structure bukkit) {
        return CraftRegistry.bukkitToMinecraft(bukkit);
    }

    private final NamespacedKey key;
    private final net.minecraft.world.level.levelgen.structure.Structure structure;
    //? if >= 1.21.1 {
    private final Supplier<StructureType> structureType;
    //?} else {
    /*private final StructureType structureType;
    *///?}

    public CraftStructure(NamespacedKey key, net.minecraft.world.level.levelgen.structure.Structure structure) {
        this.key = key;
        this.structure = structure;
        //? if >= 1.21.1 {
        this.structureType = Suppliers.memoize(() -> CraftStructureType.minecraftToBukkit(structure.type()));
        //?} else {
        /*this.structureType = CraftStructureType.minecraftToBukkit(structure.type());
        *///?}
    }

    @Override
    public net.minecraft.world.level.levelgen.structure.Structure getHandle() {
        return this.structure;
    }

    @Override
    public StructureType getStructureType() {
        //? if >= 1.21.1 {
        return this.structureType.get();
        //?} else {
        /*return this.structureType;
        *///?}
    }

    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
}
