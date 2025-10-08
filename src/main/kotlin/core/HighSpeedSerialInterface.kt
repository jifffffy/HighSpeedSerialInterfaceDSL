package core

import core.builders.ElectricalParamsBuilder
import core.builders.PerformanceTestBuilder
import core.builders.SpecBuilder

/**
 * 顶层接口：HighSpeedSerialInterface
 * 定义高速串行通信接口的通用行为，涵盖书籍中所有接口共有的 “技术规范”“电气参数”“性能测试” 三大核心能力，
 * 所有具体接口（LVDS、HDMI、DVI 等）均实现此接口。
 */
interface HighSpeedSerialInterface {
    val name: String // 接口名称（如"LVDS"、"HDMI"）
    val standard: String // 遵循标准（如"ANSI/TIA/EIA-644"、"HDMI 1.3"）
    val applicationScenarios: List<String> // 应用场景（参考书籍第1、5、6章）

    // 技术规范配置（DSL入口）
    fun spec(config: SpecBuilder.() -> Unit)

    // 电气参数配置（DSL入口）
    fun electricalParams(config: ElectricalParamsBuilder.() -> Unit)

    // 性能测试配置（DSL入口）
    fun performanceTest(config: PerformanceTestBuilder.() -> Unit)

    // 生成接口技术文档（输出书籍对应章节的核心信息）
    fun generateTechDoc(): String
}