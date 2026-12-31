<div align="center">

# 🛍️ 京特卖商城 · AI 赋能全栈电商系统

**Vue 3 + Spring Boot 3 + MySQL + Redis + PyTorch LSTM 价格预测 + 讯飞星火 AI 导购**

[![Vue](https://img.shields.io/badge/Vue-3.3.4-4FC08D?style=flat-square&logo=vuedotjs&logoColor=white)](https://vuejs.org/)
[![Element Plus](https://img.shields.io/badge/Element_Plus-2.9.8-409EFF?style=flat-square&logo=element&logoColor=white)](https://element-plus.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.1.3-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![PyTorch](https://img.shields.io/badge/PyTorch-LSTM-EE4C2C?style=flat-square&logo=pytorch&logoColor=white)](https://pytorch.org/)
[![Flask](https://img.shields.io/badge/Flask-2.0+-000000?style=flat-square&logo=flask&logoColor=white)](https://flask.palletsprojects.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-Cache-DC382D?style=flat-square&logo=redis&logoColor=white)](https://redis.io/)

<p>
  <a href="#-项目亮点">项目亮点</a> •
  <a href="#-系统架构">系统架构</a> •
  <a href="#-功能模块">功能模块</a> •
  <a href="#-目录结构">目录结构</a> •
  <a href="#-快速开始">快速开始</a> •
  <a href="#-价格预测-api">价格预测 API</a>
</p>

</div>

---

## 📖 项目简介

**京特卖商城** 是一套前后端分离、融合 **深度学习与大语言模型能力** 的全栈电商与运营管理平台。系统包含 **C 端在线商城**、**B 端综合运营管理后台**、**Java 业务核心服务** 以及 **Python 深度学习价格预测微服务** 四大部分。

除覆盖「浏览选品 → 购物车 → 结算下单 → 支付宝支付 → 收货评价」完整交易闭环外，项目重点落地了 **LSTM 商品明日价格预测**、**基于余弦相似度的协同过滤推荐** 以及 **讯飞星火 AI 智能购物助手** 三大智能化特性。

---

## ✨ 项目亮点

| 亮点模块 | 核心实现与技术细节 |
| :--- | :--- |
| 📈 **LSTM 商品价格预测** | 独立 Python + Flask 推理服务，基于 **3 层 PyTorch LSTM（hidden_size=256）+ BatchNorm + 对数尺度回归** 对时间特征与商品独热编码建模，预测商品明日价格及涨跌趋势；后端通过 `PricePredictionScheduler` 定时同步刷新。 |
| 🎯 **协同过滤个性化推荐** | 后端 `RecommendServiceImpl` 融合用户**已完成订单（权重 2）**与**有效收藏（权重 1）**构建用户-商品行为矩阵，基于 **User-CF 余弦相似度** 定时计算并生成首页「为你推荐」。 |
| 🤖 **讯飞星火 AI 智能导购** | 集成讯飞星火大模型（`SparkAuthUtils` 鉴权 + 多轮会话上下文缓存），支持商品选购咨询、促销问答、退款与售后流程自助解答。 |
| 💳 **完整交易与支付闭环** | 接入 **支付宝 SDK（沙箱支付）**、收货地址管理、购物车实时库存校验、待支付倒计时及 `OrderScheduler` 超时订单自动关闭机制。 |
| 🔐 **多方式认证与多账号隔离** | 支持**账号密码登录、QQ 邮箱验证码登录、邮箱找回密码**；基于 **JWT + Redis** 校验会话，前端支持多标签页独立登录不同账号。 |
| 📊 **ECharts 可视化数据看板** | 管理后台内置 4 大交互图表（热销商品排行、分类数量统计、用户增长趋势、订单状态分布）及 9 大运营管理模块。 |

---

## 🏗️ 系统架构

```mermaid
flowchart TB
    subgraph Client["前端应用层 (mall_system · Vue 3 + Vite + Element Plus)"]
        MallUI["C端商城前台：首页 / 商品 / 价格预测 / 购物车 / 订单 / AI导购 / 资讯"]
        AdminUI["B端管理后台：ECharts看板 / 商品 / 分类 / 订单 / 评价 / 用户 / 内容"]
    end

    subgraph Core["Java 业务核心层 (xupt · Spring Boot 3.1.3 + Java 17)"]
        Auth["认证与拦截器 (JWT + Login/Admin Interceptor)"]
        Biz["核心业务服务 (商品 / 订单 / 支付 / 购物车 / 评价 / 资讯 / 公告)"]
        Rec["个性化推荐引擎 (User-CF 协同过滤)"]
        Sched["定时调度中心 (超时关单 / 推荐计算 / 预测刷新)"]
    end

    subgraph AI["AI 与算法服务层"]
        Flask["Python Flask 价格预测微服务 :5000 (PyTorch 3层LSTM)"]
        Spark["讯飞星火大模型 API (多轮对话导购)"]
    end

    subgraph Infra["数据与第三方基础设施"]
        MySQL[("MySQL 8.0 业务持久化")]
        Redis[("Redis Token与缓存")]
        Alipay["支付宝 SDK 在线支付"]
        OSS["阿里云 OSS / 本地图片存储"]
        Mail["SMTP 邮箱验证码服务"]
    end

    MallUI -->|Vite Proxy / REST API| Auth
    AdminUI -->|Vite Proxy / REST API| Auth
    Auth --> Biz
    Auth --> Rec
    Biz --> MySQL
    Biz --> Redis
    Biz --> Alipay
    Biz --> OSS
    Biz --> Mail
    Rec --> MySQL
    Sched --> Biz
    Sched --> Flask
    Biz -->|HTTP POST /predict| Flask
    Biz -->|API 鉴权对话| Spark
```

---

## 🧩 功能模块

### 1. C 端在线商城（用户前台）
- **首页导览**：轮播图展示、分类快捷导航、最新公告栏、「为你推荐」个性化商品、热销商品榜单
- **商品浏览与详情**：关键词搜索、分类筛选、商品图文详情、**明日价格预测与涨跌趋势提示**、买家星级评价分页
- **购物与交易**：购物车增删改数量与库存预警、收货地址管理、确认订单、支付宝在线支付（含支付成功/失败回跳）、订单全生命周期管理（待付款倒计时 / 取消 / 确认收货 / 去评价）
- **互动与内容**：商品收藏夹、我的评价中心、商城资讯列表与详情阅读、**星火 AI 智能导购聊天室**
- **个人中心**：个人资料与头像上传、邮箱验证码登录与找回密码

### 2. B 端运营管理后台（管理员）
- **数据看板**：用户 / 商品 / 订单 / 分类统计卡片 + 热销商品、分类占比、用户增长、订单状态 4 大 ECharts 图表 + 最近订单列表
- **交易管理**：商品上下架与多图管理、商品分类维护、全站订单查询与发货流转、用户评价审核与统计
- **内容运营**：首页轮播图配置、商城资讯文章发布、系统公告推送
- **用户权限**：用户列表管理、管理员个人资料维护

---

## 🛠️ 技术栈

| 层级 | 技术选型 |
| :--- | :--- |
| **前端** | Vue 3.3、Vue Router 4、Vite 4、Element Plus 2.9、Axios、ECharts 5.6、Sass |
| **后端** | Java 17、Spring Boot 3.1.3、MyBatis / MyBatis-Plus 3.5、PageHelper、JWT (`java-jwt`)、Spring Mail |
| **AI / 算法** | Python 3、Flask 2、PyTorch 2.6+ (LSTM)、NumPy、scikit-learn、Joblib、讯飞星火大模型 |
| **存储与三方** | MySQL 8.0、Redis、支付宝 SDK (`alipay-sdk-java`)、阿里云 OSS |

---

## 📁 目录结构

```text
keshe/
├── mall_system/                 # 前端工程（Vue 3 + Vite + Element Plus）
│   ├── src/
│   │   ├── api/                 # 接口封装（mall 前台模块 + 后台管理 + spark + pricePrediction）
│   │   ├── layout/              # 导航栏与布局组件
│   │   ├── router/              # 路由表与多角色权限守卫
│   │   ├── stores/              # 用户会话状态管理
│   │   └── views/
│   │       ├── home/            # 商城首页
│   │       ├── mall/            # 商城前台（商品/详情/购物车/结算/订单/支付/AI助手/资讯/个人中心）
│   │       └── admin/           # 后台管理（看板/用户/商品/分类/订单/评价/轮播/文章/公告）
│   └── vite.config.js           # 开发代理配置（转发至 :8080）
│
├── xupt/                        # 后端工程（Spring Boot 3.1.3 + Java 17）
│   └── src/main/
│       ├── java/com/example/xupt/
│       │   ├── config/          # 支付宝 / 讯飞星火 / Web / RestTemplate 配置
│       │   ├── controller/      # 20+ REST 控制器（商品/订单/支付/推荐/预测/星火AI等）
│       │   ├── interceptors/    # JWT 登录拦截器 & 管理员权限拦截器
│       │   ├── scheduler/       # 定时任务（超时关单 / 推荐刷新 / 价格预测）
│       │   ├── service/         # 业务逻辑层（含协同过滤推荐实现）
│       │   └── mapper/ & pojo/  # MyBatis 映射与数据实体
│       └── resources/
│           ├── sql/mall.sql     # 数据库初始化建表脚本
│           └── application.yml  # 后端配置文件
│
├── app.py                       # Python Flask 价格预测微服务（默认端口 5000）
├── models/                      # PyTorch 预训练 LSTM 模型权重（best_model.pth / global_model.pth）
├── scalers/                     # 特征标准化器与商品映射（feature_scaler.joblib）
├── price_history.csv            # 商品历史价格训练数据集
├── requirements.txt             # Python 推理服务依赖
└── test_api.py                  # 价格预测接口测试脚本
```

---

## 🚀 快速开始

### 环境要求
- **JDK 17+** & **Maven 3.8+**
- **Node.js 16+** & **npm**
- **Python 3.9+**
- **MySQL 8.0** & **Redis**

### 1. 初始化数据库与 Redis
1. 在 MySQL 中创建数据库 `mall_system`，导入 [`xupt/src/main/resources/sql/mall.sql`](xupt/src/main/resources/sql/mall.sql) 与 [`xupt/src/main/resources/cart.sql`](xupt/src/main/resources/cart.sql)。
2. 启动本地 Redis 服务（默认端口 `6379`）。

### 2. 配置并启动 Spring Boot 后端（端口 `8080`）
修改 `xupt/src/main/resources/application.yml` 中的数据库连接、Redis、本地上传路径、邮箱 SMTP、讯飞星火及支付宝沙箱配置，然后启动：

```bash
cd xupt
mvn spring-boot:run
```

> [!IMPORTANT]
> 请勿将真实的数据库密码、邮箱授权码、讯飞星火 `apiKey/apiSecret`、支付宝私钥或阿里云 OSS 密钥直接提交到公开仓库，建议使用环境变量或本地 `application-local.yml` 管理。

### 3. 启动 Python LSTM 价格预测服务（端口 `5000`）
确保 `models/` 目录下包含 `best_model.pth`（或 `global_model.pth`），`scalers/` 下包含 `feature_scaler.joblib`：

```bash
pip install -r requirements.txt
python app.py
# 服务启动于 http://localhost:5000
```

### 4. 启动 Vue 3 前端应用（端口 `5173`）

```bash
cd mall_system
npm install
npm run dev
# 浏览器访问 http://localhost:5173
```

---

## 📡 价格预测 API

<details>
<summary>点击展开 Python Flask 价格预测微服务接口说明（<code>http://localhost:5000</code>）</summary>

### 1. 获取支持预测的商品 ID 列表
- **接口**：`GET /products`
- **响应示例**：
```json
{
  "success": true,
  "message": "获取可用商品ID成功",
  "data": {
    "available_product_ids": [2, 3, 4, 5, 6, 7, 8, 9, 10]
  }
}
```

### 2. 预测指定日期的商品价格
- **接口**：`POST /predict`
- **请求体**：
```json
{
  "product_id": 5,
  "date": "2025/05/26"
}
```
- **响应示例**：
```json
{
  "success": true,
  "message": "预测成功",
  "data": {
    "product_id": 5,
    "date": "2025/05/26",
    "predicted_price": 7709.66,
    "formatted_price": "¥7709.66"
  }
}
```

- **常见状态码**：`400` 请求参数错误（日期格式需为 `YYYY/MM/DD` 或商品 ID 不支持）；`500` 服务器内部错误。

</details>

---

## 📄 开源说明

本项目为全栈电商与 AI 算法融合课程设计实践项目，欢迎交流与二次开发。
