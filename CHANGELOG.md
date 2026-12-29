# Changelog

## [0.5.11](https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/tag/v0.5.11) — 2026-12-29

- Add Polish speech text preparation for numbers, dates, times, prices, units, lists, symbols, and Bible references.
- Publish an experimental Polish FP32 language pack with the six-layer community model, its Polish tokenizer, and an attributed reference voice.
- Verify model-pack import and Polish speech generation through the Android TTS service in an Android emulator.

## [0.5.10](https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/tag/v0.5.10) — 2026-12-20

- Update the packaged AndroidX Core and Core KTX libraries to 1.20.0.
- Build with Gradle 9.9.4, which includes security fixes for the build tool.

## [0.5.9](https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/tag/v0.5.9) — 2026-12-14

- Read a letter suffix as part of the house number when a nearby street name identifies an address. This works with all five model languages. For example, the English voice reads `57A Jones St` with the letter A.
- Continue to expand units such as amperes in measurements.

## [0.5.8](https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/tag/v0.5.8) — 2026-12-11

- Read short word lists as one phrase with a localized conjunction in all five model languages. Give longer bullet items their own sentence and respect the configured pause.
- Expand times, durations, time ranges, euro prices and common unit prices. Preserve extra decimal precision for rates.
- Read Bible references, common symbols, abbreviations and additional units aloud. Protect web and email addresses during text preparation.
- Keep the existing model packs, voice data and settings. This update changes the text sent to the speech model.

## [0.5.7](https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/tag/v0.5.7) — 2026-11-30

- Spell out numbers, decimals, dates, ordinals, numbered lists, and common units before synthesis in the selected English, German, Italian, Portuguese, or Spanish model pack. This applies to Android TTS clients and the built-in read-aloud screen.
- Add speech volume adjustment from 100% to 200% in app settings and on the read-aloud screen. Add a back button to that screen.
- Refresh the interface with a blue palette, rounded buttons, and a clearer read-aloud text field while keeping the existing controls and screen order.
- Include the plain-text sharing destination and Uber engine-discovery fix from 0.5.6-rc1.
- Keep compatibility with existing model packs and voices. The language-pack download button opens the ZIP download list on the repository home page.

## [0.5.6-rc2](https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/tag/v0.5.6-rc2) — 2026-11-23

- Spell out standalone English and German integers from 1,000 to 999,999,999,999,999 before synthesis, using the selected model pack language. English `500,000` and `500000` become “five hundred thousand”; German `500.000` becomes “fünfhunderttausend”.
- Apply the same conversion to external Android TTS clients and the built-in read-aloud screen. Preserve small numbers, leading-zero identifiers and compound numeric expressions such as decimals, dates, versions and chapter/verse references.
- Add number preparation and public-client synthesis regression tests. Listening confirmed an incorrect ungrouped English number in the previous app; German sentence beginnings and artifacts remain unresolved. The exact AndBible/Tecarta behavior still needs application-level confirmation in #47.
- Include reviewed build-tool and CI dependency updates. Prepare ONNX Runtime headers and native binaries from the same checksum-verified Android AAR, avoiding the unavailable source archive.
- Retain existing model packs, ONNX Runtime 1.20.0, Android 8/API 26 minimum, ARM64 ABI and signing certificate. This is a prerelease; the stable channel remains 0.5.5.

## 0.5.6-rc1 — Uber discovery compatibility candidate

- Add a real plain-text share destination and a read-aloud screen with review, selected pack/voice, explicit playback, and stop controls in all five UI languages.
- Make the engine discoverable through the `SEND` / `text/plain` query used by Uber Driver 4.602.10001, addressing the reporter-confirmed package filtering in #28.
- Add a separate-UID discovery regression client without a TTS-service query, covering default-engine synthesis and the share workflow.
- Keep existing model packs, ARM64 ABI, Android minimum, and release certificate. This is a prerelease; signed-in Uber confirmation remains pending.


## [0.5.5](https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/tag/v0.5.5) — 2026-10-25

- Fix Settings voice-data checks by returning ISO3 language/country IDs and matching per-voice variants.
- Normalize ISO2/ISO3 language and country requests, report matching country/variant availability, and provide localized sample text through `GET_SAMPLE_TEXT`.
- Apply Android speech-rate and pitch requests independently through streaming Sonic processing, keeping the output sample rate at 24 kHz. Neutral requests retain the original audio path.
- Add host and on-device DSP measurements, repeated metadata checks, speech-rate regression, and a standalone Settings probe that closes and reopens the actual system page without terminating the engine process.
- Validate the signed APK on NX809J / Android 16 and a Google Play Android 14 emulator. Settings controls remain enabled on both opens and sample playback succeeds.
- Keep existing model packs and signing certificate. Uber-specific engine routing remains tracked in #28.

## [0.5.4](https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/tag/v0.5.4) — 2026-10-22

- Fix Android system TTS output: synthesize and deliver audio synchronously
  inside `onSynthesizeText`, on Android's existing synthesis thread. Removing
  the extra executor keeps the callback valid until `done` or `error`.
- Add a device regression runner through Android's public `TextToSpeech`
  client, covering German and English non-silent WAV output and German playback.
- Compile the regression runner in CI and document how to run it against an
  installed release without removing user models or settings.
- Verify the signed update on NX809J / Android 16. The same client test fails
  on 0.5.3 and passes on 0.5.4. See [validation details](docs/VALIDATION.md).
- Keep the existing signing certificate and all seven previously released
  model packs. Existing model imports remain usable.

## [0.5.3](https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/tag/v0.5.3) — 2026-10-10

- Add a language-pack download button and setup guidance in all five UI languages.
- Document ready-to-use release packs and the manual ZIP import workflow.
- Update the Android build toolchain, AndroidX dependencies, and CI setup actions.

Users experiencing silent Android TTS output on this version should update to
0.5.4. Build checks and the native self-test alone did not detect the service
callback lifetime failure.
