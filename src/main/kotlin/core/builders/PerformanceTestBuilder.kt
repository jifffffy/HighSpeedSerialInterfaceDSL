package core.builders

// 性能测试构建器（覆盖书籍第2章LVDS眼图测试、误码率测试，第6章HDMI信号质量测试）
class PerformanceTestBuilder {
    var testItems: MutableList<TestItem> = mutableListOf()

    // 添加测试项（如眼图、误码率、EMI测试）
    fun testItem(name: String, config: TestItemBuilder.() -> Unit) {
        val test = TestItemBuilder(name)
        test.config()
        testItems.add(test.build())
    }
}