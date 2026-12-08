# Ugra Audio Lab V1

Independent experimental Android app assembled from the saved complete V12 project and V21 Frontend.kt. Live main-repository HEAD was not verified. The existing ordinary animated WebP sticker pipeline is retained. This is not a WhatsApp sound-sticker implementation.

- Application ID: `com.ugra.audiolab`
- Provider authority: `com.ugra.audiolab.stickers`
- App label: `Ugra Audio Lab`
- Standard GIF downloads: `Download/UgraAudioLab`

## Build

Upload all contents of this folder (not the ZIP itself) to the new `ugra-audio-lab` repository. Ensure `.github/workflows/build.yml` is at the repository root's workflow path. The push or manual workflow dispatch builds the ARM64 debug APK. The workflow builds FFmpeg and WebP from source. Download the APK artifact from Actions after a successful build. Install independently of the main app. No Android Studio required.

## Audio test

1. Import an MP4 or GIF as usual and open Studio.
2. Choose Audio Lab · Add sound.
3. Select original sound if present, import an audio file or record up to 30 seconds with microphone permission.
4. Choose video start, clip length (0.3–9.8 seconds, experimental app limit), audio start and volume. Original audio starts aligned to the initial video trim; update the audio start manually if you change the trim.
5. Render & preview with sound. Preview loops; leave the screen to stop it.
6. Export MP4 with sound and select a destination. This outputs an ordinary MPEG-4 video with AAC sound, not a sticker with sound.

Audio Lab uses the raw selected source and the initial trim values, not Studio crop, speed, reverse, or text edits. No live waveform or audio scrubbing yet. Audio is kept in the temporary workspace, not in ordinary sticker packs. The standard animated WebP export remains silent. Audio is processed locally; X fetching retains the existing network behavior.

## Verification and limitations

The FFmpeg command was smoke-tested on desktop with a supplied video and generated audio. Android build, microphone, picker, playback and WhatsApp pack export still require testing. FFmpeg and WebP license notices are copied into the APK by the existing workflow; public distribution requires a full dependency/licensing review. Inter font assets are not bundled.
