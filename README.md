# 📖 MarkRead

一款简洁优雅的 Android Markdown 文档阅读器。

## 功能特性

- **文档导入** — 通过系统文件选择器导入 `.md` 文件
- **Markdown 渲染** — 支持标题、列表、表格、代码块、引用、图片等完整语法
- **阅读进度** — 自动保存阅读位置，下次打开自动恢复
- **目录导航** — 自动识别文档标题层级，点击快速跳转
- **字体调节** — 自由调整字体大小（12~24sp）和行间距（1.0~2.5）
- **护眼模式** — 暖黄色背景，减少蓝光刺激
- **主题切换** — 亮色/深色/跟随系统，即时切换无需重启
- **文档搜索** — 支持标题和内容的实时搜索，匹配文字高亮
- **文档排序** — 按名称、日期、文件大小排序
- **中英文切换** — 应用界面语言即时切换
- **代码块样式** — 代码块等宽字体 + 背景色区分（无需注解处理器）
- **分享文档** — 一键分享文档内容

## 技术栈

| 技术 | 用途 |
|------|------|
| Kotlin | 开发语言 |
| Jetpack Compose + Material 3 | UI 框架 |
| Clean Architecture (MVVM) | 架构模式 |
| Koin | 依赖注入 |
| Markwon | Markdown 解析与渲染 |
| Gson | JSON 序列化 |
| Navigation Compose | 页面路由 |
| Kotlin Coroutines + Flow | 异步与反应式编程 |
| Timber | 日志记录 |

## 项目结构

```
app/src/main/java/com/kirami/markread/
├── data/                    # 数据层
│   ├── database/            # JSON 文件持久化（DocumentStore）
│   ├── file/                # 文件读写管理（FileManager）
│   └── repository/          # 仓库实现
├── domain/                  # 领域层
│   ├── model/               # 领域模型
│   ├── repository/          # 仓库接口
│   └── usecase/             # 业务用例
├── di/                      # 依赖注入（Koin）
├── ui/                      # 表现层
│   ├── components/          # 通用组件（MarkdownViewer, DocumentCard, AppIcon）
│   ├── home/                # 首页（文档列表）
│   ├── reader/              # 阅读页面
│   ├── settings/            # 设置页面
│   ├── navigation/          # 页面导航
│   └── theme/               # 主题、颜色、字符串管理
└── MainActivity.kt          # Activity 入口
```

## 环境要求

- **最低 SDK**: Android 7.0 (API 24)
- **目标 SDK**: Android 16 (API 36)
- **开发工具**: Android Studio
- **JDK**: 17+

## 构建与运行

### 调试构建

```bash
gradlew assembleDebug
```

APK 输出位置：`app/build/outputs/apk/debug/app-debug.apk`

### 发布构建

```bash
gradlew assembleRelease
```

APK 输出位置：`app/build/outputs/apk/release/app-release-unsigned.apk`

> ⚠️ 发布版 APK 需签名后方可安装。签名方式：
> 1. Android Studio: `Build → Generate Signed Bundle/APK`
> 2. 或配置 `app/build.gradle.kts` 中的 `signingConfigs.release`

## 应用截图

| 首页 | 阅读页 | 设置页 |
|------|--------|--------|
| 文档列表、搜索、排序 | Markdown 渲染、字体调节 | 主题切换、语言切换 |

## 使用指南

### 导入文档
1. 点击首页右下角 **+** 按钮
2. 在文件选择器中选取 `.md` 文件
3. 自动导入并显示在文档列表中

### 阅读与管理
- **阅读**：点击文档卡片进入阅读模式
- **搜索**：点击顶部搜索图标输入关键词
- **排序**：点击排序图标切换排序方式
- **删除**：点击卡片右侧删除图标（需确认）
- **分享**：阅读页顶部分享按钮

### 阅读设置
- **字体**：阅读页点击 `Aa` 图标，拖动滑块调节
- **行距**：同上面板可调节行间距
- **护眼**：阅读页字体面板中开启/关闭

## 开源许可

本项目基于 Apache License 2.0 开源。
