# 基于SpringBoot+Vue的潮玩盲盒抽盒与库存盲池管理系统

**项目编号** `NEW-025`  
**技术栈** Spring Boot / Vue / MySQL

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 NEW-025，基于SpringBoot+Vue的潮玩盲盒抽盒与库存盲池管理系统」。具体材料以回复为准。

## 项目简介

建立盲池库存与概率公示机制，用户在线抽盒即时出结果并锁定库存，支持重复款兑换、端盒购买与集卡成就，全流程概率可查、库存可对。

盲盒的核心是「不知道抽到啥」，但很多小商家用 Excel 记库存，抽到稀有款没货、重复款无法置换，概率也不公示，容易引发投诉。

#### 适用角色

- **玩家**　抽盒、查看结果、兑换重复款、集卡。
- **运营**　系列与盲池配置、概率设置、活动。

#### 核心功能

**盲池配置**

- **概率设置**　千分比配置，总和必须为 1000。
- **库存联动**　抽中即扣减，售罄自动下架。

**抽盒体验**

- **单抽/连抽**　支持十连，结果逐张揭晓。
- **概率公示**　系列页展示各款概率。

**兑换与集卡**

- **重复款兑换**　换积分或指定普通款。
- **集卡进度**　按系列展示已集/未集。
- **端盒保底**　购买整盒保证不重复。

#### 业务流程与规则

**核心业务流程**

运营创建系列与款式，配置各款概率与库存。玩家选择系列抽盒，支付后系统按概率随机并锁定库存。开出结果即时展示，稀有款触发特效。重复款可申请兑换为积分或指定普通款。集齐一套可申请端盒保底或成就奖励。

**关键业务规则**

同一系列所有款式概率之和必须等于 1000‰。库存为 0 的款式不再进入随机池，其概率按比例分配给其他款。抽盒记录需保存概率快照，用于事后核对。端盒购买保证 12 款不重复。

#### 系统设计

- **分层约定**　Controller 只做参数校验与协议转换，业务规则全部落在 Service，Mapper 只负责数据访问。跨表事务在 Service 层用 @Transactional 声明，禁止在 Controller 中开启事务。

#### 业务数据

- **盲盒系列**　相关记录包括系列名、封面、单抽价格、端盒价格、在售、下架。
- **款式**　相关记录包括系列、款式名、普通、稀有、隐藏、概率、库存、图片。
- **抽盒记录**　相关记录包括玩家、系列、抽中款式、抽取时概率、抽取时间、关联订单。
- **重复款兑换**　相关记录包括玩家、抽盒记录、换积分、换指定款、目标款式、获得积分、待处理、已完成。
- **集卡进度**　相关记录包括玩家、系列、已集款式 ID、是否集齐。

#### 技术栈与数据关联

案例采用 Spring Boot、MyBatis-Plus、Vue 3、Element Plus 和 MySQL。前端按角色提供操作页面、详情和查询入口，后端集中处理数据校验和业务状态，数据库保存流程各阶段产生的记录。阅读项目时可以先用盲盒系列、款式、抽盒记录定位核心数据，再对照页面操作前后的记录变化。查看业务页面时，可以把当前状态、提交人和处理结果放在一起核对。同一条记录从办理页面进入汇总查询之后，可以继续按对应业务条件回查详情，便于解释统计结果来自哪些操作。

## 界面截图

[![项目界面 1](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/01.jpg)
[![项目界面 2](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/02.jpg)

[![项目界面 3](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/03.jpg)
[![项目界面 4](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/04.jpg)

[![项目界面 5](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/05.jpg)
[![项目界面 6](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-025/10.jpg)

### 功能要点

- 盲池配置

- 抽盒体验

- 兑换与集卡

### 演示视频

原项目包含演示视频。联系时发送「领取项目 NEW-025」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
