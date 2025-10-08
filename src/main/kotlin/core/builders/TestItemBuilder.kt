package core.builders

data class TestItem(
    val name: String,
    val standards: List<String>, // 测试标准（如"ANSI/TIA/EIA-644-A"）
    val equipment: List<String>, // 测试设备（如"示波器"、"误码率测试仪"）
    val resultMetrics: Map<String, String> // 结果指标（如"抖动≤1.16ns"、"误码率≤1×10⁻¹²"）
)

class TestItemBuilder(private val name: String) {
    private val standards = mutableListOf<String>()
    private val equipment = mutableListOf<String>()
    private val resultMetrics = mutableMapOf<String, String>()

    fun standard(standard: String) { standards.add(standard) }
    fun equipment(equip: String) { equipment.add(equip) }
    fun resultMetric(key: String, value: String) { resultMetrics[key] = value }

    fun build() = TestItem(name, standards, equipment, resultMetrics)
}