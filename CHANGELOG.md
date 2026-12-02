# Changelog

## 0.1.0

首个版本，从 AgentBus 的内部实现中拆出。

- 统一引导会话：步骤、当前步、代次、完成 / 跳过 / 失败。
- Spotlight：锚点注册、Canvas 挖洞、四矩形命中、气泡定位、目标超时与丢失。
- Paged：线性翻页、页码事件、跟手拖动、260ms 过渡锁、读屏播报。
- `GuideProgressRecorder` 与 `GuideProgressStorage`、SharedPreferences 适配。
- `GuideAnalyticsRecorder` 与事件接口。
- Android 已验收；iOS / 鸿蒙 / Web 未验证。
