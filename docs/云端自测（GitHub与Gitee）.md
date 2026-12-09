# 用 GitHub / Gitee 跑自测（云端构建，不用本地环境）

> 一句话：**平台替你把 APK 编译出来，你下载装上手机就能自测**；真正让云端跑模拟器点屏幕也行，但很慢，只在要留证据时用。
> 配置已写好放在仓库里：`.github/workflows/android-ci.yml`（GitHub）、`.workflow/android-ci.yml`（Gitee Go）。**推送到远程后才生效。**

**先推一次**（本地现在领先远程）：

```bash
cd "D:/work Buddy/301/Android/Android-test/Sokoban"
git push gitee main && git push github main
```

推完 30 秒内去 GitHub 仓库的 `Actions` 页就能看到任务在跑。

---

## 0 三个平台能力对比

| 做法 | 能做什么 | 耗时 | 成本 |
|---|---|---|---|
| GitHub Actions | 自动编译 APK、跑关卡 BFS 校验、产物可下载 | 首次 3~5 分钟 | 公开库免费；私有库 2000 分钟/月 |
| Gitee Go | 同上（Gitee 自己的流水线） | 3~6 分钟 | 需在仓库开通，免费额度较小 |
| 云端真模拟器 | 自动装 App、点按、截图 | **10~15 分钟/次**，且容易抖 | 只有 GitHub 好使 |

结论：**日常自测走 GitHub Actions**，拿到 APK 装手机上玩；Gitee 那条当备份。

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
