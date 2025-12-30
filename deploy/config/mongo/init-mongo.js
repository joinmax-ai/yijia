// ==========================================================================
// MongoDB 初始化脚本
// 创建应用数据库和用户
// ==========================================================================

// 切换到 admin 数据库进行用户管理
db = db.getSiblingDB('admin');

// 创建应用数据库
db = db.getSiblingDB('shopping');

// 创建应用用户
db.createUser({
    user: 'shopping',
    pwd: '123456',
    roles: [
        { role: 'readWrite', db: 'shopping' }
    ]
});

// 创建初始集合
db.createCollection('chat_messages');
db.createCollection('operation_logs');

// 创建索引
db.chat_messages.createIndex({ "memberId": 1, "createdAt": -1 });
db.chat_messages.createIndex({ "sessionId": 1 });
db.operation_logs.createIndex({ "createTime": -1 });
db.operation_logs.createIndex({ "operName": 1 });

print('MongoDB 初始化完成!');
