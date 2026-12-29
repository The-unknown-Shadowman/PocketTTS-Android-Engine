# Bundled Pocket TTS reference voices

The standard model packs bundle the default reference voices defined by Kyutai
Pocket TTS. The Polish community pack bundles the reference recording documented
by its model author.

| Pack | Voice | Upstream recording | License and attribution |
| --- | --- | --- | --- |
| English | Alba | [`alba-mackenna/casual.wav`](https://huggingface.co/kyutai/tts-voices/blob/main/alba-mackenna/casual.wav) | Voice performance by Alba MacKenna; CC BY 4.0 |
| German | Jürgen | [`de-DE-juergen.mp3`](https://huggingface.co/kyutai/pocket-tts/blob/64ab7d24c479d736a83b8cc666c4a776fca30fda/de-DE-juergen.mp3) | Kyutai Pocket TTS model repository; CC BY 4.0 |
| Italian | Giovanni | [`common_voice_it_36520747-enhanced-v2.mp3`](https://huggingface.co/kyutai/pocket-tts/blob/64ab7d24c479d736a83b8cc666c4a776fca30fda/common_voice_it_36520747-enhanced-v2.mp3) | Kyutai Pocket TTS model repository; CC BY 4.0 |
| Portuguese | Rafael | [`g-Vi8PgmSY0-enhanced-v2.wav`](https://huggingface.co/kyutai/pocket-tts/blob/64ab7d24c479d736a83b8cc666c4a776fca30fda/g-Vi8PgmSY0-enhanced-v2.wav) | Kyutai Pocket TTS model repository; CC BY 4.0 |
| Spanish | Lola | [`common_voice_es_19762977-enhanced-v2.mp3`](https://huggingface.co/kyutai/pocket-tts/blob/64ab7d24c479d736a83b8cc666c4a776fca30fda/common_voice_es_19762977-enhanced-v2.mp3) | Kyutai Pocket TTS model repository; CC BY 4.0 |
| Polish (community) | Polski (CML-TTS) | [`reference.wav`](https://huggingface.co/shefowl/pocket-tts-polish-6l/blob/a8630f2a39055d3e5a91acb7922e31bd0c506cfe/reference.wav) | [CML-TTS](https://www.openslr.org/146) by Frederico S. Oliveira, Edresson Casanova, Arnaldo Candido Junior, Anderson S. Soares, and Arlindo R. Galvão Filho. Redistributed by shefowl under CC BY 4.0. |

License: https://creativecommons.org/licenses/by/4.0/

Changes made for the Android packs: each upstream recording is converted to
24 kHz mono 16-bit PCM WAV and renamed to its stable Pocket TTS voice ID. No
voice is synthesized, edited to impersonate another speaker, or mixed with a
user recording during packaging.

The names above are Pocket TTS catalog identifiers. Their inclusion does not
imply endorsement by Kyutai or by any recorded speaker. Other rights, including
privacy, publicity, and moral rights, may still apply. Use the voices lawfully
and do not present generated speech as an authentic recording of a real person.
