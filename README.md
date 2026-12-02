# KuiklyGuide

[English](README.en.md) | **中文**

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Release](https://img.shields.io/badge/release-v0.1.0-orange.svg)](CHANGELOG.md)
[![Kuikly](https://img.shields.io/badge/Kuikly-2.24.0--2.1.21-4C8BF5.svg)](https://github.com/Tencent-TDS/KuiklyUI)
[![Android](https://img.shields.io/badge/Android-minSdk%2021-3DDC84.svg)](#平台要求)

基于 [Kuikly](https://github.com/Tencent-TDS/KuiklyUI) 的**跨端引导组件**：Spotlight 高亮、整页分页、进度恢复与无障碍。

用于新手引导（Onboarding）和功能导览（Guided tour）：在真实页面上挖洞高亮某个控件，或整屏分页说明；会话、进度和埋点由宿主决定怎么存、发给谁。

## 目录

- [仓库职责](#仓库职责)
- [支持情况](#支持情况)
- [平台要求](#平台要求)
- [引入依赖](#引入依赖)
- [快速开始](#快速开始)
- [Spotlight 高亮](#spotlight-高亮)
- [整页分页](#整页分页)
- [进度、恢复与埋点](#进度恢复与埋点)
- [无障碍](#无障碍)
- [边界与限制](#边界与限制)
- [开发](#开发)
- [License](#license)

---

## 仓库职责

本仓库只做「在 Kuikly 页面上显示引导」：

- 统一会话：步骤、当前步、代次、完成/跳过/失败。
- Spotlight：锚点测量、Canvas 挖洞、四矩形命中、气泡定位。
- Paged：整页翻页、页码事件、跟手拖动、过渡锁、播报。
- 进度记录器与存储接口、埋点事件接口。

不在本仓库范围内：

- 引导文案、图片和业务素材：由宿主提供（Paged 的 `GuideVisual` 是页面自己画的）。
- 自动滚动到屏幕外目标；懒列表只承诺「已挂载目标」。
- 后台配置、远程下发、A/B 实验。
- 埋点上报后端：只提供事件和 Sink。

## 支持情况

| 能力 | Android | iOS | 鸿蒙 |
|---|---|---|---|
| Spotlight 高亮 / 命中 | 已验证 | 未验证 | 未验证 |
| Paged 翻页 / 跟手 / 播报 | 已验证 | 未验证 | 未验证 |
| 会话、进度、埋点（common） | 已验证 | 未验证 | 未验证 |

> 当前只有 Android 验收证据。iOS / 鸿蒙保留编译目标，但没有真机冒烟，不写成同等支持。

## 平台要求

| 项 | 要求 |
|---|---|
| Kuikly | `2.24.0-2.1.21`（与宿主一致） |
| Kotlin | `2.1.21` |
| Android | `minSdk 21`、`compileSdk ≥ 34` |
| iOS / 鸿蒙 | 由宿主 KMP 工程提供 Kuikly 运行时 |

## 引入依赖

发布前可以直接用源码模块（project / composite build）：

```kotlin
// settings.gradle.kts
includeBuild("../KuiklyGuide")

// 宿主的 shared 模块
dependencies {
    implementation("io.github.arialentropy:KuiklyGuide:0.1.0")
}
```

发布到 `maven-repo/`（见 [开发](#开发)）后：

```kotlin
repositories {
    maven { url = uri("https://<user>.github.io/KuiklyGuide/maven-repo") }
}

dependencies {
    implementation("io.github.arialentropy:KuiklyGuide:0.1.0")
}
```

`KuiklyGuide` 通过 `compileOnly` 依赖 Kuikly core，宿主需要自己提供运行时。

## 快速开始

### 1. 建会话

```kotlin
GuideSessionStore.start(
    sessionId = "app.onboarding.v1",
    steps = listOf(
        GuideStep(id = "home.fab", targetId = "home.fab", pageScope = "home"),
        GuideStep(id = "chat.approve", targetId = "chat.approve", pageScope = "chat"),
    ),
)
```

### 2. 页面挂宿主

```kotlin
class HomePage : BasePager() {
    private val guideHost = GuideHost(
        pagerId = pagerId,
        pageScope = "home",
        page = { GuideFrame(0f, 0f, pagerData.pageViewWidth, pagerData.pageViewHeight) },
        isOverlayVisible = { guideActive },
        isTargetVisible = { guideActive },
        onSkip = { GuideSessionStore.dispatch(GuideEvent.Skip) },
    )

    override fun pageDidAppear() {
        guideHost.onPageAppeared()
    }

    override fun pageWillDestroy() {
        guideHost.onPageWillDestroy()
    }
}
```

### 3. 注册锚点

```kotlin
View {
    ref { ref ->
        guideHost.registerAnchor(
            id = "home.fab",
            ref = ref,
            shape = GuideHoleShape.Circle(padding = 0f),
            padding = 6f,
        )
    }
    event {
        layoutFrameDidChange { guideHost.onAnchorLayoutChanged("home.fab", it) }
        didDisappear { guideHost.onAnchorDisappeared("home.fab") }
    }
}
```

### 4. 渲染覆盖层

```kotlin
vif({ guideHost.showsOverlay }) {
    View {
        vbind({ guideRevision }) {
            GuideOverlay(
                content = GuideContent(
                    title = "从这里创建任务",
                    body = "选择 Agent 并描述你的事。",
                    primaryLabel = "下一步",
                    secondaryLabel = "跳过",
                    step = 1,
                ),
                page = pageFrame,
                hole = guideHost.hole,
                onPrimary = { GuideSessionStore.dispatch(GuideEvent.Next) },
                onSkip = { GuideSessionStore.dispatch(GuideEvent.Skip) },
            )
        }
    }
}
```

返回键先交给 `guideHost.onBackPressed()`，再由页面处理。

## Spotlight 高亮

- `GuideHost` 用 `ViewRef` + `convertFrame` 把锚点换算成页面坐标；布局变化、重建后要重新注册。
- 洞外由四个透明矩形拦截点击，洞内放行真实控件；圆洞的视觉是 Canvas 差集，命中是外接矩形。
- 气泡在上下左右和安全区候选位里选第一个不重叠的位置。
- 目标整个在屏幕外或消失时，会话进入 `Failed(TargetLost)`，宿主展示提示或结束引导。

## 整页分页

```kotlin
val controller = PagedGuideController()

PagedGuideOverlay(
    pages = listOf(
        PagedGuidePage(
            id = "page1",
            kicker = "01 / 02",
            title = "第一步",
            body = "说明文字",
            visual = { /* 宿主自己画插图 */ },
        ),
        PagedGuidePage("page2", "02 / 02", "第二步", "说明文字"),
    ),
    currentIndex = { (GuideSessionStore.session.state as? GuideState.Active)?.stepIndex ?: 0 },
    revision = { revision },
    page = pageFrame,
    topInset = statusBarHeight,
    bottomInset = safeBottom,
    controller = controller,
    onPageChanged = { index ->
        val s = GuideSessionStore.session
        GuideSessionStore.dispatch(
            GuideEvent.PagedPageChanged(s.sessionId, s.stepId, s.generation, index),
        )
    },
    onComplete = { GuideSessionStore.dispatch(GuideEvent.Complete) },
    onSkip = { GuideSessionStore.dispatch(GuideEvent.Skip) },
)
```

- 页码只认会话 `stepIndex`；按钮、手势、返回键都提交 `PagedPageChanged` / `Previous`。
- 严格线性，末页不能滑回首页；按钮有 260ms 过渡锁。
- `visual` 由宿主提供，库内不带任何业务素材。

## 进度、恢复与埋点

```kotlin
val storage = GuidePreferencesStorage(prefs, keyPrefix = "myapp_guide_")
val recorder = GuideProgressRecorder(
    storage = storage,
    specVersion = 1,
    now = { currentTimeMillis() },
)
GuideSessionStore.observe { recorder.onSession(it) }
```

- `GuideProgressStorage` 是接口，宿主可以换成自己的存储。
- `GuideProgressStatus`：`IN_PROGRESS` / `COMPLETED` / `SKIPPED`；是否自动再展示由产品决定。
- 埋点：

```kotlin
val analytics = GuideAnalyticsRecorder(GuideAnalyticsSink { event ->
    // event.name / sessionId / stepId / stepIndex / mode / reason
})
GuideSessionStore.observe { analytics.onSession(it, restored = false) }
```

事件：`guide_started`、`guide_step_shown`、`guide_restored`、`guide_completed`、`guide_skipped`、`guide_target_wait_timeout`、`guide_render_fallback`。

## 无障碍

- Paged 翻页会播报「标题。第 N 页，共 M 页。正文」，挂在「跳过」按钮上，不额外创建隐藏节点。
- 三个按钮都有明确文本和 `BUTTON` 角色；翻页会重建按钮，旧焦点不保留。
- 全屏 Paged 打开时，建议把被覆盖的页面区域设为 `visibility(false)`（保留布局），避免读屏读到幕后内容；`opacity(0)` 不行。
- Spotlight 不隐藏真实页面的无障碍树。
- 已知缺口：没有主动移动焦点；Spotlight 气泡本身不播报。

## 边界与限制

- 不承诺任意滚动位置、懒列表屏外目标自动定位；目标未挂载时会超时或走 fallback。
- 圆洞的命中区是外接矩形。
- iOS / 鸿蒙未验收；Web 未验收。
- Paged 视觉、文案、素材全部由宿主提供。

## 开发

```bash
./gradlew :KuiklyGuideCore:testDebugUnitTest :KuiklyGuide:testDebugUnitTest
./gradlew :KuiklyGuide:compileKotlinJs
./gradlew publish-maven   # 见 publish-maven.sh，产物进 maven-repo/
```

提交前跑模块测试；不要提交 `local.properties`、`build/` 和生成的 `*.podspec`。

## License

[MIT](LICENSE)
