package org.bukkit;

import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import org.bukkit.support.AbstractTestingBase;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * This test makes sure that Bukkit always has Minecraft structure types up to
 * date.
 */
public class StructureTypeTest extends AbstractTestingBase {

    private static Map<String, StructureType> structures;

    @BeforeClass
    public static void setUp() {
        StructureTypeTest.structures = StructureType.getStructureTypes();
    }

    @Test
    public void testMinecraftToBukkit() {
        for (ResourceLocation key : Registry.STRUCTURE_FEATURE.keySet()) {
            Assert.assertNotNull(key.getPath(), StructureTypeTest.structures.get(key.getPath()));
        }
    }

    @Test
    public void testBukkit() {
        for (Map.Entry<String, StructureType> entry : StructureTypeTest.structures.entrySet()) {
            Assert.assertNotNull(entry.getKey(), StructureType.getStructureTypes().get(entry.getKey()));
            Assert.assertNotNull(entry.getValue().getName(), StructureType.getStructureTypes().get(entry.getValue().getName()));
        }
    }

    @Test
    public void testBukkitToMinecraft() {
        for (Map.Entry<String, StructureType> entry : StructureTypeTest.structures.entrySet()) {
            Assert.assertNotNull(entry.getKey(), Registry.STRUCTURE_FEATURE.get(new ResourceLocation(entry.getKey())));
            Assert.assertNotNull(entry.getValue().getName(), Registry.STRUCTURE_FEATURE.get(new ResourceLocation(entry.getValue().getName())));
        }
    }
}
