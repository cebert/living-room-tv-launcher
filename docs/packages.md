# What the disabled packages do

Here are the 22 packages listed in [disabled-packages.txt](../scripts/disabled-packages.txt). I checked each one's name, app file, services, and permissions on my TV. **An asterisk means I'm guessing its purpose based on that info.** I didn't test every feature before and after disabling.

Package names can be different depending on your TV model. Check your own before turning anything off. [Connecting with ADB](adb.md) explains how to disable and re-enable a package.

## Tracking and ads

| Package | What it is |
| --- | --- |
| `com.vt.tv.evservice` | Automatic content recognition (ACR), which identifies what's on screen. My TV reports the feature as unsupported, but the service was running. |
| `com.android.adservices.api` | Android's ad services: advertising ID, ad selection and ad measurement |
| `com.android.ondevicepersonalization.services` | Android's service for personalizing content and ads with data kept on the device |
| `com.android.federatedcompute.services` | Trains machine learning models on the device and shares the results, not the raw data |

## Hisense and VIDAA

| Package | What it is |
| --- | --- |
| `net.vidaatv.hisense.android.tv` | VIDAA's streaming channels app* |
| `com.vidaa.oemtabcontentprovider` | Supplies VIDAA content for a tab on Google's home screen* |
| `com.vt.hishow` | Family photo and video app with a screensaver* |
| `com.vt.storemode` | Demo mode for TVs on display in stores* |
| `com.vt.tv.b2b` | Management for business or hotel TVs*. It requests permission to restart and factory reset the TV. |
| `com.hisense.odinbrowser` | Web browser |
| `com.vt.alexa` | Alexa setup and voice control |
| `com.vt.tv.calmanconnector` | Connects to Calman screen calibration software* |

## Sharing and broadcast TV

| Package | What it is |
| --- | --- |
| `com.vt.tv.mobiledeviceconnectiontips` | **Miracast screen sharing**, despite the name. Leave it on if you mirror a phone or PC this way. |
| `com.vt.tv.dlna` | Plays media from other devices on the home network. Leave it on if you use DLNA. |
| `tv.mopa.tias` | Runs interactive apps that come with broadcast channels* |
| `tv.mopa.ginga` | Ginga, the interactive TV system used in Brazil |

## Google and Android apps

| Package | What it is |
| --- | --- |
| `com.google.android.youtube.tvmusic` | YouTube Music |
| `com.google.android.youtube.tvunplugged` | YouTube TV |
| `com.google.android.play.games` | Google Play Games |
| `com.google.android.feedback` | Sends feedback and bug reports to Google |
| `com.android.tv.feedbackconsent` | Asks for consent before a feedback report is sent* |
| `com.android.printspooler` | Android's printing service |
