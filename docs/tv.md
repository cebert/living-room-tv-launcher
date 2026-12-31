# My TV

I built and tested the launcher on a **Hisense 55U7SG**. I saved the specs here in case the listing disappears.

## As sold

I bought it [on Amazon](https://www.amazon.com/dp/B0GR9NQZQQ) (item B0GR9NQZQQ). These specs come from the December 2026 listing.

| | Amazon listing |
| --- | --- |
| Model | 55U7SG, 2026 |
| Series | Hisense U7, 55 inches |
| Screen | Mini-LED ULED 4K with Hi-QLED color and an anti-reflection finish |
| Refresh rate | 165 Hz native, VRR 330 |
| Picture formats | HDR10+, Dolby Vision IQ, IMAX Enhanced |
| Sound | Dolby Atmos, 2.1.2 channels |
| System | Google TV |

RTINGS also has a [review of the U7SG](https://www.rtings.com/tv/reviews/hisense/u7sg).

## What my TV reports

| | My TV |
| --- | --- |
| Brand | Hisense |
| Model | 55U75SUA |
| Size | 55 inches |
| Name shown to `adb` | `SmartTV_4K_FFM_SE` (device `wutaishan`) |
| System | Google TV, Android 14 |
| Processor | MediaTek MT9690, four Cortex-A73 cores at 1.8 GHz |
| Graphics | Arm Mali-G57, OpenGL ES 3.2 |
| Apps | 32-bit only (`armeabi-v7a`) |
| Memory | About 2.3 GB usable, plus 1 GB of swap |
| Storage | About 19 GB for apps and data |
| Wi-Fi | Wi-Fi 6 with reported support for 2.4, 5 and 6 GHz |
| Other connections | Ethernet and Bluetooth |
| Panel | 3840 x 2160. Apps and menus draw at 1920 x 1080. |
| HDR formats reported | Dolby Vision, HDR10, HDR10+, HLG |
| Firmware tested | `UKN6.251123.001.057` (August 2026 security patch) |

I read the model number with this command.

```bash
adb shell getprop ro.vt.product.model
```

I couldn't find `55U75SUA` in a web search. If you're looking for the same TV, search for `55U7SG`.

## Resource use

I took these readings on December 30, 2026, while HappyKids was playing a video. The TV had been running for 16 hours with 24 packages disabled.

| | Reading |
| --- | --- |
| Processor | 33 to 37% busy over 24 seconds |
| Memory | About 570 MB available of 2.3 GB |
| Swap | About 800 MB used of 1 GB |
| Storage | About 17 GB free of 19 GB |
| Wi-Fi | 5 GHz at a link speed of 1,201 Mbps |

The Wi-Fi link speed only measures the connection to the router.

These commands only read information from the TV.

```bash
adb shell cat /proc/meminfo      # memory and swap
adb shell df -h /data            # storage
adb shell top -b -n 1 -m 10      # processor use, busiest programs first
adb shell cmd wifi status        # Wi-Fi
```

**Before you share the Wi-Fi output, remove your network name and addresses.**
