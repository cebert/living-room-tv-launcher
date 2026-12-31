# How I replaced my TV's home screen

We only use roughly six apps on my 55" Hisense Google TV. I wanted those apps at the top of the home screen. The ads and suggestions that came with the TV were unnecessary and distracting. Additionally, I don't want my TV tracking my behavior. Fortunately, you can reclaim control of your TV by customizing the launcher that powers your home screen and turning off unnecessary services. Since you are only changing the launcher, licensing and content protection still work, and you can keep using apps like Netflix that stream protected content.

While this was always possible, AI agents make customizing your TV trivial and make customization more accessible to everyone. I happened to use Claude Code to *customize my TV in under an hour*, but any of the leading coding harnesses and models should be more than capable of doing the same.

Most Google TVs support ADB, which makes customization easy. I do not have any LG WebOS-based TVs, but I have read that they are also highly customizable. I also have a Roku-based TV in my house, but unfortunately these don’t seem as easy to customize without taking extraordinary measures.

## 1. Connecting to the TV

I enabled Wireless debugging in Developer options. My TV didn't show up until I put it on the same Wi-Fi as my computer. I paired them with the code on the TV and checked the connection with `adb devices -l`.

## 2. Turning off 22 packages

I disabled 22 of the 174 packages that came with my TV.

| Group | Packages |
| --- | --- |
| Viewing recognition | `com.vt.tv.evservice` (the service was running even though my TV claimed the feature as unsupported) |
| Ad targeting and personalization | `adservices.api`, `ondevicepersonalization.services`, `federatedcompute.services` |
| VIDAA content | `net.vidaatv.hisense.android.tv`, `com.vidaa.oemtabcontentprovider` |
| Store demo and business use | `storemode`, `b2b` |
| Interactive broadcast TV | `tv.mopa.tias`, `tv.mopa.ginga` |
| Apps I don't use | YouTube Music, YouTube TV, Play Games, Hisense's browser, Alexa |
| Other | Printing, feedback, media sharing (DLNA), screen mirroring (Miracast), family photos (`hishow`), screen calibration |

[What the disabled packages do](packages.md) covers all 22 services I disabled.

`pm disable-user` left the packages installed, so I can re-enable any of them with one command. They stayed disabled through restarts and a firmware update.

## 3. Building the launcher

The launcher is written in plain Java. It uses no third-party libraries and builds without Gradle. The APK is only 33 KB and uses considerably less memory than the default launcher the TV shipped with.

The launcher draws everything on a canvas, including one of [Ryan's Bobs](https://ryansgames.xyz). It stops its timers when I open another app.

![The home screen with a Bob in bunny ears walking between tiles. The calendar events are made up.](images/home-screenshot.png)

![Photo of the TV with a Bob in headphones standing on DirecTV](images/home-directv.jpg)

Google had already synced our calendar to the TV, so the launcher reads it locally without an extra sign-in or a server for me to run.

### System usage

My TV only has ~2.3 GB of usable memory and has a somewhat limited CPU. The table below compares my custom launcher to what shipped with my TV.

| Measured on my TV | The Eberts | Google's home screen |
| --- | --- | --- |
| Memory | about 40 MB | 112 to 221 MB |
| Processor while idle | under 0.1% | 38% |

## 4. What went wrong

- Changing the default launcher didn't fix the Home button. When I turned off Google's home screen, a setup helper called `setupwraith` tried to reopen it. I had to deactivate both.
- Six packages came back on when the TV restarted seconds after I disabled them—waiting 30 seconds before restarting fixed it.
- When I put the TV to sleep over `adb`, it dropped off Wi-Fi. Only the remote could wake it.
- The debugging port changes, and debugging can turn itself off when Wi-Fi drops. The TV's `adb` name can also pick up a space. That broke my scripts, so they now use the connection number.
- My DirecTV box tells the TV to switch inputs when it wakes up. I wanted that, but a few times the TV switched away from the home screen while the box was still starting up.

## 5. What I couldn't change

I still see the Hisense logo after a full restart. The bootloader is locked and I can't unlock it. When I turn the TV on normally, it goes straight to my home screen.

Netflix, YouTube, and the other apps still see what you do in them. After these changes, I couldn't find any ad or viewing trackers running on the TV itself. I could see how much data the TV sent, but I couldn't see what it contained. I at least limited what information Hisense is able to collect about my family's viewing habits.

## If you try this

Start with the [README](../README.md). Keep a list of what you turn off. Disable one package at a time and make sure you can undo each step. From the repo root, `scripts/restore.sh` re-enables the extras and `scripts/google-home.sh` brings back Google's home screen.
