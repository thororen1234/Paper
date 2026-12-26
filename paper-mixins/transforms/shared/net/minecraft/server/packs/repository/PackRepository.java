package io.papermc.paper.transforms.net.minecraft.server.packs.repository;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PackRepository implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PackRepository/selected", """
            private final net.minecraft.world.level.validation.DirectoryValidator validator; // Paper - add validator
        """);
        source.replace("PackRepository/<init>(RepositorySource[])/sources", """
            // Paper start - add validator
            public PackRepository(final net.minecraft.world.level.validation.DirectoryValidator validator, final RepositorySource... sources) {
                this.validator = validator;
                // Paper end - add validator
        """);
        source.insert("before PackRepository/reload()/call map", """
                // Paper start - add pendingReload flag to determine required pack loading
                this.reload(false);
            }
            public void reload(final boolean pendingReload) {
                // Paper end - add pendingReload flag to determine required pack loading
        """);
        source.replace("PackRepository/reload()/call rebuildSelected", """
                this.selected = this.rebuildSelected(currentlySelectedNames, pendingReload); // Paper - add pendingReload flag to determine required pack loading
        """);
        source.replace("PackRepository/discoverAvailable()/call copyOf", """
                // Paper start - custom plugin-loaded datapacks
                final io.papermc.paper.datapack.PaperDatapackRegistrar registrar = new io.papermc.paper.datapack.PaperDatapackRegistrar(this.validator, discovered);
                io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner.INSTANCE.callStaticRegistrarEvent(io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents.DATAPACK_DISCOVERY,
                    registrar,
                    io.papermc.paper.plugin.bootstrap.BootstrapContext.class
                );
                return ImmutableMap.copyOf(registrar.discoveredPacks);
                // Paper end - custom plugin-loaded datapacks
        """);
        source.replace("PackRepository/isAbleToClearAnyPack()/call of", """
                List<Pack> newSelected = this.rebuildSelected(List.of(), false); // Paper - add pendingReload flag to determine required pack loading
        """);
        source.replace("before PackRepository/setSelected(Collection<String>)", "after PackRepository/setSelected(Collection<String>)/call rebuildSelected", """
            public void setSelected(final Collection<String> packs, final boolean pendingReload) { // Paper - add pendingReload flag to determine required pack loading
                this.selected = this.rebuildSelected(packs, pendingReload); // Paper - add pendingReload flag to determine required pack loading
        """);
        source.replace("PackRepository/rebuildSelected(Collection<String>)/selectedNames", """
            private List<Pack> rebuildSelected(final Collection<String> selectedNames, final boolean pendingReload) { // Paper - add pendingReload flag to determine required pack loading
        """);
        source.replace("PackRepository/rebuildSelected(Collection<String>)/call contains", """
                    // Paper - compare IDs without converting plugin pack titles before registries are loaded
                    if (pack.isRequired() && !selectedNames.contains(pack.getId()) && pendingReload) { // Paper - add pendingReload flag to determine required pack loading
        """);
    }
}
