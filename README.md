# 时光存信馆（TimeLetter）全栈项目

包含三个子项目：

| 目录 | 说明 |
|------|------|
| `backend/` | Spring Boot 3.3 + Java 17 + MySQL，REST API |
| `mobile-app/` | Vue 3 + Vite + Capacitor（用户端，可打包 Android） |
| `admin-web/` | Vue 3 + Vite + Element Plus（运营管理后台） |

## 一、数据库

- 库名：`time_letter`（JDBC URL 已带 `createDatabaseIfNotExist=true`，MySQL 用户需有 `CREATE` 权限，或手动建库）。
- 用户表在库中实体名为 **`tl_user`**（避免与 MySQL 保留字 `user` 冲突），字段：`phone`、**`password_hash`（BCrypt 登录密码）**、`created_at` 等；`gesture_password` 列保留可空，不再使用。
- 订单表名：`payment_order`（避免 `order` 保留字）。
- 其余表名：`letter`、`service_order`、`product`、`app_notification`、`admin_log`。

### 环境变量（生产必配）

| 变量 | 说明 |
|------|------|
| `MYSQL_PASSWORD` | MySQL 密码（默认 `123456` 仅本地） |
| `AES_SECRET_KEY` | 任意字符串，服务端用 SHA-256 派生 32 字节 AES-256 密钥 |
| `JWT_SECRET` | JWT 签名用密钥字符串（建议 ≥32 字符） |
| `ADMIN_API_TOKEN` | 运营后台请求头 `X-Admin-Token` 的值（默认 `timeletter-admin-dev-token`） |
| `ALIPAY_APP_ID` / `ALIPAY_PRIVATE_KEY` | 预留，对接支付宝时填写 |

## 二、运行后端

```powershell
cd TimeLetter\backend
.\mvnw.cmd spring-boot:run
```

默认端口：`http://localhost:8081`（与常见 8080 项目错开，避免冲突）。

### 模拟支付回调

创建信件后会得到 `orderId`。支付成功后由支付平台回调；本地可手动 POST：

```powershell
curl -X POST http://localhost:8081/api/order/pay-callback -H "Content-Type: application/json" -d "{\"orderId\":1,\"tradeNo\":\"MOCK001\",\"success\":true}"
```

成功后会将订单置为 `SUCCESS`，信件从 `PENDING_PAY` 变为 `SEALED`；若套餐为 **PREMIUM**（含人工寄语），会生成 `service_order` 待办。

## 三、运行用户端（mobile-app）

```powershell
cd TimeLetter\mobile-app
npm install
npm run dev
```

浏览器访问终端提示的地址（默认 `http://localhost:5173`），Vite 已将 `/api` 代理到 `8081`。

### 打包 Android（Capacitor）

```powershell
npm run build
npx cap add android
npx cap sync
npx cap open android
```

在 Android Studio 中编译安装。**防截图/防录屏**需在原生侧集成 Capacitor 插件（如 `FLAG_SECURE`），本仓库仅保留说明位。

## 四、运行运营后台（admin-web）

```powershell
cd TimeLetter\admin-web
npm install
npm run dev
```

浏览器访问 `http://localhost:5174`。在页面顶部填写 **`X-Admin-Token`**（需与后端 `ADMIN_API_TOKEN` 一致，默认 `timeletter-admin-dev-token`），再点「刷新全部」。

## 五、主要 API 摘要

- `POST /api/user/register`、`POST /api/user/login`（请求体 `{ phone, password }`，返回 JWT，7 天）
- `GET /api/products`（无需登录）
- `POST /api/letter/create`（Bearer JWT）：服务端 **AES-256-GCM** 加密 `contentText` 与 `images` JSON 后入库；生成封存号 `TSyyyyMMdd` + 6 位字母数字；创建 `PENDING` 订单
- `POST /api/order/pay-callback`：模拟/支付平台回调
- `POST /api/order/create-vas`：增值订单
- `GET /api/letter/my-letters`、`GET /api/letter/expiring-soon`、`POST /api/letter/unseal`、`POST /api/letter/destroy`、`POST /api/letter/renew`
- 运营：`GET/POST /api/admin/*`（请求头 `X-Admin-Token`）

定时任务：每天 8:00 扫描未来 **3 天**内到期的封存信，发送站内通知（`app_notification`），并允许 `early_unseal_allowed` 提前解封（需 `unseal` 时 `acknowledgeEarlyUnlock: true`）。

## 六、OSS 说明

`POST /api/letter/destroy` 会尝试解析加密图片列表并调用 **`OssStubService`**（当前仅打日志）。接入阿里云 OSS 时在该类中实现真实删除即可。
