# 跑自测的三条路：GitHub / Gitee / Android Studio

> 一句话：**云端只替你把 APK 编译出来，真正的"玩起来对不对"还得在设备上跑**；最省事、最快的是 Android Studio 本地 Run（第 7 节）。

## 当前真实状态（2026-12-09 23:47 实测）

| 通道 | 状态 | 说明 |
|---|---|---|
| **GitHub Actions** | ✅ **已跑通**：`main` = `4abd555`，4 个 tag，51 个文件；首次运行 [run 48338341579](https://github.com/gtrdhuijnccbv/sokoban/actions/runs/48338341579) **12 个步骤全绿，约 100 秒**，产物 `sokoban-debug-apk` 4.98 MB | 令牌需同时有 `repo` + `workflow` 权限，缺 `workflow` 会被拒 |
| Gitee 仓库 | ✅ `main` = `4abd555`，`.workflow/android-ci.yml` 已在远程 | 还差在网页「服务 → Gitee Go」开通才会跑 |
| 本地构建 | ✅ 三种方式都通过（`jbr-17.0.14`、Studio 自带 JDK 25、CI 的 temurin 17），50~100 秒 | 无 |

**踩过的坑，记下来免得重犯**：GitHub 令牌只有 `repo` 时会报
`refusing to allow a Personal Access Token to create or update workflow ... without workflow scope`。
只要提交里含 `.github/workflows/` 下的文件，就必须额外勾 `workflow` 权限；补上后一句 `git push github main` 即通。
不想换令牌的应急办法：在网页 `Add file → Create new file` 手建该文件（走登录态，不受 scope 限制），但远程与本地会变成两份，需手工同步。

---

## 0 三个平台能力对比

| 做法 | 能做什么 | 耗时 | 成本 |
|---|---|---|---|
| GitHub Actions | 自动编译 APK、跑关卡 BFS 校验、产物可下载 | 首次 3~5 分钟 | 公开库免费；私有库 2000 分钟/月 |
| Gitee Go | 同上（Gitee 自己的流水线） | 3~6 分钟 | 需在仓库开通，免费额度较小 |
| 云端真模拟器 | 自动装 App、点按、截图 | **10~15 分钟/次**，且容易抖 | 只有 GitHub 好使 |

结论：**边改边测用 Android Studio 本地 Run（第 7 节）**，一分钟一轮；**要留"每版都编译通过"的证据走 GitHub Actions**；Gitee 那条当镜像备份。

## 1 GitHub Actions：推一次就自动跑

配置文件已提交到 `.github/workflows/android-ci.yml`，触发条件是：

- 推送到 `main`
- 打 `v*` 标签
- 手动点 `Run workflow`（不用改代码也能重跑）

它干三件事：
1. `chmod +x ./gradlew`（本仓库 `gradlew` 在 git 里是 644，不 chmod 直接 `Permission denied`，这是最容易踩的一步）
2. `./gradlew assembleDebug` 编译
3. 跑 `python3 _verify_levels.py` 检查 12 关，并上传 APK 产物

**第 3 步顺带修掉了一个真问题**：旧版 `_verify_levels.py` 自带一份关卡副本，和 `Levels.java` 早就漂移了（脚本里 L30 最优 1 步、L50/L90/L110 箱子数与目标数对不上，只能解 9 关）。现在改成**直接从 `Levels.java` 解析关卡**，BFS 结果与代码里声明的 `optimalSteps` 逐个比对，不一致就返回退出码 1 让 CI 失败。本地实测 12 关全 PASS：3/4/6/7/5/8/11/12/9/21/15/22。

**看结果**：仓库页 → `Actions` 标签 → 点最新那次 `Android CI` → 左侧 `build` → 日志里能看到每一关的 `solved` 和 `optimal` 步数。

**拿 APK**：同一次运行的页面底部 `Artifacts` → 下载 `sokoban-debug-apk.zip` → 解压得到 `app-debug.apk` → 发手机安装。

### 1.1 首次运行实测（2026-12-09 23:35 触发，run 48338341579）

| 步骤 | 结果 |
|---|---|
| Set up job / 检出代码 / 安装 JDK 17 / Gradle 缓存 | 全部 success |
| 赋予 gradlew 可执行权限 | success（没有这步会直接 `Permission denied`） |
| 编译 Debug APK | success |
| 关卡可解性校验（12 关 BFS） | success |
| 上传 APK 产物 | success，`sokoban-debug-apk` = **4,975,643 字节** |
| 总耗时 | **约 100 秒**（比预估的 3~5 分钟快，因为 Gradle 缓存生效） |

结论：**从现在起每次 push 都会自动验一遍"能编译 + 12 关可解 + 最优步数没漂"**，答辩时这条可直接当"持续集成"的证据讲。

## 2 装上之后怎么自测

用的是 debug 签名，可以直接装。装完按 `docs/使用与反馈指南.md` 的清单走一遍：L10→L40 挑卡点、撤销/重开/选关连按、进看板对数字。

**注意**：CI 出来的 APK 和你手机上已装的 `归仓 v1.0` 是**同一个 applicationId**，装的时候会覆盖旧版，旧版的 `events.csv` 会保留（数据在外部存储目录，卸载才清）。

## 3 Gitee Go（可选，有坑）

开通路径：仓库页 → `服务` → `Gitee Go` → 开通 → 流水线会自动识别 `.workflow/*.yml`。

**已知风险**：Gitee Go 的 `build@gradle` 插件官方注释写的是「支持 JDK 6~11」，而本项目 AGP 8.2.2 必须 JDK 17。我在配置里写了 `jdkVersion: 17`，若平台拒绝或不提供该版本，会直接构建失败。

真失败的话**不要为了 CI 去降 AGP 版本**（会连带改 Gradle、compileSdk，答辩口径全乱）。正确做法：Gitee 只当代码镜像，构建交给 GitHub。

## 4 想让云端真跑模拟器（留证据用）

GitHub 可以，Gitee 基本没有现成方案。把下面这段加进 `.github/workflows/android-ci.yml` 的 `jobs` 下（需要时再开，平时别开）：

```yaml
  emulator:
    name: 模拟器冒烟
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: '17' }
      - run: chmod +x ./gradlew
      - name: 启用 KVM
        run: |
          echo 'KERNEL=="kvm", GROUP="kvm", MODE="0666", OPTIONS+="static_node=kvm"' \
            | sudo tee /etc/udev/rules.d/99-kvm4all.rules
          sudo udevadm control --reload-rules && sudo udevadm trigger --name-match=kvm
      - name: 起模拟器并安装
        uses: reactivecircus/android-emulator-runner@v2
        with:
          api-level: 30
          arch: x86_64
          disable-animations: true
          script: |
            adb install -r app/build/outputs/apk/debug/app-debug.apk
            adb shell am start -n com.hznu.sokoban/.SplashActivity
            sleep 5
            adb exec-out screencap -p > screenshot.png
      - uses: actions/upload-artifact@v4
        with:
          name: emulator-screenshot
          path: screenshot.png
```

限制说清楚：单次 10~15 分钟、偶尔因 KVM/系统镜像抖动失败、**它只会截图，不会替你判断好不好玩**。答辩现场演示还是用本地模拟器或真机更稳。

## 5 自测记录怎么留证

| 方式 | 怎么做 | 作用 |
|---|---|---|
| Actions 运行记录 | 每次 push 的构建日志自动保留 90 天 | 证明"持续集成、每版都编译通过" |
| 产物 Artifact | 每次构建的 APK 存 30 天 | 证明交付物可复现 |
| Issues | 发现 bug 就开一条，贴截图，修完关掉 | 答辩讲"数据驱动优化"时有真实素材 |
| 提交信息 | `fix(ui): 轻点上下半屏只横移` | 与评分点挂钩的连续开发证据 |

## 6 常见失败对照

| 报错 | 原因 | 处理 |
|---|---|---|
| `Permission denied ./gradlew` | gradlew 没执行位 | 已加 chmod 步骤 |
| `Unsupported class file major version 61` | JDK 版本不对 | 必须 17，别用默认 11 |
| `Failed to find target android-34` | 镜像缺 SDK | 换 `ubuntu-latest`，或在 workflow 里 `sdkmanager "platforms;android-34"` |
| `BUILD FAILED ... lint` | lint 报错 | 本次配置没跑 lint，只有 `assembleDebug` |
| Gitee Go 直接 build 失败 | JDK 17 不支持 | 见第 3 节，改用 GitHub |
| `refusing to allow a Personal Access Token to create or update workflow` | 令牌缺 `workflow` 权限 | 见开头「当前真实状态」两种解法 |

## 7 用 Android Studio 自测（本机已装好，最推荐）

先说结论：**这条路不用等任何云端，改一行代码 20 秒就能看到效果**，适合"边玩边挑刺"的阶段。云端 CI 更适合最后留一份"每版都编译通过"的证据。

### 7.1 打开工程

- 程序位置：`D:\App\application\Android studio\setup\bin\studio64.exe`（版本 AI-261，自带 JBR 25）
- `File → Open` → 选 **`D:\work Buddy\301\Android\Android-test\Sokoban`**（**不要选上一层 `Android-test`**，那层没有 `settings.gradle`）
- 弹 Trust 询问点 `Trust Project`，等右下角 Gradle Sync 转完
- SDK 路径已在 `local.properties` 里写好（`C:/Users/33982/AppData/Local/Android/Sdk`），不用手配

**关于 JDK**：Studio 自带的是 JDK 25，我实测用它跑 `assembleDebug` 也能成功（`BUILD SUCCESSFUL in 50s`），所以**默认别动**。只有当 Sync 报 JDK 不兼容时，才去 `Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK` 选 `C:\Users\33982\.jdks\jbr-17.0.14`。

### 7.2 跑起来

1. 顶部设备下拉里选 **`Pixel_7`**（我这轮已把模拟器启动起来，`emulator-5554`）；没有就点 `Device Manager → ▶` 启动
2. 确认运行配置是 `app`，点绿色 ▶（或 `Shift+F10`）
3. 首次会装 APK 并自动拉起启动页

命令行等价（不想开 Studio 时）：

```bash
cd "D:/work Buddy/301/Android/Android-test/Sokoban"
export JAVA_HOME=/c/Users/33982/.jdks/jbr-17.0.14
./gradlew installDebug          # 只安装
adb shell am start -n com.hznu.sokoban/.SplashActivity   # 启动
```

### 7.3 三个面板能直接帮你挑毛病

| 面板 | 打开方式 | 用途 |
|---|---|---|
| **Logcat** | 底部 `Logcat`，过滤框输 `package:com.hznu.sokoban` | 看有无异常栈、`EventLogger` 写入是否报错 |
| **App Inspection → File Explorer** | `View → Tool Windows → App Inspection` | 直接翻 `/sdcard/Android/data/com.hznu.sokoban/files/events.csv`，边玩边看是否真的追加了行 |
| **Layout Inspector** | 同上，选 `Layout Inspector` | 抓实时层级，查棋盘有没有被系统栏遮住、文字有没有被裁 |

### 7.4 想要"自动跑"的自测，目前还差一层

仓库里现在**没有任何单元测试**（`app/src/test`、`app/src/androidTest` 都不存在），所以 `./gradlew test` 是空跑，不会验证任何东西；真正的把关是 `_verify_levels.py`（12 关 BFS + 最优步数比对），CI 里跑的就是它。

如果要补 JUnit 单测（比如验证推箱规则、撤销栈、星级判定），需要给 `app/build.gradle` 加 `testImplementation` 并在 `app/src/test/java/...` 下写测试类——**答辩前不是必需**，但可以作为"工程规范"的加分项。要加我再来做，会连带改构建文件，属于要复测的改动。

