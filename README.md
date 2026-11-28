# Bitwig Novation Impulse 25/49/61

Bitwig Studio controller extension for the **Novation Impulse 25, 49 and 61**
keyboards.

This repository is a locally maintained fork of
[tlipinski/bitwig-novation-impulse](https://github.com/tlipinski/bitwig-novation-impulse).
See [docs/CONTROLS.md](docs/CONTROLS.md) for the complete MIDI mapping.

## Quick install

1. Download
   [`NovationImpulse.bwextension`](https://github.com/Binaryca/bitwig-novation-impulse_controller/releases/latest)
   from the latest release.
2. Copy it to the Bitwig extensions directory:
   - **Windows:** `%USERPROFILE%\Documents\Bitwig Studio\Extensions`
   - **macOS:** `Documents/Bitwig Studio/Extensions`
   - **Linux:** `$HOME/Bitwig Studio/Extensions`
3. Restart Bitwig Studio and add the **Novation Impulse** controller in
   **Settings > Controllers** (both Impulse MIDI inputs, if auto-detection
   does not select them).
4. Send the controller template: in the controller settings press
   **Send template**, confirm it on the Impulse with **Save** and select
   that template — see [Installation](#installation) below for the full
   step-by-step guide.

## Improvements over the original

The original script was built for an older Bitwig Extension API and stopped
working on current Bitwig versions. This fork modernises it, fixes long
standing bugs and adds new features:

**Compatibility and stability**

- Migrated to **Bitwig Extension API 25** (Bitwig Studio 6.x)
- Fixed double handling of button release messages (transport, encoder and
  track bank buttons acted twice per press)
- Replaced the stream-based command matcher with a simple boolean check,
  added MIDI mapping constants and removed duplicated/dead code
- Fixed the Mixer encoder mode button: the mode buttons report their state
  value instead of a velocity, which the press matcher rejected

**Mixer and faders**

- Extended the mixer encoder pages from pan + 2 sends to **pan + 6 sends**
- Added **fader soft takeover (pickup)**: non-motorised faders take over a
  track only when their physical position reaches the value; stray hardware
  messages from resting faders (touch sensor cross-talk) are filtered out so
  volumes do not wiggle
- Added exclusive mute/solo (Shift + track button) and clearing all
  mutes/solos (Shift + mute/solo mode button)
- Verified the master fader controls the master track on Impulse 49/61

**Transport and workflow**

- Transport button **LED feedback** for play, record and loop
- **Undo/redo** (Shift + rewind/fast-forward) with display feedback
- **Metronome toggle** (Shift + Play) and **project save** (Shift + Stop)
- **Transport scrub** (rewind/fast-forward: one beat per click, continuous
  while held) and **device navigation** in the plugin encoder mode
  (previous/next device of the cursor track, name on the display)
- One-scene track bank so scene navigation and clip launch always refer to
  the same scene window, and clip pad LEDs driven by the current scene only
- Shift + Scene Launch stops all clips; scene navigation works with the Mix
  panel open

**Devices, presets and display**

- **Data knob preset browsing** for the selected device (Program Change mode)
- Device on/off and selection on the track buttons in the plugin encoder
  mode: the buttons address the devices of the chain that contains the
  selected device (they follow the selection level in nested project
  structures), and the button LEDs follow the device enabled states
- The display shows `Ready` and the detected model at startup, scene numbers,
  track and parameter names and numeric values
- Optional persistent control labels and numeric value displays for the
  fader, button and knob zones (Novation SysEx `67 05` / `67 09`)

**Project**

- Unit test suite (24 tests) and Windows build helpers (`build.cmd`,
  `build.ps1`) that resolve localized-folder junctions
- Complete documentation: the control mapping
  ([docs/CONTROLS.md](docs/CONTROLS.md)), the hardware and SysEx reference
  ([docs/HARDWARE.md](docs/HARDWARE.md)) and the implementation roadmap
  ([docs/IMPLEMENTACE.md](docs/IMPLEMENTACE.md))
- Automatic template send at startup (preference, on by default)

## Features

- 8 track faders plus master fader (Impulse 49/61)
- Track mute/solo buttons with LED feedback
- Shift + track button for exclusive mute/solo
- Two encoder modes:
  - **Plugin** - controls the remote-control pages of the selected device
  - **Mixer** - controls pan and sends 1-6 of the eight mixer tracks
- Transport controls
- Clip launcher on the eight drum pads, including pad LED feedback
- Scene navigation and scene launch while the Bitwig Mix panel is open
- Track bank paging and cursor-track selection
- Impulse display feedback (track names, parameter names, page names and ranges)
- Data knob as a preset browser for the selected device (Program Change mode:
  Shift + MIDI Chan); the browser keeps the last used preset tab per device
  (Bitwig Presets / Plug-in Presets)
- Undo/redo (Shift + rewind/fast-forward) and clearing all mutes/solos
  (Shift + mute/solo mode button)
- Device navigation in the plugin encoder mode: rewind/fast-forward select
  the previous/next device of the cursor track
- Device on/off on the track buttons in the plugin encoder mode, with the
  button LEDs following the device enabled states (Shift + button selects
  the device)
- Arranger position scrub with the transport rewind/fast-forward buttons
  (one beat per click, continuous while held)
- Metronome toggle (Shift + Play) and project save (Shift + Stop)
- The master fader can follow the cursor track (master button toggle)
- Punch in/out of the arranger loop (Shift + Loop: first press sets the
  loop start, a second press within 30 seconds sets the loop end)
- Fader soft takeover (pickup): the faders take over a track only when their
  physical position reaches the value, with stray hardware messages from
  resting faders filtered out
- Transport button LED feedback for play, record and loop
- Sustain, modulation and expression pedal support through Bitwig note input
- SysEx template sender in the Bitwig controller preferences, optional
  automatic template send at startup

## Changes in 1.8

- Fixed Mod/expression routing after changing its preference: the selected
  target is now fixed for the running extension, matching the documented
  restart requirement and preventing duplicate or missing routing
- Fixed a browser retry race where a manually opened popup could be treated
  as extension-owned and committed after an earlier knob turn

## Changes in 1.7

- Fixed the master-fader takeover reset when switching between cursor tracks
  with the same name: the track position is now observed as well as its name
- Fixed audition-state preservation when the preset browser needs to retry opening
- Prevented a stale data-knob timestamp from committing a manually opened browser

## Changes in 1.6

- Added the **master fader follow toggle**: the master button (plugin mode:
  plain press; mixer mode: Shift + press) switches the master fader between
  the master track and the cursor track; the soft takeover re-engages on the
  change and on cursor track changes while following
- Added **punch in/out** for the arranger loop: Shift + Loop sets the loop
  start (the loop is enabled), a second press within 30 seconds sets the
  loop end at the current position; works with the Mix panel closed
- Removed the dead CircleCI configuration; a GitHub Actions workflow is
  prepared separately (publishing it requires a token with GitHub `workflow`
  scope)

## Changes in 1.5

- Added **device on/off on the track buttons in the plugin encoder mode**:
  a button press toggles the enabled state of the corresponding device,
  **Shift + button selects** it (like the official Nektar scripts). The
  buttons address the devices of the chain that contains the selected
  device, so they follow the selection level in nested project structures
  (drum machine lanes, instrument layers)
- The track button **LEDs follow the device enabled states** in the plugin
  mode and re-sync when the encoder mode is switched; mute/solo LEDs keep
  working in the mixer mode
- Fixed the device toggle using an API-version-2 deprecated method that
  threw at runtime (the value API `isEnabled().toggle()` is used instead)
- Controller script **dispatch decisions are logged to the log file** when
  debug logging is enabled (which command handled each MIDI message)

## Changes in 1.4

- Added **fader soft takeover (pickup)**: the faders are not motorised, so
  after a track bank change their physical position can differ from the
  value they control. A fader only takes over when its physical position
  reaches the value — the display shows the track name and the value to
  sweep to; a track bank change re-engages all faders for the new values
- Dropped the stray messages the Impulse hardware sends for **resting
  faders** while another fader is being moved (touch sensor cross-talk),
  which made the resting fader's volume wiggle slightly
- Added **device navigation**: in the plugin encoder mode the rewind /
  fast-forward buttons select the previous / next device of the cursor
  track and show its name on the display
- Added **transport scrub**: the rewind / fast-forward buttons scrub the
  arranger position, one beat per click or continuously while held
- Added a **metronome toggle** (Shift + Play, shows `Click On/Off`) and
  **project save** (Shift + Stop)
- Fixed the **Mixer encoder mode button**: the mode buttons report their
  state value instead of a button velocity, which the press matcher
  rejected, so switching to Mixer mode did not work
- Fixed device navigation stepping two devices per button press

## Changes in 1.3

- Extended the mixer encoder pages from pan + 2 sends to **pan + 6 sends**
- Added **data knob preset browsing**: in Program Change mode (Shift + MIDI
  Chan) the data knob moves the device browser through the presets of the
  selected device and loads the highlighted preset after a short pause
- Verified the master fader controls the master track on Impulse 49/61
- Added automatic template send at startup (**Send template at startup**
  preference, on by default)
- Added transport LED feedback: Play, Record and Loop light up according to the
  Bitwig transport state
- Added Shift + Rewind = Undo and Shift + Fast-forward = Redo with display
  feedback
- Added Shift + Mute/Solo mode button to clear all mutes or all solos of the
  visible tracks
- The display shows `Ready` (and the model number) when the Impulse answers
  the device inquiry at startup

## Changes in 1.2

- Fixed clip-launch pad LED feedback so only the current scene drives the LEDs
- Added a one-scene track bank so scene navigation and clip launch always refer
  to the same scene window
- Added Shift + Scene Launch to stop all clips
- Added scene number feedback on the display
- Fixed double handling of button release messages for transport, encoder and
  track-bank buttons
- Replaced the stream-based command matcher with a simple boolean check
- Added MIDI mapping constants and removed duplicated/dead code
- Added unit tests and Windows build helpers (`build.cmd`, `build.ps1`)
- Added optional persistent control labels (`67 05`) and numeric value display
  (`67 09`)
- Added [docs/HARDWARE.md](docs/HARDWARE.md) with the full hardware and SysEx
  reference
- Updated to Bitwig Extension API 25
- Documented the complete control mapping in [docs/CONTROLS.md](docs/CONTROLS.md)

## Compatibility

- Built against **Bitwig Extension API 25** and requires a Bitwig Studio version
  that provides API 25 (Bitwig Studio 6.x)
- The extension identifies the connected model automatically through the
  Impulse SysEx welcome message

## Installation

1. Download the latest `NovationImpulse.bwextension` release, or build it from
   source (see below).
2. Copy `NovationImpulse.bwextension` to the Bitwig extensions directory:
   - **Windows:** `%USERPROFILE%\Documents\Bitwig Studio\Extensions`
   - **macOS:** `Documents/Bitwig Studio/Extensions`
   - **Linux:** `$HOME/Bitwig Studio/Extensions`
3. Restart Bitwig Studio.
4. Open **Settings > Controllers**, add the **Novation Impulse** controller and
   select both Impulse MIDI inputs if auto-detection does not do it for you.

## Setting the controller template

The extension sends a SysEx template to the Impulse. The template maps the
keyboard controls to the CC numbers expected by this script.

1. Using the **Data** knob, select an unused template. Templates **15-20** are
   blank by default.
2. Open the controller settings in Bitwig and press **Send template**.
3. Confirm the new template on the Impulse with **Save** (`Shift` + keyboard
   combination).
4. Set a name for the template using the **Data** knob.
5. Confirm by pressing the **Data** knob.

Select this template on the Impulse before using the controller script.

## Quick reference

| Control | Action |
| --- | --- |
| Faders 1-8 | Track volume |
| Master fader | Master volume (Impulse 49/61; cursor track on Impulse 25) |
| Track buttons 1-8 | Mute or solo, depending on the button mode |
| Track buttons 1-8 in Plugin mode | Device on/off (Shift + button selects the device) |
| Shift + track button | Exclusive mute/solo |
| Encoders 1-8 | Selected device parameters (Plugin mode) or pan/sends (Mixer mode) |
| Encoder mode buttons | Switch between Plugin and Mixer encoder modes |
| Encoder page buttons | Previous/next remote-control page or mixer page |
| Transport | Rewind, fast-forward, stop, play, arranger loop, record |
| Shift + Rewind / Fast-forward | Undo / redo |
| Drum pads 1-8 | Launch clip in the current scene for tracks 1-8 |
| Shift + drum pad | Stop the corresponding track |
| Rewind/Forward in Mix view | Previous/next scene |
| Loop in Mix view | Launch the current scene |
| Shift + Loop in Mix view | Stop all clips |
| Rewind/Fast-forward in Plugin mode | Previous/next device in the chain |
| Rewind/Fast-forward otherwise | Scrub the arranger position (click = 1 beat, hold = continuous) |
| Shift + Play | Toggle the metronome click |
| Shift + Stop | Save the project |
| Master button in Plugin mode | Toggle: master fader follows the cursor track |
| Shift + Loop (Arrange view) | Punch in, then punch out of the arranger loop |
| Track bank buttons | Scroll the track bank by pages |
| Track previous/next | Select the cursor track |
| Data knob (Prog Change mode) | Browse and load presets of the selected device |

The full mapping, including CC numbers, is in
[docs/CONTROLS.md](docs/CONTROLS.md). The hardware and SysEx reference is in
[docs/HARDWARE.md](docs/HARDWARE.md). The implementation roadmap is in
[docs/IMPLEMENTACE.md](docs/IMPLEMENTACE.md).

## Building from source

Requirements:

- JDK 11 or newer (JDK 21 is used for development)
- Maven 3.9 or newer

### Windows

The helper scripts locate a JDK and Maven in `JAVA_HOME`/`MAVEN_HOME`, on
`PATH`, or in `%USERPROFILE%\.local\tools`.

```powershell
.\build.cmd
```

To build and copy the extension directly into the Bitwig extensions folder:

```powershell
.\build.cmd -Install
```

`build.ps1` can be used directly from PowerShell 7. The `build.cmd` wrapper
also works when PowerShell script execution is disabled.

### macOS / Linux

```bash
mvn clean package
./install-extension.sh
```

The build output is `target/NovationImpulse.bwextension`.

### Tests

```bash
mvn test
```

## Preferences

The controller preferences contain:

- **Debug logging** - logs received MIDI messages and some controller events to
  the Bitwig controller console.
- **Control labels** - sends persistent eight-character labels for the fader,
  button and knob zones to the Impulse (`Vol 1`-`Vol 8`, `Master`, `Mute 1`-`Mute 8`,
  `Knob 1`-`Knob 8`, Novation SysEx command `67 05`). The hardware displays
  these labels when it runs in label mode; see [docs/HARDWARE.md](docs/HARDWARE.md).
- **Send template at startup** - sends the SysEx template automatically when the
  extension starts (on by default).
- **Preview while turning** - plays a short preview of each preset while the
  data knob browses (off by default). Auditioning loads the preset per step
  and grows Bitwig's memory during fast sweeps, which once caused an
  out-of-memory crash, so keep it off for quick browsing.
- **Mod/expression target** - routes the Mod Wheel (CC 1) and Expression
  pedal (CC 11) to the normal **Note input** (default), or to cursor remote
  control parameter 1-8. Changing this setting requires restarting the
  controller extension.
- **Send template** - sends the SysEx template described above on demand.

## Troubleshooting

### The controller is not detected

- Make sure both Impulse MIDI inputs are enabled for the controller.
- On Windows the input ports are usually `Novation Impulse` and
  `MIDIIN2 (Novation Impulse)`.
- If auto-detection fails, add the controller manually and select the same
  input/output ports.
- The extension queries the Impulse model over SysEx. If the model is not
  detected, the script falls back to the Impulse 25 layout until the welcome
  message arrives.

### Faders or pads do not control Bitwig

- Confirm that the template created by **Send template** is selected on the
  Impulse.
- Check the MIDI channel configuration in the template.
- Enable **Debug logging** and inspect the controller console to see whether
  MIDI messages arrive.

### The display shows stale characters

The extension pads display text to eight characters and clears the remaining
positions. If the display still looks wrong, send the template again and
restart the controller script.

### Build fails on Windows with a path/junction error

Use `build.cmd` or `build.ps1`. The scripts resolve directory junctions (for
example a localized `Dokumenty` folder) before invoking Maven, because `javac`
cannot read a classpath that goes through such a junction.

## Project structure

```
src/main/java/net/tlipinski/bitwig/controller/
  Midi.java                 MIDI CC mapping constants
  MidiCommand.java          command interface
  MidiCallback.java         dispatches incoming MIDI to commands
  NovationImpulseExtension  extension entry point
  Tracks.java               Bitwig track/scene/device model
  ClipLauncher.java         clip pad LED feedback
  commands/                 transport, mixer, encoder and clip commands
  observers/                Bitwig value observers and display callbacks
  Template.java             Impulse SysEx template
```

Tests live in `src/test/java`.

## Credits

Original project by [tlipinski](https://github.com/tlipinski/bitwig-novation-impulse).
