# Reviewed upstream fixes

## GeyserModelEngine task publication fix

[GeyserModelEngine 1.0.10](https://github.com/GeyserExtensionists/GeyserModelEngine/tree/d7d966049efb0f9b6c6baad7722cad7997cf97c4)
starts a zero-delay task inside its constructor, before `BetterModelEntityData.entityTask`
is assigned. A visible Bedrock viewer can be recorded before its actor spawn throws
on the null task, preventing a retry. The [source patch](geyser-model-engine-task-publication.patch)
makes that field volatile and returns early from unpublished or replaced handlers
before they update viewers.

To rebuild, use Java 25 with the exact upstream JAR whose SHA-256 is
`48f53e0460c6103bcb9bba62911a5a7b76c3446e343d38e11ca66cb8c37befb6`.

```sh
java dino-plugin/upstream-patches/GeyserModelEngineTaskPublicationFix.java /path/to/GeyserModelEngine-1.0.10.jar /private/output/GeyserModelEngine-1.0.10.jar
```

The Java ClassFile transformer changes only the two affected classes and preserves
every other entry's content. Recompression may change ZIP storage metadata.
It needs no Gradle dependency downloads, rejects a different or signed baseline,
never overwrites an input or output, and prints the rebuilt SHA-256. Two independent
rebuilds with Java 25.0.5+8 produced
`2073e07fc7e78f24a5ab8d38846383bcf3ad744bd7dfaa7db7d86094d109cdb8`.
Compare that hash before using the output. For a full upstream source build, apply
the source patch to the linked commit.

The native regression uses the installed Paper, BetterModel and Geyser stack.
It runs the first task before its constructor returns, verifies a single outgoing
actor spawn with animation data, then checks that a replaced handler cannot update
viewers.

```sh
DINO_BRIDGE_RACE=1 DINO_GME_JAR=/private/output/GeyserModelEngine-1.0.10.jar DINO_MODEL_OUTPUT=/private/evidence node dino-plugin/model-runtime-test.mjs
```

The runtime manifest pins the reviewed output SHA-256 and original input SHA-256
separately. Set `JAVA_HOME` to a Java 25 JDK for source installations. Setup
reuses a verified cached output or rebuilds the bridge before installation.

New binary packages contain the verified derived JAR separately at
`runtime-dependencies/GeyserModelEngine-1.0.10.jar`, alongside the project plugins.
Binary setup verifies its exact manifest checksum before copying it and needs no
host JDK or bridge download. A changed bundled JAR is rejected. No binary is stored
in Git, and existing release archives are unchanged.

The [upstream project](https://github.com/GeyserExtensionists/GeyserModelEngine)
uses the [MIT license](LICENSE-GeyserModelEngine.txt). The derived JAR retains
the original licensing information. The original download URL, both checksums,
license, source patch and transformer remain in the binary archive for provenance.
Rebuilding does not deploy anything or modify existing installations.

## GeyserUtils entity-property validation

ARK's model configuration sets `disable_part_visibility: true`, so GeyserModelEngine
omits the corresponding `modelengine:boneN` properties from the Bedrock entity
registration. Its BetterModel sender still produces those updates. The pinned
GeyserUtils receiver passed them to Geyser's internal property manager without
checking the declaration; an unknown name becomes property index `-1`.

The accompanying [source patch](geyser-utils-entity-property-validation.patch)
validates the current entity's registered definitions, canonicalizes identifiers
(including the default `minecraft:` namespace), rejects unknown names and type
mismatches, and uses the declared Boolean/Integer property object for accepted
updates. A rejected or malformed update neither mutates nor flushes pending
properties. The source baseline is GeyserUtils commit
`df79d2175dc225b8e1ffd4396bbdd7313cd05bbd`.

Rebuild the pinned original extension with Java25:

```sh
java dino-plugin/upstream-patches/GeyserUtilsEntityPropertyValidationFix.java /path/to/upstream/geyserutils-geyser-1.0-SNAPSHOT.jar /private/output/geyserutils-geyser-1.0-SNAPSHOT.jar
```

- Original SHA-256: `cef0d67048d6ef560127bce674f9865f1b18da3046ee12380cc5ced10671937e`.
- Derived SHA-256 with Temurin25.0.5+8: `e64c4a787433750c879997733a4977a872687bb33a5b331c7b646778c27a7c81`.

The standalone transformer changes only `GeyserUtils.class`. It preserves the old
receiver and its stack maps under a private name, adds a small dispatcher for
`EntityPropertyPacket`, and implements the source patch's validated handling in a
private helper. Every other packet type still uses the unchanged original body.
This avoids rebuilding unrelated dependencies or requiring a server classpath
while applying the patch. All 3,425 JAR entries are retained, and repeated builds
produce identical bytes. The original input, pre-existing outputs, signed inputs
and unexpected input hashes are protected in the same way as the other patches.

The runtime manifest keeps the upstream URL and input checksum alongside the
new output checksum. Source setup applies the transformer automatically. Binary
packages include the verified extension at
`runtime-dependencies/geyserutils-geyser-1.0-SNAPSHOT.jar`; fresh setup installs it
under `data/plugins/Geyser-Spigot/extensions` without a host JDK or download.
Use the matching Spigot-side GeyserUtils plugin from the same upstream build.
The `latest` asset names are reused across builds. Verify both SHA-256 values
against `dependencies-runtime.json` before updating an existing installation.

### Regression checks

Run with Java25 and Maven on PATH:

```sh
python3 scripts/verify_geyser_properties.py
python3 -m unittest discover -s scripts -p 'test_distribution.py'
```

If an older checkout cached the pristine extension at
`.deps/geyserutils-geyser-1.0-SNAPSHOT.jar`, checksum validation rejects that stale
build-cache entry. Remove that one cached file and rerun to rebuild the pinned patch.

The receiver suite loads the actual checksum-verified, classfile-patched JAR with
Geyser **2.13.0-b1359** and the earlier builds **2.12.2-b1333**, **2.12.1-b1298** and **2.12.1-b1303**.
There is no upstream source project's `target/classes` on the test classpath.
The real receiver, identifiers and property manager are used; the session/entity
lookup and final network-send boundary are substituted. Tests cover undeclared
names, type mismatches, valid indices, pending changes, absent/empty definitions,
null/malformed names or values, default namespaces, and delegation of a different
packet type. Maven dependencies and the startup instrumentation agent are test-only.
The installation fixture also checks the extension destination, checksum rejection,
and operation from a bundled artifact without host Java or network access.

These are offline regression checks. The observed Switch 2 crash has not been
reproduced in the test suite or proven fixed. A controlled client join, including
nearby models and animations, is still required. For an existing server, stop
Minecraft, back up and replace only the Geyser-side extension, then fully start it.
Keep the previous JAR outside the loaded extension directory for rollback. No
pack, DNS, authentication, player-data or world migration is part of this change.

Upstream: [GeyserUtils](https://github.com/GeyserExtensionists/GeyserUtils), with its
[MIT license](LICENSE-GeyserUtils.txt). The source patch, transformer, license and
regression sources are included in the distribution allowlist; no binary is committed.
