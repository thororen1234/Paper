package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityEnderChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TileEntityEnderChest", "head TileEntityEnderChest", """
        public class TileEntityEnderChest extends TileEntity { // Paper - Remove ITickable
        """);
        source.insert("before TileEntityEnderChest/tick()/i", """
                // Paper start
                /*
        """);
        source.insert("before TileEntityEnderChest/tick()/if [2/7]", """
                */
                // Paper start
            }
            private void doOpenLogic() {
                int i = this.position.getX();
                int j = this.position.getY();
                int k = this.position.getZ();
                // Paper end
        """);
        source.replace("before TileEntityEnderChest/tick()/plus [2/6]", "before TileEntityEnderChest/tick()/use d1", """
                    double d0 = (double) k + 0.5D; // Paper
        """);
        source.replace("after TileEntityEnderChest/tick()/if [2/7]", "before TileEntityEnderChest/tick()/conditional_or", """
                // Paper start
            }
            private void doCloseLogic() {
                int i = this.position.getX();
                int j = this.position.getY();
                int k = this.position.getZ();
                this.e = this.a;
                double d0;
                // Paper end
        """);
        source.insert("tail TileEntityEnderChest/c()", """
                doOpenLogic(); // Paper
        """);
        source.insert("tail TileEntityEnderChest/d()", """
                doCloseLogic(); // Paper
        """);
    }
}
