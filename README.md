# 基于 RMI 技术的远程英汉互译词典应用

一个纯 JDK（Java 8+）实现的 Java RMI 实验项目，包含：
- 公共接口模块（`common`）
- 服务端模块（`server`）
- 客户端模块（`client`）

功能支持：
- 英文 -> 中文
- 中文 -> 英文
- 词典不存在时返回 `null`（客户端展示为“词典中不存在”）
- 客户端循环输入，输入 `exit` 退出

---

## 1. 项目结构

```text
study/分布式
├── common
│   └── src/com/example/dictionary/common
│       ├── RmiConfig.java
│       ├── Translator.java
│       └── TranslatorRemote.java
├── server
│   └── src/com/example/dictionary/server
│       ├── ServerMain.java
│       ├── TranslatorRemoteImpl.java
│       └── TranslatorService.java
└── client
    └── src/com/example/dictionary/client
        └── ClientMain.java
```

---

## 2. 环境要求

- 操作系统：Windows / Linux / macOS 均可
- JDK：**Java 8 或以上**
- 关键要求：`javac` 必须可用（仅安装 JRE 不够）

检查命令：

```bash
java -version
javac -version
```

---

## 3. 词典说明

服务端使用 `HashMap` 初始化词典（内存存储，无数据库），包含至少 10 组英汉词条（当前为 12 组）：

- hello <-> 你好
- world <-> 世界
- computer <-> 计算机
- network <-> 网络
- java <-> Java
- dictionary <-> 词典
- student <-> 学生
- teacher <-> 老师
- book <-> 书
- school <-> 学校
- data <-> 数据
- algorithm <-> 算法

---

## 4. 本地运行（同一台机器）

在项目根目录执行：

```bash
cd /home/UserLFY/LFY/study/分布式
mkdir -p out/common out/server out/client

javac -encoding UTF-8 -d out/common $(find common/src -name "*.java")
javac -encoding UTF-8 -cp out/common -d out/server $(find server/src -name "*.java")
javac -encoding UTF-8 -cp out/common -d out/client $(find client/src -name "*.java")
```

### 4.1 启动服务端（终端1）

```bash
cd /home/UserLFY/LFY/study/分布式
java -cp out/common:out/server com.example.dictionary.server.ServerMain 127.0.0.1 1099 TranslatorService 1100
```

参数说明：
- `127.0.0.1`：服务端对外地址（跨机器时必须改成真实内网/公网 IP）
- `1099`：RMI Registry 端口
- `TranslatorService`：服务名
- `1100`：远程对象导出端口（固定端口，便于防火墙放行）

### 4.2 启动客户端（终端2）

```bash
cd /home/UserLFY/LFY/study/分布式
java -cp out/common:out/client com.example.dictionary.client.ClientMain 127.0.0.1 1099 TranslatorService
```

### 4.3 交互示例

```text
> hello
翻译结果: 你好
> 学生
翻译结果: student
> unknown
词典中不存在: unknown
> exit
客户端已退出。
```

---

## 5. 两台电脑跨机器部署测试

示例：
- 服务端机器 IP：`192.168.1.10`
- 客户端机器 IP：`192.168.1.20`

### 5.1 服务端机器操作

编译并启动服务端：

```bash
cd /home/UserLFY/LFY/study/分布式
mkdir -p out/common out/server
javac -encoding UTF-8 -d out/common $(find common/src -name "*.java")
javac -encoding UTF-8 -cp out/common -d out/server $(find server/src -name "*.java")
java -cp out/common:out/server com.example.dictionary.server.ServerMain 192.168.1.10 1099 TranslatorService 1100
```

要点：
- `ServerMain` 第一个参数务必传服务端真实 IP，不能写 `127.0.0.1`
- 保证客户端可访问服务端 `1099` 和 `1100` 端口

### 5.2 防火墙端口放行

Linux（ufw）示例：

```bash
sudo ufw allow 1099/tcp
sudo ufw allow 1100/tcp
```

Windows（管理员命令行）示例：

```bat
netsh advfirewall firewall add rule name="RMI Registry 1099" dir=in action=allow protocol=TCP localport=1099
netsh advfirewall firewall add rule name="RMI Object 1100" dir=in action=allow protocol=TCP localport=1100
```

### 5.3 客户端机器操作

编译并启动客户端：

```bash
cd /home/UserLFY/LFY/study/分布式
mkdir -p out/common out/client
javac -encoding UTF-8 -d out/common $(find common/src -name "*.java")
javac -encoding UTF-8 -cp out/common -d out/client $(find client/src -name "*.java")
java -cp out/common:out/client com.example.dictionary.client.ClientMain 192.168.1.10 1099 TranslatorService
```

---

## 6. 常见问题与解决

### 6.1 `javac: command not found`

原因：只安装了 JRE，未安装 JDK。  
解决：安装 JDK（Java 8+），并确认 `javac -version` 有输出。

### 6.2 `Connection refused` / 无法连接服务端

检查：
- 服务端是否在运行
- 客户端连接的 IP/端口是否正确
- 网络是否互通（同网段、可 ping）
- 防火墙是否放行 `1099` 和 `1100`

### 6.3 `NotBoundException: TranslatorService`

原因：客户端查找服务名和服务端绑定服务名不一致。  
解决：两端统一为同一个 `serviceName`（例如 `TranslatorService`）。

### 6.4 `ClassNotFoundException` / `NoClassDefFoundError`

原因：启动时 classpath 缺少公共模块。  
解决：客户端和服务端启动都要包含 `out/common`。

### 6.5 能连注册中心但调用时报错

常见原因：`java.rmi.server.hostname` 设置错误。  
解决：服务端启动参数中的 `host` 必须是客户端可达 IP。

---

## 7. 代码要点说明

- 严格保留了实验要求的接口定义：`Translator#translate(String str)`。
- 为满足 RMI 远程调用，额外提供了 `TranslatorRemote`（继承 `Remote`，方法抛 `RemoteException`）。
- 服务端将业务逻辑与远程暴露分层：
  - `TranslatorService`：词典业务逻辑
  - `TranslatorRemoteImpl`：RMI 远程对象包装
- 客户端提供输入校验、连接异常处理与循环交互。

---

## 8. 适合提交实验报告的验证点

- 本地回环地址测试（`127.0.0.1`）
- 跨机器 IP 测试（`192.168.x.x`）
- 英文翻中文 / 中文翻英文 / 不存在词条 / 空输入 / `exit` 退出
- 端口与服务名可配置性演示

