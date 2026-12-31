# Using the TV scripts

Run these commands from the root of the repository.

## Build without a TV

Check the [build requirements, paths and TV settings](../README.md#build-and-install).

Copy `launcher/config.example.sh` to `launcher/config.sh` and edit the copy.

- `TITLE` sets the app name and home screen title. Long titles get cut off.
- `NWS_GRID` selects the National Weather Service forecast. The build checks only the format.

Run `launcher/build.sh` to create `launcher/build/eberts.apk`.

Git ignores `config.sh`, but the APK contains both settings. The app sends the grid to the weather service.

**Back up `launcher/signing.keystore` after the first build.** Git ignores it. If you lose the key, uninstall the app before installing a build signed with a new key.

## Use the TV scripts

[Connect the TV with ADB](adb.md) first. The scripts load `scripts/tv.sh` automatically. If more than one connection matches your model, every connection must report the same serial number.

Run `bash tests/tv.sh` to check device selection with simulated ADB responses. This test does not connect to your TV.

### Install or update the launcher

```bash
launcher/build.sh install
```

This builds and installs the launcher without changing the default home screen. I'd recommend testing it before [making it the default](../README.md#changing-the-home-screen).

### Turn packages back on

By default, `scripts/restore.sh` re-enables every package in [disabled-packages.txt](../scripts/disabled-packages.txt) for Android user 0.

```bash
scripts/restore.sh
```

Pass one or more package names to skip the file.

```bash
scripts/restore.sh com.google.android.play.games
```

The script reports each failure and tries the remaining packages. It exits with status 1 if any failed. None of the scripts [disable packages](adb.md#commands-and-how-to-undo-them).

### Restore defaults

```bash
scripts/google-home.sh
```

This enables Google's setup helper and launcher for Android user 0, then sets the original launcher as the default.

### Take a screenshot

```bash
scripts/screenshot.sh
```

This saves whatever is on the TV to your Desktop without interrupting it. Pass a file name to save it somewhere else. Protected video may come out black.

Home screen shots show your real calendar. Check them before sharing.

## Troubleshooting

| Message | What to do |
| --- | --- |
| `TV not connected over adb` | Check Wireless debugging, reconnect and verify `TV_MODEL` in `scripts/tv.sh`. |
| `More than one ... is connected` | Disconnect other matching TVs. |
| `Cannot verify TV serial number` | Check the connection with `adb -t ID shell getprop ro.serialno` using the transport ID from the error. Keep the serial number private. |
| `Copy config.example.sh to config.sh and fill it in first` | Create and edit `config.sh` in the `launcher` folder. |
| `NWS_GRID should look like TOP/32,81` | Use three uppercase letters, a slash and two numbers separated by a comma. Omit spaces. |
| `Couldn't take a screenshot` | Turn the TV on and check the ADB connection. |
| `Not restored: PACKAGE` | Check the package name and whether it's installed on your TV. |
