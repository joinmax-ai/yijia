# ==========================================================================
# CentOS 7 Docker 部署指南 - 傻瓜式教程
# 适用于纯净环境（无 Java, Node, MySQL, Redis, MongoDB, Jenkins）
# ==========================================================================

## 目录

1. [安装 Docker](#1-安装-docker)
2. [首次启动基础服务](#2-首次启动基础服务)
3. [配置 Jenkins](#3-配置-jenkins)
4. [验证部署](#4-验证部署)
5. [常用运维命令](#5-常用运维命令)
6. [配置 Ngrok](#6-配置-ngrok)

---

## 1. 安装 Docker

```bash
# 卸载旧版本（如果有）
sudo yum remove docker docker-client docker-client-latest docker-common docker-latest docker-latest-logrotate docker-logrotate docker-engine

# 安装依赖
sudo yum install -y yum-utils device-mapper-persistent-data lvm2

# 添加 Docker 官方仓库
sudo yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo

# 安装 Docker
sudo yum install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin

# 启动 Docker
sudo systemctl start docker
sudo systemctl enable docker

# 验证安装
docker --version
docker compose version
```

### 1.1 配置 Docker DNS (重要！)

> ⚠️ **必须配置**：否则 Docker 构建时可能无法解析域名（如 Maven 仓库、npm 仓库等）。

```bash
# 配置 Docker 守护进程的 DNS
cat > /etc/docker/daemon.json << 'EOF'
{
  "dns": ["8.8.8.8", "114.114.114.114"]
}
EOF

# 重启 Docker 服务
systemctl restart docker
```

---

## 2. 首次启动基础服务

### 2.1 分发配置文件

> **说明**: `mkdir -p` 目录已存在不会报错，`\cp -rf` 强制覆盖已存在的文件/文件夹。

```bash
cd /opt/shopping

# 创建目录结构
mkdir -p config/{nginx,mysql,mongo}
mkdir -p data/{mysql,redis,mongo,jenkins_home}
mkdir -p logs/{backend,nginx}
mkdir -p upload

# 复制配置文件到根目录
\cp -rf deploy/docker-compose.yml .
\cp -rf deploy/Dockerfile.backend .
\cp -rf deploy/Dockerfile.frontend .
\cp -rf deploy/Jenkinsfile .
\cp -rf deploy/.env.example .env

# 复制配置到各目录
\cp -rf deploy/config/nginx/nginx.conf config/nginx/
\cp -rf deploy/config/mongo/init-mongo.js config/mongo/
\cp -rf sql/init.sql config/mysql/

# 设置 Jenkins 目录权限
chown -R 1000:1000 data/jenkins_home
```

### 2.2 配置环境变量 (可选)

> 默认密码已设置为 `123456`，如需修改请编辑 `.env` 文件：

```bash
vi .env
```

### 2.3 启动数据库和 Jenkins

```bash
# 启动数据库和 Jenkins
docker compose up -d mysql redis mongo jenkins

# 查看状态，等待所有服务变为 healthy
docker compose ps

# 查看 Jenkins 启动日志
docker compose logs -f jenkins
```

### 2.4 测试数据库连通性

```bash
# 使用临时容器测试数据库连通性
docker run --rm --network shopping_app_net alpine sh -c "nc -zv mysql 3306 && echo 'MySQL OK'"
docker run --rm --network shopping_app_net alpine sh -c "nc -zv redis 6379 && echo 'Redis OK'"
docker run --rm --network shopping_app_net alpine sh -c "nc -zv mongo 27017 && echo 'MongoDB OK'"
```

---

## 3. 配置 Jenkins

### 3.1 获取初始密码

```bash
docker exec shopping-jenkins cat /var/jenkins_home/secrets/initialAdminPassword
```

### 3.2 首次登录

1. 访问 `http://服务器IP:8081`
2. 输入上一步获取的初始密码
3. 安装推荐插件
4. **创建管理员账户**：
   - 用户名: `admin`
   - 密码: `123456`

### 3.3 安装必要插件

在 **Manage Jenkins** -> **Plugins** -> **Available plugins** 中搜索并安装：

- **Git**
- **Pipeline**
- **Docker Pipeline**
- **Localization: Chinese (Simplified)** (中文汉化包)
- **Blue Ocean** (可选，界面更好看)

### 3.4 配置 Git 凭据

1. 进入 **Manage Jenkins** → **Credentials**
2. 添加 **Username with password** 类型凭据
3. ID 设置为 `git-credentials`

### 3.5 创建流水线任务

1. 新建任务 → 流水线
2. 配置 Git 仓库地址
3. 脚本路径设置为 `Jenkinsfile`
4. 保存并点击 **Build Now** 触发构建

> **构建成功后**，后端和前端将自动部署，`shopping-backend` 和 `shopping-nginx` 容器会启动。

---

## 4. 验证部署

> ⚠️ **注意**: 以下测试需要 Jenkins 构建成功后才能执行

### 4.1 检查所有服务状态

```bash
docker compose ps
# 期望输出：所有服务 State 为 "Up" 或 "healthy"
```

### 4.2 测试访问

```bash
# 测试 Nginx 健康检查
curl http://localhost:8080/health

# 测试 API
curl http://localhost:8080/api/health

# 测试 Jenkins
curl http://localhost:8081
```

### 4.3 浏览器访问

| 服务 | 地址 |
|------|------|
| H5 前端 | http://服务器IP:8080 |
| Admin 后台 | http://服务器IP:8080/admin |
| API 接口 | http://服务器IP:8080/api |
| Jenkins | http://服务器IP:8081 |

---

## 5. 常用运维命令

### 5.1 日志查看

```bash
# 查看所有服务日志
docker compose logs -f

# 查看特定服务日志
docker compose logs -f app-backend
docker compose logs -f nginx

# 查看宿主机后端日志
tail -f /opt/shopping/logs/backend/shopping.log
```

### 5.2 服务管理

```bash
# 重启服务
docker compose restart app-backend

# 停止服务
docker compose stop

# 启动服务
docker compose start

# 停止并删除容器（保留数据）
docker compose down
```

### 5.3 更新应用

```bash
# 通过 Jenkins 触发自动构建
# 或者手动更新：
docker compose up -d --build --no-deps app-backend nginx
```

### 5.4 数据库备份

```bash
# MySQL 备份
docker exec shopping-mysql mysqldump -u root -p123456 shopping > backup_$(date +%Y%m%d).sql

# MongoDB 备份
docker exec shopping-mongo mongodump --host localhost --port 27017 --authenticationDatabase admin -u root -p123456 --out /tmp/backup
docker cp shopping-mongo:/tmp/backup ./mongo_backup_$(date +%Y%m%d)
```

---

## 6. 配置 Ngrok

### 6.1 安装 Ngrok

```bash
curl -O https://bin.equinox.io/c/bNyj1mQVY4c/ngrok-v3-stable-linux-amd64.tgz
tar xvzf ngrok-v3-stable-linux-amd64.tgz
sudo mv ngrok /usr/local/bin/
ngrok version
```

### 6.2 配置并启动

```bash
# 登录 ngrok.com 获取 authtoken
ngrok config add-authtoken YOUR_AUTH_TOKEN

# 启动隧道
ngrok http 8080

# 后台运行
nohup ngrok http 8080 > /dev/null 2>&1 &
```

---

## 常见问题

### Q1: MySQL 启动失败，提示数据目录已存在

```bash
docker compose down
rm -rf data/mysql
mkdir -p data/mysql
docker compose up -d mysql
```

### Q2: 容器启动失败，提示端口被占用

```bash
sudo netstat -tlnp | grep 8080
sudo kill -9 <PID>
```

### Q3: Jenkins 无法构建 Docker 镜像

确保 `/var/run/docker.sock` 正确挂载，并且 Jenkins 容器以 root 用户运行。

---

## 快速命令汇总

```bash
# 一键部署基础服务
cd /opt/shopping && docker compose up -d mysql redis mongo jenkins

# 查看状态
docker compose ps

# 查看日志
docker compose logs -f

# 更新应用 (Jenkins 构建后)
docker compose up -d --build --no-deps app-backend nginx
```
