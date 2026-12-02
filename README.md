<div align="center">

<img src="docs/icon.svg" width="96" height="96" alt="BetterColorOS Icon" />

# BetterColorOS

**面向 ColorOS 16 的聚合优化 Xposed 模块，专注系统与内置应用体验增强。**

![Platform](https://img.shields.io/badge/ColorOS-16.0.2%20%7C%2017.0.0-0078D7?style=flat-square)
![Device](https://img.shields.io/badge/Tested%20on-OnePlus%20Ace%203%20Pro-EB0028?style=flat-square)
![Framework](https://img.shields.io/badge/Xposed-libxposed%20API%20102%20%7C%20LSPosed-4CAF50?style=flat-square)
![Version](https://img.shields.io/badge/Version-26.12.02.2--coloros17-informational?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)

</div>

---

> **关于本 Fork**：本仓库为 [RainView-ovo/better-coloros](https://github.com/RainView-ovo/better-coloros) 的 Fork，由 **猫羽bot** 针对 **ColorOS 17.0.0（Android 17）** 做了适配：逐项核对了各作用域 Hook 目标的类名与方法签名，并移除了在 ColorOS 17 中已被重构、无法继续工作的「锁定桌面卡片」功能。

## 版本兼容性

| 系统版本 | 状态 | 说明 |
| :--- | :--- | :--- |
| ColorOS 16.0.2（Android 16） | 上游支持 | 全部功能（含桌面锁定卡片） |
| ColorOS 17.0.0（Android 17） | 本 Fork 适配 | 已移除桌面锁定卡片，其余功能在类名与方法签名层面核对通过 |

ColorOS 17 中 `com.android.launcher3.popup.PopupContainerWithArrow` 与 `OplusPopupContainerWithArrow` 已被 `ArrowPopup` / `OplusAlertPopup` 取代，桌面长按菜单结构发生变化，因此本 Fork 删除了该功能及其作用域，避免在桌面进程里做无效注入。

## ✨ 功能特性

所有功能均可在模块内按需单独开启，配置实时同步至对应应用。

### 🛠️ 系统限制与权限管理
- **移除链式启动弹窗**：屏蔽应用间跳转时的「XX 想要打开 XX」二次确认弹窗，跳转更流畅。
- **移除读取应用列表权限白名单**：解除系统内置白名单豁免，允许在权限管理中管控全部第三方应用的「读取应用列表」权限。

### ⌨️ 输入法与辅助填充
- **验证码一键全部输入**：点击短信验证码气泡时直接一次性填充完整验证码，告别逐位延迟输入。
- **自定义验证码输入延迟**：若关闭一键输入，可自由调整逐位输入时的字符间隔（支持 `0–5000 ms`，默认 `150 ms`）。
- **隐藏 AI 写作浮标**：隐藏搜狗输入法定制版键盘顶部工具栏中的 AI 写作入口图标，保持工具栏简洁。

### ⚙️ 系统设置与管理
- **默认显示系统应用**：进入「设置 → 应用管理」时默认展示系统应用，无需每次手动切换筛选。
- **显示应用占用大小**：在应用管理列表右侧直接显示每个应用的存储占用大小。
- **停用应用免输密码**：在应用详情页停用应用时跳过锁屏密码验证。
- **软件更新入口控制**：自由控制「设置 → 系统与更新」中软件更新入口的显示方式（默认 / 强制显示 / 强制隐藏）。
- **版本卡片显示控制**：自由控制「设置 → 关于本机」顶部 ColorOS 版本卡片的显示方式（默认 / 强制显示 / 强制隐藏）。

### 🎨 模块集成与外观
- **在系统设置中显示模块入口**：在「设置 → 系统与更新」顶部添加 BetterColorOS 快捷入口，并支持直接在系统设置内嵌打开模块页面。
- **隐藏桌面图标**：隐藏桌面上的模块图标，隐藏后仍可通过系统设置快捷入口或 LSPosed 管理器进入。
- **ColorOS 风格界面**：基于 COUI KMP 构建，支持浅色 / 深色 / 跟随系统主题、全局功能搜索，以及各作用域页面右上角快捷重启（需 Root 权限）。

---

## 📱 环境要求与使用说明

### 运行环境
- **系统与机型**：上游适配 **ColorOS 16.0.2（Android 16）**，实测机型为 **一加 Ace 3 Pro**；本 Fork 额外在 **ColorOS 17.0.0（Android 17） / 一加 Turbo 6（PLU110）** 上逐项核对了 Hook 目标。其他系统版本或机型仍未适配与验证，不保证兼容。
- **框架要求**：设备已获取 Root 权限，并安装支持 `libxposed` API 102 的 Xposed 框架（推荐 **LSPosed**）。

### 推荐勾选的作用域
模块已声明静态作用域，在 LSPosed 中启用模块时建议按需勾选以下作用域：

| 作用域名称 | 包名 | 说明 |
| :--- | :--- | :--- |
| 系统框架 | `system` | 链式启动弹窗移除（修改开关后需重启手机生效） |
| 设置 | `com.android.settings` | 应用管理、停用免密、更新入口、版本卡片及设置内嵌入口 |
| 密码本 | `com.coloros.codebook` | 短信验证码一键填充与自定义输入延迟 |
| 权限管理 | `com.oplus.securitypermission` | 读取应用列表权限白名单移除 |
| 搜狗输入法定制版 | `com.sohu.inputmethod.sogouoem` | 隐藏键盘顶部 AI 写作浮标 |

### 三步安装与激活
1. **安装模块**：下载并安装 BetterColorOS APK。
2. **启用作用域**：打开 LSPosed 管理器，启用 BetterColorOS 并勾选你需要优化的应用作用域。
3. **配置并重启**：打开 BetterColorOS 开启所需功能开关，随后强行停止并重启对应的作用域应用即可生效（各作用域页面右上角提供快捷重启按钮；「系统框架」需重启设备）。

---

## 🤖 开发背景与维护说明

> **请在使用或反馈前阅读本节说明：**

- **AI 辅助开发声明**：本项目由作者通过 **AI Vibe Coding** 辅助开发完成，个人编码经验有限，主要负责需求设计、功能规划与真机实测验证。
- **反馈与建议（Issue）**：受限于个人精力与技术能力，**不保证所有反馈都能得到修复或及时回复**（尤其是非适配机型/系统版本的问题）。Issue 主要用于记录已知兼容情况与收集功能灵感，反馈问题时建议附上以下信息以便参考或借助 AI 尝试排查：
  1. **机型与 ColorOS 具体版本号**（例如：ColorOS 16.0.2.xxx）
  2. **LSPosed 版本及对应的模块日志**
  3. **详细的复现步骤**（最好能附带截图或录屏）
- **关于贡献**：本项目为个人自用与分享性质，受限于精力与技术栈，暂不接受外部 Pull Request。如需自定义功能，欢迎直接 Fork 修改使用。

---

## ⚠️ 风险提示与免责声明

- 本模块涉及对系统框架（`system`）及系统核心内置应用的 Hook 修改，**使用前请务必备份重要数据**。
- 因系统版本差异、第三方模块冲突或不当操作导致的系统异常、卡开机或数据丢失，作者不承担任何责任。
- **救砖思路**：若启用模块后出现无法开机或系统桌面持续崩溃，可通过以下方式恢复：
  - **LSPosed 安全模式**：在开机过程中按住音量键或通过 LSPosed 支持的快捷键触发禁用模块。
  - **ADB / Recovery**：连接电脑使用 ADB 或进入自定义 Recovery（如 TWRP）禁用或卸载 BetterColorOS / LSPosed 模块后重启设备。

---

## 🙏 致谢与开源协议

### 开源致谢
本项目基于以下优秀的开源项目构建：
- [libxposed API](https://github.com/libxposed/api) & [libxposed Service](https://github.com/libxposed/service) — 现代 Xposed API 标准接口与远程配置服务（Apache-2.0）
- [DexKit](https://github.com/LuckyPray/DexKit) — 高性能运行时 DEX 字节码检索库（LGPL-3.0 / Apache-2.0）
- [COUI KMP](https://github.com/suqi8/coui) — ColorOS 风格 Compose Multiplatform 组件库（Apache-2.0）
- [Jetpack Compose](https://developer.android.com/jetpack/compose) & AndroidX — 现代化 Android UI 工具包（Apache-2.0）

### 开源协议
本项目采用 [MIT License](LICENSE) 开源。
