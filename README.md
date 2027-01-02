# MaterialCalendar (Android)

Android 端万年历、老黄历、法定节假日调休与日程同步应用。内置 **Material You (Material 3 Expressive)** 与 **最新三星 One UI (One UI 8 / 8.5)** 双设计规范主题，全面适配折叠屏与 Wear OS 手表。

## 核心功能

- **多视图日历（月 / 周 / 日）**
  - 42 格（6×7）可左右滑动翻页月视图，显示公历、农历/传统节日/二十四节气、法定节假日「休」与调休补班「班」角标、同步日程指示点、可选周数与周首日（周日/周一）。
  - 实时时钟（可选显示秒数）、快速跳转「今」与日期选择器。
  - 选中日期下方/侧栏即时展示中国传统黄历详情与当日日程。
- **老黄历（基于 `tyme4j`）**
  - 公历/农历（含生肖、干支年柱/月柱/日柱）、星座、二十四节气、三伏/数九/梅雨。
  - 每日宜忌、吉神宜趋、凶神宜忌、今日胎神、彭祖百忌、五行纳音、日九星、十二建星、二十八宿。
- **多地区法定节假日与二十四节气**
  - 支持 **中国大陆**（`NateScarlet/holiday-cn` 多 CDN 竞速 + 2025–2027 离线兜底）、**香港特别行政区**（香港政府 1823 iCal）、**澳门特别行政区**（澳门特区政府 iCal）、**台湾、澎湖、金门、马祖**（`ruyut/TaiwanCalendar`，自动附带民国纪年徽章）。
  - 本地 7 天 JSON 缓存，节假日倒计时、放假/补班日期快捷跳转、全年二十四节气四季卡片。
- **实用工具箱**
  - **相隔天数 / 日期推算**：实时计算两日期间隔天数、周数与工作日数量，支持日期互换与前后推算 N 天。
  - **公历 / 农历双向转换**：支持闰月识别与准确天数校验，一键跳转日历或老黄历。
- **日历同步与多语言**
  - 一键授权读取 Android 本机系统日历（Google Calendar / Samsung Calendar / Microsoft Outlook 等）。
  - 支持添加/开关/同步外部 `.ics`（RFC 5545）日历订阅。
  - 支持跟随系统、简体中文、繁體中文、English 切换。
- **Android 桌面小组件**
  - **万年历月历小组件**：桌面直接显示月历、农历以及法定放假「休」与调休上班「班」标记，支持切换月份、一键返回「今」与点击日期直达应用。
  - **下个假期倒计时小组件**：支持 **4×1 单行条形**、4×2 标准卡片与 2×2 紧凑卡片自适应，展示距离下一个法定假期的倒计时、假期起止日期、补班提醒、当前假期状态以及下个二十四节气，自动随应用主题与地区刷新。
  - **今日老黄历小组件**：桌面速览今日农历、干支生肖、每日宜忌卡片、十二建星、五行纳音与节气，支持 4×2 / 2×2 自适应布局，点击直达老黄历详情。

## 双套设计规范主题

在 **设置 > 界面规范与主题**（或日历顶栏/侧栏调色盘按钮）即可一键无缝切换：

1. **Material You（Material 3 Expressive）**
   - 支持 Android 12+ 壁纸动态取色（Dynamic Color），并提供晴空蓝、竹青绿、朱砂红、鸢尾紫 4 套精选色板。
   - 采用 M3 色调表面层次（Tonal Surface Containers）、表现力分组圆角列表、底部 `NavigationBar` 与大屏 `NavigationRail`。
2. **三星 One UI（One UI 8 / 8.5）**
   - 视觉/交互分区（Extended Collapsing Viewing Area 扩展大标题页眉，随滚动平滑收起）。
   - One UI 8.5 标志性悬浮磨砂胶囊底栏（Floating Pill Navigation Bar）与大屏圆角悬浮侧栏。
   - 26dp 超椭圆大圆角焦点区块（Focus Blocks），浅色模式 `#F2F2F7` 柔和灰底配纯白卡片，深色模式 AMOLED 纯黑 `#000000` 背景配深炭灰卡片。

## 折叠屏全形态适配

基于 `androidx.window:window`（`WindowInfoTracker` + `FoldingFeature`）实时监测屏幕尺寸与折痕姿态：

- **折叠外屏 / 常规手机（Compact）**：单栏竖向滚动布局 + Material You 底部导航栏 / One UI 悬浮胶囊底栏。
- **展开大屏 / 平板（Medium / Expanded）**：自动切换侧边导航栏（`NavigationRail` / One UI 圆角侧栏），月视图、老黄历、假期与节气、工具箱全部切换双栏布局，周视图展开为 7 列横向看板。
- **书本半折模式（Book Posture，竖向折痕）**：严格按折痕位置与宽度左右分栏，内容完全避开中轴铰链区域。
- **悬停/立式模式（Tabletop / Flex Posture，横向折痕）**：上半屏作为视觉展示区（日历网格/黄历主卡片），下半屏作为交互与详情操作区，完美避开横向折痕。

## 模块结构

- `:core` — 跨形态共享核心库（`tyme4j` 农历/黄历引擎、4 地区节假日网络竞速拉取与离线缓存、RFC 5545 `IcsParser`、DataStore 偏好设置）。
- `:app` — 手机 / 平板 / 折叠屏端应用（Material You + 三星 One UI 8.5 双规范主题、折叠屏书本/悬停/展开全形态适配）。
- `:wear` — **Wear OS 手表端独立应用**（基于 Wear OS Material 3 Expressive：`AppScaffold` + `TimeText` + `HorizontalPagerScaffold` + `TransformingLazyColumn` + `EdgeButton`）：
  - **Material You Watch**（OLED 色调四色板）与 **三星 One UI Watch**（纯黑 AMOLED + Galaxy Watch 蓝/珊瑚红主题）双主题切换。
  - **4 大横向滑屏页面**：圆形表盘安全区月视图（含节假日/补班指示点与农历速览）、旋转表冠老黄历页（宜忌/神煞/胎神/彭祖/纳音/九星）、法定节假日倒计时与二十四节气页、手表快捷设置页。
  - **2 个原生 Wear OS 资讯方块（Tiles，基于 ProtoLayout Material 3）**：
    - **今日黄历方块（`TodayAlmanacTileService`）**：展示公历/农历、干支生肖、节气/节假日与宜忌双色速览卡片，自动午夜刷新，点击直达日历/老黄历。
    - **假期倒计时方块（`HolidayCountdownTileService`）**：跨年自动计算所选地区下个法定节假日倒计时与下个二十四节气，切换主题或地区时即时刷新。

## 构建与测试

```bash
# 运行共享核心单元测试
./gradlew :core:testDebugUnitTest

# 编译手机/折叠屏端 Debug APK
./gradlew :app:assembleDebug

# 编译 Wear OS 手表端 Debug APK
./gradlew :wear:assembleDebug
```
