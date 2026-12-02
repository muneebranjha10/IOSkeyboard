# iOS 27 Keyboard — 0.6 experimental
Two independent modes in one APK:
- Reference keyboard: a custom Android input method. Enable and select in app. No root needed. Disable the existing Samsung LSPosed module if it causes issues.
- Samsung visual module: unchanged 0.5 experimental hooks; not necessary for the new keyboard.

Reference mode uses original Canvas drawing with normalized screenshot proportions, compact four rows, rounded charcoal panel, blue shift, animated touch glow, English/German QWERTY/QWERTZ, symbols, delete, space, editor actions, local aggregate WPM, and globe (hold for system picker). Three fixed quick-insert suggestions, not a predictive engine. No typed-text logs, network permission, or clipboard capture. Optional on-device speech only where supported and explicitly granted microphone permission; disabled in private fields. No live background blur/refraction yet in reference mode. No Samsung autocorrect/swipe engine in this mode. German umlauts, more languages, emoji, gesture typing and accessibility testing remain unfinished. Not an official Apple product. Device behavior unverified.

## 0.7
Adaptive keyboard sizing with a 70–110% height preference (default 90%), portrait and landscape screen-height caps, compact toggle, smoother corner curves, refined icons and a persistent blue shift reflection. The system navigation bar remains controlled by Android. The grid switches symbols; the hand toggles compact height. Reference mode remains procedural shading without live refraction. On-device rendering remains unverified.

## 0.8
Globe and microphone vector contours adapted from KeyOS iOS by Feng-Dev, with permission reported by the project owner. No KeyOS binaries, fonts, dictionaries or Apple emoji redistributed. Original AGSL optical highlights on Android 13+ with procedural fallback; not genuine live backdrop refraction. Refined shift spill and spring release. Runtime shader and device appearance not verified.

## 0.9 KeyOS add-on
With the user's reported permission, adds an original theme adapter for the separately installed KeyOS iOS by Feng-Dev (`com.feng.ioskeyboard`). DEX-confirmed signatures: `KeyboardView.onDraw(Canvas)`, `drawKey(Canvas, KeyboardView.Key, boolean)`, `pKey`, `cShadow`, `cBlue`, `cBlueDown`, `light`, `capturing`, `menuOpen`, and `IosKeyboardService.onCreateInputView()`. It replaces only surface paints inside those draw calls; original engine, geometry, settings, icons, menus and other functionality remain in KeyOS. No key events or typed content intercepted. Private fields use stock appearance. No KeyOS binary or proprietary assets redistributed by this adapter. Scope to KeyOS only; restart and select KeyOS as your keyboard. This is a separate add-on, not a standalone KeyOS port; native layout and settings remain those of KeyOS. True background blur/refraction is not implemented. Device compatibility and renderer interception are unverified.

## 0.10 S23 Hype interface
Original charcoal settings dashboard with live mode status, keyboard selection, illustrated theme preview, height, system/dark/light theme, optical highlights, animation and haptic controls for the independent reference IME. Controls do not alter original KeyOS preferences. Original developer attribution retained. The compiled KeyOS app was not modified; its menu and anti-tamper check are untouched. Separate app, no claim of integrating its engine. Device testing pending.
