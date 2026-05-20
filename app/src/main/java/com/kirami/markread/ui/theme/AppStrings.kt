package com.kirami.markread.ui.theme

object AppStrings {
    val appName get() = t("MarkRead", "MarkRead")

    // Home
    val search get() = t("搜索", "Search")
    val settings get() = t("设置", "Settings")
    val sort get() = t("排序", "Sort")
    val sortByName get() = t("按名称", "Name")
    val sortByDate get() = t("按日期", "Date")
    val sortBySize get() = t("按大小", "Size")
    val importAction get() = t("导入", "Import")
    val noDocuments get() = t("还没有文档\n点击右下角 + 导入", "No documents yet\nTap + to import")
    val noResults get() = t("没有找到匹配的文档", "No matching documents")
    val searchPlaceholder get() = t("搜索文档...", "Search documents...")
    val loadFailed get() = t("加载失败", "Load failed")

    // Reader
    val reading get() = t("阅读", "Reading")
    val back get() = t("返回", "Back")
    val share get() = t("分享", "Share")
    val toc get() = t("目录", "Contents")
    val noToc get() = t("无标题", "No headings")
    val font get() = t("字体", "Font")
    val lineSpacing get() = t("行距", "Spacing")
    val sepiaOn get() = t("护眼模式 ON", "Sepia ON")
    val sepiaOff get() = t("护眼模式 OFF", "Sepia OFF")
    val docNotFound get() = t("文档不存在", "Document not found")

    // Settings
    val appearance get() = t("外观", "Appearance")
    val themeSystem get() = t("跟随系统", "System")
    val themeLight get() = t("亮色", "Light")
    val themeDark get() = t("深色", "Dark")
    val language get() = t("语言", "Language")
    val langSystem get() = t("跟随系统", "System")
    val langZh get() = t("中文", "中文")
    val langEn get() = t("English", "English")
    val about get() = t("关于", "About")
    val version get() = t("MarkRead v1.0", "MarkRead v1.0")

    // Delete dialog
    val confirmDeleteTitle get() = t("确认删除", "Confirm Delete")
    val confirmDeleteMessage get() = t("将永久删除「%s」，此操作不可撤销。", "Permanently delete「%s」?")
    val delete get() = t("删除", "Delete")
    val cancel get() = t("取消", "Cancel")

    private fun t(zh: String, en: String): String = if (LanguageState.current == "en") en else zh
    fun format(template: String, vararg args: Any?): String = String.format(template, *args)
}