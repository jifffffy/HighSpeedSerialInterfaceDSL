package core.builders

// 技术规范构建器（覆盖书籍中各接口的协议、编码、拓扑等规范）
class SpecBuilder {
    var protocol: String = "" // 传输协议（如"TMDS"、"8B/10B编码"）
    var topology: String = "" // 拓扑结构（如"点对点"、"多点总线"，参考第3章LVDS应用）
    var maxDataRate: String = "" // 最大传输速率（参考第2、6、9章）
    var signalType: String = "" // 信号类型（如"低压差分信号"、"最小转换差分信号"）

    // 修正核心：初始化EncodingBuilder，存储编码配置（贴合文件中编码专属定义）
    val encoding = EncodingBuilder()

    // 编码配置（针对HDMI/DVI的TMDS、LVDS的差分编码）
    // 编码配置方法（用于配置encoding属性，与文件中编码步骤对齐）
    fun encoding(config: EncodingBuilder.() -> Unit) {
        encoding.config()
        // 关联编码与接口规范
    }
}