package hdmi

// 10. 使用示例 - 模拟完整的 HDMI 传输
fun main() {
    val hdmiSystem = hdmiSystem {
        hdmi1080p60 {
            // 模拟传输几帧数据
            repeat(2) { frameNum ->
                frame(frameNum) {
                    // 有效视频数据期
                    transmitVideoData {
                        // 模拟传输几行视频
                        repeat(3) { lineNum ->
                            // 每行传输几个像素
                            val pixels = List(3) { pixelNum ->
                                Triple(
                                    (frameNum * 100 + lineNum * 10 + pixelNum) % 256,
                                    (lineNum * 80 + pixelNum * 20) % 256,
                                    (pixelNum * 100) % 256
                                )
                            }
                            line(lineNum, pixels)
                        }
                    }

                    // 水平消隐期 - 传输音频
                    transmitDataIsland {
                        audioPacket(sampleRate = 192000, channels = 8) {
                            // 传输 8 声道音频样本
                            sample(0.1f, -0.2f, 0.05f, -0.1f, 0.3f, -0.15f, 0.08f, -0.12f)
                            sample(0.15f, -0.18f, 0.12f, -0.08f, 0.25f, -0.1f, 0.18f, -0.09f)
                        }
                        controlPacket("水平同步")
                    }

                    // 垂直消隐期 - 更多控制信息
                    transmitControlPeriod {
                        syncSignal()
                        blankingSignal()
                    }

                    transmitDataIsland {
                        audioPacket(sampleRate = 192000, channels = 8) {
                            sample(-0.05f, 0.12f, -0.08f, 0.15f, -0.22f, 0.18f, -0.11f, 0.14f)
                        }
                        controlPacket("垂直同步")
                    }
                }
            }
        }
    }

    // 输出传输统计
    printTransmissionStats()
}

// 修正后的传输统计函数
fun printTransmissionStats() {
    val pixelClock = 148.5e6 // 1080p60 像素时钟
    val totalPixelsPerLine = 2200
    val totalLinesPerFrame = 1125
    val activeVideoPixels = 1920
    val activeVideoLines = 1080

    val blankingRatio = (totalPixelsPerLine - activeVideoPixels) * 1.0 / totalPixelsPerLine
    val audioBandwidth = 8 * 192000 * 24 // 8声道 × 192kHz × 24位

    // 修正：使用 String.format 进行数字格式化
    val effectiveVideoPercent = (1 - blankingRatio) * 100
    val blankingPercent = blankingRatio * 100
    val audioBandwidthMbps = audioBandwidth / 1e6

    println("\n" + "=".repeat(50))
    println("HDMI 传输统计:")
    println("视频格式: 1920x1080 @ 60Hz")
    println("音频格式: 8 声道 @ 192kHz")
    println("传输特性:")
    println("  - 3个TMDS数据通道 + 1个时钟通道")
    println("  - 时分复用: 视频数据期 + 消隐期数据岛")
    println("  - 音频数据嵌入在视频消隐期间隙")
    println("  - TMDS编码确保信号完整性和DC平衡")

    println("\n时序分析:")
    println("有效视频占比: ${"%.1f".format(effectiveVideoPercent)}%")
    println("消隐期占比: ${"%.1f".format(blankingPercent)}%")
    println("音频数据带宽: ${"%.1f".format(audioBandwidthMbps)} Mbps")
    println("可用于音频传输的时间窗口: ~${"%.1f".format(blankingPercent)}% 的帧时间")
    println("=".repeat(50))
}