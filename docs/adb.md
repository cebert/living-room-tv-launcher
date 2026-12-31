# Connecting with ADB

Android Debug Bridge (ADB) is a developer command-line tool that lets us customize our TV and other Android devices. You can read more about ADB in [Google's official ADB documentation](https://developer.android.com/tools/adb). I used Google's Android Debug Bridge (`adb`) to install the launcher and turn packages on/off. Debugging is off by default on Google TV, but it's easy to enable. I was able to connect to my TV wirelessly from my laptop on the same network.

## Pair your computer

The launcher requires Android 11 or later. Wireless debugging on a TV requires Android 13 or newer.

1. Install Google's [platform tools](https://developer.android.com/tools/releases/platform-tools). On a Mac with Homebrew, run `brew install android-platform-tools`.
2. Connect the TV and computer to the same Wi-Fi network.
3. On the TV, go to `Settings > System > About`. Press OK on the build number *seven times* to unlock Developer options. If successful, you will see a message stating, "You are a developer now."
4. Go to `Settings > System > Developer options` and turn on **Wireless debugging**.
5. Select **Pair device with pairing code**. Leave the code on the screen. Use the address and port shown there for `adb pair`. For `adb connect`, use the port on the main Wireless debugging screen.

```bash
adb pair TV_ADDRESS:PAIRING_PORT      # then type the code
adb connect TV_ADDRESS:DEBUG_PORT     # the port on the main Wireless debugging screen
adb devices -l                        # the TV should be listed
```

You only need to pair once, but the debugging port can change. If the TV disappears, check `adb mdns services` or the developer mode screen for the new port number.

## Commands and how to undo them

| Command | What it does | Undo |
| --- | --- | --- |
| `adb install -r app.apk` | Installs or updates an app | `adb uninstall PACKAGE` removes the app, including its data |
| `adb shell pm list packages` | Lists packages. Add `-d` for disabled ones | Nothing to undo |
| `adb shell pm disable-user --user 0 PACKAGE` | Disables a package without deleting it | `adb shell pm enable --user 0 PACKAGE` |
| `adb shell cmd package set-home-activity NAME` | Sets the default home screen | Run the same command with the previous home screen's name |

## Precautions

- Pair only your own computers. Anyone with a paired computer can control the TV. Never share the pairing code.
- If you don't know what a package does, leave it on.
- Disable one package at a time. Wait 30 seconds before restarting the TV. Then check the picture, sound, inputs, and remote.
- Turn Wireless debugging off when you're done. The launcher doesn't need it.

Google's guides cover [developer options](https://developer.android.com/studio/debug/dev-options).
