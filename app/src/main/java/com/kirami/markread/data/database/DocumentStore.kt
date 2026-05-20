package com.kirami.markread.data.database

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File

class DocumentStore(private val context: Context) {

    private val gson = Gson()
    private val storeFile = File(context.filesDir, "documents.json")
    private val versionFile = File(context.filesDir, "demo_version.txt")
    private val documentsFlow = MutableStateFlow<List<DocumentEntity>>(emptyList())

    init {
        runBlocking(Dispatchers.IO) {
            var docs = loadFromDisk()
            if (docs.isEmpty() || isDemoOutdated()) {
                versionFile.writeText("2")
                docs = createDemoDocuments()
                saveToDisk(docs)
            }
            documentsFlow.value = docs
        }
    }

    private fun isDemoOutdated(): Boolean {
        return try {
            versionFile.readText().trim() != "2"
        } catch (_: Exception) {
            true
        }
    }

    private fun createDemoDocuments(): List<DocumentEntity> {
        val now = System.currentTimeMillis()
        val demoContent = """
# 📖 MarkRead 使用指南

欢迎使用 MarkRead！这是一款简洁优雅的 Markdown 文档阅读器。

---

## 🚀 快速开始

### 导入文档
1. 点击首页右下角的 **+** 按钮
2. 在文件选择器中找到 `.md` 文件
3. 选择后自动导入并显示在列表中

### 阅读文档
- 点击文档卡片即可进入阅读模式
- 阅读进度会自动保存，下次打开自动恢复

### 管理文档
- **删除**：点击文档卡片右侧的删除图标
- **搜索**：点击顶部的搜索图标，输入关键词
- **排序**：点击排序图标，按名称/日期/大小排序
- **收藏**：（即将上线）

---

## ⚙️ 功能设置

### 主题切换
在设置页面可选择：
- **跟随系统**：自动适配系统亮/暗模式
- **亮色模式**：白色背景
- **深色模式**：黑色背景

### 阅读设置
阅读页面支持：
- **字体大小**：点击顶部 `Aa` 图标，拖动滑块调节（12~24sp）
- **行间距**：同上，可调节行距（1.0~2.5）
- **护眼模式**：暖黄色背景，减少蓝光刺激

### 目录导航
点击顶部目录图标，可快速跳转到文档各章节标题位置。

---

## 📝 Markdown 语法示例

### 文本样式

**粗体文本** — 使用 `**双星号**`

*斜体文本* — 使用 `*单星号*`

~~删除线文本~~ — 使用 `~~双波浪线~~`

`行内代码` — 使用反引号包裹

### 引用

> 这是一段引用文字。
> 引用可以换行继续。
>
> > 引用还可以嵌套。

### 列表

1. 有序列表第一项
2. 有序列表第二项
   - 嵌套无序列表
   - 继续嵌套

- 无序列表项
- 另一项

### 代码块

```kotlin
// Kotlin 代码示例
data class Document(
    val id: String,
    val title: String,
    val content: String
)

fun readDocument(id: String): Document {
    // 在这里读取文档
    return Document(id, "示例", "内容")
}
```

```python
# Python 代码示例
def hello():
    print("Hello MarkRead!")
```

### 表格

| 功能 | 状态 | 说明 |
|------|------|------|
| 文档导入 | ✅ | 支持 .md 文件 |
| Markdown 渲染 | ✅ | 完整语法支持 |
| 阅读进度 | ✅ | 自动保存恢复 |
| 中英文切换 | ✅ | 即时切换 |
| 代码高亮 | ✅ | 多种语言支持 |

### 分割线

---

---

## 💡 使用技巧

- **导入后文件会自动复制到应用内部**，即使原文件被删除也不影响阅读
- **搜索支持标题和内容匹配**，输入关键词即实时过滤
- **目录导航自动识别 h1~h6 标题**，点击即可跳转
- **护眼模式与深色模式可同时使用**，在深色主题下开启护眼会有更好的阅读体验

---

*MarkRead v1.0 - 祝你阅读愉快！*
        """.trimIndent()

        return listOf(
            DocumentEntity(
                id = "demo-1",
                title = "MarkRead 使用指南",
                filePath = "",
                content = demoContent,
                lastModified = now,
                fileSize = demoContent.length.toLong(),
                createdAt = now
            )
        )
    }

    private fun loadFromDisk(): List<DocumentEntity> {
        return try {
            if (storeFile.exists()) {
                val json = storeFile.readText()
                if (json.isBlank()) return emptyList()
                val type = object : TypeToken<List<DocumentEntity>>() {}.type
                val result: List<DocumentEntity>? = gson.fromJson(json, type)
                result ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Timber.e(e)
            try {
                val backup = File(context.filesDir, "documents.json.bak")
                storeFile.copyTo(backup, overwrite = true)
            } catch (_: Exception) {}
            storeFile.delete()
            emptyList()
        }
    }

    private fun saveToDisk(documents: List<DocumentEntity>) {
        try {
            val json = gson.toJson(documents)
            storeFile.writeText(json)
        } catch (e: Exception) {
            Timber.e(e)
        }
    }

    fun getAllDocuments(): Flow<List<DocumentEntity>> = documentsFlow

    suspend fun getDocumentById(id: String): DocumentEntity? {
        return documentsFlow.value.find { it.id == id }
    }

    fun searchDocuments(query: String): Flow<List<DocumentEntity>> {
        return documentsFlow.map { list ->
            list.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.content.contains(query, ignoreCase = true)
            }
        }
    }

    suspend fun insertDocument(document: DocumentEntity) {
        val current = withContext(Dispatchers.IO) {
            val list = documentsFlow.value.toMutableList()
            val index = list.indexOfFirst { it.id == document.id }
            if (index >= 0) list[index] = document
            else list.add(0, document)
            saveToDisk(list)
            list
        }
        documentsFlow.value = current
    }

    suspend fun updateDocument(document: DocumentEntity) {
        insertDocument(document)
    }

    suspend fun deleteDocumentById(id: String) {
        val current = withContext(Dispatchers.IO) {
            val list = documentsFlow.value.toMutableList()
            list.removeAll { it.id == id }
            saveToDisk(list)
            list
        }
        documentsFlow.value = current
    }

    suspend fun updateReadingProgress(id: String, progress: Float) {
        val current = withContext(Dispatchers.IO) {
            val list = documentsFlow.value.toMutableList()
            val index = list.indexOfFirst { it.id == id }
            if (index >= 0) {
                list[index] = list[index].copy(readingProgress = progress)
                saveToDisk(list)
            }
            list
        }
        documentsFlow.value = current
    }

    fun getDocumentCount(): Flow<Int> {
        return documentsFlow.map { it.size }
    }
}