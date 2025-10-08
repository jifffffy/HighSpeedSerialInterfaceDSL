package impl

import core.HighSpeedSerialInterface
import core.builders.ElectricalParamsBuilder
import core.builders.PerformanceTestBuilder
import core.builders.SpecBuilder

/**
 * （1）LVDS 接口（对应书籍第 2、3 章）
 * 重点覆盖低压差分信号的电气规范、总线应用、背板设计，通过 DSL 支持 “点对点”“双向”“多负载” 三种拓扑配置，
 * 同时关联书籍中 LVDS 与 RS-422、PECL 的参数对比。
 */
class LVDS : HighSpeedSerialInterface {
    override val name = "LVDS"
    override val standard = "ANSI/TIA/EIA-644-A, IEEE 1596.3"
    override val applicationScenarios = listOf(
        "平板显示接口（第5章）",
        "背板总线（第3章）",
        "高速电路设计（第4章）"
    )

    // 修正：LVDS专属引脚配置（参考第3章LVDS接口引脚定义）
    private var pinConfig: PinConfig = PinConfig(
        count = 4, // 典型差分对+电源地
        types = mapOf("差分信号对" to 2, "电源（3.3V）" to 1, "地" to 1)
    )

    private lateinit var specData: SpecBuilder
    private lateinit var electricalData: ElectricalParamsBuilder
    private lateinit var testData: PerformanceTestBuilder

    // LVDS专属：配置引脚（替代原ElectricalParamsBuilder的pins方法）
    fun pinConfig(config: PinConfig.() -> Unit) {
        pinConfig.config()
    }

    override fun spec(config: SpecBuilder.() -> Unit) {
        specData = SpecBuilder().apply {
            config()
            if (topology.isBlank()) topology = "点对点（可扩展为双向/多负载）"
            if (signalType.isBlank()) signalType = "低压差分信号（恒流源驱动）"
        }
    }

    override fun electricalParams(config: ElectricalParamsBuilder.() -> Unit) {
        electricalData = ElectricalParamsBuilder().apply {
            config()
            // 默认电气参数（参考书籍表2-1 ANSI/TIA/EIA-644-A标准）
            if (voltageSwing.isBlank()) voltageSwing = "247-454mV（差分输出电压）"
            if (commonModeVoltage.isBlank()) commonModeVoltage = "1.125-1.375V（偏移电压）"
            if (impedance.isBlank()) impedance = "100Ω（差分阻抗）"
            if (shortCircuitCurrent.isBlank()) shortCircuitCurrent = "≤24mA（参考表2-1）"
        }
    }

    override fun performanceTest(config: PerformanceTestBuilder.() -> Unit) {
        testData = PerformanceTestBuilder().apply {
            config()
            if (testItems.isEmpty()) {
                testItem("眼图测试") {
                    standard("ANSI/TIA/EIA-644-A")
                    equipment("高带宽示波器（≥1GHz）")
                    resultMetric("1m线缆@400Mb/s", "抖动≤0.49ns")
                }
                testItem("误码率测试") {
                    standard("ANSI/TIA/EIA-644-A")
                    equipment("误码率测试仪（BERT）")
                    resultMetric("5m CAT3线缆@100Mb/s", "误码率≤1×10⁻¹²")
                }
            }
        }
    }

    override fun generateTechDoc(): String {
        return """
            # LVDS接口技术文档（参考《现代高速串行通信接口技术与应用》第2、3章）
            ## 1. 技术规范
            - 标准：${standard}
            - 拓扑结构：${specData.topology}
            - 最大传输速率：${specData.maxDataRate.ifBlank { "理论1.923Gb/s，推荐655Mb/s" }}
            ## 2. 电气参数
            - 差分输出电压：${electricalData.voltageSwing}
            - 共模偏移电压：${electricalData.commonModeVoltage}
            - 特征阻抗：${electricalData.impedance}
            - 短路电流：${electricalData.shortCircuitCurrent}
            - 工作温度：${electricalData.operatingTempRange.ifBlank { "0~70℃" }}
            ## 3. 引脚配置
            - 引脚总数：${pinConfig.count}
            - 引脚类型：${pinConfig.types.map { "${it.key}=${it.value}路" }.joinToString(", ")}
            ## 4. 性能测试
            ${testData.testItems.joinToString("\n") {
            "- ${it.name}：\n  测试标准：${it.standards.joinToString(", ")}\n  结果指标：${it.resultMetrics.map { "${it.key}=${it.value}" }.joinToString(", ")}"
        }}
            ## 5. 应用建议（参考第3章）
            - 端接匹配：接收端跨接100Ω电阻，靠近接收器输入（≤7mm）
            - 背板设计：引脚长度≤2.54cm，容性负载≤10pF
        """.trimIndent()
    }

    // LVDS引脚配置数据类
    data class PinConfig(
        var count: Int,
        var types: Map<String, Int>
    )
}