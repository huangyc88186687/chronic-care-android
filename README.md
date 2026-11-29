# 慢病管家

血压、血糖、用药、体重——记录简单，复诊时直接给医生看。

给需要长期监测指标的人用。各平台上的同类 App 要么塞满广告和付费墙，要么操作繁琐到老人用不了。这个只做一件事：把数字记下来，画成图，导出给医生。

**这是纯原生 Android 应用**——Java + Android 原生控件 + SQLite，没有 WebView，没有一行 HTML/JS。

## 下载

已构建的 APK：[Releases](https://github.com/huangyc88186687/chronic-care-android/releases/latest)

也可以 clone 后自行构建，见下方「构建」。

## 功能

- **快速记录**：血压（高压/低压/脉搏/状态）、血糖（数值/时段）、用药（药品/剂量）、体重
- **今日概览**：最近一次关键数字，异常值标红，近 7 天异常汇总提醒
- **历史记录**：按日期倒序，超出参考范围的标红，可删除
- **趋势分析**：最近 30 条血压/血糖折线图（自绘 View），超标点单独标红
- **数据导出**：CSV 表格（带 BOM，Excel 直接打开），存到应用外部文件目录
- **参考范围可调**：默认 140/90 mmHg、空腹血糖 7.0 mmol/L，按医生建议改

## 技术说明

- 原生实现，无第三方依赖、无网络权限
- 数据存 SQLite（`chronic.db`），不上传任何服务器
- 绘图用自定义 View（Canvas），不引入图表库
- minSdk 24 / targetSdk 36 / JDK 17+

## 构建

```bash
cd android
./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

Windows 用 `gradlew.bat assembleDebug`。用 Android Studio 打开 `android/` 目录也能直接运行。

## 免责声明

本工具仅用于日常数据记录，不提供医疗诊断建议。参考范围仅用于标记异常，具体标准请遵医嘱。

## 隐私

无账号、无网络权限、无数据采集。更换手机或卸载前请先导出 CSV。

## 许可证

MIT
