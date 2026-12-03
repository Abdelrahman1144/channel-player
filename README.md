<div align="center">

<img src="docs/icon.png" width="96" height="96" alt="ChanPlayer icon">

# مشغل القنوات · ChanPlayer

تطبيق Android مجاني بواجهة عربية بسيطة لتشغيل قنوات ملف الريسيفر بدون طبق.

A free Android app with a simple Arabic interface: open a receiver channel file and play its channels' free legal streams.

![release](https://img.shields.io/github/v/release/Abdelrahman1144/channel-player?color=0d9488&label=release) ![platform](https://img.shields.io/badge/platform-Android-3ddc84?logo=android&logoColor=white) ![min Android](https://img.shields.io/badge/min%20Android-6.0%2B-0d9488)

</div>

## ✨ المزايا

- 📂 يفتح ملفات القنوات الناتجة عن برنامج محرر القنوات (Sunplus / CHMax / GX / Montage) ويعرضها بنفس ترتيب الملف، مثل الريسيفر.
- ▶️ يشغّل البث المجاني القانوني المتاح لكل قناة بالاسم (iptv-org وTDTChannels وradio-browser).
- 🔀 أكثر من مصدر بث لكل قناة، مع تحويل تلقائي للمصدر التالي عند توقف البث، وزر لاختيار المصدر يدويا.
- 📻 يدعم قنوات التلفزيون والإذاعة.
- 🎨 واجهة زجاجية باللون التركواز.

ملاحظة: القنوات اللي مالهاش بث مجاني قانوني بتظهر رمادية وغير قابلة للتشغيل، والتطبيق محتاج إنترنت للبث.

## 📥 التحميل / Download

حمّل أحدث نسخة من صفحة الإصدارات:
[⬇️ Releases](https://github.com/Abdelrahman1144/channel-player/releases)

## 🧩 البناء من المصدر / Build from source

تحتاج JDK 17 وAndroid SDK (platform 36 + build-tools). اضبط متغيرات البيئة `KEYSTORE` و`KEYSTORE_PASSWORD` لمفتاح التوقيع الخاص بك، ثم:

```bash
sh build.sh 1
```
