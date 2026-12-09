# 推送到 Gitee / GitHub（本项目可直接照做）

> **已完成（2026-12-09 22:58 实测）**：双远程推送成功，各 47 个文件、4 个 tag。
> - GitHub https://github.com/gtrdhuijnccbv/sokoban ｜ Gitee https://gitee.com/yuxinxue/sokoban
> - 远程名 `github` / `gitee`；v1.0 指向 `9146382`（终版冻结，后续改动另起 v1.1，不再前移 tag）
> - 远程已核对：无 `local.properties`、无 `*.apk`、无令牌等密钥。

---

## 0 仓库地址到底在哪拿（没建过库先看这节）

**最快入口**：直接在浏览器地址栏输 `https://gitee.com/projects/new` 或 `https://github.com/new`，比在网站上找按钮快。

### Gitee

1. 登录 gitee.com → 右上角 **「+」→ 新建仓库**。
2. **仓库名称**填 `sokoban`（路径会自动生成，可改成 `guicang-sokoban`）；**是否开源**选「公开」（老师要看，私有也行）。
3. 三个下拉/勾选**全部留空**：不勾「使用 Readme 文件初始化这个仓库」、`.gitignore` 选「无」、许可证选「无」。勾了会和本地历史冲突。
4. 点「创建」。成功后自动跳到仓库首页，页面顶部就显示仓库名。
5. 拿地址：仓库首页右侧橙色 **「克隆/下载」** 按钮 → 弹窗选 **HTTPS** → 点复制。得到：
   ```
   https://gitee.com/<你的账号>/sokoban.git
   ```

### GitHub

1. 登录 github.com → 右上角 **「+」→ New repository**。
2. **Repository name** 填 `sokoban`；**Public / Private** 选一个。
3. 下面三项**都不要动**：不勾「Add a README file」、`.gitignore` 选 `None`、`license` 选 `None`。
4. 点绿色「Create repository」，进入 **Quick setup** 页，默认就是 HTTPS 那一栏，右侧有复制图标，点它即得：
   ```
   https://github.com/<你的账号>/sokoban.git
   ```
5. 若页面已关掉：仓库首页绿色 **「Code」** 按钮 → **Local** → **HTTPS** → 复制。

### 两个地址别搞混

| 类型 | 样子 | 用途 |
|---|---|---|
| 网页地址 | `https://gitee.com/账号/sokoban` | 浏览器里看仓库用 |
| 克隆地址 | `https://gitee.com/账号/sokoban.git` | git 推送用，**要的是这个** |

git 会自动补 `.git`，所以两个都能推；但请直接把**带 `.git` 的那串**发我，避免抄错。

### 怎么确认建对了

用浏览器打开那串地址：应看到一个**空白仓库引导页**（Gitee 显示「仓库为空」、GitHub 显示 Quick setup 命令）。如果能看到 README 内容，说明第 3 步勾错了，需要删库重建（本地已有完整历史，删线上空库零风险）。

### 地址发我时的格式

```
gitee:  https://gitee.com/xxx/sokoban.git
github: https://github.com/xxx/sokoban.git
```
只建一个也行，只发那一行即可。推送时终端会问用户名和密码：**Gitee 密码填私人令牌，GitHub 密码填 PAT**，不要填登录密码（见下一节）。

---

## 1 先建两个空仓库

| 平台 | 操作 |
|---|---|
| Gitee | 新建仓库 → 私有/公开均可 → **不要**勾"初始化 README/.gitignore"（会与本地历史冲突）→ 复制 HTTPS 地址 |
| GitHub | New repository → 同样**不勾** Add README → 复制 HTTPS 地址 |

## 2 配认证（一次即可）

- **Gitee**：设置 → 私人令牌 → 生成（勾 `projects` 权限）→ 推送时用户名填账号，密码填令牌。
- **GitHub**：Settings → Developer settings → Personal access tokens (classic) → 勾 `repo` → 密码处填令牌。
- 令牌只贴进弹出的密码框，**不要写进任何文件**（本项目也不接受令牌入库）。

## 3 一条命令接两个远程

```bash
cd "D:/work Buddy/301/Android/Android-test/Sokoban"

git remote add gitee  https://gitee.com/<你的账号>/sokoban.git
git remote add github https://github.com/<你的账号>/sokoban.git

# 首次推送（main 分支 + 全部 tag）
git push -u gitee  main && git push gitee  --tags
git push -u github main && git push github --tags
```

之后日常只需：

```bash
git add -A && git commit -m "feat(level): ..."
git push gitee main && git push github main
```

## 4 推完怎么自查

```bash
git remote -v                 # 应有两行（gitee / github）
git ls-remote --tags gitee    # 应列出 4 个 tag
```

平台上应能看到：`Sokoban/app`（源码）、`docs/`（SPEC/PLAN/关卡表/优化闭环/证据图）、`data/events.csv`（真实埋点）、`归仓_答辩PPT骨架.pptx`。
**看不到** `local.properties` 与 `*.apk`（这是对的，不是漏传）。

## 5 常见坑

| 现象 | 处理 |
|---|---|
| `rejected (fetch first)` | 仓库建时勾了 README，先 `git pull --rebase <remote> main` 再推 |
| `Authentication failed` | Gitee 用私人令牌、GitHub 用 PAT，不能用登录密码 |
| 中文文件名乱码 | 本地 `git status` 里的八进制转义只是显示问题；平台网页按 UTF-8 正常显示 |
| tag 没上去 | 单独执行 `git push <remote> --tags`，`git push` 默认不带 tag |
| 想换默认分支名 | 本项目用 `main`，平台默认若是 `master`，在仓库设置里改默认分支即可 |
| `could not read Username` | 本机没存凭据（见下节），不是密码错 |

## 6 本机实测：凭据管理器是坏的，每次推送要带令牌

**现象**：`git push` 直接报 `fatal: could not read Username for 'https://github.com'`，但账号在网页上登录正常。

**根因排查（三步定位）**：
1. `cmdkey /list | grep git` —— Windows 凭据管理器里没有任何 `git:https://github.com` 条目，说明从没存过。
2. `git config --list --show-origin | grep credential` —— helper 指向 WorkBuddy 内置 PortableGit 的 `git-credential-manager.exe`。
3. 直接跑该 exe 的 `--version` / `--help` / `get` —— **全部无输出、静默失败**，helper 取不到东西，git 只能回落到终端提示 → 非交互环境报错。

**临时方案（本次采用）**：远程地址临时内嵌令牌推送，推完立刻还原：

```bash
git remote set-url github "https://<用户名>:<PAT>@github.com/xxx/sokoban.git"
git push -u github main && git push github --tags
git remote set-url github https://github.com/xxx/sokoban.git   # 立刻还原
```

Gitee 同理，`<用户名>:<私人令牌>`。**还原后必须 `grep -r "ghp_\|令牌" .git/config` 确认零命中**，令牌不进仓库也不长期留在本地。

**根治方案（以后想免输令牌）**：从 https://git-scm.com/download/win 重装 Git 并勾选 Git Credential Manager，或 `winget install Git.Git`；装好后 `git config --global credential.helper manager`，首次推送弹窗登录一次即可长期记住。

