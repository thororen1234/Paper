# Shared server mixins

Run `./gradlew buildAll` with JDK 25 and a full Git checkout that contains both pinned revisions. Git must support `clone --revision`. To build one target, use `./gradlew createPaperclipJar26.3` or `./gradlew createPaperclipJar26.4.1`.

Each build uses the Paper sources at its pinned commit and the mixins in this working tree. Other local Paper edits are outside the matrix. The normal Paper build still uses its original patches.

The matrix owns `build/matrix/<version>`. Find the Paperclip jar under `paper-server/build/libs` there. Use a single build invocation for each checkout.

## Moving a hook

Start with a patch whose entire change can move into a mixin. Register the mixin in `paper.mixins.json` and add the target class and original patch blob ID to `targets.properties`. Get the ID with `git rev-parse <revision>:<patch-path>` for each version.

The build checks each blob ID before removing that patch from its checkout. Keep the patch in the normal source tree. The transformer runs after compilation, so ordinary Java code cannot yet reference members introduced by a mixin.

The server includes support for cancellable void callbacks. Additional callback types need their runtime classes packaged too.
