# 推送到 Gitee / GitHub（本项目可直接照做）

> 当前状态（2026-12-09 22:0x 实测）：仓库 46 个文件、4 个 tag（v0.1/v0.5/v0.8/v1.0）、工作区 clean、**无远程**、无密钥入库。
> `local.properties`（含本机 SDK 路径）与 `*.apk` 已被 `.gitignore` 排除，推送不会带出去。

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
