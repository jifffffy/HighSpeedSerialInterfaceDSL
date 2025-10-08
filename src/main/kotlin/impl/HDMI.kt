package impl

import core.HighSpeedSerialInterface
import core.builders.ElectricalParamsBuilder
import core.builders.PerformanceTestBuilder
import core.builders.SpecBuilder

/**
 * HDMI 接口（对应书籍第 6、7 章）
 * 覆盖 HDMI 1.3 规范、TMDS 编码、音视频同步、CEC 控制、HDCP 内容保护，
 * 通过 DSL 支持 A 型 / B 型接口配置、音频采样率设置，关联书籍中 HDMI 与 DVI 的兼容性设计。
 */
class HDMI : HighSpeedSerialInterface {
    override val name = "HDMI"
    override val standard = "HDMI 1.3（兼容HDMI 1.0/1.2）"
    override val applicationScenarios = listOf(
        "高清多媒体传输（第6章）",
        "家庭影院系统",
        "PC与显示设备连接（第7章）"
    )

    // 修正：HDMI专属引脚配置（参考第6章表6-5 A型19针接口）
    private var pinConfig: PinConfig = PinConfig(
        count = 19,
        types = mapOf(
            "TMDS数据通道" to 6, // 3对差分（+/-）
            "TMDS时钟通道" to 2, // 1对差分（+/-）
            "CEC控制通道" to 1,
            "DDC通道（SCL/SDA）" to 2,
            "热插拔检测（HPD）" to 1,
            "电源（+5V）" to 1,
            "地（DDC/CEC）" to 1,
            "保留引脚" to 5
        )
    )

    private lateinit var specData: SpecBuilder
    private lateinit var electricalData: ElectricalParamsBuilder
    private lateinit var testData: PerformanceTestBuilder
    private val audioConfig = AudioConfigBuilder()

    // HDMI专属：配置引脚
    fun pinConfig(config: PinConfig.() -> Unit) {
        pinConfig.config()
    }

    // HDMI专属：音频配置（参考第6章6.5节）
    fun audio(config: AudioConfigBuilder.() -> Unit) {
        audioConfig.config()
    }

    override fun spec(config: SpecBuilder.() -> Unit) {
        specData = SpecBuilder().apply {
            config()
            if (protocol.isBlank()) protocol = "TMDS（最小转换差分信号）"
            if (encoding.type.isBlank()) encoding {
                type = "8/10位编码（直流平衡）"
                dcBalance = true
                syncMechanism = "像素时钟同步（TMDS时钟通道）"
            }
        }
    }

    override fun electricalParams(config: ElectricalParamsBuilder.() -> Unit) {
        electricalData = ElectricalParamsBuilder().apply {
            config()
            // 默认参数（参考第6章6.1.1节TMDS电气特性）
            if (voltageSwing.isBlank()) voltageSwing = "150-800mV（差分摆幅）"
            if (commonModeVoltage.isBlank()) commonModeVoltage = "3.3V（共模偏置）"
            if (impedance.isBlank()) impedance = "50Ω（终端电阻，±10%）"
        }
    }

    override fun performanceTest(config: PerformanceTestBuilder.() -> Unit) {
        testData = PerformanceTestBuilder().apply {
            config()
            if (testItems.isEmpty()) {
                testItem("TMDS信号质量测试") {
                    standard("HDMI CTS 1.2a")
                    equipment("差分探头、示波器")
                    resultMetric("差分输入电压", "150mV≤Vidiff≤1200mV")
                    resultMetric("共模电压", "AVcc-300mV≤Vicm≤AVcc-37mV")
                }
            }
        }
    }

    override fun generateTechDoc(): String {
        return """
            # HDMI接口技术文档（参考《现代高速串行通信接口技术与应用》第6、7章）
            ## 1. 技术规范
            - 标准：${standard}
            - 编码方式：${specData.encoding.type}（${if (specData.encoding.dcBalance) "支持直流平衡" else ""}）
            - 传输速率：${specData.maxDataRate.ifBlank { "4.95Gb/s（单链路）" }}
            ## 2. 电气参数
            - 差分摆幅：${electricalData.voltageSwing}
            - 共模偏置电压：${electricalData.commonModeVoltage}
            - 终端电阻：${electricalData.impedance}
            ## 3. 引脚配置（${if (pinConfig.count == 19) "A型接口" else "B型接口"}）
            - 引脚总数：${pinConfig.count}
            - 关键引脚：${pinConfig.types.map { "${it.key}=${it.value}路" }.joinToString(", ")}
            ## 4. 音频配置（参考第6章6.5节）
            - 采样率：${audioConfig.sampleRates.joinToString(", ")}
            - 声道数：${audioConfig.channelCount}
            - 音频格式：${audioConfig.formats.joinToString(", ")}
            ## 5. 性能测试
            ${testData.testItems.joinToString("\n") {
            "- ${it.name}：\n  测试设备：${it.equipment.joinToString(", ")}\n  结果指标：${it.resultMetrics.map { "${it.key}=${it.value}" }.joinToString(", ")}"
        }}
            ## 6. 兼容说明（参考第7章3节）
            - 兼容DVI：通过电缆转换器，仅支持RGB编码，无音频传输
            - 内容保护：支持HDCP（高带宽数字内容保护）
        """.trimIndent()
    }

    // HDMI引脚配置数据类
    data class PinConfig(
        var count: Int,
        var types: Map<String, Int>
    )

    // HDMI音频配置构建器
    class AudioConfigBuilder {
        val sampleRates = mutableListOf<String>("32kHz", "44.1kHz", "48kHz")
        var channelCount: Int = 2
        val formats = mutableListOf<String>("L-PCM")
        var supportHDCP: Boolean = true

        fun sampleRate(rate: String) { sampleRates.add(rate) }
        fun format(format: String) { formats.add(format) }
    }
}