# BlockRush Alpha 0.3 — integration branch

Experimental Android front-end over Amethyst-Android pinned to 9423d6054115767b56de7ed0b83ed18fc1eba3c2 (LGPLv3; preserve upstream notices and provide corresponding source). This branch leaves Grey Valley untouched.

Implemented in source: local preview profiles, persistent imported PNG 64x64/64x32, Classic/Slim preview, textured cuboids with rotation and wave animation, Rust JNI SHA-256 for imported PNG, and explicit transition into the existing Amethyst launcher for game selection and authentication. The preview is not synchronized to the actual in-game skin or account. Legacy skin mirroring, outer skin layers and cosmetics are not implemented. Minecraft ownership and game authentication remain upstream; no account or entitlement bypass.

GitHub Actions builds a debug APK and archives corresponding source. Android SDK 37, NDK 27.3.13750724 and Java 21 follow the pinned upstream Gradle configuration. CI pulls the upstream JRE artifact; availability is an external dependency. Other game runtimes may require separate installation. The workflow is untested until its first successful run. No game assets are bundled by this repository.

The independent app ID is io.blockrush.amethyst.debug; OAuth callbacks and storage paths must be verified on device. No claim is made that gameplay or any version has been tested. Source under blockrush/ is experimental, offered under LGPL-3.0-or-later; upstream component licenses apply independently. Use the upstream license notices in the generated source archive.

Next: synchronize version selection and profiles with Amethyst, implement texture overlays, proper legacy UV mirroring, cosmetics, safe mod installation and test a legitimately owned Minecraft 1.20.1 installation on ARM64.
