package core.builders

// 电气参数构建器（覆盖书籍第2章LVDS电气标准、第6章HDMI引脚定义、第9章DVI电气参数）
class ElectricalParamsBuilder {
    var voltageSwing: String = "" // 电压摆幅（如"LVDS 247-454mV"、"HDMI TMDS 150-800mV"）
    var commonModeVoltage: String = "" // 共模电压（如"LVDS ±1V"、"HDMI 3.3V"）
    var impedance: String = "" // 特征阻抗（如"LVDS 100Ω"、"DVI 50Ω"）
    var operatingTempRange: String = "" // 工作温度范围（参考书籍第9章DVI环境特征）
    var shortCircuitCurrent: String = "" // 短路电流（参考第2章LVDS电气标准）
}
