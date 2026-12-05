# 版本兼容检查

Apeiron 编译一次，运行时检测依赖类和方法，选择对应 Mixin 或桥接实现。玩家使用一个 JAR；版本清单只用于切换检查的运行依赖。

## 当前范围

版本清单固定在 `gtnh-profiles.json`，包含 GTNH 2.9.0-beta-1 到 2.9.2 的发布版本，以及指定的官方每日构建。新增版本需更新清单并重新验证。

| GTNH | AE2 | GregTech |
| --- | --- | --- |
| 2.9.0-beta-1 | rv3-beta-977-GTNH | 5.09.52.594 |
| 2.9.0-beta-2 | rv3-beta-1000-GTNH | 5.09.54.20 |
| 2.9.0-beta-3 | rv3-beta-1050-GTNH | 5.09.54.132 |
| 2.9.0-RC-1 | rv3-beta-1073-GTNH | 5.09.54.183 |
| 2.9.0-RC-2 | rv3-beta-1080-GTNH | 5.09.54.205 |
| 2.9.0 | rv3-beta-1095-GTNH | 5.09.54.265 |
| 2.9.1 | rv3-beta-1104-GTNH | 5.09.54.275 |
| 2.9.2 | rv3-beta-1104-GTNH | 5.09.54.277 |
| daily-2026-12-05+872 | AE2-NH 1.0.22 | 5.09.55.58 |

清单记录官方整合包对应的模组版本与提交。检查加载 Apeiron 所需核心模组及其依赖闭包，并按清单固定已加载的 GTNH 模组版本。它不是启动完整整合包或玩家存档；第三方模组的历史版本组合暂不在矩阵范围内。Minecraft 启动器与 Java 25 引导来自项目已有的开发环境。

## 运行

| 命令 | 静态检查 | Minecraft 启动 |
| --- | --- | --- |
| `./gradlew build` | 清单内各版 Mixin 契约及最终发布 JAR 的 Minecraft 调用映射 | 最新正式版和指定每日构建的核心服务端 |
| `./gradlew compatibilityCheck` | 清单内各版所选 Mixin 的目标方法、调用／字段位置与配置归属 | 最新正式版和指定每日构建的核心服务端 |
| `./gradlew releaseMappingCheck` | 对照 MCP→SRG 映射检查发布 JAR 内的注入锚点与 refmap | 不启动游戏 |
| `./gradlew compatibilityClientCheck` | — | 最新正式版和指定每日构建的核心客户端 |
| `./gradlew compatibilityFullCheck` | 清单内各版 | 清单内各版的服务端和客户端 |
| `./gradlew compatibility_2_9_0_beta_1` | — | 指定版本服务端一次 |
| `./gradlew compatibilityClient_2_9_0_beta_1` | — | 指定版本客户端一次 |

日常 CI 执行代表服务端和客户端；`alpha*` 标签或手动选择 `full_compatibility` 时执行完整构建与历史运行矩阵。Linux 无桌面环境使用 `xvfb-run -a` 启动客户端检查。

矩阵按官方清单固定整合包的依赖组合。依赖升级、修改注入位置或发布版本前运行 `compatibilityFullCheck`；静态检查之后仍需验证实际类转换与游戏行为。

检查任务记录成功凭据，并将实际运行类路径、测试 JAR、版本清单及环境配置纳入输入；输入未变时 Gradle 可跳过已通过任务。配置先生成内容摘要，Java properties 和 IC2 INI 的时间戳注释不参与摘要，实际配置值仍参与；其他配置文件按原始内容检查。修改代码或依赖后重新验证；要强制启动，使用 `--rerun-tasks`。静态报告在 `build/reports/mixins/`，逐项记录功能开关、目标类、注入方法及能力选择结果。

测试目录在 `build/compatibility/<版本>/`，客户端在其 `client/` 子目录。检查串行运行，服务端使用临时端口。每个目录保存实际依赖清单、被测开发 JAR 的 SHA-256 和启动日志。所有版本加载同一个开发 JAR；测试方法独立编译为 `build/verification/apeiron-verification.jar`，仅复制到隔离测试目录。正常发布 JAR 和源码 JAR 不包含验证模组或测试类。任一版本解析失败、实际依赖版本不符、运行失败或缺少完成标记，检查即失败。不能仅凭 Minecraft 返回码为 0 判定通过。

客户端检查在 `client/xdg-data/` 创建独立桌面数据目录，并传入 `XDG_DATA_HOME`，供 Linux 启动器写入桌面入口文件；无桌面用户目录的 CI 也可正常启动。

## 验证内容

真实加载环境中验证所选 Mixin，覆盖物品／流体大数存取与 NBT、创造元件、CPU 发现与取消、大数合成入口和树数据包、存储整理及取消回滚、输入总成和镜像、360 格存储输入、锅炉／涡轮的基础消耗接口、输出缓存及结构注册、普通／终极能源仓的电量预算与暂停恢复、诸神之锻模块。客户端另验证合成树节点布局、大数标签、物品渲染与电源配置面板。

未安装的可选第三方集成不加入历史矩阵，当前开发环境可继续运行已有集成自检。所有测试使用独立库存、临时电网账户和测试目录；玩家世界内的任意机器组合仍需实测。

## 发布 JAR 验证

历史矩阵加载开发 JAR，不能替代正式安装环境验证。`alpha0.0.5` 首次发布曾遗漏合成完成通知的 Minecraft 方法映射：开发环境能命中 `translateToLocalFormatted`，正式环境使用 `func_74837_a`，因而启动失败。修复在该调用锚点启用映射，仍保留严格的注入命中要求。

`build` 现在包含 `releaseMappingCheck`：直接读取 `reobfJar` 产物中的注册 Mixin、嵌套注入锚点和 refmap，对照构建所用 MCP→SRG 表核对 Minecraft 调用。它不启动游戏，不增加历史版本排列组合。可用 `-PreleaseMappingArtifact=/绝对路径/旧包.jar` 检查现成产物；原故障包应在此处失败。静态检查只证明映射条目一致，不替代实际的类转换或模组交互验证。

发布前还需验证最终安装包：

1. 执行 `./gradlew build compatibilityFullCheck productionVerificationJar`。
2. 新建独立游戏实例，使用实际发布版 Forge、AE2、GT 及需要验证的可选模组；复制所需配置与脚本，不使用玩家存档。
3. 在该实例中安装 `build/libs/apeiron-<版本>.jar`（不能用 `-dev.jar`），并加入 `build/verification/apeiron-production-verification.jar`。
4. 用正常启动器启动客户端。验证模组会加载当前启用的 Mixin 目标（包括延迟加载的界面类），新建单人世界并实际登录。玩家仍在世界中且集成服务端在登录后至少运行 200 Tick 时，写入 `production-verification-passed.txt` 并正常关闭客户端。
5. 可用 Java 参数 `-Dapeiron.verify.mods=<模组ID>,<模组ID>` 指定必须加载的可选集成。进世界后还会用测试玩家账户验证超过 long 上限的无线扣电；装有 Infinity Cell 时，验证已安装通道的大数存取和 NBT 往返。确认进程成功退出且本轮生成成功文件；文件记录实际 JAR 的 SHA-256 及指定模组的版本。发布时使用同一个 JAR。

正式安装验证需要已有的完整游戏环境，未默认加入每次日常构建。验证模组独立位于 `src/productionVerification`，不会打入发布 JAR 或源码包，验证完成后不应安装到玩家实例。
