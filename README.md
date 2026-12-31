# The Eberts TV

This repository contains a custom launcher I made for my TV that helps debloat it and provides a custom home screen that displays my family’s Google Calendar and news from sources like Hacker News. I wrote about it in this [blog post](https://chrisebert.net/reclaim-your-google-tv-with-a-custom-launcher/).

## Background

One project I wanted to complete over my 2026 holiday break was customizing my family’s living room TV. We have a 55-inch Hisense 55U7SG TV. While the TV works fine, it came loaded with unnecessary apps, tracking software, and ads (yuck). The home screen (launcher) suggested videos, apps, and ads we weren’t interested in, and the UI was needlessly complex. I wanted a simplified TV experience with no ads or trackers, letting me launch the apps we use most. Using Claude Code, I was able to build a custom Google TV launcher and launch apps we use without ads or "Top picks for you" recommendations. I also turned off unnecessary background processes, which made my TV feel faster and snappier. This could be a fun project to try on your own TV, and I wanted to share what I did.

I was inspired to build my own custom launcher by Steve Gibson in [episode 1106](https://twit.tv/shows/security-now/episodes/1106) of the [Security Now](https://twit.tv/shows/security-now) podcast. Steve mentioned this is possible and that nearly any coding harness, like Claude Code, Codex, or OpenCode, can help you reclaim your TV.

I set this all up in under an hour with the help of my coding agent. It's exciting that we're in an era where AI makes it easy for everyone to customize hardware in a streamlined, personal way. Aside from the main documentation in this repo, all the code was vibe-coded with AI... I did not write any of the code in this repo by hand, which is the point of projects like this. AI makes it easier for us to build things and customize solutions for our needs, which we demonstrate here.

The screenshot below shows you what my custom launcher looks like running on my TV:

![The launcher on my TV, with app tiles, weather and a calendar on a dark notebook page. A Bob wearing a crown stands on Prime Video.](docs/images/home.jpg)

### Home screen design

This custom launcher is tailored to my family’s needs. The home screen background looks like notebook paper, giving it a fun, lively experience. My son, Ryan, has designed characters he calls Bobs. One of [Ryan's Bobs](https://ryansgames.xyz) stands on the selected app and changes outfits as you move. Below the apps, I see the weather, our family calendar, and one headline from [Hacker News](https://news.ycombinator.com/). On busy days, the calendar automatically cycles through events. Select “Calendar” for a full-screen view. You can still access system settings and input menus from the main screen too.

Here's what the full-screen calendar view looks like with three days of made-up events:

![The full-screen calendar with three days of made-up events](docs/images/calendar-screenshot.png)

The launcher reads our shared Google calendars, which Google already syncs to the TV. It gets weather from the National Weather Service and headlines from Hacker News. There's no tracking, extra sign-in or server I need to run.

[How I replaced my TV's home screen](docs/build-story.md) · [Using the scripts](docs/scripts.md) · [My TV](docs/tv.md) · [Is this legal?](docs/legal.md)

## Use your own coding agent

I used Claude Code to build the launcher and had Codex adversarially review everything. Once I was happy with the launcher design, Claude Code deployed my custom launcher to my TV. You should be able to get similarly good results with any leading code harness and model.

Connect your TV with [Android Debug Bridge (ADB)](docs/adb.md), point your agent at this repo and describe the home screen you want, and you should be on your way to building your own custom TV experience.

## Build and install

On macOS or Linux, you'll need `adb`, `zip`, JDK 17, and the Android SDK's `platforms/android-34` and `build-tools/34.0.0`. Set `JAVA_HOME` if you don't use Homebrew's JDK. Set `ANDROID_HOME` to your SDK directory if it isn't in `~/Library/Android/sdk`.

VS Code finds the Android SDK through `.vscode/settings.json`. Change the path there if your SDK is somewhere else. Run `launcher/build.sh` once to generate `Config.java`, or the editor will report it as missing.

Android Debug Bridge, or ADB, is a command-line tool that allows us to customize Google TV. Enabling it is not difficult and should not void your warranty or damage your device. Follow the [Connecting with ADB](docs/adb.md) page for more guidance on how to do this (or just let your agent guide you through the process).

```bash
cd launcher
cp config.example.sh config.sh
```

### What to change for your specific Google TV

| Setting | What to check |
| --- | --- |
| TV model | In `scripts/tv.sh`, `TV_MODEL` defaults to my TV's model (`SmartTV_4K_FFM_SE`). Use the value after `model:` in `adb devices -l`. |
| HDMI 1 | The tile uses my TV's input ID. Find yours with `adb shell dumpsys tv_input` and set `HDMI_1` in `Apps.java`. |
| Apps | Edit `ROW` in [Apps.java](launcher/src/tv/eberts/home/Apps.java). Keep at least one entry. The first tile is wider. |
| Packages | `scripts/disabled-packages.txt` lists the 22 extras I disabled. Packages vary by TV. Check each name and what the package does before turning it off. |
| Title and weather | Set `TITLE` and `NWS_GRID` in `config.sh`. The comments explain how to find your grid. Weather is US only. |

Run either command from `launcher`.

```bash
./build.sh                       # makes build/eberts.apk
./build.sh install               # also installs it on a TV connected over adb
```

## Finding your way around the code

The Java files are located in [launcher/src/tv/eberts/home](launcher/src/tv/eberts/home). To add an app, put a line like `app("YouTube", "com.google.android.youtube.tv"),` in the list in `Apps.java`. Missing apps open a Play Store search when selected.

| File | What it does |
| --- | --- |
| `Apps.java` | Lists the tiles, loads app icons, and opens apps or an HDMI-connected device |
| `Home.java` | Renders the home screen and handles remote navigation and the activity lifecycle |
| `Refresh.java` | Schedules updates, retries failed requests, and clears weather and headlines after three hours without a successful refresh |
| `Data.java` | Reads the calendar and fetches weather and headlines |
| `Page.java`, `Tile.java`, `Look.java` | Draw the page and tiles and define colors and fonts |
| `Bob.java` | Draws the character above the selected tile |

## Changing the home screen

**Install the launcher and make sure it opens before changing the default.** It asks for calendar access on first launch. If you grant it, anyone watching can see event titles.

On my TV, `com.google.android.tungsten.setupwraith` intercepted the Home button and tried to reopen Google's home screen (`com.google.android.apps.tv.launcherx`). I had to turn off both packages to get things to work the way I wanted.

To go back, run `scripts/google-home.sh` from the repo root. Without a computer, re-enable both packages under `Settings > Apps > See all apps > disabled apps > Enable`.

Run these commands one at a time. Stop if any command fails.

```bash
adb shell cmd package set-home-activity tv.eberts.home/.Home
adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
adb shell pm disable-user --user 0 com.google.android.tungsten.setupwraith
```

## Optional cleanup

I used `pm disable-user` to turn off the extras. It leaves the packages installed. [What the disabled packages do](docs/packages.md) describes each one.

From the repo root, run `scripts/restore.sh` to re-enable all 22 or `scripts/restore.sh PACKAGE` for just one.

## Credit

I got this idea from Steve Gibson on [Security Now](https://twit.tv/shows/security-now). In [episode 1106](https://twit.tv/shows/security-now/episodes/1106), he mentioned how he used Claude to clean up his TV and replace its home screen. He showed the results in [episode 1107](https://twit.tv/shows/security-now/episodes/1107). Then in [episode 1108](https://twit.tv/shows/security-now/episodes/1108), a listener reported trying it on a Sony and a Hisense. This should work on most Google TVs, so give it a try. I've also seen examples of successful customizations on WebOS-based LG TVs too.

## License

The [MIT License](LICENSE) covers the source code, including the drawing routines in [Bob.java](launcher/src/tv/eberts/home/Bob.java). Ryan’s Bob character designs are excluded, including their appearance in the screenshots and photos. Please draw your own character for your launcher.

This project isn't affiliated with Hisense, Google, DirecTV, Security Now or any of the apps shown. I don't take any responsibility for the outcome of attempting this on your own TV (though I do think the risk of damage is low).
