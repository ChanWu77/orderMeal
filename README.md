# orderMeal — 員工餐廳高併發訂餐與效能驗證平台

一個以「**高併發系統設計 + 效能驗證**」為核心的示範專案，而非單純的 CRUD 點餐系統。
平台模擬員工餐廳在尖峰時段對同一熱門菜色的瞬間搶單情境，驗證**防超賣（oversell）**機制，
並透過即時儀表板觀察 QPS、延遲分佈（P50/P95/P99）、成功/售罄/錯誤比例與即時庫存。

---

## ✨ 核心特色

- **兩層防超賣防線**：Redis Lua 原子扣減（第一層）+ 資料庫條件更新（第二層），理論超賣次數恆為 0。
- **快取讀路徑**：菜單與單一菜色走 Redis cache-aside，降低資料庫壓力。
- **效能可視化**：Micrometer + Actuator/Prometheus 匯出指標，並提供前端易消費的彙總端點。
- **壓測友善**：提供 `reset`（重設庫存）與 `verify`（超賣驗證）端點，方便壓測前後掛載。
- **多環境切換**：同一套程式碼可在 H2（免 Docker）、MySQL（Docker Compose）、PostgreSQL（Render 雲端）間切換，無需改動 Java 邏輯。

---

## 🧱 技術棧

| 層級 | 技術 |
|------|------|
| 後端語言 | Java 8 |
| 後端框架 | Spring Boot 2.7.x（Web / Validation / JPA / Data Redis / Actuator） |
| 資料庫 | H2（本機）／MySQL 8（Docker）／PostgreSQL（Render） |
| 快取 / 原子扣減 | Redis 7（Lettuce） |
| 指標 | Micrometer + Spring Boot Actuator + Prometheus endpoint |
| 前端 | React 18 + TypeScript + Vite + Tailwind CSS + ECharts |
| 容器化 | Docker / Docker Compose |
| 雲端部署 | Render（Blueprint `render.yaml`） |

---

## 🏗️ 系統架構

```mermaid
graph LR
    subgraph Client
        FE[React + TS + Tailwind + ECharts]
    end

    subgraph Backend[Spring Boot Backend]
        API[REST Controller]
        SVC[Order / Stock Service 熱點路徑]
        METRIC[Metrics / Actuator]
    end

    subgraph Infra
        RDS[(Redis 庫存原子扣減 + 快取)]
        DB[(DB 訂單 + 最終庫存)]
    end

    FE -->|HTTP JSON| API
    API --> SVC
    SVC --> RDS
    SVC --> DB
    API --> METRIC
    FE -->|輪詢指標| METRIC
```

### 訂餐熱點路徑（防超賣）

1. **第一層（Redis 原子扣減）**：以 Lua 腳本在 Redis 中原子性地 check-and-decrement 庫存，
   擋掉絕大多數併發請求。腳本見 [`deduct_stock.lua`](src/main/resources/lua/deduct_stock.lua)。
2. **第二層（資料庫條件更新）**：寫入訂單時以 `UPDATE ... WHERE stock > 0` 作為最終保證；
   受影響列數為 0 代表無庫存，回滾並退還 Redis 計數。

```mermaid
sequenceDiagram
    participant U as User
    participant C as Controller
    participant S as OrderService
    participant R as Redis Lua
    participant D as DB

    U->>C: POST /api/orders
    C->>S: placeOrder(dishId, userId, qty)
    S->>R: EVAL 原子扣減庫存
    alt Redis 庫存不足
        R-->>S: -1 已售罄
        S-->>C: 409 SOLD_OUT
    else Redis 扣減成功
        R-->>S: 剩餘庫存
        S->>D: UPDATE stock WHERE stock>0
        alt 受影響列數 = 0
            D-->>S: 0 rows
            S->>R: INCR 退還庫存
            S-->>C: 409 SOLD_OUT
        else 成功
            D->>D: INSERT order + order_item
            S-->>C: 201 Created
        end
    end
    C-->>U: 回應 記錄延遲與結果 metric
```

---

## 📁 專案結構

```
orderMeal/
├─ pom.xml                      # Maven（Spring Boot 2.7 / Java 8）
├─ Dockerfile                   # 後端多階段建置
├─ docker-compose.yml           # mysql + redis + backend
├─ render.yaml                  # Render 一鍵部署 Blueprint
├─ plans/                       # 設計與部署文件
│  ├─ design.md
│  └─ deploy-render.md
├─ src/main/java/org/example/
│  ├─ OrderMealApplication.java
│  ├─ config/                   # DataSeeder, MetricsSampler, RedisConfig, WebConfig
│  ├─ controller/               # Menu / Order / Admin / Metrics
│  ├─ service/                  # OrderService, StockService, MetricsService...
│  │  └─ stock/                 # StockBackend (Redis / InMemory 實作)
│  ├─ repository/               # Dish / Order / OrderItem
│  ├─ entity/                   # Dish, Order, OrderItem
│  ├─ dto/                      # 請求 / 回應物件
│  └─ exception/                # GlobalExceptionHandler, SoldOutException...
├─ src/main/resources/
│  ├─ application.yml           # local profile（H2）
│  ├─ application-docker.yml    # docker profile（MySQL）
│  ├─ application-render.yml    # render profile（PostgreSQL）
│  ├─ db/schema.sql
│  └─ lua/deduct_stock.lua
└─ frontend/                    # React + TS + Tailwind + ECharts
   └─ src/
      ├─ api/                   # axios client + 型別
      ├─ components/            # MenuCard, StatCard, Charts
      ├─ pages/                 # OrderPage, DashboardPage
      ├─ hooks/                 # usePolling（輪詢 metrics）
      └─ types/
```

---

## 🚀 快速開始

### 方式一：本機最速（H2，免 Docker）

後端預設 `local` profile，使用內嵌 H2，不需安裝資料庫；若本機有 Redis 會自動連線，否則退回記憶體庫存後端。

```bash
# 1. 啟動後端（port 8080）
./mvnw spring-boot:run        # Windows 可用 mvnw.cmd

# 2. 啟動前端（port 5173，走 proxy 連 8080）
cd frontend
npm install
npm run dev
```

啟動後 [`DataSeeder`](src/main/java/org/example/config/DataSeeder.java) 會自動植入排骨/雞腿/素食便當與牛肉麵等範例菜色。

- 前端：<http://localhost:5173>
- 後端 API：<http://localhost:8080/api/menu>
- H2 Console：<http://localhost:8080/h2-console>

### 方式二：完整環境（Docker Compose：MySQL + Redis + Backend）

```bash
docker compose up --build
```

啟動後端（`docker` profile，連 MySQL 8 與 Redis 7）於 <http://localhost:8080>。
前端仍以 Vite dev server 本機啟動：

```bash
cd frontend && npm install && npm run dev
```

---

## 🔌 REST API

### 使用者 / 訂餐

| Method | Path | 說明 |
|--------|------|------|
| GET  | `/api/menu`         | 取得菜單（走 Redis 快取） |
| GET  | `/api/dishes/{id}`  | 取得單一菜色與即時庫存 |
| POST | `/api/orders`       | 下訂（熱點路徑，防超賣） |
| GET  | `/api/orders/{id}`  | 查詢訂單 |

`POST /api/orders` 請求：
```json
{ "userId": "emp-1001", "dishId": 1, "quantity": 1 }
```
成功回應（201）：
```json
{ "orderId": 9001, "status": "CREATED", "remainingStock": 142 }
```
售罄回應（409）：
```json
{ "code": "SOLD_OUT", "message": "庫存不足" }
```

### 管理 / 壓測準備

| Method | Path | 說明 |
|--------|------|------|
| POST | `/api/admin/dishes`           | 新增菜色 |
| POST | `/api/admin/reset`            | 重設庫存並同步 Redis（壓測前呼叫） |
| GET  | `/api/admin/verify?dishId={id}` | 驗證無超賣（壓測後呼叫） |

`POST /api/admin/reset` 請求：
```json
{ "dishId": 1, "stock": 500 }
```

`GET /api/admin/verify` 回應（見 [`VerifyResponse`](src/main/java/org/example/dto/VerifyResponse.java)）：
```json
{
  "dishId": 1,
  "dishName": "排骨便當",
  "initialStock": 500,
  "availableStock": 0,
  "successfulQuantity": 500,
  "oversell": false,
  "message": "無超賣"
}
```

### 指標 / 監控

| Method | Path | 說明 |
|--------|------|------|
| GET | `/actuator/prometheus` | Prometheus 格式原始指標 |
| GET | `/actuator/health`     | 健康檢查 |
| GET | `/api/metrics/summary` | 前端儀表板用彙總指標 |

`/api/metrics/summary` 彙總結構見 [`MetricsSummary`](src/main/java/org/example/dto/MetricsSummary.java)：
總請求數、成功/售罄/錯誤數、估算 QPS、延遲 P50/P95/P99/Max/Mean（毫秒）、
超賣次數、各菜色即時庫存，以及 QPS 與 P95 延遲的時間序列（供折線圖）。

---

## 📊 效能指標

透過 Micrometer 自訂與內建指標：

- `order_requests_total{result="success|sold_out|error"}`：請求計數器
- `order_latency_seconds`：延遲 Timer → 導出 P50 / P95 / P99
- `oversell_count`：超賣驗證（理論上恆為 0）
- 即時庫存 Gauge、JVM / HikariCP / HTTP 伺服器內建指標

前端**效能儀表板** `/dashboard` 以輪詢（polling）`/api/metrics/summary` 更新：

- QPS 即時折線圖
- 延遲 P50/P95/P99 折線圖
- 成功 vs 售罄 vs 錯誤 長條圖
- 各菜色即時庫存
- 超賣驗證卡片（綠色 = 0 超賣，紅色 = 偵測到超賣）

---

## 🧪 壓力測試整合（Gatling，選用）

本專案的 API 設計對壓測友善：訂餐端點**無狀態**、以 `userId` 參數化，
並提供 `reset` / `verify` 端點可掛在 simulation 的 `before` / `after` 階段。

建議整合步驟：
1. 在 [`pom.xml`](pom.xml) 加入 `gatling-maven-plugin` 與 `gatling-charts-highcharts`。
2. 建立 `OrderSimulation`（feeder 餵不同 `userId`，scenario：reset → 並發下訂 → verify）。
3. 以 `mvn gatling:test` 產出 HTML 報告。

建議壓測情境：50 / 200 / 500 / 1000 並發使用者對同一熱門菜色下訂。

---

## ☁️ 部署到 Render（免費方案）

專案已附 [`render.yaml`](render.yaml) Blueprint，可一鍵建立 PostgreSQL + Key Value(Redis) + 後端 Web Service + 前端 Static Site。
完整步驟與環境變數對照見 [`plans/deploy-render.md`](plans/deploy-render.md)。

重點環境變數：

| 元件 | 變數 | 說明 |
|------|------|------|
| 後端 | `SPRING_PROFILES_ACTIVE=render` | 啟用 PostgreSQL profile |
| 後端 | `DB_HOST` / `DB_PORT` / `DB_NAME` / `JDBC_DATABASE_USERNAME` / `JDBC_DATABASE_PASSWORD` | PostgreSQL 連線 |
| 後端 | `SPRING_REDIS_URL` | Redis 連線字串 |
| 前端 | `VITE_API_BASE_URL` | 後端公開網址（含 `https://`，結尾不加 `/`） |

> 免費方案後端閒置 15 分鐘會休眠，Demo 前先手動開啟 `/actuator/health` 暖機。

---

## 📝 多環境 Profile 對照

| Profile | 資料庫 | 快取 | 啟用方式 |
|---------|--------|------|----------|
| `local`（預設） | H2（記憶體） | Redis（有則連，無則退回記憶體庫存） | 直接啟動 Spring Boot |
| `docker`  | MySQL 8 | Redis 7 | `docker compose up` |
| `render`  | PostgreSQL | Key Value(Redis) | Render 設 `SPRING_PROFILES_ACTIVE=render` |

對應設定檔：[`application.yml`](src/main/resources/application.yml)、
[`application-docker.yml`](src/main/resources/application-docker.yml)、
[`application-render.yml`](src/main/resources/application-render.yml)。

---

## 📚 延伸文件

- 設計文件：[`plans/design.md`](plans/design.md)
- 部署指南：[`plans/deploy-render.md`](plans/deploy-render.md)

