# Glow now playing

Glow is a local playback preview for a commuter using one hand. The priority is to recognize the current song, reach play and seek, then browse the queue. It uses Material 3 Android 1.5.0 with Compose BOM 2026.08.00 and the existing track data and vector icons.

## Layout decision

Keep the album cover and title together above the controls. A library-first layout would make the four-item queue dominate the player. Placing play on the cover would move the most frequent action out of the thumb zone and obscure the illustration.

- On phones, the top app bar opens the queue. The square cover and track details scroll in the space reserved by Scaffold. The bottom bar holds a seek slider, timestamps and a horizontal floating toolbar.
- Below 520dp in height, the controls scroll with the track details. The cover moves alongside them when the player has at least 560dp of width. Narrower players use a thumbnail.
- At 840dp window width, a navigation rail switches the second pane between the queue and liked tracks. The player and list can scroll independently. Filtering changes only the visible rows and preserves playback order.
- On compact screens, the modal queue opens expanded. Filter chips wrap as needed. At large font sizes the queue action and rail use labeled icons, and each row moves its duration or playback status below the title.

## Material 3 styling

- The player uses a single expressive focal point (L4) with a square illustration up to 480dp inside a Card with the extraExtraLarge shape token. All custom drawing is confined to the artwork. The queue uses quieter two-line selectable ListItems (L2) with thumbnails with the medium shape token and a primary container for the current track.
- MaterialExpressiveTheme supplies the default type family, shapes and expressive motion. The song title uses bold displaySmall, headlineMedium or headlineSmall. The artist and album use titleMedium. Times use labelLarge. Track text wraps and stays outside the artwork.
- Each track has light and dark tonal schemes. Midnight Drive pairs violet controls with lavender surfaces and a rose liked state. Paper Moon, Glass Cities and Slow Signal retain their amber, teal and orchid palettes.
- The slider uses a determinate LinearWavyProgressIndicator. The wave stops when paused. Disabled system animations select a straight LinearProgressIndicator. Play and pause also have distinct icons, shapes and spoken states.

## Behavior and verification

The existing PlaybackState and saver own play, track choice, elapsed time, likes, shuffle and repeat. Queue selection preserves play state. The seek slider exposes elapsed and total time and a range in seconds. The queue reports its selected row and playing or paused status. The original player and queue test tags remain, with additional previous and next tags.

Run these checks locally from this directory with ANDROID_HOME set to D:/Android/Sdk.

```powershell
./gradlew.bat --console=plain :app:assembleDebug :app:testDebugUnitTest
python check_contrast.py
```

The contrast check reads all eight schemes from GlowTheme.kt. It checks opaque text pairs against 4.5:1 and icon or progress pairs against 3:1. The lowest measured ratios are 6.00:1 and 4.87:1 respectively. No UI text sits on a gradient or album cover.
