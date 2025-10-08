package impl

import core.HighSpeedSerialInterface
import core.builders.ElectricalParamsBuilder
import core.builders.PerformanceTestBuilder
import core.builders.SpecBuilder

/**
 * DVI 接口（对应书籍第 9 章）
 * 聚焦 DVI 的 TMDS 链路、热插拔检测、电源管理，通过 DSL 支持单 / 双通道配置，关联书籍中 DVI 与 LVDS 的参数对比，同时覆盖数字监视器电源管理（DMPM）6 种状态
 */
class DVI : HighSpeedSerialInterface {
    override val name = "DVI"
    override val standard = "DVI 1.0（DDWG制定）"
    override val applicationScenarios = listOf(
        "PC显示器连接（第9章）",
        "数字视频传输（无压缩）",
        "LED显示屏驱动（第9章9.3.2节）"
    )

    // 修正：DVI专属引脚配置（参考第9章表9-2 24+5针接口）
    private var pinConfig: PinConfig = PinConfig(
        count = 29, // 24+5针（含模拟信号）
        types = mapOf(
            "TMDS数据通道" to 12, // 6对差分（+/-）
            "TMDS时钟通道" to 2, // 1对差分（+/-）
            "DDC通道（SCL/SDA）" to 2,
            "热插拔检测（HPD）" to 1,
            "模拟信号（R/G/B）" to 3,
            "模拟同步信号" to 2,
            "电源（+5V）" to 1,
            "地" to 6
        )
    )

    private lateinit var specData: SpecBuilder
    private lateinit var electricalData: ElectricalParamsBuilder
    private lateinit var testData: PerformanceTestBuilder
    private val powerManagement = DviPowerManagementBuilder()

    // DVI专属：配置引脚
    fun pinConfig(config: PinConfig.() -> Unit) {
        pinConfig.config()
    }

    // DVI专属：电源管理（参考第9章9.4.2节）
    fun powerManagement(config: DviPowerManagementBuilder.() -> Unit) {
        powerManagement.config()
    }

    override fun spec(config: SpecBuilder.() -> Unit) {
        specData = SpecBuilder().apply {
            config()
            if (protocol.isBlank()) protocol = "TMDS（3条数据通道+1条时钟通道）"
            if (maxDataRate.isBlank()) maxDataRate = "4.95Gb/s（单链路）"
        }
    }

    override fun electricalParams(config: ElectricalParamsBuilder.() -> Unit) {
        electricalData = ElectricalParamsBuilder().apply {
            config()
            // 默认参数（参考第9章9.6节TMDS电气参数）
            if (voltageSwing.isBlank()) voltageSwing = "±3.3V（差分电压）"
            if (commonModeVoltage.isBlank()) commonModeVoltage = "-0.5~4.0V（共模范围）"
            if (impedance.isBlank()) impedance = "50Ω（终端电阻，±10%）"
        }
    }

    override fun performanceTest(config: PerformanceTestBuilder.() -> Unit) {
        testData = PerformanceTestBuilder().apply {
            config()
            if (testItems.isEmpty()) {
                testItem("热插拔功能测试") {
                    standard("DVI 1.0")
                    equipment("电源、HPD检测电路")
                    resultMetric("HPD高电平", "≥2.4V")
                    resultMetric("HPD低电平", "≤0.4V")
                }
            }
        }
    }

    override fun generateTechDoc(): String {
        return """
            # DVI接口技术文档（参考《现代高速串行通信接口技术与应用》第9章）
            ## 1. 技术规范
            - 标准：${standard}
            - TMDS链路：${specData.protocol}
            - 传输速率：${specData.maxDataRate}
            ## 2. 电气参数
            - 差分电压范围：${electricalData.voltageSwing}
            - 共模电压范围：${electricalData.commonModeVoltage}
            - 终端电阻：${electricalData.impedance}
            ## 3. 引脚配置（${if (pinConfig.count == 29) "DVI-I（数字+模拟）" else "DVI-D（纯数字）"}）
            - 引脚总数：${pinConfig.count}
            - 引脚分布：${pinConfig.types.map { "${it.key}=${it.value}路" }.joinToString(", ")}
            ## 4. 电源管理（DMPM，参考第9章9.4.2节）
            - 支持状态：${powerManagement.states.joinToString(", ")}
            - 低功耗触发：${powerManagement.lowPowerTrigger.ifBlank { "DE信号1s无变化或像素时钟<22.5MHz" }}
            ## 5. 性能测试
            ${testData.testItems.joinToString("\n") {
            "- ${it.name}：\n  测试标准：${it.standards.joinToString(", ")}\n  结果指标：${it.resultMetrics.map { "${it.key}=${it.value}" }.joinToString(", ")}"
        }}
        """.trimIndent()
    }

    // DVI引脚配置数据类
    data class PinConfig(
        var count: Int,
        var types: Map<String, Int>
    )

    // DVI电源管理构建器
    class DviPowerManagementBuilder {
        val states = mutableListOf(
            "开启（Active）", "待机（Standby）", "关闭（Off）",
            "休眠（Suspend）", "深度休眠（Deep Suspend）", "离线（Disconnected）"
        )
        var lowPowerTrigger: String = ""

        fun addState(state: String) { states.add(state) }
    }
}