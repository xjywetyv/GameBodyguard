# 游戏保镖（GameBodyguard）

> 基于 Shizuku（UID 2000 / shell）的 Android 游戏场景后台治理、显示帧率稳态与悬浮娱乐辅助工具。

| 项目 | 值 |
|---|---|
| 代号 | GameBodyguard |
| 中文名 | 游戏保镖 |
| 文档版本 | v0.1（立项与标准规划） |
| 目标平台 | Android 8.0+（API 26），重点适配 MIUI / HyperOS |
| 主语言 | Kotlin、Java、C++ |
| 特权通道 | Shizuku API v13+（ADB shell，UID 2000；Root 模式 UID 0 可选兼容） |
| 分发方式 | GitHub Releases 源码公开构建（GB-NC-1.0，禁止商用；首版不依赖应用商店） |
| 文档状态 | 规划定稿，待 M0 立项评审 |

---

## 目录

1. [项目定位与边界](#1-项目定位与边界)
2. [头脑风暴：需求发散与收敛](#2-头脑风暴需求发散与收敛)
3. [Shizuku UID 2000 能力矩阵与可行性结论](#3-shizuku-uid-2000-能力矩阵与可行性结论)
4. [权限体系与 MIUI / HyperOS 适配](#4-权限体系与-miui--hyperos-适配)
5. [系统架构设计](#5-系统架构设计)
6. [模块划分与目录规范](#6-模块划分与目录规范)
7. [核心机制与接口约定](#7-核心机制与接口约定)
8. [开源项目调研与借鉴结论](#8-开源项目调研与借鉴结论)
9. [开发路线图与里程碑验收](#9-开发路线图与里程碑验收)
10. [测试策略与质量门禁](#10-测试策略与质量门禁)
11. [安全、合规与风险兜底](#11-安全合规与风险兜底)
12. [默认决策与术语表](#12-默认决策与术语表)
13. [参考资料](#13-参考资料)
14. [用户行为准则与免责声明（APK 内置样本）](#14-用户行为准则与免责声明apk-内置样本)
15. [许可协议（GB-NC-1.0）](#15-许可协议gb-nc-10)
16. [UI 源码与空壳 APK](#16-ui-源码与空壳-apk)

---

## 1. 项目定位与边界

### 1.1 一句话定位

进入游戏时，以用户可审计、可一键回滚的方式冻结无关后台、锁定显示刷新率并实时监测帧率；游戏外提供悬浮音乐控制与轻量娱乐面板。

### 1.2 设计目标

| 维度 | 目标 |
|---|---|
| 帧率稳态 | 降低后台 CPU/RAM 争抢与通知打断，减少游戏过程中的掉帧与卡顿尖峰 |
| 可控性 | 所有冻结/限速动作均有快照记录，退出游戏或点击「一键恢复」后回到原始状态 |
| 最小权限 | 仅使用 Shizuku 的 shell（UID 2000）能力，不要求 Root、不修改系统分区 |
| 低侵入 | 常驻监测自身 CPU < 1%、内存 < 30 MB，悬浮窗可随时关闭 |
| 机型适配 | 优先覆盖小米 / Redmi 的 MIUI 与 HyperOS，提供通用降级路径 |

### 1.3 明确不做（合规红线）

- 不修改、重打包、注入任何第三方游戏 APK，不读写游戏私有数据目录。
- 不绕过反作弊、不伪造设备身份、不修改游戏配置文件。
- 不禁用温控、不强行拉高 CPU/GPU 频率、不刷写内核或系统分区；性能调度只使用 shell 身份下可验证的官方接口，并设温度护栏。
- 不内置在线音源抓取或破解音源；音乐能力只通过系统 `MediaSession` 控制已安装的播放器。
- 不承诺「帧率翻倍」或「固定帧率」——UID 2000 无法强制改变游戏引擎自身的渲染上限。

### 1.4 能力边界说明

Shizuku 提供的是 **ADB shell（UID 2000）** 身份，而非 Root（UID 0）。其权限由 Android 授予 Shell 的 Android 权限、Linux capability、SELinux 策略与 ROM 定制共同决定，且随系统版本变化。[^shizuku-api]

因此「游戏保镖」的帧率收益来自三层可验证手段的组合：

1. **后台减负**：停止/冻结非必要进程，减少调度争抢与后台唤醒。
2. **显示侧锁刷新率**：通过 `Settings.System.MIN_REFRESH_RATE / PEAK_REFRESH_RATE` 将屏幕固定在目标刷新率，减少 LTPO 动态升降频带来的抖动。
3. **帧率可观测**：以 `dumpsys SurfaceFlinger --timestats` 与 C++ 帧时间统计给出真实 FPS / P95 帧耗时 / 掉帧率，让用户用数据判断方案是否有效。

> Android 14+ 上，直接调用 SurfaceFlinger 的 composer 级接口受签名权限限制，已不可用于普通 shell 应用；刷新率控制须回退到系统 Settings 行，并支持按机型探测与回滚。[^catsmoker][^multi-refresh]

---

## 2. 头脑风暴：需求发散与收敛

### 2.1 用户旅程拆解

| 阶段 | 用户动作 | 系统应完成 | 失败兜底 |
|---|---|---|---|
| 首次安装 | 打开应用 | 权限自检、Shizuku 引导、加载受保护名单、建立默认方案 | 无 Shizuku 时仍可浏览与配置，执行功能置灰并给出引导 |
| 游戏前 | 选择游戏并点「开启保护」 | 采集当前状态快照 → 冻结选定后台 → 锁刷新率 → 启动 HUD | 任一步失败即按逆序回滚已执行步骤 |
| 游戏中 | 游戏运行 | 悬浮 HUD 显示 FPS / 帧耗时 / 冻结数量；音乐控制条可切歌、调音量 | 悬浮窗被系统收起时提示重新授权，不影响游戏进程 |
| 游戏后 | 退出游戏 | 自动解冻、恢复刷新率、清除临时策略、写执行报告 | 进程被强杀时由启动自检读取持久化快照完成恢复 |
| 异常时 | 误冻关键应用 | 「一键恢复全部」+ 离线 ADB 恢复命令卡片 | 提供系统安全模式与恢复说明 |

### 2.2 功能池（共 24 项，按优先级收敛）

| 编号 | 优先级 | 功能 | 说明 | 实现方式 |
|---|---|---|---|---|
| F01 | P0 | Shizuku 状态诊断 | 服务状态、授权状态、UID、版本、UserService 绑定结果 | `Shizuku.getUid()` + 绑定探针 |
| F02 | P0 | 应用清单与保护名单 | 区分用户应用、系统应用、受保护应用，支持搜索与分组 | `PackageManager` + 硬保护规则 |
| F03 | P0 | Kill（强行停止） | 结束后台进程，不改变包启用状态 | `ActivityManager.forceStopPackage` |
| F04 | P0 | 冻结 / 解冻 | 停用非必要应用并支持精确还原 | `IPackageManager.setApplicationEnabledSetting` |
| F05 | P0 | 快照与一键恢复 | 操作前记录原状态，支持批量回滚 | Room 持久化 + 事务执行器 |
| F06 | P0 | 权限解析与引导 | 自启动、MIUI 后台豁免、悬浮窗、通知权限自检与跳转 | 组件探测 + 显式 Intent（见 §4） |
| F07 | P0 | 游戏悬浮菜单 | 在任意游戏上层显示可折叠菜单：一键恢复、冻结开关、性能档位、锁帧、音乐、退出保护 | `SYSTEM_ALERT_WINDOW` + 拖拽吸附 |
| F08 | P0 | 常驻后台通知 | 明确提示「游戏保镖正在后台运行」，点击可展开菜单或一键恢复，让后台状态可感知 | 前台服务 + 常驻通知 |
| F09 | P1 | 游戏方案（Profile） | 按游戏绑定「冻结清单 + 性能档位 + 目标刷新率 + HUD 开关」 | Room + 前台游戏检测 |
| F10 | P1 | 自动触发与回滚 | 检测目标游戏进入前台时执行方案，离开时自动恢复 | 前台服务 + `UsageStats` 事件 |
| F11 | P1 | 刷新率锁定 | 锁定 `min/peak/default refresh rate`，退出恢复原值 | `Settings.System` via UserService |
| F12 | P1 | FPS 实时监测 | 悬浮显示当前 FPS、P95 帧耗时、掉帧率 | `dumpsys SurfaceFlinger --timestats` + C++ 统计 |
| F13 | P1 | 悬浮窗音乐控制 | 播放/暂停、上下曲、进度、音量、封面与歌名 | `MediaSessionManager` + `MediaController` |
| F14 | P1 | 性能调度 | 固定性能模式、ART 预编译、缓存进程调度，含温度护栏与回滚 | `cmd power` / `cmd package` / `device_config` |
| F15 | P2 | AppOps 后台约束 | 限制选定应用的后台启动、关联唤醒、自启（不冻结） | `IAppOpsService` via Binder |
| F16 | P2 | 规则引擎 | 内存阈值、后台时长、锁屏触发、冷却防抖 | 纯函数规则评估 + 调度器 |
| F17 | P2 | 悬浮歌词 | 读取当前媒体歌词或本地 LRC 悬浮显示，附带轻量频谱条 | MediaMetadata / 本地 LRC + C++ FFT |
| F18 | P2 | 执行报告 | 记录释放内存、冻结数量、FPS 前后对比、调度变更 | Room + 文本导出 |
| F19 | P2 | 缓存进程上限调度 | 调整系统缓存进程上限与原生冻结器开关，备份原值 | `device_config` / `settings global` |
| F20 | P2 | 温度与功耗只读监测 | 读取电池温度、温控状态、CPU 占用，用于护栏与展示 | `/sys/class/thermal`、`dumpsys` |
| F21 | P2 | 游戏勿扰 | 游戏期间静默通知弹窗与横幅，退出自动恢复 | `NotificationManager` Zen Mode |
| F22 | P3 | 音频焦点联动 | 游戏启动时可选降低后台音乐音量或暂停，退出恢复 | `AudioManager` + MediaSession |
| F23 | P3 | 快捷磁贴（QS Tile） | 一键开关保护、一键恢复、性能档位切换 | `TileService` |
| F24 | P3 | 自动化广播接口 | 供 Tasker / MacroDroid 拉起方案与恢复 | 签名权限广播 |

### 2.3 后台治理手段对比（关键决策）

| 手段 | 进程是否可运行 | 是否从启动器消失 | 可否后台唤醒 | 可逆性 | 适用场景 | 风险 |
|---|---|---|---|---|---|---|
| `forceStopPackage` | 否（直到再次启动） | 否 | 可以 | 天然可逆 | 临时清理进程 | 易被闹钟/推送重新拉起 |
| `pm disable-user` | 否 | 是 | 否 | `pm enable` 可逆 | 游戏时冻结非必要应用 | 误冻系统或支付类应用会导致功能异常 |
| `pm suspend`（API 24+） | **后台仍可运行** | 图标变灰 | 可以 | `pm unsuspend` 可逆 | 仅限制用户交互 | 不能作为「冻结后台」手段 |
| `am freeze <pid>` | 临时冻结指定进程 | 否 | 由系统解冻 | 系统生命周期自动解除 | 单进程短时压制 | 不稳定，非长期策略 |
| AppOps 限制 | 受限 | 否 | 可精细控制 | 可恢复 | 保留应用但限制自启/关联唤醒 | 各 ROM 对 op 支持不同 |

**结论**：主冻结策略采用 `pm disable-user`（Shizuku ADB 模式支持[^hail]），辅以 `forceStopPackage` 立即释放内存；`suspend` 仅用于「只隐藏不阻断」的次要模式，不作为后台治理主力；AppOps 作为温和降级手段。

### 2.4 悬浮窗形态收敛（游戏上层菜单）

悬浮窗核心定位是**在每个游戏之上显示本软件的快捷菜单**，而不是常驻遮挡画面。

```mermaid
flowchart TB
    O["悬浮球 / 迷你条<br/>FPS · 冻结数 · 档位"] -->|"点击展开"| M["游戏悬浮菜单"]
    M --> M1["一键恢复全部"]
    M --> M2["冻结 / 解冻快捷开关"]
    M --> M3["性能档位：均衡 / 性能"]
    M --> M4["刷新率切换"]
    M --> M5["音乐控制 + 歌词开关"]
    M --> M6["勿扰 / 静音 / 隐藏浮窗"]
    M --> M7["退出保护并关闭菜单"]
```

| 形态 | 内容 | 默认 | 交互 |
|---|---|---|---|
| 迷你条 | 当前 FPS + 冻结数量 + 当前性能档位 | 开启 | 可拖拽、贴边吸附、半透明、不拦截游戏触控 |
| 悬浮球 | 极简圆形入口，仅显示 FPS | 游戏态可选 | 点击呼出游戏悬浮菜单 |
| 游戏悬浮菜单 | 上表 F07 的全部快捷入口 | 点击展开 | 展开态 3 s 无操作自动收起，避免遮挡 |
| 音乐控制条 | 封面、歌名、上一曲/播放/下一曲、音量 | 开启 | 与迷你条合并或独立 |
| 歌词浮层 | 单行/双行歌词 + 轻量频谱 | 关闭 | 仅媒体提供歌词或本地 LRC 时启用 |

> 悬浮窗仅自身控件区域接收触摸，其余区域透传至游戏；需避开挖孔、状态栏与手势导航区；游戏中默认折叠以最小化 GPU 合成开销。

### 2.5 性能调度设计（F14 / F19 / F20）

UID 2000 无法直接写 `/sys/devices/system/cpu/*/cpufreq/*`、GPU devfreq、ZRAM 或 `/proc/sys/vm/*`，这些节点属主为 root 且受 SELinux 限制。因此性能调度**只使用 shell 身份下真实可用且有官方依据的接口**，并逐项做写入—读回探针，将结果分为「可用 / 可读回 / 写入失败 / 不支持」四态展示。[^axmanager]

| 调度项 | 接口 | 作用 | 回滚方式 | 风险与护栏 |
|---|---|---|---|---|
| 固定性能模式 | `cmd power set-fixed-performance-mode-enabled true/false` | 系统级性能偏好，减少调度犹豫 | 记录原值并写回 `false` | 发热与耗电增加；温度超阈值自动退出 |
| ART 预编译 | `cmd package compile -m speed-profile -f <game>` | 游戏启动前预编译热点代码，减少运行时 JIT 抖动 | 无需回滚，仅缓存产物 | 首次执行耗时；仅对目标游戏执行 |
| 缓存进程上限 | `device_config put activity_manager max_cached_processes <n>` | 压缩后台缓存数量，降低内存压力 | `device_config get` 读回原值并恢复 | 过大影响多任务；默认不启用 |
| 系统原生冻结器 | `settings put global cached_apps_freezer enabled/disabled` | 启用/关闭系统自带缓存应用冻结 | 记录原键值并还原或 `delete` | 依内核 cgroup v2 支持，逐机探测 |
| 待机桶约束 | `am set-standby-bucket <pkg> <bucket>` | 对非白名单应用收紧后台调度 | 记录原 bucket 并恢复 | 仅按方案白名单执行 |
| 温度监测 | `/sys/class/thermal/*`、`dumpsys thermalservice` | 只读采样，用于触发性能模式退让 | 只读无需回滚 | 高温时强制回到均衡档并提示用户 |

**温度护栏状态机**：

```mermaid
stateDiagram-v2
    [*] --> BALANCED
    BALANCED --> PERFORMANCE: 用户选择性能档 / 游戏方案触发
    PERFORMANCE --> BALANCED: 电池温度 >= 42°C 持续 30s
    PERFORMANCE --> BALANCED: 游戏退出 / 用户点一键恢复
    BALANCED --> DEGRADED: 探针显示接口不可用
    DEGRADED --> BALANCED: 用户切换机型覆盖配置
```

> 性能调度绝不调用温控覆盖或频率强行拉高接口；默认档位为「均衡」，性能档为显式手动或方案选择，并在界面上披露发热与耗电代价。

---

## 3. Shizuku UID 2000 能力矩阵与可行性结论

### 3.1 特权通道工作原理

```mermaid
flowchart LR
    A["游戏保镖 App<br/>普通 UID"] -->|"1. 绑定 Binder / 申请授权"| B["Shizuku 服务进程<br/>app_process 启动"]
    B -->|"2. transactRemote 转发"| C["system_server<br/>PackageManager / ActivityManager<br/>AppOps / Settings"]
    B -->|"3. UserService<br/>UID 2000"| D["特权 UserService<br/>Java + JNI 自定义逻辑"]
    D -->|"4. Binder / 本地调用"| C
    D -->|"5. 只读系统状态"| E["/proc · /sys · dumpsys"]
```

两种调用方式的分工：

| 方式 | 机制 | 优点 | 限制 | 本项目用途 |
|---|---|---|---|---|
| 远程 Binder 调用 | `ShizukuBinderWrapper` 包装系统服务 Binder | 接入简单、延迟低 | 仅能发起 Binder 调用；隐藏 API 需绕过限制 | 单项包管理、Settings 读写、AppOps |
| UserService | Shizuku 以 shell 身份加载本应用的 Java/JNI 类 | 可执行自定义 Java + JNI，不受隐藏 API 限制，适合长连接与批量操作 | 非标准 Android 进程，`Context.registerReceiver` / `getContentResolver` 等不可用 | 核心执行器、快照事务、状态采样 |

### 3.2 UID 2000 可以做 / 不能做

| 类别 | 可以做（shell 权限内） | 不能做（超出 shell 权限） |
|---|---|---|
| 包管理 | 查询安装包、停用/启用用户与系统应用、卸载当前用户预装应用、清除缓存 | 修改系统分区、永久移除系统镜像内 APK |
| 进程 | 查询进程列表与内存、`forceStopPackage`、`am freeze`（受系统支持） | 读取其他应用 `/data/user/0/<package>` 私有数据 |
| 显示 | 读写 `Settings.System` 刷新率相关键值、读取显示配置 | Android 14+ 直接调用 SurfaceFlinger composer 特权接口（签名权限） |
| 性能调度 | `cmd power` 固定性能模式、`cmd package compile`、`device_config`、`settings global` 缓存冻结开关、`am set-standby-bucket` | 写 `/sys/devices/system/cpu/*/cpufreq/*`、`/sys/class/kgsl` 等 GPU devfreq、`/proc/sys/vm/swappiness`、ZRAM 大小、`/oom_score_adj` |
| 权限 | 通过 `IAppOpsService` 调整 AppOps、授予/撤销运行时权限 | 获取 Root 才能持有的 capability 与 SELinux 豁免 |
| 观测 | `dumpsys SurfaceFlinger --timestats`、`dumpsys thermalservice`、`dumpsys activity`、`ps`、`/proc/*` 与 `/sys/class/thermal/*` 只读 | 绕过或关闭内核温控、修改 GPU 驱动频率、关闭安全启动校验 |
| 持久化 | 仅会话级：非 Root 设备重启后 Shizuku 需重新启动 | 开机免重启自启（除非 Root/Sui 或可信 WLAN 自动启动） |

### 3.3 UserService 工程约束（必须遵守）

来源于官方 API 指南与社区实践[^sth-key]：

| 约束 | 规则 | 原因 |
|---|---|---|
| 身份校验 | 绑定成功后必须校验 `Shizuku.getUid() == 2000`（或显式允许的 0） | 避免以错误身份执行特权操作 |
| `tag` | 使用稳定字符串常量，禁止用类名 | R8 混淆会重命名类名，导致服务不一致 |
| `version` | 每次 AIDL 接口变更递增 | 否则可能连上旧进程并触发 `TransactionTooLargeException` |
| `daemon` | 保持默认 `true` | 应用进程被杀后特权执行器仍可完成回滚 |
| 生命周期结束 | 实现 destroy transaction `16777115`，清理后 `System.exit()` | `unbindUserService` 不会自动杀死远端进程 |
| R8 规则 | keep UserService 类与 AIDL 接口 | 反射按字符串类名加载 |
| 调试标志 | `debuggable(BuildConfig.DEBUG)`，正式包必须为 false | 正式包开启会导致 `app_process` 等待 JDWP 而绑定超时 |
| Binder 就绪 | 先等 `awaitServiceReady`，再调用绑定 | `pingBinder()` 成功不代表 SDK 内部 service 已初始化 |
| 绑定失败分类 | 仅超时重试；UID 不符、异常直接判失败 | 确定性失败重试只会掩盖真实原因 |
| `Context` 限制 | 不在 UserService 中使用广播注册、ContentResolver 等 | 该进程不是合法 Android 应用进程 |

---

## 4. 权限解析与 MIUI / HyperOS 适配

### 4.1 四项核心权限解析

游戏保镖能否「真的在后台挂着并在游戏上显示菜单」，取决于以下四项权限共同成立，缺一项都会造成可感知的功能降级。

```mermaid
flowchart LR
    P1["自启动<br/>能被拉起"] --> P2["后台豁免<br/>拉起后不被杀"]
    P2 --> P3["前台服务 + 通知<br/>后台可见可感知"]
    P3 --> P4["悬浮窗<br/>游戏上层菜单"]
    S["Shizuku UID 2000<br/>特权执行通道"] -.-> P2
    S -.-> P4
```

| 权限 | 用户语义 | 系统层作用 | 不授权的后果 | 检测方式 |
|---|---|---|---|---|
| **自启动** | 在后台运行 | 允许系统或关联启动在开机、应用更新、进程被回收后重新拉起本应用；是「后台常驻」的起点 | 手机重启后守护服务不恢复，自动触发与快照自愈失效；手动打开 App 仍可使用全部功能 | 无公开 API，提供引导页 + 用户确认标记，并在下次启动做存活探测 |
| **后台豁免**（MIUI 专属） | 同上，但由 MIUI / HyperOS 单独管控 | 比标准「忽略电池优化」更严：包含省电策略「无限制」、后台弹出界面、关联启动、最近任务卡片锁定；决定进程被拉起后能否持续存活不被冻结或清理 | 游戏切出几分钟后守护服务被杀，冻结策略无法自动回滚，悬浮菜单消失；MIUI 上「忽略电池优化」不等于「无限制」 | `PowerManager.isIgnoringBatteryOptimizations()` 可检标准项；MIUI 专属项无公开 API，采用图文核对 + 用户确认 |
| **悬浮窗** | 在每个游戏上面显示我们软件菜单功能 | `SYSTEM_ALERT_WINDOW`，创建 `TYPE_APPLICATION_OVERLAY` 窗口，把 F07 游戏悬浮菜单覆盖在游戏画面之上 | 无法在游戏内呼出菜单；FPS HUD、音乐条、歌词浮层全部不可用；其余后台治理与性能调度不受影响 | `Settings.canDrawOverlays()`（API 23+） |
| **通知权限** | 提示用户「我在后台挂着」 | `POST_NOTIFICATIONS`（API 33+ 运行时申请），支撑前台服务常驻通知，主动告知用户后台守护状态并提供一键恢复入口；是 Android 对前台服务的合规要求 | 前台服务无法正常显示常驻通知，系统可能限制后台运行；用户无法从通知栏感知守护状态，违反「可感知」设计原则 | `NotificationManagerCompat.areNotificationsEnabled()` |

**四项权限的关系说明**：

- **自启动 vs 后台豁免**：自启动决定「能不能被系统拉起来」，后台豁免决定「拉起来之后能不能一直活着」。在 MIUI / HyperOS 上两者是两道独立开关，必须同时打开。
- **悬浮窗 ≠ 通知**：通知用于常驻告知「后台正在运行」，悬浮窗用于游戏画面上呈现操作菜单；通知不可代替悬浮窗，悬浮窗也不可代替前台服务通知。
- **Shizuku 授权与四项权限正交**：Shizuku 提供 UID 2000 的执行能力，四项权限提供进程存活与界面呈现能力；特权通道就绪但权限缺失时，功能按上表逐项降级，不崩溃、不静默失败。

### 4.2 AndroidManifest 权限清单

| 权限 | 级别 | 用途 | 缺失影响 |
|---|---|---|---|
| `moe.shizuku.manager.permission.API_V23` | 普通（Shizuku 自定义） | 调用 Shizuku API | 无法连接特权通道 |
| `SYSTEM_ALERT_WINDOW` | 特殊 | 游戏悬浮菜单、HUD、音乐条、歌词 | 悬浮功能不可用 |
| `POST_NOTIFICATIONS`（API 33+） | 运行时 | 前台服务常驻通知，提示后台运行中 | 前台服务无法合规常驻 |
| `FOREGROUND_SERVICE` | 普通 | 游戏会话守护服务 | 后台检测与自动恢复失效 |
| `FOREGROUND_SERVICE_SPECIAL_USE` | 普通（API 34+） | 声明守护服务类型 | 目标 34+ 启动前台服务抛异常 |
| `RECEIVE_BOOT_COMPLETED` | 普通 | 开机自检快照并恢复 | 重启后冻结状态无法自动回滚 |
| `PACKAGE_USAGE_STATS` | 特殊（用户手动授予） | 检测前台游戏包 | 自动触发失效，可降级为手动模式 |
| `ACCESS_NETWORK_STATE` | 普通 | 诊断信息（可选） | 无影响 |
| `INTERNET` | 普通 | 仅用于开源检查更新（可选） | 无影响 |

`ShizukuProvider` 声明（固定写法）：

```xml
<uses-permission android:name="moe.shizuku.manager.permission.API_V23" />

<provider
    android:name="rikka.shizuku.ShizukuProvider"
    android:authorities="${applicationId}.shizuku"
    android:multiprocess="false"
    android:enabled="true"
    android:exported="true"
    android:permission="android.permission.INTERACT_ACROSS_USERS_FULL" />
```

> 不使用 `WRITE_SECURE_SETTINGS`、`READ_LOGS`、`ACCESSIBILITY_SERVICE` 作为常规依赖；仅当特定 ROM 的刷新率探测确需时，在用户显式确认后按最小范围申请。

### 4.3 权限跳转引导表

所有跳转前先做 `PackageManager.queryIntentActivities` / `getComponentName` 存在性探测，失败则回退到应用详情页或图文说明。

| 目标 | Intent / Component | 备注 |
|---|---|---|
| 忽略电池优化 | `Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`，data = `package:<自身包名>` | 标准 API，不可代为自动授予 |
| MIUI 自启动管理 | `ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")` | 社区已验证的 MIUI 入口[^skip] |
| 悬浮窗授权 | `Settings.ACTION_MANAGE_OVERLAY_PERMISSION`，data = `package:<自身包名>` | API 23+ |
| 通知权限 | `Settings.ACTION_APP_NOTIFICATION_SETTINGS`，extra `EXTRA_APP_PACKAGE` | API 26+，引导开启常驻通知 |
| 使用统计 | `Settings.ACTION_USAGE_ACCESS_SETTINGS` | 用于前台游戏检测 |
| 应用详情 | `Settings.ACTION_APPLICATION_DETAILS_SETTINGS` | 通用兜底 |

**MIUI / HyperOS 后台豁免核对清单**（应用内图文引导逐项确认）：

1. 设置 → 应用设置 → 应用管理 → 游戏保镖 → 省电策略 → **无限制**。
2. 同页 → 自启动 → **开启**。
3. 同页 → 其他权限 → **后台弹出界面**、**显示悬浮窗**、**锁屏显示** → 允许。
4. 最近任务界面长按游戏保镖卡片 → **锁定**。

> MIUI「省电策略无限制」与「后台弹出界面」无稳定公开 Intent，采用图文指引 + 应用详情页跳转，并在权限页展示自检结果；不伪造已授权状态。

---

## 5. 系统架构设计

### 5.1 分层架构

```mermaid
flowchart TB
    subgraph UI["表现层 · Kotlin / Jetpack Compose"]
        U1["权限自检与引导"]
        U2["应用清单 / 方案管理"]
        U3["悬浮窗 HUD · 音乐条"]
        U4["执行报告与诊断"]
    end

    subgraph APP["应用层 · Kotlin"]
        A1["GameSessionCoordinator<br/>游戏会话状态机"]
        A2["SnapshotRepository<br/>快照与回滚事务"]
        A3["RuleEngine<br/>纯函数规则评估"]
        A4["GuardForegroundService<br/>前台守护 + 常驻通知"]
        A5["PerformanceScheduler<br/>性能档位 · 温度护栏"]
    end

    subgraph PRIV["特权层 · Java / Kotlin + AIDL"]
        P1["PrivilegedUserService<br/>UID 2000"]
        P2["PackageOpsBridge<br/>disable / enable / forceStop"]
        P3["DisplayOpsBridge<br/>refresh rate 读写"]
        P4["AppOpsBridge"]
        P5["DiagnosticsBridge<br/>dumpsys / proc / thermal"]
        P6["PerfOpsBridge<br/>cmd power · compile · device_config"]
    end

    subgraph NATIVE["原生层 · C++ / JNI"]
        N1["libguard-native.so<br/>帧时间环形缓冲 · P95/P99"]
        N2["系统采样<br/>/proc/stat · /proc/meminfo"]
        N3["音频频谱 DSP（可选）"]
    end

    subgraph DATA["数据层"]
        D1[(Room<br/>方案 · 快照 · 规则 · 报告)]
        D2[(DataStore<br/>设置与权限确认态)]
    end

    UI --> APP
    APP --> PRIV
    PRIV --> NATIVE
    APP --> DATA
    PRIV -->|"Binder / shell 身份"| SYS["Android system_server"]
```

### 5.2 语言职责分配

| 语言 | 职责范围 | 理由 |
|---|---|---|
| Kotlin | Compose UI、用例编排、状态机、Room、DataStore、前台服务、悬浮窗、MediaSession 控制 | 现代 Android 官方首选，表达力强，与 Jetpack 生态一致 |
| Java | `PrivilegedUserService` AIDL Stub、系统服务 Binder 封装、隐藏 API 桥接 | Shizuku UserService 与 AIDL 示例以 Java 为主，便于对照 AOSP 隐藏接口签名 |
| C++ | JNI 原生库：帧时间滑动窗口统计（P95/P99/掉帧率）、`/proc` 采样解析、可选音频 FFT | 高频采样与数值计算低开销、无 GC 抖动，避免影响被测游戏帧率 |

### 5.3 游戏会话状态机

```mermaid
stateDiagram-v2
    [*] --> IDLE
    IDLE --> PREPARING: 目标游戏进入前台 / 手动开启
    PREPARING --> ACTIVE: 快照成功 + 冻结完成 + 刷新率锁定
    PREPARING --> RESTORING: 任一步失败
    ACTIVE --> MONITORING: 启动 HUD 与帧率采样
    MONITORING --> RESTORING: 游戏离开前台 / 用户点恢复
    RESTORING --> IDLE: 全部回滚成功
    RESTORING --> DEGRADED: 回滚失败，保留快照并告警
    DEGRADED --> RESTORING: 用户重试 / 开机自检
    IDLE --> DEGRADED: 检测到未完成的持久化快照
```

### 5.4 执行事务与幂等规则

1. **先快照，后执行**：冻结、AppOps、刷新率变更前先写入 `Snapshot` 表，状态标记为 `PENDING`。
2. **按序执行，逆序回滚**：`freeze → forceStop → lockRefreshRate → startHud`，任一步失败按反方向恢复已完成步骤。
3. **幂等**：同一包重复冻结/解冻结果一致；刷新率变更记录原始 `min/peak/default` 值（含 `null` 与「键不存在」的区分）。
4. **冷却防抖**：全局执行冷却默认 5 s，同一包 30 s 内不重复操作；前台游戏切换事件去抖 2 s。
5. **崩溃自愈**：`Application.onCreate` 与 `BOOT_COMPLETED` 检查未完成快照并触发恢复。

---

## 6. 模块划分与目录规范

```text
GameBodyguard/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/libs.versions.toml
├── app/                          # 壳模块：Application、MainActivity、导航、权限引导
│   └── src/main/assets/
│       └── LEGAL_NOTICES.md      # APK 内置用户行为准则与免责声明（见 §14）
├── core-common/                  # Result 封装、纯函数工具、日志、常量
├── core-database/                # Room Entity / DAO / Migration
├── core-privileged/              # Java: AIDL、UserService、Binder 桥接
├── core-native/                  # C++: CMakeLists.txt + JNI + 统计单元测试
├── feature-guard/                # 受保护名单、冻结策略、快照事务、规则引擎
├── feature-display/              # 刷新率控制、FPS 观测、帧时间统计
├── feature-overlay/              # 悬浮窗 HUD、音乐控制、歌词、拖拽吸附
├── docs/
│   ├── adr/                      # 架构决策记录
│   ├── permissions.md            # 各 ROM 权限引导图与文案
│   └── recovery.md               # 误冻恢复与 ADB 应急命令
├── .github/workflows/            # CI：单测、Lint、构建与 Release 签名
├── CHANGELOG.md
├── LICENSE
└── README.md
```

### 6.1 构建基线（默认决策）

| 项 | 值 |
|---|---|
| JDK | 17+（`jvmTarget = 17`） |
| Gradle / Android Gradle Plugin | 8.9 / 8.7.3 |
| Kotlin / Compose BOM | 2.2.21 / 2025.09.00 |
| `compileSdk` / `targetSdk` | 36 / 35 |
| `minSdk` | 26（API 26，`pm suspend` 与悬浮窗基线） |
| 依赖管理 | Gradle Version Catalog（`gradle/libs.versions.toml`） |
| UI 核心依赖 | Jetpack Compose Material 3、Cupertino 3.3.1、Navigation Compose、FloatingX 3.0.0、Coil 3.2.0、Shizuku API 13.1.5 |
| 签名 | 本地 `local.properties` 读取，不入库；CI 用 Secrets 注入 |

### 6.2 命名与代码风格

- 包名：`com.gamebodyguard.app`。
- 模块包名：`com.gamebodyguard.<module>`。
- 独有常量前缀：`GB_`（广播 Action、AIDL transaction、SharedPreferences key）。
- Kotlin 遵循 Android Kotlin Style Guide；Java 遵循 Google Java Style；C++ 遵循 Google C++ Style。
- 业务代码不写解释性注释；复杂决策沉淀到 `docs/adr/`。

---

## 7. 核心机制与接口约定

### 7.1 特权执行契约（AIDL 概念签名）

```java
interface IPrivilegedService {
    int getUid();
    ParceledListSlice<PackageState> listPackages(int flags);
    boolean setPackageEnabled(String packageName, boolean enabled, int userId);
    boolean forceStop(String packageName, int userId);
    boolean setAppOp(String packageName, int opCode, int mode, int userId);
    DisplayRateState getDisplayRateState();
    boolean setDisplayRate(float minRate, float peakRate, float defaultRate);
    boolean setFixedPerformanceMode(boolean enabled);
    boolean precompilePackage(String packageName);
    boolean setCachedProcessLimit(int limit);
    int readBatteryTemperatureC();
    FrameStats readFrameStats(String layerName);
    void destroy();
}
```

> `destroy` 通过固定 transaction code `16777115` 触发，清理后调用 `System.exit()`。

### 7.2 受保护名单（硬规则，不可由规则引擎覆盖）

| 类别 | 示例 | 判定依据 |
|---|---|---|
| 自身与特权通道 | 本应用、`moe.shizuku.privileged.api` | 固定包名 |
| 系统核心 | `android`、launcher、keyboard/IME、`com.android.systemui`、`com.android.server.telecom` | `ApplicationInfo.FLAG_SYSTEM` + Intent 类别 + 系统角色 |
| 安全与支付 | 设备管理器、钱包、支付、银行类（用户可标注，默认保护） | 角色查询 + 用户标记 |
| 当前媒体会话持有者 | 正在播放音乐的应用 | `MediaSessionManager.getActiveSessions()` |
| 前台游戏与目标游戏 | 当前方案绑定的游戏包 | 会话状态 |
| 用户显式保护 | 用户勾选「永不冻结」 | Room 白名单 |

### 7.3 帧率统计纯函数（C++ 侧输出）

```cpp
struct FrameStats {
    int64_t frame_count;
    double fps_avg;
    double frame_ms_p95;
    double frame_ms_p99;
    double jank_ratio;   // frame_ms > 1.5 * target_frame_ms 的占比
};
```

C++ 职责限定为对输入帧时间戳序列做确定性统计，所有阈值与单位显式传入，不在原生层做运行时猜测；对应 Kotlin 侧提供等价纯函数用于单元测试对照。

### 7.4 展示层状态模型（Kotlin 约定）

```kotlin
sealed interface GuardResult<out T> {
    data class Success<T>(val value: T) : GuardResult<T>
    data class Failure(val code: GuardErrorCode, val cause: Throwable? = null) : GuardResult<Nothing>
}

enum class GuardErrorCode {
    SHIZUKU_NOT_RUNNING,
    SHIZUKU_PERMISSION_DENIED,
    UID_MISMATCH,
    USER_SERVICE_TIMEOUT,
    PACKAGE_PROTECTED,
    COMMAND_REJECTED,
    SNAPSHOT_CONFLICT,
    OVERLAY_PERMISSION_DENIED,
}
```

---

## 8. 开源项目调研与借鉴结论

调研时间：2026-12-26。以下项目均核验过公开文档或仓库说明。

| 项目 | 许可证 | 核心机制 | 本项目借鉴点 | 不借鉴 / 注意 |
|---|---|---|---|---|
| [RikkaApps/Shizuku](https://github.com/RikkaApps/Shizuku) · [Shizuku-API](https://github.com/RikkaApps/Shizuku-API) | MIT | `app_process` 启动 shell/root 进程，Binder 转发系统 API，UserService 运行自定义 Java/JNI | API 接入、权限流程、UserService 生命周期约束 | 不修改 Shizuku 本体，不强推用户开启高危权限 |
| [RikkaApps/AppOps](https://appops.rikka.app/) | 见仓库 | 通过 Shizuku 暴露隐藏 AppOps 层 | AppOps 作为温和后台约束的参考实现 | 按需最小化 op 集合，不批量放开全部隐藏开关 |
| [aistra0528/Hail（雹）](https://github.com/aistra0528/Hail) | GPL-3.0 | Shizuku 模式支持 force-stop、disable、suspend、系统应用卸载/重装 | 明确区分「停用/隐藏/暂停」语义；冻结需同模式解冻；恢复与风险提示文案 | **仅作设计参考，不复制源码**（GPL 传染性）；Shizuku ADB 模式不支持 hide |
| [w2018/adb-process-killer](https://github.com/w2018/adb-process-killer) | 见仓库 | Shizuku + 规则引擎 + 看门狗 + 冷却防抖 + 前台服务 | 阈值规则、冷却防抖、锁屏/充电降频、守护报告 | 不引入无障碍服务作为事件源，避免额外权限 |
| [Shappky（Shell App Killer）](https://gitcode.com/gh_mirrors/sh/shappky) | GPL-3.0 | Root/Shizuku 清理后台、受保护名单、Quick Tile、多触发规则 | 触发规则分类、受保护应用灰显、Quick Tile 设计 | 仅参考设计，不复制代码 |
| [anlaki-py/akihz](https://github.com/anlaki-py/akihz) | MIT | Shizuku 切刷新率；`dumpsys SurfaceFlinger --timestats` 悬浮 FPS 与历史曲线 | FPS 数据源、悬浮窗可拖动、Quick Settings Tile、诊断日志导出 | 其 OEM 覆盖参数需按机型实测，不作为默认配置 |
| [catsmoker/com.app.catsmoker](https://github.com/catsmoker/com.app.catsmoker) | 见仓库 | 游戏会话自动触发、刷新率机制运行时探测与回退、中断会话恢复 | 「探测机制 → 不可用则回退 Settings 行 → 告知用户缺什么」；冻结/锁定会话中断恢复 | 不借鉴设备伪装、游戏文件修改、Xposed 模块；其已确认 Android 14+ composer 路线被签名权限阻断 |
| [Kifranei/Halcyon](https://github.com/Kifranei/Halcyon) | Apache-2.0 | Compose + Miuix + Media3，逐字歌词与桌面歌词 | Media3 播放状态、桌面歌词悬浮窗与权限引导思路 | 本项目不自做播放器内核，不集成在线曲库 |
| [wangchenyan/ponymusic](https://github.com/wangchenyan/ponymusic) | Apache-2.0 | Media3 + ExoPlayer，歌词控件与桌面小组件 | MediaSession 通知栏控制与前台播放保活结构 | 不接入第三方在线音乐 API |
| [something-sth/sth-key · shizuku.md](https://github.com/something-sth/sth-key/blob/master/docs/shizuku.md) | 见仓库 | UserService 实战踩坑记录 | `tag` 常量、`daemon=true`、`uid==2000` 校验、失败分类、诊断面板、R8 keep | 其 `/dev/input` 读取能力不涉及，不引入 |
| [LLeo1024/AutoAppLauncher](https://github.com/LLeo1024/AutoAppLauncher) | MIT | MIUI 自启动、省电策略、后台弹出界面引导 | MIUI 权限引导文案与「应用更新后恢复调度」的自愈思路 | 不采用透明 Activity 熄屏拉起 |
| [abysssnare/Axmanager-modle](https://github.com/abysssnare/Axmanager-modle) | MIT | shell（UID 2000）真实可用接口清单与能力探针、三态回滚日志 | `cmd power set-fixed-performance-mode-enabled`、`cmd package compile`、`device_config` 等性能调度路径，以及「不写 cpufreq/sysfs、不伪造 persist 属性」的能力边界与四态探针 | 不复制其脚本实现；不使用 `cmd thermalservice override-status` 覆盖温控，仅做只读温度监测 |
| [AOSP: Cached apps freezer](https://source.android.com/docs/core/perf/cached-apps-freezer) | AOSP | cgroup v2 冻结缓存进程，`am freeze/unfreeze` | 理解系统原生冻结边界与解冻时机 | 非 Root 下不可直接控制全部进程 |

**许可证合规结论**：本项目自身采用 GB-NC-1.0（见 §15 与根目录 `LICENSE`）；GPL-3.0 项目只阅读设计思路与文档，不拷贝任何源码或资源；MIT / Apache-2.0 依赖按规范在 `NOTICE` 与「关于」页署名。

---

## 9. 开发路线图与里程碑验收

| 里程碑 | 目标 | 交付物 | 验收标准 |
|---|---|---|---|
| M0 立项 | 锁定范围与合规边界 | 本文档评审版、`docs/adr/0001-scope.md` | 红线清单确认；无 Root、不改游戏、不做设备伪装 |
| M1 通道 | 打通 Shizuku UID 2000 | `core-privileged`、诊断页、UserService 绑定与 UID 校验 | 在 Android 11/13/14 真机显示 `uid=2000`；绑定超时与权限拒绝分类正确；destroy 后进程退出 |
| M2 治理 | 后台治理 MVP | 应用清单、保护名单、Kill/冻结、快照与一键恢复 | 冻结 3 个测试应用后重启 App，快照自动恢复；保护名单内应用无法被冻结 |
| M3 会话 | 游戏方案与自动回滚 | 方案管理、前台检测、前台服务、规则引擎单测 | 打开目标游戏 3 s 内执行方案；退出游戏 3 s 内恢复原状态；执行失败自动逆序回滚 |
| M4 显示与调度 | 刷新率、FPS 监测、性能调度 | `feature-display`、性能调度器、`core-native`、迷你 HUD | 锁定 120Hz 前后 `settings get` 与 HUD 读数一致且退出还原；`cmd power` 固定性能模式可写回原值；42°C 温度护栏自动退回均衡档 |
| M5 娱乐 | 游戏悬浮菜单与音乐控制 | 悬浮球、展开菜单、媒体会话控制、音乐条、歌词浮层、折叠吸附 | 在 2 款主流游戏之上可呼出菜单并执行一键恢复；在 2 款音乐 App 上可播放/暂停/切歌；游戏内默认折叠不影响触控 |
| M6 适配 | 四项权限解析与 MIUI 引导 | 权限自检页、跳转表、图文引导、常驻通知、保活策略 | 小米真机完成自启动/后台豁免/悬浮窗/通知权限引导；后台常驻通知可见；权限状态展示与系统一致 |
| M7 发布 | 稳定性与 RC | 兼容矩阵报告、崩溃治理、CI 签名与 Release | 连续 30 分钟游戏会话无自身崩溃；一键恢复 100% 成功；24 项功能逐项验收；APK 体积与内存达基线 |

### 9.1 默认方案模板（随 M3 交付）

| 方案 | 冻结范围 | 性能档位 | 刷新率 | 悬浮菜单 |
|---|---|---|---|---|
| 轻量 | 仅用户手动勾选的后台应用 | 均衡（不改调度） | 保持系统默认 | 仅迷你条 |
| 均衡（默认） | 非白名单用户后台 + 禁用自启的推荐清单 | 均衡 + ART 预编译 | 锁定设备最高刷新率 | 迷你条 + 游戏菜单 + 音乐条 |
| 性能 | 均衡 + 额外允许的系统非核心应用（二次确认） | `cmd power` 固定性能模式 + 42°C 护栏 | 锁定最高刷新率 | 迷你条 + 游戏菜单 |

---

## 10. 测试策略与质量门禁

### 10.1 单元测试（确定性纯函数）

| 模块 | 用例 |
|---|---|
| 保护名单 | 系统核心包、本身包名、当前游戏、媒体会话持有者均不可冻结 |
| 快照合并 | 重复执行同一操作不覆盖原始值；`null` 与键不存在可区分 |
| 规则引擎 | 阈值边界、冷却时间、锁屏降频、多规则优先级 |
| 帧统计 | 固定帧时间戳序列的 FPS、P95、P99、掉帧率与 C++/Kotlin 结果一致 |
| 状态机 | 失败回滚、进程被杀后恢复、重复触发幂等；性能档温度护栏触发与退让 |
| 能力探针 | shell 接口四态判定（可用 / 可读回 / 写入失败 / 不支持），不支持时禁用对应开关 |
| 权限降级 | 自启动、后台豁免、悬浮窗、通知四项分别缺失时，仅降级受影响功能 |

### 10.2 真机兼容矩阵

| 维度 | 覆盖 |
|---|---|
| 系统版本 | Android 8.1、11、13、14、15 |
| ROM | MIUI 12.5 / 14、HyperOS 1.x / 2.x；原生 AOSP 作为对照 |
| Shizuku 后端 | ADB shell（UID 2000）、Root（UID 0，可选兼容） |
| 关键场景 | Shizuku 重启后重连、应用更新后快照恢复、权限中途撤销、误冻回滚 |

### 10.3 性能与稳定性基线

| 指标 | 目标 |
|---|---|
| 守护服务常驻内存 | < 30 MB |
| 监测采样额外 CPU | < 1% |
| 单次冻结操作延迟（P95） | < 300 ms（UserService 常驻，无反复进程创建） |
| 悬浮窗自身帧开销 | 折叠态不主动重绘，展开态不超过 1 个合成层 |
| 一键恢复成功率 | 100%（含进程被杀与重启后恢复场景） |

### 10.4 发布前检查清单

- [ ] 所有保护名单规则通过单测，核心系统包不可被冻结。
- [ ] 快照事务在断电/强杀模拟后能完整恢复。
- [ ] 刷新率锁定的原值在退出后逐项还原。
- [ ] 性能调度接口逐项通过能力探针，写入值可回滚，高温护栏触发后退回均衡档。
- [ ] 通知权限关闭时给出引导，前台服务不崩溃；四项权限缺失的降级路径逐一验证。
- [ ] 悬浮窗权限被撤销时不崩溃，界面给出明确引导。
- [ ] Shizuku 未启动 / 未授权 / UID 异常三态均有对应 UI 文案。
- [ ] 无未声明权限、无硬编码密钥、无动态拼接 shell 命令。
- [ ] 开源许可声明与依赖清单齐全。

---

## 11. 安全、合规与风险兜底

### 11.1 最小权限与命令安全

- 所有特权操作优先走 Binder 接口，避免执行文本 shell 命令；确需命令时仅从预定义常量表选取，参数经包名白名单正则校验，**禁止字符串拼接任意命令**。
- UserService 仅绑定本应用签名与固定 `tag`，`ShizukuProvider` 使用 `INTERACT_ACROSS_USERS_FULL` 保护。
- 权限请求全部由用户显式确认，不静默写入 secure settings。

### 11.2 风险清单与缓解

| 风险 | 影响 | 缓解措施 |
|---|---|---|
| 误冻系统/支付类应用 | 功能不可用，严重时需恢复模式 | 硬保护名单 + 二次确认 + 一键恢复 + `docs/recovery.md` ADB 命令 |
| Shizuku 重启失效 | 保护能力中断 | 状态监听 + 降级提示；已冻结应用保持冻结，App 内提供恢复入口 |
| Android 14+ 刷新率接口受限 | 锁帧不生效 | 运行时机制探测，回退 Settings 行，UI 明确标注当前机制与限制 |
| 悬浮窗影响游戏触控/性能 | 操作遮挡、掉帧 | 游戏态默认折叠、非拦截区域、可一键隐藏 |
| 固定性能模式导致发热耗电 | 长时间游戏触发热节流，反而降帧 | 默认均衡档；性能档设 42°C / 30 s 温度护栏并自动退回；绝不覆盖温控 |
| 权限未开导致后台失效 | 守护服务被杀、自动回滚失效 | 四项权限自检页逐项说明用途、跳转引导与降级表现；常驻通知提示后台状态 |
| 规则过激反复清理 | 增加重载耗电 | 冷却防抖、内存变化阈值、锁屏/充电降频 |
| 合规与商店审核 | `SYSTEM_ALERT_WINDOW` 与包管理权限受严格审查 | 首版 GitHub Releases 分发；权限用途逐项披露；不做伪装与绕过 |

### 11.3 应急恢复（写入 `docs/recovery.md`）

```bash
adb shell pm list packages -d
adb shell pm enable <package_name>
adb shell settings delete system min_refresh_rate
adb shell settings delete system peak_refresh_rate
adb shell am force-stop com.gamebodyguard.app
```

> 若设备无法进入系统，可在恢复模式清除本应用数据（不影响被冻结应用的数据本身），或通过 ADB 逐条 `pm enable` 恢复。

---

## 12. 默认决策与术语表

本文档对可自决项直接给出默认决策，避免实现期反复摇摆：

| 议题 | 默认决策 | 依据 |
|---|---|---|
| 包名与最低版本 | `com.gamebodyguard.app`，`minSdk 26` / `targetSdk 35` | 覆盖 `pm suspend` 与悬浮窗基线，匹配主流真机 |
| 音乐功能范围 | 仅 `MediaSession` 控制 + 悬浮歌词，不内置播放器与在线曲库 | 规避版权与审核风险，聚焦游戏场景 |
| 帧率方案定义 | 后台减负 + 刷新率锁定 + 性能调度 + FPS 可观测，不承诺强制改游戏帧率 | UID 2000 权限边界与 Android 14+ 签名限制 |
| 性能调度默认档 | 均衡档（不改 cpufreq / 不覆盖温控），性能档需显式选择并设 42°C 护栏 | shell 可用官方接口与温度安全边界 |
| 主冻结手段 | `pm disable-user`，辅以 `forceStopPackage` | ADB 模式下稳定可逆，语义明确 |
| 守护保活 | 自启动 + MIUI 后台豁免 + 前台服务 + 常驻通知 + 开机快照自检 | 不引入无障碍权限，后台状态对用户可见 |
| 首版分发 | GitHub Releases 源码公开构建，采用 GB-NC-1.0（禁止商用，衍生版须软件内声明来源） | 特权类应用商店审核受限；保留商业化授权空间 |

### 术语表

| 术语 | 定义 |
|---|---|
| 冻结（Freeze） | 本项目特指 `pm disable-user` 使应用不可运行、不可自启，可随时恢复 |
| Kill（强行停止） | `forceStopPackage` 结束进程，不改变包启用状态 |
| 刷新率锁定 | 将 `MIN_REFRESH_RATE` / `PEAK_REFRESH_RATE` 固定为同一目标值，抑制 LTPO 动态切换 |
| 快照（Snapshot） | 执行保护前记录的应用启用状态、系统设置与性能调度原值，用于精确回滚 |
| 游戏悬浮菜单 | 通过悬浮窗在游戏画面上层显示的软件快捷菜单（F07），区别于纯展示型 HUD |
| 后台豁免 | MIUI / HyperOS 的省电策略无限制、后台弹出界面、关联启动与任务锁定组合开关 |
| 性能调度 | 在 shell 权限内通过 `cmd power`、ART 预编译、`device_config` 等官方接口调节系统调度策略 |
| UserService | Shizuku 以 shell/root 身份加载并运行本应用 Java/JNI 类的独立进程 |
| UID 2000 | Android ADB shell 用户的 Linux UID，低于 Root（UID 0） |

---

## 13. 参考资料

[^shizuku-api]: [RikkaApps/Shizuku-API — Developer Guide](https://github.com/RikkaApps/Shizuku-API)；[Shizuku 官网（中文）](https://shizuku.rikka.app/zh-hans/)
[^hail]: [aistra0528/Hail — 工作模式与冻结语义](https://github.com/aistra0528/Hail)
[^catsmoker]: [catsmoker/com.app.catsmoker — Releases 中的刷新率机制探测与 Android 14+ 限制说明](https://github.com/catsmoker/catsmoker-app/releases)
[^multi-refresh]: [AOSP — 多种刷新率：DisplayManager 与 SurfaceFlinger 策略](https://source.android.com/docs/core/graphics/multiple-refresh-rate?hl=zh-cn)
[^sth-key]: [something-sth/sth-key — Shizuku 通道实践记录](https://github.com/something-sth/sth-key/blob/master/docs/shizuku.md)
[^skip]: [SKIP 后台保活配置指南 — MIUI 自启动 Intent 与前台服务实践](https://blog.gitcode.com/11f7c0652ab2e39735c88f0d18d0a86c.html)
[^axmanager]: [abysssnare/Axmanager-modle — shell（UID 2000）真实可用接口与能力边界清单](https://github.com/abysssnare/Axmanager-modle)

---

## 14. 用户行为准则与免责声明（APK 内置样本）

APK 内置路径：`app/src/main/assets/LEGAL_NOTICES.md`。打包前须保证该文件与下方样本逐字一致；应用内「关于 → 用户行为准则与免责声明」页面直接读取该内置文件展示。

<details>
<summary>展开查看 APK 内置文本样本全文</summary>

# 游戏保镖 · 用户行为准则与免责声明

> 文本版本：v1.0｜发布日期：2026-12-26｜APK 内置路径：`app/src/main/assets/LEGAL_NOTICES.md`
> 适用对象：游戏保镖（GameBodyguard）全部版本的最终使用者。

---

## 第一部分　用户行为准则

### 1. 总则

1.1 本准则约束游戏保镖的全部使用行为。下载、安装、启动或继续使用本软件，即表示已阅读、理解并同意遵守本准则。

1.2 本软件是面向个人自有设备的系统工具，仅用于在用户明确知情并授权的前提下管理后台进程、显示刷新率、性能调度与悬浮辅助菜单。

1.3 用户应当遵守所在国家或地区的法律法规、设备制造商规定以及所使用第三方服务的服务条款。

### 2. 允许的使用方式

2.1 仅在本人合法持有并拥有完全管理权的 Android 设备上使用。

2.2 仅通过官方渠道获取本软件与 Shizuku 授权组件，并核对发布签名与校验值。

2.3 按最小必要原则授予权限：自启动、后台豁免、悬浮窗、通知权限与 Shizuku 授权均应在了解用途后逐项开启，不再使用时及时撤销。

2.4 首次执行冻结或性能调度前，核对受保护名单与目标应用清单，并保留「一键恢复」入口可用。

2.5 通过软件内「执行报告」与「诊断面板」核查实际生效状态，以真实数据判断方案效果。

### 3. 禁止的行为

3.1 禁止对本软件进行二次分发、二次打包、植入广告或代码，并以本软件名义对外提供。

3.2 禁止使用本软件修改、重打包、注入、逆向或篡改任何第三方游戏与应用程序，或读写其他应用的私有数据目录。

3.3 禁止使用本软件绕过反作弊机制、伪造设备身份、修改游戏存档或竞技数据，以及实施任何破坏游戏公平性的行为。

3.4 禁止将本软件用于未经授权的设备，或在他人设备上隐蔽安装、维持后台驻留、控制应用运行。

3.5 禁止利用本软件的特权执行能力执行备份恢复、批量操作之外的任意命令，或构造自动化脚本对系统服务与第三方应用进行干扰。

3.6 禁止通过本软件关闭设备温控保护、强行超频、刷写系统分区或内核，以及实施可能导致设备硬件损坏的操作。

3.7 禁止将本软件与游戏账号交易、代练、自动化脚本牟利等违规经营活动结合使用。

### 4. 数据与版权纪律

4.1 本软件不采集、不上传用户的账号密码、通讯录、聊天内容、位置轨迹与游戏数据；诊断日志仅在用户主动导出时生成本地文件。

4.2 悬浮音乐控制与歌词功能依赖设备已安装的播放器与系统媒体会话，相关音频、封面与歌词的版权归原权利人所有；用户应通过合法渠道获取和播放音乐。

4.3 用户应自行备份重要应用数据。执行冻结、强行停止或系统设置变更前，建议确认关键应用已加入受保护名单。

### 5. 异常与退让义务

5.1 出现应用异常、系统卡顿、明显发热或电量异常消耗时，应立即使用「一键恢复全部」退出保护状态，并关闭性能档位。

5.2 发现误冻关键应用时，按软件内应急恢复指引或 ADB 命令逐项恢复；不将未核验的冻结状态长期保留。

5.3 设备重启导致 Shizuku 服务失效后，应重新核验特权通道状态，再决定是否继续使用，不假定策略仍然生效。

### 6. 违规处理

6.1 违反本准则任一条款的，开发者有权停止提供更新、技术支持与相关服务，且不承担由违规行为引发的任何后果。

6.2 用户的违规行为造成第三方损失或引发账号处罚、设备损坏的，由用户自行承担全部责任。

### 7. 准则更新

7.1 本准则随版本发布更新，更新后的文本随 APK 内置并同步至项目主仓库 README.md。

7.2 继续使用更新后的版本，即视为接受更新后的准则。

---

## 第二部分　免责声明

### 1. 软件性质

1.1 游戏保镖为免费、开源的个人技术工具，按「现状」（AS IS）提供，不附带任何明示或默示的担保，包括但不限于适销性、特定用途适用性与不侵权担保。

1.2 开发者不承诺本软件在所有 Android 版本、芯片平台、定制系统（含 MIUI / HyperOS）及第三方应用上均能正常运行或长期兼容。

### 2. 权限边界与效果不保证

2.1 本软件通过 Shizuku 获取 ADB shell（UID 2000）能力，该权限低于 Root，受 Android 权限模型、SELinux 策略、系统版本与应用厂商限制的约束。

2.2 本软件不承诺固定的帧率提升幅度、稳定帧率数值或特定游戏的兼容结果。实际效果取决于硬件性能、系统调度、游戏引擎、温度与后台负载，可能在部分设备上无可见改善。

2.3 Android 14 及以上版本中，直接控制 SurfaceFlinger 的接口受签名权限限制；显示刷新率控制采用系统设置项回退方案，具体操作能力以设备实测为准。

2.4 非 Root 设备上 Shizuku 服务在重启后失效，需要用户重新启动并授权；此期间依赖特权通道的功能不可用。

### 3. 设备与应用风险

3.1 冻结、强行停止、限制后台运行与调整缓存策略会改变系统原有调度行为，可能导致部分应用通知延迟、同步中断、闹钟失效、后台服务被终止或首次启动变慢。

3.2 误将系统核心组件、安全组件、支付类应用或通讯类应用纳入冻结清单，可能造成设备功能异常甚至无法进入系统；用户应严格遵循受保护名单与二次确认提示。

3.3 性能档位会提高系统性能偏好，带来发热与耗电增加；软件内置的温度护栏属于辅助保护措施，不能替代用户对设备温度的观察与人工干预，也不保证避免热节流或硬件损伤。

3.4 用户应自行承担使用本软件前后数据备份、业务连续性与设备安全的责任。

### 4. 第三方组件与服务

4.1 本软件依赖 Shizuku 等第三方开源组件，该等组件由其各自作者按各自许可证提供，本软件不对其可用性、安全性与行为作担保。

4.2 本软件仅通过系统媒体会话接口控制已安装的音乐播放器，不提供音源、不存储音乐内容，对第三方音乐服务的可用性与内容合法性不承担责任。

4.3 本软件的设计参考了社区开源项目，遵守相应开源许可证要求；任何第三方商标、应用名称与游戏名称归其权利人所有。

### 5. 合规责任

5.1 用户应自行确认其使用方式符合所安装游戏的软件许可协议、服务条款及所在地法律；因违反第三方服务条款导致的账号限制、封禁或数据损失，由用户自行承担。

5.2 本软件不提供、不鼓励、不支持任何形式的游戏作弊、付费内容破解、设备身份伪造或未经授权的设备管控。

### 6. 责任限制

6.1 在适用法律允许的最大范围内，开发者对因使用或无法使用本软件而产生的直接损失、间接损失、附带损失、惩罚性损失、数据丢失、收益损失或设备损坏不承担赔偿责任。

6.2 本免责声明不排除适用法律强制规定不得排除或限制的责任。

### 7. 效力与联系

7.1 本免责声明自软件发布之日起生效，并随版本更新同步调整。

7.2 关于条款内容的意见与勘误，通过项目主仓库的公开议题渠道提交。

---

## 第三部分　许可协议与二次修改声明义务

### 1. 适用协议

本软件源代码、文档与 APK 制品采用「游戏保镖非商业许可协议 1.0（GB-NC-1.0）」，由 PolyForm Noncommercial License 1.0.0 与附加条款共同构成，完整文本见仓库根目录 `LICENSE` 与本软件「关于」页面。本协议属于源码公开（source-available）许可，不属于 OSI 定义的开源许可。

### 2. 允许与禁止

2.1 允许在非商业目的下使用、研究、修改、制作衍生作品并免费再分发，包括个人学习、实验、研究、业余项目及非商业组织使用。

2.2 禁止商业使用，包括但不限于销售、出租、转售、捆绑进付费产品或服务、以托管或订阅形式对外提供、用于营利主体的内部业务系统，以及以本软件或衍生作品直接获取收入。商业使用须另行取得许可人书面授权。

### 3. 二次修改的软件内声明义务（强制）

3.1 任何对本软件进行修改、二次开发、合并或改编形成的版本，必须在软件内用户可见的持续位置（「关于」页、设置页或启动界面）以清晰易读、不可折叠隐藏的方式标明以下声明：

> 本软件基于 游戏保镖（GameBodyguard）二次修改 · 原项目：https://github.com/xjywetyv/GameBodyguard

3.2 该声明须随每一份衍生作品分发给最终用户；不得删除、遮盖、弱化、折叠或更改原项目名称与原项目地址；允许追加二次开发者署名，但不得使原声明难以辨认。

3.3 衍生作品的名称、图标与界面不得足以使普通用户误认为其是官方原版；本协议不授予使用「游戏保镖」「GameBodyguard」名称或作者名义为衍生作品背书的权利。

### 4. 通知与第三方组件

4.1 再分发时须随副本保留 `LICENSE` 全文或其官方 URL，并保留 `Required Notice: Copyright (c) 2026 xjywetyv — GameBodyguard (https://github.com/xjywetyv/GameBodyguard)`。

4.2 本软件依赖的第三方组件按各自许可证授权；本协议的非商业限制不覆盖第三方独立组件，具体以各组件声明为准。

</details>

---

## 15. 许可协议（GB-NC-1.0）

本项目采用 **游戏保镖非商业许可协议 1.0（GameBodyguard Noncommercial License 1.0，GB-NC-1.0）**，完整文本见根目录 [`LICENSE`](LICENSE)。协议由「附加条款」与 PolyForm Noncommercial License 1.0.0 官方全文共同构成；两者冲突时以附加条款为准。

| 项 | 约定 |
|---|---|
| 许可性质 | 源码公开（source-available），非 OSI 定义的开源许可 |
| 允许 | 非商业目的下使用、研究、修改、制作衍生作品、免费再分发 |
| 禁止 | 销售、出租、转售、捆绑进付费产品或服务、托管/订阅提供、营利主体内部业务使用、以本软件直接获取收入；商业使用需另行书面授权 |
| 强制声明 | 二次修改版必须在软件内用户可见的持续位置标明：`本软件基于 游戏保镖（GameBodyguard）二次修改 · 原项目：https://github.com/xjywetyv/GameBodyguard` |
| 通知保留 | 随副本保留 `LICENSE` 全文或其官方 URL，以及 `Required Notice: Copyright (c) 2026 xjywetyv — GameBodyguard (https://github.com/xjywetyv/GameBodyguard)` |
| 名称与背书 | 不得使用「游戏保镖」「GameBodyguard」名称或作者名义为衍生作品背书或暗示官方身份 |
| 第三方组件 | 按各自原许可证授权，本协议的非商业限制不覆盖第三方独立组件 |

应用内「关于」页读取 `app/src/main/assets/LEGAL_NOTICES.md`，该内置文本与 §14 样本逐字一致，并载有上述二次修改声明义务。

---

## 16. UI 源码与空壳 APK

### 16.1 当前状态

UI 层源码已落地并完成真机格式编译打包，产物为**无真实功能的空壳 APK**：界面、导航、权限自检页、应用列表、设置页、法律文本页与游戏悬浮菜单均可交互，但冻结、性能调度、FPS 采样等特权操作尚未接入，页面数据为预览态。

### 16.2 开源轮子选型（不重复造轮子）

| 库 | 版本 | 用途 | 选型结论 |
|---|---|---|---|
| Jetpack Compose Material 3 | BOM 2025.09.00 | 主体界面、导航、设置控件 | 官方稳定基线 |
| Navigation Compose | 2.8.5 | 单 Activity 底部四 Tab + 法律页路由 | 官方稳定基线 |
| [Petterpx/FloatingX](https://github.com/Petterpx/FloatingX) | 3.0.0 | 系统级浮窗、拖拽、边缘吸附、位置持久化、Compose 内容、权限自动申请与降级 | 直接用于 F07 游戏悬浮菜单，不自行实现 WindowManager |
| [Coil](https://github.com/coil-kt/coil) | 3.2.0 | 应用图标异步加载 | 直接用于 F02 应用列表 |
| [RikkaApps/Shizuku-API](https://github.com/RikkaApps/Shizuku-API) | 13.1.5 | 特权通道依赖与 `ShizukuProvider` | 预埋接入点，M1 启用 |

**调研后未引入的库**：

- [compose-miuix-ui/miuix](https://github.com/compose-miuix-ui/miuix)（`0.9.5-rc06`）：MIUI 风格契合，但为 KMP 实验版本，API 可能无通知变更，首版不引入。
- [alorma/Compose-Settings](https://github.com/alorma/Compose-Settings)（`3.5.0`）：其 POM 传递 Kotlin 2.4.21 与 Compose 1.13.0-rc01，与 Android-only 稳定工具链冲突；改用基于 Material 3 的轻量 `PreferenceTile`（约 130 行）实现状态提升。

### 16.3 UI 源码结构

```text
app/src/main/java/com/gamebodyguard/app/
├── GameBodyguardApp.kt
├── MainActivity.kt
└── ui/
    ├── model/UiModels.kt
    ├── theme/Theme.kt
    ├── component/PreferenceTile.kt
    ├── component/StatusHeader.kt
    ├── home/HomeScreen.kt
    ├── apps/AppListScreen.kt
    ├── permissions/PermissionScreen.kt
    ├── settings/SettingsScreen.kt
    ├── legal/LegalScreen.kt
    ├── overlay/GameOverlay.kt
    └── navigation/AppNavHost.kt
```

| 页面 | 对应功能 | 空壳态行为 |
|---|---|---|
| 总览 | F01/F07/F08/F14 | 状态卡、档位切换、调度开关；点击「开启保护」切换预览态数值 |
| 应用 | F02/F04 | 搜索、筛选、受保护灰显；开关只改本地预览状态 |
| 权限 | F06 | 四项权限自检；悬浮窗与通知页读取系统真实状态，MIUI 两项为手动核对态 |
| 设置 | F10/F20/F21 | 外观、自动触发、高温护栏开关；法律文本与协议入口 |
| 法律与协议 | APK 内置文本 | 直接读取 `assets/LEGAL_NOTICES.md` 与 `assets/LICENSE` |
| 游戏悬浮菜单 | F07 | FloatingX 系统浮窗 + 应用内降级，可展开折叠，动作回调待接入 |

### 16.4 构建与产物

```bash
./gradlew assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`（根目录副本 `GameBodyguard-shell-debug.apk`）。

| 校验项 | 实测结果 |
|---|---|
| 包名 / 版本 | `com.gamebodyguard.app` / `0.1.0-alpha`（versionCode 1） |
| SDK 范围 | minSdk 26 / targetSdk 35 / compileSdk 35 |
| 权限 | 悬浮窗、通知、前台服务、前台服务特殊用途、开机自启、使用统计、Shizuku API |
| 内置资产 | `assets/LEGAL_NOTICES.md`（9,765 字节）、`assets/LICENSE`（7,980 字节） |
| 签名 | Android Debug 证书，SHA-256 `1fec2df851aec2b09636a9aaed12501b61e6c662b60cd1c469dd3bc90853684d` |
| APK SHA-256 | `8a0fbd4b57bcc33ad6c05e171194ccff1aa47f64cba3aa5356adad1920b65344` |
| 编译结果 | `BUILD SUCCESSFUL`，35 个任务 |

### 16.5 接入边界

UI 通过 `UiActions` 接口与业务层解耦，M1–M6 阶段只需在 `MainActivity` 中替换 `UiActions` 实现与 `HomeUiState` 数据源，页面代码无需改动。当前 `GameOverlayContent` 的回调为空实现，Shizuku UserService、冻结事务、刷新率锁定与帧率采样均尚未接入。

### 16.6 iOS 风格改版与引导流程

| 项 | 内容 |
|---|---|
| 开源组件 | [RobinPcrd/compose-cupertino](https://github.com/RobinPcrd/compose-cupertino) `3.3.1`（Apache-2.0）：`CupertinoNavigationBar`、`CupertinoSegmentedControl`、`CupertinoSwitch`、`CupertinoTheme` |
| 调研未引入 | [feice11/mochi-compose](https://github.com/feice11/mochi-compose) `0.7.0`（Kotlin 2.3.21，与当前工具链冲突）；Miuix `0.9.5-rc06`（KMP 实验版）；Compose-Settings `3.5.0`（传递 Kotlin 2.4.21 / Compose 1.13 RC） |
| 悬浮窗视觉参考 | [mohnish-ydv/mohnish-island](https://github.com/mohnish-ydv/mohnish-island)、[ng1145/dynamic-island-mchack](https://github.com/ng1145/dynamic-island-mchack)、[bguerraDev/DynamicIslandMusic](https://github.com/bguerraDev/DynamicIslandMusic)、[Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)（仅参考外观与降级策略，不复制源码） |

**首次进入引导流程**（`ui/onboarding/OnboardingScreen.kt`）：

1. **欢迎页**：iOS 大标题、渐变光晕、三项能力卡片，页码指示器 + 「开始设置」。
2. **权限页**：自启动、MIUI 后台豁免、悬浮窗、通知权限四项状态卡，点击直达系统设置，支持真实状态检测与降级提示。
3. **守则页**：直接读取 APK 内 `assets/LEGAL_NOTICES.md` 全文；底部按钮执行 **5 秒倒计时**（`请阅读守则 · 5s` → `我已阅读并同意 · 进入应用`），倒计时结束前不可点击。

完成后将 `onboarding_done` 写入本地 SharedPreferences，后续启动直接进入主页；主页「权限」页仍可随时复查与跳转。

**iOS 视觉与流畅度收敛**：

- 替换为 Cupertino 底部毛玻璃导航栏、iOS 分段控件与 iOS 开关；分组卡片采用 0.6 dp 分隔线、16 dp 连续圆角、无多层阴影。
- 主按钮按压使用弹簧缩放（`Spring.DampingRatioMediumBouncy`），页面切换使用淡入淡出过渡。
- 悬浮窗重做为 **Dynamic Island 风格**：紧凑态为 124 dp 黑色胶囊（状态点 + FPS + 冻结数），点击后以弹簧动画展开为 224 dp / 28 dp 圆角卡片，内置 6 项 iOS 风格动作行；锚点 `TOP_CENTER`，支持边缘吸附与位置持久化。

**改版后校验**：`BUILD SUCCESSFUL`（35 任务，0 编译警告）；`compileSdk 36 / targetSdk 35 / minSdk 26`；内置 `assets/LEGAL_NOTICES.md` 与 `assets/LICENSE` 保持完整；APK 20 MB，SHA-256 `8a0fbd4b57bcc33ad6c05e171194ccff1aa47f64cba3aa5356adad1920b65344`。
