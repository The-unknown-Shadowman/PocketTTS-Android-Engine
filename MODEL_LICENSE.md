# Model license and use conditions

The Pocket TTS model weights and converted ONNX derivatives are not covered by
this repository's MIT software license.

The original model weights are published by Kyutai under the
[Creative Commons Attribution 4.0 International license](https://creativecommons.org/licenses/by/4.0/)
and are distributed from the gated
[kyutai/pocket-tts model repository](https://huggingface.co/kyutai/pocket-tts).
Converted ONNX files remain subject to that model license and its attribution
requirements.

## Attribution

Pocket TTS was created by Manu Orsini, Simon Rouard, Gabriel De Marmiesse,
Vaclav Volhejn, Neil Zeghidour, and Alexandre Defossez at Kyutai.

- Project: https://github.com/kyutai-labs/pocket-tts
- Model: https://huggingface.co/kyutai/pocket-tts
- Paper: https://arxiv.org/abs/2509.06926
- License: https://creativecommons.org/licenses/by/4.0/

Changes made by this project include exporting the PyTorch model graph to ONNX
for Android inference and packaging the resulting files in an Android-importable
archive. No training or fine-tuning is performed.

## Polish community model

The Polish 6-layer pack uses [pocket-tts-polish-6l by shefowl](https://huggingface.co/shefowl/pocket-tts-polish-6l),
derived from Kyutai Pocket TTS. The model card lists the model under
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). The Android pack
exports the supplied weights to FP32 ONNX graphs and packages them with the
original Polish SentencePiece tokenizer. Model weights and tokenizer come from
[revision `cd9047e`](https://huggingface.co/shefowl/pocket-tts-polish-6l/tree/cd9047ee2fc9d1eb40ed38673d8b220485713863).

## Required responsible use

Use of Pocket TTS must comply with applicable laws and the conditions shown on
the upstream model page. In particular, do not clone or impersonate a voice
without explicit, lawful consent. Do not use generated speech for fraud,
deception, harassment, privacy invasion, misinformation, or other harmful or
unauthorized activity.

Voice recordings have their own copyright, privacy, publicity, and consent
requirements. Release packs may include reference voices under CC BY 4.0 with
the attribution documented in
[`VOICE_ATTRIBUTION.md`](VOICE_ATTRIBUTION.md). For any additional recording,
only import audio that you created yourself or are authorized to use.
