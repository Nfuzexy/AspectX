# Release signing

The connector that edits this repository cannot change workflows, so add this yourself.

## 1. Create a key once (Codespaces), outside the repository
```
keytool -genkeypair -v -keystore ~/aspectx.jks -alias aspectx -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 ~/aspectx.jks
```
Keep a private backup of `aspectx.jks` and its password. Never commit or share them.

## 2. Add repository secrets
Settings > Secrets and variables > Actions:
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## 3. Add `.github/workflows/release.yml` on the GitHub website
```yaml
name: release
on: workflow_dispatch
jobs:
  apk:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: 17 }
      - uses: gradle/actions/setup-gradle@v4
        with: { gradle-version: "8.7" }
      - name: Restore keystore
        env:
          DATA: ${{ secrets.KEYSTORE_BASE64 }}
        run: echo "$DATA" | base64 -d > "$RUNNER_TEMP/aspectx.jks"
      - name: Build
        env:
          ASPECTX_KEYSTORE: ${{ runner.temp }}/aspectx.jks
          ASPECTX_KEYSTORE_PASSWORD: ${{ secrets.KEYSTORE_PASSWORD }}
          ASPECTX_KEY_ALIAS: ${{ secrets.KEY_ALIAS }}
          ASPECTX_KEY_PASSWORD: ${{ secrets.KEY_PASSWORD }}
        run: gradle testDebugUnitTest lintRelease assembleRelease
      - uses: actions/upload-artifact@v4
        with: { name: AspectX-release, path: app/build/outputs/apk/release/app-release.apk, if-no-files-found: error }
```
The **Run workflow** button appears only once this file is also on the default branch.
