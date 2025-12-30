# ==========================================================================
# CentOS 7 Docker 部署指南 - 傻瓜式教程
# 适用于纯净环境（无 Java, Node, MySQL, Redis, MongoDB, Jenkins）
# ==========================================================================

## 目录
1. [安装 Docker & Docker Compose](#1-安装-docker--docker-compose)
2. [创建项目目录结构](#2-创建项目目录结构)
3. [配置环境变量](#3-配置环境变量)
4. [首次启动](#4-首次启动)
5. [验证部署](#5-验证部署)
6. [常用运维命令](#6-常用运维命令)
7. [配置 Jenkins](#7-配置-jenkins)
8. [配置 Ngrok](#8-配置-ngrok)

---

## 1. 安装 Docker & Docker Compose

### 1.1 安装 Docker

```bash
# 卸载旧版本（如果有）
sudo yum remove docker \
                docker-client \
                docker-client-latest \
                docker-common \
                docker-latest \
                docker-latest-logrotate \
                docker-logrotate \
                docker-engine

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

---

## 2. 创建项目目录结构

```bash
# 创建项目根目录
sudo mkdir -p /opt/shopping
cd /opt/shopping

# 创建目录结构
mkdir -p data/{mysql,redis,mongo,jenkins_home}
mkdir -p config/{nginx,mysql,mongo}
mkdir -p logs/{backend,nginx}
mkdir -p upload

# 设置权限
sudo chmod -R 755 /opt/shopping
sudo chown -R 1000:1000 /opt/shopping/data/jenkins_home  # Jenkins 用户
```

### 目录结构预览

```
/opt/shopping/
├── docker-compose.yml      # 服务编排
├── Dockerfile.backend      # 后端构建
├── Dockerfile.frontend     # 前端构建
├── Jenkinsfile            # CI/CD 流水线
├── .env                   # 环境变量（从 .env.example 复制）
├── pom.xml                # Maven 配置
├── src/                   # 后端源码
├── frontend/              # 前端源码
│   ├── h5/
│   └── admin/
├── sql/
│   └── init.sql          # 数据库初始化脚本
├── config/
│   ├── nginx/
│   │   └── nginx.conf
│   ├── mysql/
│   │   └── init.sql      # 复制自 sql/init.sql
│   └── mongo/
│       └── init-mongo.js
├── data/                  # 持久化数据（自动生成）
│   ├── mysql/
│   ├── redis/
│   ├── mongo/
│   └── jenkins_home/
├── logs/                  # 日志文件
│   ├── backend/
│   └── nginx/
└── upload/                # 上传文件
```

---

## 3. 首次启动

### 3.1 分发配置文件

> **说明**: `mkdir -p` 目录已存在不会报错，`\cp -rf` 强制覆盖已存在的文件/文件夹。

```bash
cd /opt/shopping

# 创建目录结构 (已存在则跳过)
mkdir -p config/{nginx,mysql,mongo}
mkdir -p data/{mysql,redis,mongo,jenkins_home}
mkdir -p logs/{backend,nginx}
mkdir -p upload

# 复制配置文件到根目录 (强制覆盖)
\cp -rf deploy/docker-compose.yml .
\cp -rf deploy/Dockerfile.backend .
\cp -rf deploy/Dockerfile.frontend .
\cp -rf deploy/Jenkinsfile .
\cp -rf deploy/.env.example .env

# 复制配置到各目录 (强制覆盖)
\cp -rf deploy/config/nginx/nginx.conf config/nginx/
\cp -rf deploy/config/mongo/init-mongo.js config/mongo/
\cp -rf sql/init.sql config/mysql/

# 设置 Jenkins 目录权限
chown -R 1000:1000 data/jenkins_home
```

### 3.2 配置环境变量 (可选)

> 默认密码已设置为 `123456`，如需修改请编辑 `.env` 文件：

```bash
vi .env
```

### 3.3 启动数据库服务

```bash
# 先启动数据库，等待健康检查通过
docker compose up -d mysql redis mongo

# 查看状态，等待所有数据库变为 healthy
docker compose ps

# 查看日志确认启动成功
docker compose logs mysql redis mongo
```

### 3.4 构建并启动应用

```bash
# 构建并启动所有服务
docker compose up -d --build

# 查看所有服务状态
docker compose ps
```

### 4.4 启动 Jenkins

```bash
# 获取 Jenkins 初始密码
docker compose logs jenkins | grep -A 2 "initialAdminPassword"

# 或者直接从文件读取
docker exec shopping-jenkins cat /var/jenkins_home/secrets/initialAdminPassword
```

---

## 5. 验证部署

### 5.1 检查服务状态

```bash
# 查看所有容器状态
docker compose ps

# 期望输出：所有服务 State 为 "Up" 或 "healthy"
```

### 5.2 测试网络连通性

```bash
# 测试后端是否能连接数据库
docker exec shopping-backend sh -c "nc -zv mysql 3306 && echo 'MySQL OK'"
docker exec shopping-backend sh -c "nc -zv redis 6379 && echo 'Redis OK'"
docker exec shopping-backend sh -c "nc -zv mongo 27017 && echo 'MongoDB OK'"
```

### 5.3 测试访问

```bash
# 测试 Nginx 健康检查
curl http://localhost:8080/health

# 测试 API
curl http://localhost:8080/api/health

# 测试 Jenkins
curl http://localhost:8081
```

### 5.4 浏览器访问

| 服务 | 地址 |
|------|------|
| H5 前端 | http://服务器IP:8080 |
| Admin 后台 | http://服务器IP:8080/admin |
| API 接口 | http://服务器IP:8080/api |
| Swagger 文档 | http://服务器IP:8080/swagger-ui |
| Jenkins | http://服务器IP:8081 |

---

## 6. 常用运维命令

### 6.1 日志查看

```bash
# 查看所有服务日志
docker compose logs -f

# 查看特定服务日志
docker compose logs -f app-backend
docker compose logs -f gateway
docker compose logs -f mysql

# 只看最近 100 行
docker compose logs --tail 100 app-backend
```

### 6.2 服务管理

```bash
# 重启服务
docker compose restart app-backend

# 停止服务
docker compose stop

# 启动服务
docker compose start

# 停止并删除容器（保留数据）
docker compose down

# 停止并删除容器和卷（危险！会删除数据）
docker compose down -v
```

### 6.3 更新应用（不影响数据库）

```bash
# 只更新应用服务
docker compose up -d --build --no-deps app-backend gateway

# 或者使用 Jenkins 自动部署
```

### 6.4 数据库备份

```bash
# MySQL 备份
docker exec shopping-mysql mysqldump -u root -p${MYSQL_ROOT_PASSWORD} yijia > backup_$(date +%Y%m%d).sql

# MongoDB 备份
docker exec shopping-mongo mongodump --host localhost --port 27017 --authenticationDatabase admin -u root -p${MONGO_ROOT_PASSWORD} --out /tmp/backup
docker cp shopping-mongo:/tmp/backup ./mongo_backup_$(date +%Y%m%d)
```

---

## 7. 配置 Jenkins

### 7.1 首次登录

1. 访问 `http://服务器IP:8081`
2. 输入初始密码（从日志获取：`docker exec shopping-jenkins cat /var/jenkins_home/secrets/initialAdminPassword`）
3. 安装推荐插件
4. **创建管理员账户**：
   - 用户名: `admin`
   - 密码: `123456`
   - 确认密码: `123456`
   - 全名: `Administrator`
   - 邮箱: 随意填写

### 7.2 安装必要插件

- Git plugin
- Pipeline
- Docker Pipeline
- Blue Ocean (可选，更好的 UI)

### 7.3 配置 Git 凭据

1. 进入 **Manage Jenkins** → **Credentials**
2. 添加 **Username with password** 类型凭据
3. ID 设置为 `git-credentials`（与 Jenkinsfile 中的 GIT_CREDENTIALS 一致）

### 7.4 创建流水线

1. 新建任务 → 流水线
2. 配置 Git 仓库地址
3. 脚本路径设置为 `Jenkinsfile`

---

## 8. 配置 Ngrok

### 8.1 安装 Ngrok

```bash
# 下载 Ngrok
curl -O https://bin.equinox.io/c/bNyj1mQVY4c/ngrok-v3-stable-linux-amd64.tgz

# 解压
tar xvzf ngrok-v3-stable-linux-amd64.tgz

# 移动到系统目录
sudo mv ngrok /usr/local/bin/

# 验证安装
ngrok version
```

### 8.2 配置 Ngrok

```bash
# 登录 ngrok.com 获取 authtoken
ngrok config add-authtoken YOUR_AUTH_TOKEN
```

### 8.3 启动隧道

```bash
# 启动隧道，将公网流量转发到本地 8080
ngrok http 8080

# 后台运行
nohup ngrok http 8080 > /dev/null 2>&1 &
```

### 8.4 获取公网地址

```bash
# 查看 Ngrok 状态
curl http://localhost:4040/api/tunnels
```

---

## 常见问题

### Q1: 容器启动失败，提示端口被占用

```bash
# 查找占用端口的进程
sudo netstat -tlnp | grep 8080
sudo kill -9 <PID>
```

### Q2: MySQL 连接被拒绝

检查 Spring Boot 配置是否使用了 Docker 服务名 `mysql` 而不是 `localhost`。

### Q3: Jenkins 无法构建 Docker 镜像

确保 `/var/run/docker.sock` 正确挂载，并且 Jenkins 容器以 root 用户运行。

### Q4: 数据丢失

检查 `docker-compose.yml` 中的 volumes 配置是否正确，确保使用了相对路径 `./data/` 挂载到宿主机。

---

## 附录：快速命令汇总

```bash
# 一键部署
cd /opt/shopping && docker compose up -d --build

# 查看状态
docker compose ps

# 查看日志
docker compose logs -f

# 重启应用
docker compose restart app-backend gateway

# 更新应用
docker compose up -d --build --no-deps app-backend gateway
```
