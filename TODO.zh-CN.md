# GreenEnergy 路线图

当前里程碑：Fabric 1.20.1 的太阳能与制氢链（氢流体、储氢罐、电解槽、氢发电机）已完成，并已移植到 1.21.1 的 Fabric + NeoForge 分支。下一步：地热。

## 已完成

- [x] Fabric 1.20.1 上的太阳能面板 + BlockEntity
- [x] 太阳能阵列控制器，支持最多 64 块水平面板
- [x] 太阳能面板与阵列控制器配方，含配方进度解锁
- [x] 太阳能发电的 GameTest（能量推送、阵列形状、昼夜天气倍率、天空光判定）
- [x] 氢流体、储氢罐、电解槽与氢发电机，含配方与配方进度解锁
- [x] 储氢、电解与氢发电的 GameTest

## 计划内容

- [ ] 储氢罐的方块内流体渲染（BER）
- [ ] 地热探测 / 热源检测
- [ ] 地热发电机
- [ ] 太阳能面板等级与升级
- [ ] 夜间或特定维度下的太阳能行为（如果确定设计）
- [ ] 配方、掉落表、标签、进度
- [ ] 自定义创造模式标签
- [ ] 配置项
- [ ] 能量显示 / GUI
- [x] Jade 显示储能与流体（使用 Jade 自带 provider）
- [ ] 可选的 TOP 集成

## 移植与基础设施

- [x] 1.21.1 Fabric + NeoForge 分支（共享 `common/` 源码，Fabric Loom + ModDevGradle，已移植 Fabric GameTest；未使用 Architectury API）
- [ ] 1.21.1 分支的 NeoForge GameTest
- [ ] 26.1.2 Architectury 分支（Fabric + NeoForge）
- [ ] 各分支、各 loader 的自动构建
- [ ] 关服与区块卸载的集成测试

## 暂不计划

除非用户明确改变范围，以下内容暂不支持：

- 风能
- 水能
- 核能
