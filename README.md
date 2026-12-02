# iOS 27 Keyboard — experimental 0.3
Original LSPosed visual layer for Samsung HoneyBoard. No Samsung APK, Apple fonts or GlassLayer code redistributed. No input collection, network, clipboard, or screen capture. Password fields restore native styling.

## Installation
Install the signed debug APK from Actions, scope to Samsung Keyboard only, and restart the keyboard. If the debug signature changes, uninstall the previous module before installing. Disable in LSPosed to recover stock appearance.

## Reference layout
Turn off Number keys (Samsung Keyboard settings → Layout) and Keyboard toolbar in Samsung Keyboard settings. Keep Predictive text on. These use native settings rather than hiding touch regions or changing stored preferences. Menu labels may vary by version.

## v0.3
Confirmed against the supplied APK DEX: KeyViewBindingImpl.keyView; KeyLabelViewBindingImpl.keyLabelView and mViewModel; LayoutBaseFrameBindingImpl.layoutBackground; KeyIconViewBindingImpl.keyIconView and currDrawableResId. Adds regular-weight key labels, a charcoal backdrop, tighter drawable insets and blue selected Shift styling. On-device rendering not yet verified.

Limitations: retains native key geometry and controls, no exact iOS bottom row, WPM, true background refraction or open/close motion yet. Effects use original procedural gradients. Not an official Apple product.
