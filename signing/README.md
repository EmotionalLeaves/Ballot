# Release signing key

`ballot-release.jks` signs every release APK (alias `ballot`, password `ballot-public`). The file name comes
from the app this repo held before; the key itself is what matters and it never changes.

It is committed on purpose, by the owner's choice: one fixed key means each release installs over the last one
and keeps the progress on the phone. Never replace or regenerate it. `FINGERPRINT` holds its SHA-256 and
release.yml fails if they differ.

Because the repo is public, anyone could sign an APK with this key. Only install Chào from this repo's
Releases page.
