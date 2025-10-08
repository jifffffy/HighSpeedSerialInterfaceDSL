import impl.configureDVI

operator fun String.times(n: Int): String {
    return this.repeat(n)
}

fun main() {
    // 1. 配置并生成LVDS技术文档
    val lvds = configureLVDS()
    println("=" * 50)
    println("LVDS接口技术文档（参考《现代高速串行通信接口技术与应用》第2、3、5章）")
    println("=" * 50)
    println(lvds.generateTechDoc())
    println("\n")

    // 2. 配置并生成HDMI+CEC技术文档
    val (hdmi, cec) = configureHDMI()
    println("=" * 50)
    println("HDMI接口技术文档（参考《现代高速串行通信接口技术与应用》第6、7、8章）")
    println("=" * 50)
    println(hdmi.generateTechDoc())
    println("\n")
    println("=" * 50)
    println("CEC控制技术文档（参考《现代高速串行通信接口技术与应用》第8章）")
    println("=" * 50)
    println(cec.generateCecDoc())
    println("\n")

    // 3. 配置并生成DVI技术文档
    val dvi = configureDVI()
    println("=" * 50)
    println("DVI接口技术文档（参考《现代高速串行通信接口技术与应用》第9章）")
    println("=" * 50)
    println(dvi.generateTechDoc())
}