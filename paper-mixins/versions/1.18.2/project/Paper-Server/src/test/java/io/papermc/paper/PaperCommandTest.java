package io.papermc.paper;

import com.destroystokyo.paper.PaperCommand;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.MobCategory;
import org.junit.Assert;
import org.junit.Test;

public class PaperCommandTest {
    @Test
    public void testMobCategoryColors() {
        final Set<String> missing = new HashSet<>();
        for (final MobCategory value : MobCategory.values()) {
            if (!PaperCommand.MOB_CATEGORY_COLORS.containsKey(value)) {
                missing.add(value.getName());
            }
        }
        Assert.assertTrue("PaperCommand.MOB_CATEGORY_COLORS map missing TextColors for [" + String.join(", ", missing + "]"), missing.isEmpty());
    }
}
