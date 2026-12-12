# 民法典合同编通则司法解释 · 理解与适用（Android 版）

一款离线可用的 Android 阅读器 App，收录最高人民法院《民法典合同编通则司法解释理解与适用》全书（822页 / 约77万字 / 69个条文）。

## 主要功能

- 📖 **全文阅读**：代序 + 条文全本 + 答记者问 + 理解与适用（69条）+ 后记
- 🔍 **智能搜索**：支持关键词（如"情势变更""预约合同"）与法条号（如"第1条""第五百零九条"）直达
- ⬇️ **双格式下载**：可将 PDF（带书签目录）和 Markdown 全文保存到手机下载目录
- 🔗 **上一条 / 下一条**：顶部快捷导航 + 底部翻页 + 键盘左右键翻页
- 🎨 **三种主题**：日间 / 护眼 / 夜间，字号可调，进度自动记忆
- 📴 **完全离线**：所有内容内嵌，无需联网

## 下载安装

前往 [Releases](../../releases) 页面下载最新的 `合同编司法解释-Android版.apk`，在手机上安装即可（需在系统设置中允许安装"未知来源"应用）。

## 从源码构建

环境要求：JDK 17+、Android SDK（platform android-34、build-tools 34.0.0）。

```bash
# 配置 local.properties
echo "sdk.dir=/path/to/android-sdk" > local.properties

# 构建 Release APK
./gradlew assembleRelease

# 产物位置
app/build/outputs/apk/release/app-release.apk
```

也可直接用 Android Studio 打开本项目构建。

## 技术说明

- 原生 Android WebView 加载内嵌 HTML，JS 桥接（`Android.savePdf` / `Android.saveMd`）实现文件保存到公共下载目录
- 内容由原书 OCR 识别整理，仅供个人学习研究使用，版权归原书著作权人所有

## 目录结构

```
app/src/main/
├── assets/
│   ├── index.html   # 阅读器主程序（内嵌全书数据）
│   └── book.pdf     # PDF 全文（带书签目录）
├── java/com/example/fadian/MainActivity.java
├── res/             # 图标、主题、字符串
└── AndroidManifest.xml
```
