# <img src="assets/EyelessRaccoon.png" width=96px> EyelessRaccoon

![Visual Editor Screenshot](./assets/in-editor.png)

A basic, lightweight 2D game engine written in Java that has a visual editor.

## Features

- Self-contained runtime.
    > The runtime have not any dependencies other than bundled with Android.
- Lightweight Runtime
    > The engine itself is smaller than 500kB (compiled size) since everything written in Java and not having any "native" library.
- Lightweight Visual Scene Editor
    > Since it's a website based editor. Any chromium based browser should work fine. Can loads assets/fonts from local files even running in browser.
- Support for sub-scenes to create some compositions.
- Android 5.0 Support
- Dynamic Resolution
    > The engine will adapt itself to 16:9 to 19:9 screen ranges without black bars. It's important since most of Android devices uses that aspect ratio range.
- Support for Android desktop/windowed mode.

## Games Created with EyelessRaccoon

![Crimson Helix](./assets/crimson-helix.png)

> [Crimson Helix](https://malisipi.itch.io/crimson-helix-beta)

## File Structure

- `runtime` contains the entire runtime required by EyelessRaccoon.
- `editor` contains the visual scene editor.

## License

- `./editor` and `./runtime` folders are licensed under MPL 2.0 license.
- All rights to the `./assets` folder are reserved. The rights of this project logo (`./assets/EyelessRaccoon.png`) are also reserved.

## Important Notes

This engine was designed for a university project within very short time period (a few weeks). The engine might behave weirdly or unexpected. Some potential issues about that I should mention about it:
- Rotation might not be handled correctly especially for event handling.
- Sub-scenes can not be rotated.
- Z-Index might be updated lately after updated (within 500ms).
- Some potential rendering differences might be happen between editor and runtime.
- High quality textures/lots of textures might full entire GPU memory. And the engine not handles these cases, and it will probably crash when out of gpu memory.
- Not supports batch draws, so it not uses full performance of GPU. If you will need a lot of objects or text, this engine might be slow.
- Text rendering engine can not align text properly. Might the text a little shift to upper/lower than expected.
- A object that not handles events cannot block the events when used a overlay. It's impotant if you're planning to show dialog in the scene. Also you might enable event handling the overlay background to fix that. Since if it will handle event, the event won't passthrough within.
- Visual editor generates Java Class however I might not being able to not sanitize correctly all inputs. Please avoid using escape chars etc in names. And also check the scene files that comes from third sources, they might contains some malicious payloads. However if you create scene files from scratch/use your own scenes, you're probably safe. Also the issue not directly affect the runtime stability. This potential issue is only related with scene compiler that is core part of visual editor. However the malicious payloads might runs on the runtime since visual editor generates Java Classes.

> [!IMPORTANT]
> Also I might fix or update in a future date however I will probably not until I need the engine or I deal with it again.