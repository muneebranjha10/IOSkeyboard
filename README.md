# iOS 27 Keyboard — 0.4 recovery beta
This is a Samsung Keyboard-only LSPosed visual module. v0.4 removes v0.3's synchronous font/size and background-image mutations, returns to the previously displayed v0.2 key drawable path, and attempts thinner main-key labels using paint-only styling. No keyboard layout or window geometry replacement. Password fields retain native visuals. No input collection, text recording or network access.

## Install
Disable v0.3 in LSPosed and restart to recover Samsung Keyboard. Install v0.4 (uninstall previous module if debug signatures differ), scope only to Samsung Keyboard, then restart. Disable if it causes any issues. Use Samsung Keyboard settings to disable Number keys and Keyboard toolbar and enable predictive text.

## Limitations
Root cause of v0.3 visibility issue not confirmed without device logs. No device test for v0.4 yet. Exact reference layout, persistent shift glow, bottom controls, WPM and true refraction are not implemented. Original procedural gradients, not GlassLayer source.

## 0.5 experimental compositor blur
Adds deferred, guarded native blur drawable for the confirmed Samsung background ImageView, translucent keys, and opaque charcoal fallback. No screen capture, no typed text access. Does not change IME window flags or layout geometry. The underlying IME window may remain opaque, so actual visible blur is not guaranteed. Original implementation using Android compositor APIs; no GlassLayer code copied. Not a complete iOS replica. Disable module if keyboard fails to display.
