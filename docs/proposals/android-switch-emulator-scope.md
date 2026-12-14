# Proposal: document host-side Switch emulation

Proposed by Tahashibur Rahman ([@TahashiburRahman](https://github.com/TahashiburRahman)).
Status: design discussion only. No emulator code, binary, keys, firmware, or game files are included.

## Recommendation

Treat a Nintendo Switch emulator as a **separate Android host app**, not an iDroid guest
feature. If useful to iDroid readers, add a short FAQ entry clarifying this boundary
and link to an independent emulator's official download and requirements.
[Eden](https://eden-emu.dev/) publishes Android builds; its
[architecture notes](https://github.com/eden-emulator/mirror/blob/master/docs/user/Architectures.md)
describe Android on ARM64.

### Phone requirements for running Eden directly

[Eden's official requirements](https://eden-emu.dev/system-requirements/) list
Snapdragon 865 and 8 GB of RAM as a minimum Android baseline, and Snapdragon
8 Gen 1 and 12 GB as recommended. The GPU must support Vulkan 1.1. Check the
requirements for the specific Android build and GPU driver; game compatibility,
temperature, and sustained frame rates vary. Leave additional storage for the
games and emulator data. These are Eden's native Android figures, not measured
minimums for iDroid, nested execution, or simultaneous use.

An Android emulator APK does not become an iOS application when opened inside iDroid.
iDroid implements interfaces for the iOS guest on an Android host; the same CPU
architecture does not make the ABIs or graphics APIs interchangeable. A nested port
would need its own iOS implementation and compatible graphics and runtime behavior,
would add another support surface, and has no demonstrated performance advantage.
See [iDroid architecture](../architecture.md).

## Smallest useful change

Start with documentation, not a launcher button: users can open the separate app from
Android themselves. Avoid auto-installing software, fetching packages on their behalf,
changing security settings, or transferring guest files. If there is later demand
for an external-app shortcut, propose it separately and keep launch explicitly
user-initiated, with a clear fallback when no compatible app is installed.

## Acceptance and non-goals

- Link to current official host-emulator requirements and distinguish native
  Android setup from execution inside an iOS guest.
- Document that the feature is optional, has no effect on iDroid's boot or guest
  state, and carries no claim of device compatibility until measured.
- A future device test should compare a native emulator by itself versus an
  iDroid guest running concurrently, with the user's consent, using freely
  redistributable homebrew or a maintainer-owned fixture and reporting sustained
  performance, memory use, and thermal effects.
- No bundling emulators, redistributing proprietary assets, bypassing
  protections, or claiming that iOS or iDroid already supports an Android APK.
