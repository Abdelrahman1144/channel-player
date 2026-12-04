<div align="center">

<img src="docs/icon.png" width="112" alt="ChanPlayer">

# مشغل القنوات · ChanPlayer

تطبيق أندرويد مجاني بواجهة عربية بسيطة: افتح ملف قنوات الريسيفر وشغّل القنوات اللي ليها بث مجاني قانوني على النت، من غير طبق ولا ريسيفر.

*A free Android app with a simple Arabic interface: open a receiver channel file and play the channels that have a free, legal stream online.*

![release](https://img.shields.io/github/v/release/Abdelrahman1144/channel-player?style=for-the-badge&labelColor=4C1D95&color=7C3AED)
![downloads](https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/Abdelrahman1144/channel-player/main/docs/downloads.json&style=for-the-badge&labelColor=4C1D95&color=7C3AED)
![platform Android](https://img.shields.io/badge/platform-Android-7C3AED?style=for-the-badge&labelColor=4C1D95&color=7C3AED&logo=android&logoColor=white)
![min Android 6.0+](https://img.shields.io/badge/min%20Android-6.0%2B-6D28D9?style=for-the-badge&labelColor=4C1D95&color=6D28D9)
![language AR](https://img.shields.io/badge/language-AR-8B5CF6?style=for-the-badge&labelColor=4C1D95&color=8B5CF6)
![license All Rights Reserved](https://img.shields.io/badge/license-All%20Rights%20Reserved-6D28D9?style=for-the-badge&labelColor=4C1D95&color=6D28D9)

[🎯 إيه هو البرنامج؟](#s1) · [✨ أهم المزايا](#s2) · [🗂️ الصيغ المدعومة](#s3) · [📥 التركيب من ملف APK](#s4) · [🔄 التحديث](#s5) · [🕘 سجل الإصدارات](#s6) · [📥 التحميل](#s7) · [✨ المزايا الكاملة بالعربية](#s8)

</div>


> ## ⚠️ Legal notice

> **All rights reserved.** Copyright © 2026 Abdelrahman A. Saeed. This repository and everything in it is the owner's property. Copying, republishing, modifying, redistributing or using any part of it, in whole or in part, is allowed **only** with the owner's personal permission, given by the owner's own mark. Any copy, fork, build or redistribution that does not carry the owner's mark is unauthorized use and is not permitted.
>
> **كل الحقوق محفوظة.** حقوق النشر © 2026 عبدالرحمن عبدالونيس سعيد. هذا المستودع وكل ما فيه ملك لصاحبه. النسخ أو إعادة النشر أو التعديل أو إعادة التوزيع أو استخدام أي جزء منه، كله أو بعضه، مسموح **فقط** بإذن شخصي من صاحب العمل، ويُوثَّق الإذن بعلامة الملكية الخاصة به. أي نسخة أو تفريعة أو بناء أو إعادة توزيع من غير علامة الملكية = استخدام غير مصرح به وغير مسموح.
>
> The owner's permission is the ownership marker `ABDO-OWN-channel-player-2026`, written in the source files listed below. A copy is authorized only if the owner has marked it with this marker. Removing, changing or forging the marker is not permitted.
>
> **إزاي الإذن بيتوثّق.** إذن صاحب العمل هو علامة الملكية `ABDO-OWN-channel-player-2026`، وهي مكتوبة في ملفات السورس المذكورة تحت. النسخة تعتبر مصرح بها فقط لو صاحب العمل حاطط عليها العلامة دي. إزالة العلامة أو تغييرها أو تزويرها غير مسموح.
>
> - `src/com/abdo/player/MainActivity.java`
> - `src/com/abdo/player/Chan.java`
> - `src/com/abdo/player/IptvIndex.java`
> - `src/com/abdo/player/RadioIndex.java`
> - `src/com/abdo/player/Match.java`


<a id="s1"></a>

## 🎯 إيه هو البرنامج؟

ملف القنوات اللي بيطلع من برنامج محرر القنوات فيه أسماء القنوات وترتيبها زي ما هي في الريسيفر. المشغل بيفتح الملف ده، وبيعرض القنوات بنفس الترتيب، وبيحاول يجيب لكل قناة بث مجاني قانوني متاح على النت بنفس الاسم، ويشغّله في التطبيق على طول.

اللي مش لاقي له بث مجاني قانوني بيظهر رمادي ومش بيتشغّل، وده مقصود: التطبيق مش بيشغّل قنوات مدفوعة ولا بث مقرصن.


<a id="s2"></a>

## ✨ أهم المزايا

| | الميزة | التفاصيل |
|---|---|---|
| 📂 | يفتح ملفات محرر القنوات | ملفات Sunplus و CHMax و GX و Montage، ويتعرضوا بنفس ترتيب الملف زي الريسيفر |
| ▶️ | تشغيل تلقائي بالاسم | يدوّر على بث مجاني قانوني للقناة في iptv-org و TDTChannels و radio-browser ويشغّله |
| 🔀 | أكتر من مصدر لكل قناة | لو مصدر وقف، بيحوّل للمصدر اللي بعده لوحده، وفيه زر لاختيار المصدر بإيدك |
| 📻 | تلفزيون وإذاعة | قنوات التلفزيون وقنوات الراديو في نفس الملف |
| 🎨 | واجهة زجاجية | تصميم زجاجي باللون التركواز، عربي بالكامل |
| 🚫 | مفيش قنوات مدفوعة | القنوات اللي مالهاش بث مجاني قانوني بتظهر رمادية، والتطبيق مش بيستخدم أي بث مقرصن |


<a id="s3"></a>

## 🗂️ الصيغ المدعومة

| الصيغة | المصدر | ملاحظة |
|---|---|---|
| Sunplus / CHMax | ملفات محرر القنوات | القناة بترتيبها وأسمائها زي الملف |
| GX | ملفات محرر القنوات | نفس الفكرة |
| Montage | ملفات محرر القنوات | نفس الفكرة |

ملف القنوات نفسه بيتعمل ببرنامج [محرر القنوات](https://github.com/Abdelrahman1144/channel-editor)، وملفات جاهزة لموديلات الريسيفرات في [receiver-channel-files](https://github.com/Abdelrahman1144/receiver-channel-files).


<a id="s4"></a>

## 📥 التركيب من ملف APK / Install from the APK

1. افتح [صفحة الإصدارات](https://github.com/Abdelrahman1144/channel-player/releases/latest) ونزّل `ChanPlayer-v1.apk`. / Open the [latest release](https://github.com/Abdelrahman1144/channel-player/releases/latest) and download `ChanPlayer-v1.apk`.
2. افتح الملف على الهاتف. لو طلب أندرويد السماح بالتثبيت من مصدر غير معروف، فعّله. / Open the file on the phone. If Android asks, allow installing from this source.

<a id="s5"></a>

## 🔄 التحديث / Updates

التطبيق مش بيقرأ أي إعدادات من سيرفر، فالتحديث بييجي بملف APK جديد من [صفحة الإصدارات](https://github.com/Abdelrahman1144/channel-player/releases). ثبّت النسخة الجديدة فوق القديمة بنفس مفتاح التوقيع وبياناتك بتضل زي ما هي. / The app does not read any settings from a server, so updates arrive as a new APK on the [Releases page](https://github.com/Abdelrahman1144/channel-player/releases). Install it over the old version, same signing key, and your data stays.

<a id="s6"></a>

## 🕘 سجل الإصدارات / Version history

آخر 1 إصدارات، وكل الإصدارات في [صفحة الإصدارات](https://github.com/Abdelrahman1144/channel-player/releases).

| الإصدار | التاريخ | اللي اتغير |
|---|---|---|
| [`v1`](https://github.com/Abdelrahman1144/channel-player/releases/tag/v1) | 2026-12-03 | ✨ أول إصدار من مشغل القنوات 📂 يفتح ملفات القنوات الناتجة عن برنامج محرر القنوات (Sunplus / CHMax / GX / Montage) ويعرضها بنفس ترتيب الملف مثل الريسيفر |

أول إصدار منشور هو v1.


<a id="s7"></a>

## 📥 التحميل / Download

**[⬇️ أحدث إصدار · Latest release](https://github.com/Abdelrahman1144/channel-player/releases/latest)** — ملف `ChanPlayer-v1.apk`.

التطبيق محتاج إنترنت وقت التشغيل، لأن البث نفسه جاي من النت. / The app needs internet while playing, because the stream itself comes from the internet.

<a id="s8"></a>

## ✨ المزايا الكاملة بالعربية

- يفتح ملف القنوات الناتج عن محرر القنوات (Sunplus و CHMax و GX و Montage) ويعرض القنوات بنفس ترتيب الملف.
- بيشغّل البث المجاني القانوني المتاح لكل قناة بالاسم، من iptv-org و TDTChannels و radio-browser.
- أكثر من مصدر بث لكل قناة، مع تحويل تلقائي للمصدر اللي بعده لو وقف، وزر لاختيار المصدر يدوياً.
- يدعم قنوات التلفزيون والإذاعة.
- واجهة زجاجية باللون التركواز، عربي بالكامل.
- القنوات اللي مالهاش بث مجاني قانوني بتظهر رمادية وغير قابلة للتشغيل.
- مفيش إعلانات، ومفيش حساب، ومفيش تتبع.

<a id="s9"></a>

## ✨ Full features in English

- Opens the channel file produced by the channel editor (Sunplus, CHMax, GX, Montage) and lists the channels in the same order as the file.
- Plays the free, legal stream that exists for each channel by name, from iptv-org, TDTChannels and radio-browser.
- Several stream sources per channel, with automatic fallback to the next source and a button to pick one yourself.
- TV channels and radio channels.
- Teal glass interface, fully Arabic.
- Channels with no free legal stream appear greyed out and cannot be played.
- No ads, no account, no tracking.

<a id="s10"></a>

## 🔒 التوافق والخصوصية / Compatibility and privacy

| | English | العربية |
|---|---|---|
| 📱 | Android 6.0+ | أندرويد 6.0 أو أحدث |
| 🌐 | Internet is needed only for the streams. The channel file stays on the phone. | الإنترنت مطلوب للبث بس. ملف القنوات بيفضل على الهاتف. |
| 🛡️ | No account, no ads, no analytics. | بدون حساب، بدون إعلانات، بدون تحليلات. |
| ⚖️ | Only free, openly published streams. No pay-TV channels and no pirated restreams. | بس البث المجاني المنشور علناً. مفيش قنوات مدفوعة ولا بث مقرصن. |

أسماء القنوات والشعارات والبث ملك أصحابها، والتطبيق بيعرض بس اللي المصادر العامة بتنشره. / Channel names, logos and streams belong to their owners; the app only uses what the public sources publish.


<a id="s11"></a>

## 🧩 البناء من المصدر / Build from source

محتاج JDK 17 و Android SDK (platform 36 و build-tools). اضبط `KEYSTORE` و `KEYSTORE_PASSWORD` لمفتاح التوقيع بتاعك، وبعدها:

```bash
sh build.sh 1
```

مفتاح التوقيع الرسمي مش منشور. أي حد يبني التطبيق بنفسه بيوقّعه بمفتاحه، فمش هيتحدّث فوق النسخة الرسمية. / The official signing key is not published. Anyone who builds the app signs it with their own key, so it will not update over the official build.


<a id="s12"></a>

## 👨‍💻 المطور / Developer

**عبدالرحمن عبدالونيس** — [@Abdelrahman1144](https://github.com/Abdelrahman1144)

تطبيقات أندرويد عربية، مجانية وبدون إعلانات. / Arabic-first Android apps. Free, no ads.

**صدقة جارية على والداي، الله يعطيهم الصحة والعافية.**

© جميع الحقوق محفوظة. / All rights reserved.
