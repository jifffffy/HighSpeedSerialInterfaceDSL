package core.builders

// 编码构建器（覆盖书籍第6章HDMI信号编码、第9章DVI TMDS编码）
class EncodingBuilder {
    // 编码类型（参考文件中各接口编码：如"LVDS差分编码"、"TMDS 8/10位编码"）
    var type: String = ""
    // 直流平衡（仅HDMI/DVI需要，参考第6章6.3.1节TMDS编码特性）
    var dcBalance: Boolean = false
    // 纠错机制（仅HDMI需要，参考第6章6.3节BCH错误纠正）
    var errorCorrection: Boolean = false
    // 同步机制（参考第6章6.3节"像素时钟同步"、第9章9.5节"PLL同步"）
    var syncMechanism: String = ""
}