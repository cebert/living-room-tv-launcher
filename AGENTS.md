# Google TV launcher

See the [README](README.md) for setup and source files. Only one TV has been tested. Verify model-specific behavior before relying on it.

## Build and test

Run from the repo root without a TV.

```bash
bash tests/tv.sh  # TV selection only
launcher/build.sh
```

If `launcher/config.sh` is missing, copy `launcher/config.example.sh` to it and ask for the launcher title and weather location.

## TV safety

See [ADB and rollback](docs/adb.md), [scripts](docs/scripts.md) and [packages](docs/packages.md).

- Check what's on screen first. Ask before interrupting playback, installing, disabling packages, pressing buttons, restarting or changing settings. Explain the change and how to undo it.
- Install and open the launcher before disabling the stock home screen.
- Disable one package at a time with `pm disable-user --user 0`. Leave unfamiliar packages enabled. Wait 30 seconds after disabling a package before restarting.
- Never uninstall system packages, put the TV to sleep over ADB, unlock the bootloader, root the TV or change firmware.

After installation, verify manually that tiles, weather and calendar appear. Back must close the full-screen calendar and never exit the launcher. Home must return from another app. Check `adb logcat -d -b crash` for new `tv.eberts.home` crashes.

## Privacy and signing

- Never commit `launcher/config.sh`, `launcher/signing.keystore` or `launcher/build/`. Never delete or replace the signing key.
- Keep calendar events, locations, network names, IP addresses and serial numbers out of code, docs, commits and shared logs. Review screenshots before committing.

## Code

- Use plain Java. Support Android 11 (API 30) and later. Guard newer APIs with version checks.
- Ask before adding libraries, Gradle, analytics, or a server.
- Run network and calendar work off the UI thread. Update views only on the UI thread. Stop timers when the launcher is hidden.
- Support Bash 3.2. Report failures and exit nonzero.
- Ryan's Bobs are outside the MIT License. Forks should use their own character.

## Docs and commits

- Keep docs brief and factual. Claim compatibility only for tested TVs.
- Update docs when scripts, settings, or filenames change.
- Use [Conventional Commits](https://www.conventionalcommits.org/).
- Push, publish, or change repo visibility only when asked.
