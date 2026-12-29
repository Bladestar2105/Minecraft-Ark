# WorldGuard 7.0.22 owned dinosaur hatch

WorldGuard uses the carrier's species for its regional `deny-spawn` check. The three carnivorous dinosaur hatchlings use Ravagers. On 2026-11-22 the ARK project added an optional hook to that check for a newly hatching owned dinosaur in the `ark` world's `adventure_beginner` region. ArkDinos supplies the permission for the duration of the native egg spawn. It evaluates overlapping regions, inherited and global restrictions with WorldGuard's flag resolver. The original check applies when ArkDinos is absent.

The JDK 25 transformer accepts the exact upstream JAR with SHA-256 `63cd44720f57312dc23bdeddab8996c4a9453f977ed7fece546fedb916e42291`. Use separate input and output files.

```sh
java config/worldguard/upstream-patches/WorldGuardOwnedHatchFix.java upstream.jar worldguard-bukkit-7.0.22.jar
```

The runtime dependency manifest pins the upstream download and both checksums. The release bundle includes the derived JAR, transformer, license texts and this notice. Source for the original 7.0.22 build is available at [EngineHub/WorldGuard, revision 44efcc1](https://github.com/EngineHub/WorldGuard/tree/44efcc1).

WorldGuard is copyright its respective authors. Its source and this modification are distributed under the GNU Lesser General Public License as provided by upstream. The upstream license includes the Priority R-Tree notice. [Upstream license](LICENSE-WorldGuard.txt) · [GNU General Public License](LICENSE-GPL-3.0.txt)
