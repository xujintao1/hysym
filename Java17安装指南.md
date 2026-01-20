# Java 17 安装指南

## 问题说明

当前系统安装的是 Java 12，但项目需要 Java 17 才能正常编译和运行测试。

错误信息：
```
错误: 不支持发行版本 17
类文件具有错误的版本 61.0, 应为 56.0
```

## 解决方案

### 方案1: 下载并安装 Oracle JDK 17（推荐）

#### 步骤1: 下载 JDK 17
访问 Oracle 官网下载页面：
- https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html

或者使用 OpenJDK：
- https://adoptium.net/temurin/releases/?version=17

选择适合 Windows 的安装包（x64 Installer）

#### 步骤2: 安装 JDK 17
1. 运行下载的安装程序
2. 按照安装向导完成安装
3. 记住安装路径（例如：`C:\Program Files\Java\jdk-17`）

#### 步骤3: 配置环境变量

**设置 JAVA_HOME:**
1. 右键点击"此电脑" → "属性"
2. 点击"高级系统设置"
3. 点击"环境变量"
4. 在"系统变量"中，点击"新建"
   - 变量名：`JAVA_HOME`
   - 变量值：`C:\Program Files\Java\jdk-17`（你的实际安装路径）

**更新 Path 变量:**
1. 在"系统变量"中找到 `Path`，点击"编辑"
2. 删除或移动旧的 Java 路径到底部
3. 添加新条目：`%JAVA_HOME%\bin`
4. 将这个条目移到最上面（确保优先使用）

#### 步骤4: 验证安装
打开新的 PowerShell 窗口，运行：
```powershell
java -version
```

应该显示：
```
java version "17.0.x"
Java(TM) SE Runtime Environment (build 17.0.x+xx)
Java HotSpot(TM) 64-Bit Server VM (build 17.0.x+xx, mixed mode, sharing)
```

### 方案2: 使用 Chocolatey 安装（快速方式）

如果已安装 Chocolatey 包管理器：

```powershell
# 以管理员身份运行 PowerShell
choco install openjdk17
```

### 方案3: 使用 SDKMAN（适用于多版本管理）

如果需要管理多个 Java 版本，可以使用 SDKMAN：

1. 安装 SDKMAN（需要 WSL 或 Git Bash）
2. 运行：
```bash
sdk install java 17.0.9-tem
sdk use java 17.0.9-tem
```

## 验证配置

### 检查 Java 版本
```powershell
java -version
javac -version
```

### 检查 Maven 使用的 Java 版本
```powershell
cd backend
mvn -version
```

应该显示：
```
Apache Maven x.x.x
Maven home: ...
Java version: 17.0.x, vendor: Oracle Corporation
Java home: C:\Program Files\Java\jdk-17
```

## 运行测试

配置完成后，可以运行测试：

```powershell
# 使用脚本
.\run-backend-tests.ps1

# 或直接使用 Maven
cd backend
mvn clean test
```

## 常见问题

### Q1: 安装后仍显示 Java 12
**解决方案：**
- 关闭所有 PowerShell/CMD 窗口
- 重新打开新窗口
- 如果还不行，重启电脑

### Q2: Maven 仍使用旧版本 Java
**解决方案：**
检查 Maven 配置文件 `~/.mavenrc` 或 `M2_HOME/bin/mvn.cmd`，确保没有硬编码旧的 Java 路径。

### Q3: 多个 Java 版本冲突
**解决方案：**
1. 在环境变量 Path 中，确保 Java 17 的路径在最前面
2. 或者卸载旧版本的 Java

### Q4: 无法下载 Oracle JDK
**解决方案：**
使用 OpenJDK 替代：
- Adoptium (Eclipse Temurin): https://adoptium.net/
- Microsoft Build of OpenJDK: https://www.microsoft.com/openjdk
- Amazon Corretto: https://aws.amazon.com/corretto/

## 推荐的 Java 17 发行版

1. **Oracle JDK 17** - 官方版本，需要注册
2. **Eclipse Temurin 17** - 开源，推荐用于生产环境
3. **Microsoft Build of OpenJDK 17** - 微软维护，Windows 友好
4. **Amazon Corretto 17** - AWS 维护，免费

## 下载链接

### Eclipse Temurin (推荐)
- Windows x64: https://adoptium.net/temurin/releases/?version=17
- 选择 `.msi` 安装包

### Microsoft OpenJDK
- https://learn.microsoft.com/zh-cn/java/openjdk/download#openjdk-17

### Oracle JDK
- https://www.oracle.com/java/technologies/downloads/#java17

## 安装后的项目配置

安装 Java 17 后，项目配置已经正确：

```xml
<properties>
    <java.version>17</java.version>
    <mybatis-plus.version>3.5.4.1</mybatis-plus.version>
</properties>
```

Spring Boot 3.1.5 需要 Java 17 作为最低版本。

## 测试验证

安装完成后，运行以下命令验证：

```powershell
# 1. 验证 Java 版本
java -version

# 2. 清理并重新编译
cd backend
mvn clean compile

# 3. 运行测试
mvn test

# 4. 运行单个测试
mvn test -Dtest=BrandControllerTest
```

## 总结

- ✅ 项目需要 Java 17
- ✅ Spring Boot 3.x 需要 Java 17+
- ✅ 所有测试代码已准备就绪
- ⚠️ 需要先安装 Java 17 才能运行测试

安装 Java 17 后，所有测试将能够正常编译和运行。
