package impl

/**
 * 辅助领域模型：CEC 控制（对应书籍第 8 章）
 * 作为 HDMI/DVI 的扩展能力，抽象消费电子控制的 “设备寻址”“命令传输”“状态转换” 三大核心，通过 DSL 支持一键播放、系统待机等书籍中定义的 13 种 CEC 特征。
 */
class CECControl {
    val supportedDevices = mutableListOf<CecDevice>() // CEC设备列表（参考第8章表8-9）
    val commands = mutableListOf<CecCommand>() // CEC命令（参考第8章8.11节）

    // 添加CEC设备（如电视、录制设备、机顶盒）
    fun device(type: String, config: CecDeviceBuilder.() -> Unit) {
        val device = CecDeviceBuilder(type).apply(config).build()
        supportedDevices.add(device)
    }

    // 添加CEC命令（如一键播放、系统待机）
    fun command(name: String, config: CecCommandBuilder.() -> Unit) {
        val command = CecCommandBuilder(name).apply(config).build()
        commands.add(command)
    }

    // 生成CEC控制文档（覆盖第8章核心内容）
    fun generateCecDoc(): String {
        return """
            # CEC控制技术文档（参考《现代高速串行通信接口技术与应用》第8章）
            ## 1. 支持设备
            ${supportedDevices.joinToString("\n") {
            "- ${it.type}：逻辑地址=${it.logicalAddress}，物理地址=${it.physicalAddress}"
        }}
            ## 2. 支持命令（CEC特征）
            ${commands.joinToString("\n") {
            "- ${it.name}：\n  触发条件：${it.trigger}\n  执行逻辑：${it.execLogic}\n  状态转换：${it.stateTransition}"
        }}
            ## 3. 通信机制
            - 帧结构：10bit数据块（1位起始位+8位数据+1位ACK）
            - 仲裁规则：CEC线空闲≥5个数据位宽后传输（表8-8）
            - 错误处理：帧重传≤5次，错误标识为1.4~1.6倍数据位宽低电平
        """.trimIndent()
    }

    // CEC设备构建器（参考第8章8.9节逻辑寻址）
    class CecDeviceBuilder(private val type: String) {
        var logicalAddress: Int = 15 // 默认未注册地址
        var physicalAddress: String = "F.F.F.F" // 默认未分配

        fun build() = CecDevice(type, logicalAddress, physicalAddress)
    }

    // CEC命令构建器（参考第8章8.11节CEC特征）
    class CecCommandBuilder(private val name: String) {
        var trigger: String = "" // 命令触发条件（如"用户按下一键播放键"）
        var execLogic: String = "" // 执行逻辑（如"发送激活源消息到电视"）
        var stateTransition: String = "" // 设备状态转换（如"电视从待机→开启"）

        fun build() = CecCommand(name, trigger, execLogic, stateTransition)
    }

    data class CecDevice(val type: String, val logicalAddress: Int, val physicalAddress: String)
    data class CecCommand(val name: String, val trigger: String, val execLogic: String, val stateTransition: String)
}

/**
 * 模拟 “PC 与 LED 显示屏连接” 场景（第 9 章 9.3.2 节）：DVI-I 24+5 针接口（兼容模拟 VGA，表 9-2），支持 4.95Gb/s 单链路速率（第 9.6 节），启用 DMPM 电源管理（第 9.4.2 节），通过热插拔测试（第 9.4.1 节）验证即插即用功能。
 */
fun configureDVI(): DVI {
    return DVI().apply {
        // 技术规范配置（对应第9章9.5节TMDS编码）
        spec {
            protocol = "TMDS（3条数据通道+1条时钟通道，第9章9.5节）"
            topology = "点对点（支持双链路扩展，第9章9.4节）"
            maxDataRate = "4.95Gb/s（单链路，第9.6节TMDS带宽）"
            signalType = "差分信号（TMDS电气特性，第9章9.6节）"

            // 编码配置（严格对应第9章9.5.1节TMDS编码步骤）
            encoding {
                type = "TMDS编码（像素数据8→10位+控制信号专属编码）"
                dcBalance = true // 第9.5.1节：TMDS确保直流平衡
                syncMechanism = "PLL锁相环同步（第9.5.2节解码器同步）"
            }
        }

        // 引脚配置（完全对应表9-2 DVI-I 24+5针接口）
        pinConfig {
            count = 29 // 24+5针（数字+模拟，第9章9.4.3节）
            types = mapOf(
                "TMDS数据通道（6对差分）" to 12, // 通道0~5（数字信号）
                "TMDS时钟通道（1对差分）" to 2, // 时钟+/-
                "DDC通道（SCL/SDA）" to 2, // 第9章9.4.1节显示数据通道
                "热插拔检测（HPD）" to 1, // 第9章9.4.1节HPD引脚
                "模拟信号（R/G/B）" to 3, // C1~C3（兼容VGA模拟信号）
                "模拟同步信号（HSYNC/VSYNC）" to 2, // C4（同步）、C5（地）
                "电源（+5V）" to 1, // 第9章9.4.1节：为EDID提供电源
                "地" to 6 // 数字地+模拟地，确保隔离
            )
        }

        // 电气参数配置（对应第9章9.6节TMDS电气参数）
        electricalParams {
            voltageSwing = "±3.3V（差分电压，表9-6极限参数）"
            commonModeVoltage = "-0.5~4.0V（共模范围，表9-6）"
            impedance = "50Ω±10%（终端电阻，表9-7正常工作参数）"
            operatingTempRange = "0℃~70℃（工作，第9章9.7节）"
        }

        // 电源管理配置（对应第9章9.4.2节DMPM 6种状态）
        powerManagement {
            states.add("离线（Disconnected）") // 新增书籍未明确的扩展状态
            lowPowerTrigger = "DE信号1s无变化（消隐期）或像素时钟<22.5MHz（第9章9.4.2节）"
        }

        // 性能测试配置（对应第9章9.6.4节电气测试流程）
        performanceTest {
            testItem("TMDS链路抖动测试") {
                standard("DVI 1.0（第9章9.6.4节）")
                equipment("时域反射仪（TDR）、高带宽示波器（≥1GHz）")
                resultMetric("像素时钟≤165MHz", "抖动≤0.6Tpixel（表9-4 tE/tR参数）")
                resultMetric("差分阻抗匹配", "50Ω±10%（表9-7）")
            }

            testItem("热插拔功能测试") {
                standard("DVI 1.0（第9章9.4.1节）")
                equipment("电源、HPD检测电路、EDID存储器")
                resultMetric("HPD高电平", "≥2.4V（第9章9.4.1节）")
                resultMetric("HPD低电平", "≤0.4V（第9章9.4.1节）")
                resultMetric("EDID读取延迟", "≤20ms（第9章9.4.1节）")
            }

            testItem("电源管理测试") {
                standard("DVI 1.0（第9章9.4.2节）")
                equipment("电源测试仪、时序分析仪")
                resultMetric("待机功耗", "≤1.8μA（表9-1泄漏电流）")
                resultMetric("低功耗触发", "DE信号1s无变化时进入休眠")
            }
        }
    }
}