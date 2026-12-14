# 推送到 GitHub（本机走代理）

本项目远端仓库：`https://github.com/cwq503448212/soybean-platform.git`，分支 `main`。
本机访问 GitHub 必须经过本地代理，因此 git 需要单独配置代理，否则会出现 `SSL_ERROR_SYSCALL` 或连接超时。

## 1. 确认本地代理端口

本机代理由 ShadowsocksR 提供，Windows 系统代理为 `127.0.0.1:1080`（HTTP / SOCKS5 同一端口）。

查询系统代理配置：

```powershell
Get-ItemProperty "HKCU:\Software\Microsoft\Windows\CurrentVersion\Internet Settings" |
    Select-Object ProxyEnable, ProxyServer
```

输出 `ProxyEnable : 1`、`ProxyServer : 127.0.0.1:1080` 即可。

也可以用 curl 验证代理是否真的能访问 GitHub：

```powershell
curl.exe -s -o NUL -w "%{http_code}`n" --max-time 20 -x http://127.0.0.1:1080 https://github.com/
```

返回 `200` 说明代理可用（代理软件没启动时这里会失败，先去启动代理）。

## 2. 给 git 配置代理

只对当前仓库生效（推荐，仓库级配置会写入 `.git/config`）：

```powershell
git -C e:\code\soybean-workspace config http.proxy http://127.0.0.1:1080
```

所有仓库生效（全局配置）：

```powershell
git config --global http.proxy http://127.0.0.1:1080
```

取消代理：

```powershell
git config --unset http.proxy
git config --global --unset http.proxy
```

查看当前生效的代理：

```powershell
git config --get http.proxy
```

> 说明：若 HTTP 代理不稳定，可改用 `socks5h://127.0.0.1:1080`，SOCKS5 由代理解析域名，通常更稳。

## 3. 首次推送（远端已有初始提交时）

GitHub 上新建仓库时勾选了 README / LICENSE，远端会存在一个初始提交，而本地历史与它没有共同祖先，直接 `git push` 会被拒绝（`non-fast-forward`）。正确做法是合并远端历史，**不要**用 `git reset --hard` 强行覆盖。

```powershell
# 1) 确认远端地址
git remote -v

# 2) 拉取远端历史（此时还没有 origin/main 本地引用）
git fetch origin

# 3) 查看远端都有哪些文件，避免合并时误删
git ls-tree -r --name-only origin/main

# 4) 允许合并不相关历史，把远端初始提交合进本地
git merge origin/main --allow-unrelated-histories -m "chore: merge remote initial commit"

# 5) 推送并建立分支跟踪关系
git push -u origin main
```

合并后历史形如：

```
*   a9d7cd2 chore: merge remote initial commit
|\
| * 175e05f Initial commit          <- 远端 GitHub 自动生成
* 7362a73 🎉 init: 初版本           <- 本地首个提交
```

## 4. 日常提交与推送

```powershell
git add -A
git commit -m "feat(web): 新增 xxx 页面"
git push
```

首次 `push -u origin main` 之后分支已建立跟踪，后续直接 `git push` 即可。

## 5. 推送前检查

确认不该入库的内容没有被 `git add` 进去：

```powershell
# 查看将被提交的文件
git status --short

# 确认 node_modules / target / .vite-hooks 等被忽略
git check-ignore -v soybean-admin/node_modules soybean-server/target
```

被忽略的目录见根目录 `.gitignore`：`node_modules/`、`target/`、`dist/`、`.vite-hooks/`、日志、IDE 配置、本地环境覆盖文件等。

## 6. 常见问题

### SSL_ERROR_SYSCALL in connection to github.com:443

代理没配或代理软件没开。先按第 1 步确认端口通，再按第 2 步给 git 配代理。代理在用但偶发报错时，重试一次通常即可。

### Updates were rejected because the remote contains work you do not have

远端有你本地没有的提交（常见于 GitHub 上直接改了文件）。先 `git fetch origin`，再 `git merge origin/main` 解决冲突后推送；**不要**用 `git push -f` 覆盖远端。

### 提示输入用户名密码

本机使用 Windows 凭证管理器（`credential.helper=wincred`）保存 GitHub 凭证。密码处不能填账号密码，需要填 Personal Access Token（GitHub 已不支持密码认证）。

### 仓库迁移目录后推送异常

`.git` 随目录一起移动即可，代理配置在 `.git/config` 里也会保留；若代理端口变了，按第 2 步重新设置。

## 7. 验证推送结果

```powershell
# 本地与远端 main 的提交应一致
git ls-remote origin main
git rev-parse HEAD

# 分支跟踪状态，输出 ## main...origin/main 且无 ahead/behind 即为同步
git status -sb
```
