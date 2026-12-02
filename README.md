# iOS 27 Keyboard — experimental
LSPosed module for Samsung HoneyBoard. Initial visual prototype: rounded glass-like keys, animated blue highlights, native typing preserved. No typed text, network access, clipboard or screen capture. Not an official Apple product.

## Build
GitHub Actions → Android APK → artifact. Debug signing only. Install APK, enable only Samsung Keyboard in LSPosed, then restart the keyboard or reboot. Disable the module in LSPosed to recover stock appearance.

## Limitations
Hook signatures confirmed in the supplied Samsung APK; actual device rendering is untested. This prototype does not implement true background refraction, layout replacement, WPM, font replacement, or keyboard open/close motion. It uses original procedural shading, not copied GlassLayer code. Password fields retain stock visuals. No Samsung APK is distributed.
