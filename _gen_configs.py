# -*- coding: utf-8 -*-
"""一次性生成工程配置文件与六个账本文件（临时脚本，生成后可留作可复现记录）"""
import os

ROOT = os.path.dirname(os.path.abspath(__file__))

FILES = {
    "build.gradle": """plugins {
    id 'com.android.application' version '8.2.2' apply false
}
""",
    "settings.gradle": """pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "Sokoban"
include ':app'
""",
    "gradle.properties": """org.gradle.jvmargs=-Xmx2048m
android.useAndroidX=true
android.nonTransitiveRClass=true
""",
    "local.properties": """sdk.dir=C\\:\\Users\\33982\\AppData\\Local\\Android\\Sdk
""",
    "gradle/wrapper/gradle-wrapper.properties": """distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\\://services.gradle.org/distributions/gradle-8.4-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
""",
    "app/build.gradle": """plugins {
    id 'com.android.application'
}

android {
    namespace 'com.hznu.sokoban'
    compileSdk 34

    defaultConfig {
        applicationId 'com.hznu.sokoban'
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName '1.0'
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
}

configurations.configureEach {
    exclude group: 'org.jetbrains.kotlin', module: 'kotlin-stdlib-jdk7'
    exclude group: 'org.jetbrains.kotlin', module: 'kotlin-stdlib-jdk8'
}
""",
    "app/proguard-rules.pro": "# no custom rules\n",
    ".gitignore": """.gradle/
.idea/
build/
app/build/
local.properties
*.apk
.DS_Store
""",
    "app/src/main/AndroidManifest.xml": """<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:allowBackup="true"
        android:label="@string/app_name"
        android:theme="@style/AppTheme">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
""",
    "app/src/main/res/values/strings.xml": """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">归仓</string>
</resources>
""",
    "app/src/main/res/values/styles.xml": """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="AppTheme" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="android:statusBarColor">#F4EFE6</item>
        <item name="android:windowBackground">#F4EFE6</item>
    </style>
</resources>
""",
    # 六个账本
    "docs/decision-log.md": """# 决策日志（选品理由证据源 → PPT P1–P2）

> 从选品阶段开始记录，每个决策写清"选了什么/为什么/放弃了什么"。

## 2026-12-03 选品决策

- **决策**：选《归仓》推箱子（Sokoban）作为大作业游戏。
- **依据**：对比 7 个候选（推箱子/平台跳跃/打砖块/俄罗斯方块/扫雷/贪吃蛇/2048），按"关卡设计潜力/埋点爽点潜力/美术表现力/3天可行性/技术风险"五维打分，推箱子 22 分最高。
- **放弃理由**：平台跳跃美术更强但要写物理引擎，3 天风险高；2048 无关卡概念，无法体现重点1。
- **详细打分表**：见工作区根目录 `大作业方案.md` 1.1 节。
""",
    "docs/level-design.md": """# 关卡设计表（重点1 证据源 → PPT P3–P4）

> 每加一关填一行。ID 用间隔编号（L10/L20…），显示序号由 List 位置动态算，插关不改历史数据。

| ID | 显示序号 | 章节/主题 | 机制标签 | 箱/目标 | 最优步数 | 设计意图 | 预期卡点 |
|----|---------|----------|---------|:------:|:-------:|---------|---------|
| L10 | 1 | 入门·空仓 | 直线推 | 1/1 | 3 | 零门槛，第一次归位爽感 | 无 |
| L20 | 2 | 入门·空仓 | 绕行 | 1/1 | 6 | 理解站到箱子另一侧 | 站位错误 |
| L30 | 3 | 入门·空仓 | 夹角 | 1/1 | 8 | 感知不可逆，引出撤销 | 推入死角 |
| L40 | 4 | 入门·空仓 | 双目标 | 2/2 | 12 | 多目标协调起步 | 顺序错误 |
| L50 | 5 | 进阶·满仓 | 死角陷阱 | 2/2 | 14 | 第一次故意失败教学 | 死角 |
| L60 | 6 | 进阶·满仓 | 借箱开路 | 2/2 | 18 | 箱子当钥匙 | 没发现互推 |
| L70 | 7 | 进阶·满仓 | 窄道顺序 | 2/2 | 22 | 顺序依赖 | 堵路 |
| L80 | 8 | 进阶·满仓 | 墙壁回收 | 3/3 | 26 | 综合小考 | 空间想象 |
| L90 | 9 | 挑战·夜仓 | 三箱协同 | 3/3 | 30 | 认知负荷升级 | 目标分配 |
| L100 | 10 | 挑战·夜仓 | 多目标顺序 | 3/3 | 34 | 强顺序依赖 | 死锁 |
| L110 | 11 | 挑战·夜仓 | 迷宫 | 4/4 | 42 | 大型空间规划 | 迷路 |
| L120 | 12 | 挑战·夜仓 | 终章 | 4/4 | 48 | 综合所有机制 | 全面 |

## 插关记录
（暂无。示例：在 L50 与 L60 间插入 L55，填此行。）
""",
    "docs/art-spec.md": """# 美术规范（情感证据源 → PPT P5）

## 情感定位
"安静地整理，然后安心地离开。"关键词：静谧 / 秩序 / 治愈 / 完成感。

## 配色
| 元素 | 色值 | 情感作用 |
|------|------|---------|
| 背景底色 | #F4EFE6 米白纸感 | 安静、留白、杂志感 |
| 主文字 | #2E2A27 墨褐 | 沉静、有质感 |
| 箱子 | #D98352 暖赭橙 | 温暖、视觉焦点 |
| 目标点 | #8FA79B 灰绿 | 冷静的归宿提示 |
| 墙壁 | #C9C0B4 暖灰 | 柔和边界 |
| 玩家 | #3B4A4F 深青灰 | 克制不抢戏 |
| 强调色 | #B5651D 琥珀 | 通关高光 |

## 字体
标题用衬线（宋体/思源宋体），正文用无衬线。对齐极简高级杂志风。

## AI 生图清单（待生成）
启动页插画 / 三章背景 / App 图标 / 通关页 / 星评图标。
""",
    "data/events.csv": """timestamp,event,level_id,params
""",
    "docs/token-ledger.csv": """date,tool,model,task,input_tokens,output_tokens,unit_price,cny,note
2026-12-03,WorkBuddy,Claude,方案设计与答疑文档,0,0,订阅制,0,订阅内不计按量费用；估算见大作业方案.md第5节
""",
    "data/README.md": """# 数据目录说明

- `events.csv`：埋点日志，由 EventLogger 在运行时追加到 App 外部文件目录；此处为表头模板，实机跑完后导出回填。
- 项目内账本与平台账单互相佐证，确保"只记本项目"。
""",
}

for rel, content in FILES.items():
    path = os.path.join(ROOT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="") as f:
        f.write(content)
    print("WROTE", rel)
