const express = require('express');
const cors = require('cors');
const bodyParser = require('body-parser');

const app = express();
const PORT = 3000;

// 中间件
app.use(cors());
app.use(bodyParser.json());

// 模拟数据库
let users = [
    { id: 1, username: '张三', email: 'zhangsan@example.com' },
    { id: 2, username: '李四', email: 'lisi@example.com' },
    { id: 3, username: '王五', email: 'wangwu@example.com' }
];

let nextId = 4;

// 统一响应格式
function sendResponse(res, code, message, data = null) {
    res.json({
        code: code,
        message: message,
        data: data
    });
}

// 健康检查
app.get('/api/health', (req, res) => {
    sendResponse(res, 200, '服务正常运行', { status: 'ok', timestamp: new Date().toISOString() });
});

// 获取所有用户
app.get('/api/users', (req, res) => {
    console.log('📋 获取用户列表');
    sendResponse(res, 200, '获取成功', users);
});

// 根据ID获取用户
app.get('/api/users/:id', (req, res) => {
    const userId = parseInt(req.params.id);
    console.log(`🔍 查询用户ID: ${userId}`);

    const user = users.find(u => u.id === userId);

    if (user) {
        sendResponse(res, 200, '获取成功', user);
    } else {
        sendResponse(res, 404, '用户不存在', null);
    }
});

// 创建用户
app.post('/api/users', (req, res) => {
    const { username, email } = req.body;
    console.log(`➕ 创建新用户: ${username}`);

    if (!username || !email) {
        return sendResponse(res, 400, '用户名和邮箱不能为空', null);
    }

    const newUser = {
        id: nextId++,
        username: username,
        email: email
    };

    users.push(newUser);
    console.log(`✅ 用户创建成功, ID: ${newUser.id}`);

    sendResponse(res, 201, '创建成功', newUser);
});

// 登录接口
app.post('/api/auth/login', (req, res) => {
    const { username, password } = req.body;
    console.log(`🔐 登录请求: ${username}`);

    if (!username || !password) {
        return sendResponse(res, 400, '用户名和密码不能为空', null);
    }

    // 简单模拟登录验证（实际项目中应该查询数据库并加密密码）
    if (password === 'password123') {
        const user = users.find(u => u.username === username) || {
            id: 999,
            username: username,
            email: `${username}@example.com`
        };

        const token = `mock_token_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`;

        console.log(`✅ 登录成功: ${username}`);
        sendResponse(res, 200, '登录成功', {
            token: token,
            user: user
        });
    } else {
        console.log(`❌ 登录失败: ${username}`);
        sendResponse(res, 401, '用户名或密码错误', null);
    }
});

// 启动服务器
app.listen(PORT, '0.0.0.0', () => {
    console.log(`🚀 服务器运行在 http://localhost:${PORT}`);
    console.log(`📱 Android模拟器访问地址: http://10.0.2.2:${PORT}`);
    console.log(`📊 API接口:`);
    console.log(`   GET  /api/health      - 健康检查`);
    console.log(`   GET  /api/users       - 获取用户列表`);
    console.log(`   GET  /api/users/:id   - 获取用户详情`);
    console.log(`   POST /api/users       - 创建用户`);
    console.log(`   POST /api/auth/login  - 用户登录`);
});
