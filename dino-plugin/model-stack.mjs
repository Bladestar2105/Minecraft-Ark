// Isolated model fixtures use the same artifacts as the installer and compiler.
import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { cp, readFile, writeFile } from 'node:fs/promises';
import { basename, delimiter, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const deps = fileURLToPath(new URL('.deps/', import.meta.url));
const build = JSON.parse(await readFile(new URL('../dependencies-build.json', import.meta.url)));
const runtime = JSON.parse(await readFile(new URL('../dependencies-runtime.json', import.meta.url)));
const pinned = project => runtime.find(item => item.project === project);
const bridge = pinned('geyser-model-engine');

// Never compile against old jars left beside the current build in the local cache.
export function fixtureClasspath(directory) {
  const jars = build.map(item => join(deps, item.name));
  if (directory) jars.push(join(directory, 'plugins', bridge.name));
  return jars.join(delimiter);
}

export async function installModelStack(cache, directory, report, fallback) {
  const plugins = join(directory, 'plugins');
  for (const name of ['BetterModel', 'GeyserModelEngine', 'Geyser-Spigot', 'floodgate']) {
    await cp(join(cache, 'plugins', name), join(plugins, name), {
      recursive: true,
      // Copy settings and model inputs, then install only the requested extensions.
      filter: path => !/^(GeyserModelEngineExtension-|geyserutils-geyser-).*\.jar$/i.test(basename(path)),
    });
  }
  if (fallback === 'without-models') return;

  const installed = report.modelStack = {};
  async function install(item, source, target = item.name) {
    const bytes = await readFile(source);
    const sha256 = createHash('sha256').update(bytes).digest('hex');
    const baseline = item === bridge && process.env.DINO_BRIDGE_RACE === '1' && sha256 === item.source_sha256;
    if (!baseline) assert.equal(sha256, item.sha256, 'Unexpected fixture artifact: ' + item.name);
    await writeFile(join(plugins, target), bytes);
    installed[item.name] = sha256;
    return sha256;
  }
  for (const project of ['bettermodel', 'packetevents']) {
    const item = pinned(project);
    await install(item, join(deps, item.name));
  }
  if (fallback === 'without-bridge') return;
  const viaVersion = pinned('viaversion');
  await install(viaVersion, join(cache, 'plugins', viaVersion.name));
  const geyser = pinned('geyser');
  await install(geyser, join(deps, 'geyser-spigot-' + geyser.version + '.jar'), 'geyser-spigot.jar');
  const floodgate = runtime.find(item => item.name.startsWith('floodgate-spigot-'));
  await install(floodgate, join(cache, 'plugins/floodgate-spigot.jar'), 'floodgate-spigot.jar');
  const sender = pinned('geyser-utils-spigot');
  await install(sender, join(cache, 'plugins', sender.name));
  report.bridgeSha256 = await install(bridge, process.env.DINO_GME_JAR ?? join(cache, 'plugins', bridge.name));
  const extension = pinned('geyser-model-engine-extension');
  const receiver = pinned('geyser-utils-geyser');
  const extensions = 'Geyser-Spigot/extensions/';
  await install(extension, join(cache, 'plugins', extensions, extension.name), extensions + extension.name);
  report.geyserUtilsExtensionSha256 = await install(receiver,
    process.env.DINO_GEYSER_UTILS_EXTENSION ?? join(cache, 'plugins', extensions, receiver.name),
    extensions + receiver.name);
  const bridgeVersion = report.bridgeSha256 === bridge.source_sha256 ? bridge.version.split('+')[0] : bridge.version;
  report.modelVersions = {betterModel: pinned('bettermodel').version, bridge: bridgeVersion,
    geyser: geyser.version, packetEvents: pinned('packetevents').version, extension: extension.version};
}
