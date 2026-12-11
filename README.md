# Hexagon

19 个正六边形按钮排成两圈蜂窝。点按某一格会切换选中，并给出与原版相同的结果文本，例如 `婚礼6true`。

界面用 Kotlin 和 Jetpack Compose 绘制，几何规则与原来的 `SpecailView.computerPoint` 一致：中心是婚礼0，第 1 圈从正上方开始顺时针为婚礼1–婚礼6，第 2 圈为婚礼7–婚礼18。

## 能跑在哪些 Android 上

依据是 Android Studio 使用的 Play 活跃设备分布（2026 年 10 月，7 天内访问过 Play 商店的设备）。份额约 1% 及以上的版本是 Android 8.1 到 Android 17，这些就是当前主流原生设备。

| Android | API | 份额 | 该版本及以上 |
| --- | ---: | ---: | ---: |
| 17 | 37 | 1.0% | 1.0% |
| 16 | 36 | 25.4% | 26.4% |
| 15 | 35 | 14.7% | 41.1% |
| 14 | 34 | 15.3% | 56.4% |
| 13 | 33 | 11.8% | 68.2% |
| 12 | 31 | 9.6% | 77.8% |
| 11 | 30 | 10.5% | 88.3% |
| 10 | 29 | 5.7% | 94.0% |
| 9 | 28 | 3.1% | 97.1% |
| 8.1 | 27 | 1.5% | 98.6% |
| 8.0 | 26 | 0.5% | 99.1% |
| 7.1–7.0 | 25–24 | 0.4% | 99.5% |

工程因此取：

| 配置 | 值 | 原因 |
| --- | --- | --- |
| `minSdk` | 24（Android 7.0） | 覆盖上表全部版本，约占活跃设备 99.5%，包含所有份额不低于 1% 的系统 |
| `targetSdk` | 36（Android 16） | 当前份额最高的正式版本；应用仍可安装到 Android 17 |
| `compileSdk` | 37.2 | Compose BOM `2026.12.00`（Compose 1.13）要求至少编译到 API 37.1 |

低于 Android 7 的设备合计不到 0.5%，不在这次兼容范围内。

为了在这些系统上保持同一套交互，界面没有写死 400dp 高度（旧布局在矮屏上会裁掉外圈）：

- `enableEdgeToEdge()`，内容避开状态栏、手势条和挖孔
- 六边形半径同时受宽和高约束，手机、横屏和平板都能放下完整的两圈
- 宽度达到 600dp 时标题与蜂窝左右分栏
- 跟随系统浅色 / 深色主题
- 选中状态用 `rememberSaveable` 保存，旋转后还在
- 启动图标是矢量，API 26 起使用自适应图标，API 33 起带主题单色层
- 打开预测性返回，不申请任何权限

## 架构

单模块。这个应用只有一块蜂窝，再用 Gradle 模块拆开会增加接线，收益很小。依赖方向放在包上：`ui` 可以使用 `domain`，`domain` 不引用 Android 或 Compose。

```mermaid
flowchart TB
    subgraph ui [界面]
        Activity[MainActivity]
        Theme[HexagonTheme]
        Screen[HexagonScreen]
        Board[HexagonBoard]
    end
    subgraph domain [几何，纯 Kotlin]
        Grid[HexGrid]
        Msg[selectionMessage]
    end
    Activity --> Theme --> Screen
    Screen --> Board
    Screen --> Grid
    Screen --> Msg
    Board --> Grid
```

| 类型 | 路径 | 职责 |
| --- | --- | --- |
| 入口 | `app/src/main/kotlin/.../MainActivity.kt` | 边到边窗口，挂上 Compose |
| 几何 | `domain/HexGrid.kt` | 轴向坐标、半径、命中检测。圈的走向与旧 `computerPoint` 相同 |
| 反馈 | `domain/HexGrid.kt` 的 `selectionMessage` | 复现 Java 的 `text + checked`，得到 `婚礼6true` |
| 界面 | `ui/HexagonScreen.kt`、`ui/HexagonBoard.kt` | 标题、蜂窝、底部结果 |
| 主题 | `ui/theme/Theme.kt` | Material 3 浅色 / 深色，格子颜色固定，避免各厂商动态色把选中态染乱 |

点按走六边形多边形检测，而不是矩形热区。相邻格子的外接矩形会重叠，用矩形会点到隔壁。

## 构建与运行

需要 JDK 17+、Android SDK Platform 37.2 和 Build-Tools 37.0.0。

```bash
export ANDROID_HOME="$HOME/Library/Android/sdk"   # 按本机 SDK 位置修改
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

调试包在 `app/build/outputs/apk/debug/app-debug.apk`。连接设备或模拟器后：

```bash
./gradlew :app:installDebug
adb shell am start -n com.example.android_hexagon/.MainActivity
```

已在 JDK 21 上通过 8 个几何单测和 `assembleDebug`。单测把 19 个圆心与旧 Java 公式逐个对照。`connectedDebugAndroidTest` 在 Pixel 10a 模拟器（Android 17 / API 37）上通过：点按婚礼0 后出现 `婚礼0true`，再点一次出现 `婚礼0false`。

## 界面

竖屏，未选中：

![竖屏蜂窝](docs/screenshots/phone-portrait.png)

点按婚礼6之后，格子填色，底部文本为 `婚礼6true`。系统 Toast 使用同一串文字。

![选中婚礼6](docs/screenshots/phone-selected.png)

横屏或宽度达到 600dp 时，说明在左、蜂窝在右，外圈仍然完整：

![横屏](docs/screenshots/phone-landscape.png)

深色主题。旋转和切换主题后，选中态保留：

![深色](docs/screenshots/phone-dark.png)

旧版 View 布局的效果图仍在 [image/0.jpg](image/0.jpg)。当时格子是位图按钮，高度固定为 400dp，外圈在较矮的屏幕上会被裁掉。
