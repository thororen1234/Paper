package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityEnderChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access SoundCategory", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("before TileEntityEnderChest", "head TileEntityEnderChest", """
        public class TileEntityEnderChest extends TileEntity { // Paper - Remove ITickable
        """);
        source.replace("after TileEntityEnderChest/b", "after TileEntityEnderChest/c", """
            public int c; public int getViewerCount() { return c; } // Paper - OBFHELPER
        """);
        source.insert("after TileEntityEnderChest/g", """
            public boolean opened; // Paper - More Lidded Block API
        """);
        source.replace("before TileEntityEnderChest/tick()", "head TileEntityEnderChest/tick()", "");
        source.insert("before TileEntityEnderChest/tick()/i", """
                /* // Paper
        """);
        source.insert("after TileEntityEnderChest/tick()/d0", """
                // Paper start
                */
            }

            private void doOpenLogic() {
                int i = this.position.getX();
                int j = this.position.getY();
                int k = this.position.getZ();
                double d0;
                // Paper end
        """);
        source.insert("after TileEntityEnderChest/tick()/if [2/7]", """
                // Paper start
            }
        """);
        source.replace("before TileEntityEnderChest/tick()/conditional_or", "before TileEntityEnderChest/tick()/f1", """
            private void doCloseLogic() {
                int i = this.position.getX();
                int j = this.position.getY();
                int k = this.position.getZ();
                double d0;

                if (this.c == 0) { /* && this.a > 0.0F || this.c > 0 && this.a < 1.0F) {
                // Paper end
        """);
        source.insert("after TileEntityEnderChest/tick()/greater_than_equal", """
                    // Paper start
                    */
        """);
        source.insert("before TileEntityEnderChest/tick()/use d2", """
                    MCUtil.scheduleTask(10, () -> {
        """);
        source.replace("after TileEntityEnderChest/tick()/use d2", "after TileEntityEnderChest/tick()/if [6/7]", """
                    }, "Chest Sounds");
        """);
        source.insert("before TileEntityEnderChest/d()/int_literal", """
                if (opened) return; // Paper - More Lidded Block API
        """);
        source.insert("tail TileEntityEnderChest/d()", """
                doOpenLogic(); // Paper
        """);
        source.insert("before TileEntityEnderChest/f()/int_literal", """
                if (opened) return; // Paper - More Lidded Block API
        """);
        source.insert("tail TileEntityEnderChest/f()", """
                doCloseLogic(); // Paper
        """);
    }
}
