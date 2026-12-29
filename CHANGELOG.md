# Changelog

## 2.5.3

- Fixed HUDs not hiding properly when using the camera item from Exposure mod
- Removed explicit compat with GUI-Clock mod (issue fixed in upstream)
- Added `zh_cn.json`
- Added support for 1.19.2 Forge

## 2.5.2

Fixed a possible game crash when parsing config file.

## 2.5.1

- Fixed compatibility with JourneyMap 6.0+ (waypoint icons & labels desync)

This release (2.5.1) does not have a corresponding build for 1.18.2 because there is currently no 6.0+ versions of JourneyMap on that version.

## 2.5.0

- Fixed a potential crash rendering HUDs
- Fixed short flickering of the HUD when opening/closing chat screen

## 2.4.6

- Fixed flickering caused by lighting state leaks in some mods
- Fixed item transparency issues with some mods

## 2.4.5

- Significantly improved pose stack handling (improves mod compatibility)
- Added GUI Clock compat. This mod previously significantly hurt performance, broke the pose stack and caused all elements to be uncachable by Gnetum.
  - For more information, see https://github.com/Serilum/GUI-Clock/pull/3 and https://github.com/Serilum/GUI-Clock/pull/6

## 2.4.4

Fixed Voidscape compatibility.

## 2.4.3

- Fixed flickering when opening/closing chat screen
- Slightly improved performance

## 2.4.2

Fixed flickering issue in GUIs when holding items from the "Timeless & Classics Guns: Zero" mod.

## 2.4.1

It is now possible to set Max HUD Framerate (GUI) to unlimited.

## 2.4.0

This version adds two new options that may improve performance in certain scenarios.

- **Downscale HUD Framebuffer**: uses a smaller resolution for the HUD framebuffer, which may improve performance in GPU-bound scenarios
- **Max HUD Framerate (GUI)**: allows using a lower HUD framerate limit when a GUI screen is open, improving performance in GUIs

## 2.3.5

- Added a search bar to element screen
- Fixed blackscreen with dash overlay from Estrogen mod

## 2.3.4

- Improved PoseStack compatibility
- Improved compatibility with mods that modify the status bar (health, food, etc.)
- Improved configuration screen for HUD elements
- Correctly handled depth buffer

## 2.3.3

- Fixed crash when Embeddium is not installed

## 2.3.2

- Fixed depth issues like chat screen ocurring behind hotbar
- Added basic integration with Embeddium config screen

## 2.3.1

- Fixed depth buffer

## 2.3.0

**This version now allows all modded HUDs to be cached, greatly improving performance. If this is not desired, go to "Modded Elements" in the config and set "Other Mods" to "OFF".**

- Caching of unknown modded HUDs is now allowed (shows up as "Other Mods" in "Modded Elements")
- Fixed partial ticks

## 2.2.2

- Fixed PoseStack crashes

## 2.2.1

- Hotfix for crash when using Gnetum alone (bundle MixinExtras via JiJ correctly)

## 2.2.0

- Fixed HUD flickering by flushing buffers before switching framebuffers
- Slightly improved HUD testing performance
- Fixed modid lookup
- Improved mod compatibility
- Changed the default number of passes to 3 (was 4)

## 2.1.3

- Fixed the issue where, when the hotbar contains enchanted items, caching for the hotbar gets disabled automatically. This fix means better performance when such items exist in the hotbar.
- Fixed entity icons breakage on Xaero's Minimap
- Improved compatibility with mods that use special blending functions

## 2.1.2

- Fixed HUD flickering when resizing framebuffer
- Fixed some depth issues
- Fixed delta tracker for HUDs
- Improved mod compatibility

## 2.1.1

- Improved compatibility with mods that directly inject into ```ForgeGui.render```
- Fixed delta frame time for HUDs

## 2.1.0

This release brings massive improvements to the compatibility department.

### Highlights

- Fixed compatibility with a lot of mods, including but not limited to [Cobblemon](https://www.curseforge.com/minecraft/mc-mods/cobblemon), [Overflowing Bars](https://www.curseforge.com/minecraft/mc-mods/overflowing-bars), and [Quark](https://www.curseforge.com/minecraft/mc-mods/quark)
- Implemented the mechanism to automatically detect incompatible blending functions and disable caching for the corresponding element (can be force-enabled by changing the setting from ```AUTO``` to ```ON```)

### Other Improvements

- The pumpkin head overlay is now cached to improved performance
- Improved handling of some vanilla elements
- The category "Vanilla Elements" was renamed to "Named Elements" to avoid confusion
- Fixed the issue where the hand sometimes disappears with hand caching enabled
- Raised the default value of max HUD FPS to 60. If you prefer better performance over smoother HUD animations you can manually set this lower in the config
- Added a button to reset configurations to default

## 2.0.1

- Fixed some modded elements being rendered twice (which resulted in Jade looking like it lost transparency)
- Fixed max FPS option not working
- Implemented hand caching that further improves performance when enabled (experimental, currently must be manually enabled at Vanilla Elements -> Hand by changing ```AUTO``` to ```ON```)

## 2.0.0

### Highlights

- Minecraft 1.20.1 support!
- A brand new configuration screen that allows advanced players and modpack makers to fine-tune Gnetum for optimal performance, accessible via keybind (bound to ```End`` by default)

### New in this version

- Rewrote the mod for Minecraft 1.20.1
- You can now configure caching settings for individual vanilla elements and modded elements
- Added option to show HUD FPS in F3
- Added Number of Passes option
- Added HUD Framerate Limit option