# NetWorkFrame 后台服务器

## 安装依赖

npm install

## 启动服务器

npm start

或使用开发模式（自动重启）：

npm run dev

## API接口

### 1. 健康检查
- **GET** `/api/health`
- 返回服务器状态

### 2. 获取用户列表
- **GET** `/api/users`
- 返回所有用户

### 3. 获取用户详情
- **GET** `/api/users/:id`
- 参数: id - 用户ID

### 4. 创建用户
- **POST** `/api/users`
- Body: `{ "username": "用户名", "email": "邮箱" }`

### 5. 用户登录
- **POST** `/api/auth/login`
- Body: `{ "username": "用户名", "password": "密码" }`
- 测试密码: `password123`

## 注意事项

- Android模拟器访问使用 `http://10.0.2.2:3000`
- 真机测试需要将IP改为电脑的局域网IP
- 服务器默认运行在端口 3000


# NetWorkFrame - Android网络框架示例

## 项目结构

NetWorkFrame/ 
├── app/ # Android应用 
│ └── src/main/java/com/goals/network/ 
│ ├── client/ # 网络客户端 
│ │ └── RetrofitClient.kt 
│ ├── data/ # 数据模型 
│ │ └── Models.kt 
│ ├── exception/ # 异常处理 
│ │ └── NetworkException.kt 
│ ├── repository/ # 数据仓库 
│ │ └── NetworkRepository.kt 
│ ├── service/ # API接口 
│ │ └── ApiService.kt 
│ └── MainActivity.kt # 主界面 
└── server/ # Node.js后台 
├── server.js # 服务器主文件 
└── package.json # 依赖配置


## 技术栈

### Android端
- **Retrofit 2.9.0** - HTTP客户端
- **OkHttp 4.12.0** - 网络请求
- **Kotlin Coroutines** - 异步编程
- **Gson** - JSON序列化
- **MVVM架构** - 清晰的分层设计

### 后端
- **Node.js** - 运行环境
- **Express** - Web框架
- **CORS** - 跨域支持

## 功能特性

### 1. 完善的网络框架
- ✅ Retrofit + OkHttp集成
- ✅ 统一的API响应格式
- ✅ 拦截器配置（日志、Header）
- ✅ 超时设置
- ✅ HTTPS支持（可选）

### 2. 异常处理
- ✅ 网络错误（无网络、超时）
- ✅ 服务器错误（5xx）
- ✅ API错误（业务逻辑错误）
- ✅ 友好的错误提示

### 3. 异步处理
- ✅ Kotlin协程
- ✅ 主线程安全
- ✅ Loading状态管理

### 4. 示例功能
- ✅ 获取用户列表
- ✅ 获取用户详情
- ✅ 用户登录
- ✅ 创建用户

## 快速开始

### 1. 启动后台服务器

bash 
cd server 
npm install 
npm start


服务器将在 `http://localhost:3000` 启动

### 2. 运行Android应用

在Android Studio中：
1. 同步Gradle项目
2. 连接模拟器或真机
3. 运行应用

### 3. 测试功能

点击界面上的按钮测试不同的网络请求：
- **获取用户列表** - GET /api/users
- **获取用户详情** - GET /api/users/1
- **登录测试** - POST /api/auth/login
- **创建用户** - POST /api/users

## 网络配置说明

### Android模拟器
- 访问地址: `http://10.0.2.2:3000`
- 已在 `RetrofitClient.kt` 中配置

### 真机测试
需要修改 `RetrofitClient.kt` 中的 `BASE_URL`:

private const val BASE_URL = "http://你的电脑IP:3000/api/"

并在手机上允许HTTP明文传输（已配置 `android:usesCleartextTraffic="true"`）

## 扩展建议

1. **添加ViewModel** - 更好地管理UI相关数据
2. **Room数据库** - 本地缓存
3. **依赖注入** - 使用Hilt或Koin
4. **JWT认证** - 真实的Token验证
5. **WebSocket** - 实时通信
6. **图片加载** - 集成Glide或Coil
7. **单元测试** - 测试网络层逻辑

## 常见问题

### Q: 请求失败显示"网络连接失败"
A: 确保后台服务器正在运行，检查网络连接

### Q: 真机无法访问
A: 修改BASE_URL为电脑局域网IP，确保手机和电脑在同一网络

### Q: 如何查看网络日志
A: 在Logcat中搜索 "OkHttp"，Debug模式下会显示完整请求/响应

## 许可证

MIT License


