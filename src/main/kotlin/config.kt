import impl.HDMI
import impl.LVDS
import impl.CECControl

/**
 * 模拟 “平板显示背板连接” 场景（书籍第 5 章 5.5 节）：
 * 采用 “多负载拓扑”（1 个驱动器→2 个接收器），
 * 差分阻抗 100Ω（表 2-1），
 * 支持 1.923Gb/s 理论速率（第 2.1 节），
 * 需通过眼图测试（第 2.8.1 节）验证信号质量。
 */
fun configureLVDS(): LVDS {
    return LVDS().apply {
        // 1. 技术规范配置（对应第2.1节ANSI/TIA/EIA-644-A标准）
        spec {
            protocol = "LVDS差分传输协议"
            topology = "多负载驱动（1个驱动器→2个接收器，参考第3章3.3节）"
            maxDataRate = "1.923Gb/s（理论极限，第2.1节）；655Mb/s（实际推荐）"
            signalType = "低压差分信号（恒流源驱动，第2.2节）"

            // 编码配置（对应第2.2节LVDS差分编码特性）
            encoding {
                type = "LVDS差分编码（无需直流平衡）"
                dcBalance = false // 书籍2.2节：LVDS恒流源模式无需额外直流平衡
                syncMechanism = "差分信号边沿同步（第2.3节点对点接口）"
            }
        }

        // 2. 引脚配置（对应第3章3.3节多负载接口引脚需求）
        pinConfig {
            count = 6 // 2对差分信号+1路电源+1路地（多负载扩展需求）
            types = mapOf(
                "差分信号对（Data+/-）" to 4, // 2对差分，支持多负载数据传输
                "电源（3.3V）" to 1, // 书籍第3章：LVDS支持3.3V供电
                "地（GND）" to 1
            )
        }

        // 3. 电气参数配置（严格对应表2-1 ANSI/TIA/EIA-644-A标准）
        electricalParams {
            voltageSwing = "247~454mV（差分输出电压，表2-1 VOD最小值/最大值）"
            commonModeVoltage = "1.125~1.375V（偏移电压，表2-1 V_os范围）"
            impedance = "100Ω±10%（差分阻抗，第2.3节端接匹配要求）"
            shortCircuitCurrent = "≤24mA（表2-1 I_SA/I_SB最大值）"
            operatingTempRange = "-40℃~150℃（存储）；0℃~70℃（工作，第2.1节）"
        }

        // 4. 性能测试配置（对应第2.8节LVDS信号质量测试）
        performanceTest {
            // 眼图测试（第2.8.1节核心测试项）
            testItem("眼图抖动测试") {
                standard("ANSI/TIA/EIA-644-A（第2.8.1节）")
                equipment("高带宽示波器（≥1GHz）、CAT3双绞线（10m）")
                resultMetric("1m线缆@400Mb/s", "抖动≤0.49ns（表2-3数据）")
                resultMetric("10m线缆@180Mb/s", "抖动≤1.16ns（表2-3数据）")
            }

            // 误码率测试（第2.8.2节）
            testItem("误码率测试（BERT）") {
                standard("ANSI/TIA/EIA-644-A（第2.8.2节）")
                equipment("误码率测试仪、5m CAT3双绞线")
                resultMetric("100Mb/s@5m线缆", "误码率≤1×10⁻¹²（测试3结果）")
                resultMetric("50Mb/s@1m线缆", "误码率≤1×10⁻¹³（测试1结果）")
            }

            // EMI测试（第4章4.2节降低EMI要求）
            testItem("电磁干扰（EMI）测试") {
                standard("EN 55022（第4章4.2.2节）")
                equipment("EMI接收机、暗室")
                resultMetric("10m距离@100MHz", "辐射≤40dBμV/m（第4章推荐值）")
            }
        }
    }
}

/**
 * 模拟 “家庭影院高清传输” 场景（第 6 章 6.1 节）：A 型 19 针接口（表 6-5），支持 4.95Gb/s 单链路速率（第 6.1.1 节），含 8 声道 L-PCM 音频（第 6.5 节），集成 CEC “一键播放”“系统待机” 功能（第 8 章 8.11 节），兼容 DVI 设备（第 7 章 3 节）。
 */
fun configureHDMI(): Pair<HDMI, CECControl> {
    // 1. HDMI接口配置
    val hdmi = HDMI().apply {
        // 技术规范配置（对应第6章6.3节TMDS编码与协议）
        spec {
            protocol = "TMDS（最小转换差分信号，第6.1.1节）"
            topology = "点对点（支持CEC总线扩展，第8章）"
            maxDataRate = "4.95Gb/s（单链路，第6.1.1节TMDS带宽）"
            signalType = "差分信号（TMDS电气特性，第6.1.1节）"

            // 编码配置（严格对应第6章6.3.1节TMDS 8/10位编码）
            encoding {
                type = "TMDS 8/10位编码（直流平衡+BCH纠错）"
                dcBalance = true // 第6.3.1节：TMDS编码确保直流平衡
                errorCorrection = true // 第6.3节：HDMI用BCH错误纠正
                syncMechanism = "像素时钟同步（TMDS时钟通道，第6.3.1节）"
            }
        }

        // 引脚配置（完全对应表6-5 A型19针接口）
        pinConfig {
            count = 19 // A型接口标准引脚数（第6章6.2.1节）
            types = mapOf(
                "TMDS数据通道（3对差分）" to 6, // 通道0（蓝）、1（绿）、2（红）
                "TMDS时钟通道（1对差分）" to 2, // 时钟+/-
                "CEC控制通道" to 1, // 第8章CEC专属引脚
                "DDC通道（SCL/SDA）" to 2, // 第6.2.3节显示数据通道
                "热插拔检测（HPD）" to 1, // 第6.2.4节HPD引脚
                "电源（+5V）" to 1, // 第6.2.2节：提供≥55mA电流
                "地（DDC/CEC）" to 1,
                "保留引脚" to 5 // 表6-5中未定义的保留引脚
            )
        }

        // 电气参数配置（对应第6章6.1.1节TMDS电气特性）
        electricalParams {
            voltageSwing = "150~800mV（差分摆幅，第6.1.1节）"
            commonModeVoltage = "3.3V±5%（共模偏置，第6.1.1节AVcc）"
            impedance = "50Ω±10%（终端电阻，表6-2正常工作参数）"
            operatingTempRange = "0℃~70℃（工作，第6章6.1.3节）"
        }

        // 音频配置（对应第6章6.5节音频采样率与格式）
        audio {
            sampleRate("32kHz")
            sampleRate("44.1kHz")
            sampleRate("48kHz")
            sampleRate("96kHz") // 第6.5节：HDMI支持最高96kHz采样率
            channelCount = 8 // 第6.5节：最大8声道
            format("L-PCM") // 基础音频格式
            format("IEC 61937（环绕立体声，第6.5节）")
            supportHDCP = true // 第7章1节：支持HDCP内容保护
        }

        // 性能测试配置（对应第6章6.8节信号质量测试）
        performanceTest {
            testItem("TMDS信号质量测试") {
                standard("HDMI CTS 1.2a（第6章6.8节）")
                equipment("差分探头、示波器、TMDS信号发生器")
                resultMetric("差分输入电压", "150mV≤Vidiff≤1200mV（表6-3）")
                resultMetric("共模电压", "(AVcc-300mV)≤Vicm≤(AVcc-37mV)（表6-4）")
            }

            testItem("音频同步测试") {
                standard("CEA-861-D（第6章6.5.8节）")
                equipment("音频分析仪、视频时序仪")
                resultMetric("音视频延迟", "≤±2ms（第6章6.5.8节同步要求）")
            }

            testItem("热插拔功能测试") {
                standard("HDMI 1.3（第6章6.2.4节）")
                equipment("电源、HPD检测电路")
                resultMetric("HPD高电平", "≥2.4V（表6-8）")
                resultMetric("HPD低电平", "≤0.4V（表6-8）")
            }
        }
    }

    // 2. CEC控制配置（对应第8章8.11节CEC特征）
    val cec = CECControl().apply {
        // 添加CEC设备（对应第8章8.9节逻辑寻址表8-9）
        device("电视") {
            logicalAddress = 0 // 电视默认逻辑地址0
            physicalAddress = "0.0.0.0" // 第8章6.9节物理地址查询规则
        }
        device("蓝光播放器") {
            logicalAddress = 4 // DVD设备默认逻辑地址4
            physicalAddress = "1.1.0.0"
        }
        device("录制设备") {
            logicalAddress = 1 // 录制设备1默认逻辑地址1
            physicalAddress = "2.1.0.0"
        }

        // 添加CEC命令（对应第8章8.11节核心特征）
        command("一键播放") {
            trigger = "用户按下蓝光播放器'播放'键"
            execLogic = "蓝光播放器发送'激活源'消息到电视（第8.11.1节），电视从待机→开启，切换到图像显示状态（关闭文本/菜单显示）"
        }
        command("系统待机") {
            trigger = "用户在电视菜单选择'系统待机'"
            execLogic = "电视广播'待机'消息到所有CEC设备（第8.11.3节），录制设备若未在录制则从开启→待机，蓝光播放器直接进入待机"
        }
        command("一键录制") {
            trigger = "用户在电视按下'录制'键"
            execLogic = "电视发送'录制电视画面'消息到录制设备（第8.11.4节），录制设备确认当前显示源（蓝光播放器），开始录制并返回'录制状态'消息"
        }
    }

    return Pair(hdmi, cec)
}

