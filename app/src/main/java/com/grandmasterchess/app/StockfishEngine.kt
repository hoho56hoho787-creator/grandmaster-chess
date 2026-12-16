package com.grandmasterchess.app

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.concurrent.TimeUnit

enum class EnginePreset(
    val titleAr: String,
    val subtitleAr: String,
    val skillLevel: Int,
    val depth: Int,
    val moveTimeMs: Long,
    val limitStrength: Boolean,
    val elo: Int
) {
    BEGINNER(
        titleAr = "مبتدئ (لعب هادئ)",
        subtitleAr = "أخطاء بشرية بسيطة وتفكير سريع جداً",
        skillLevel = 1,
        depth = 3,
        moveTimeMs = 150L,
        limitStrength = true,
        elo = 1100
    ),
    CASUAL(
        titleAr = "متوسط خفيف",
        subtitleAr = "مناسب للتجربة وتعلّم الأفكار الأساسية",
        skillLevel = 6,
        depth = 6,
        moveTimeMs = 350L,
        limitStrength = true,
        elo = 1400
    ),
    CLUB(
        titleAr = "لاعب نادي",
        subtitleAr = "مستوى متوازن ومنافس للأندية",
        skillLevel = 11,
        depth = 10,
        moveTimeMs = 650L,
        limitStrength = true,
        elo = 1750
    ),
    STRONG(
        titleAr = "قوي جداً",
        subtitleAr = "تكتيكات دقيقة وحساب عميق",
        skillLevel = 16,
        depth = 14,
        moveTimeMs = 1100L,
        limitStrength = false,
        elo = 2300
    ),
    GRANDMASTER(
        titleAr = "أستاذ كبير (أقصى قوة)",
        subtitleAr = "أقصى قوة متاحة من المحرك حسب الجهاز",
        skillLevel = 20,
        depth = 20,
        moveTimeMs = 1800L,
        limitStrength = false,
        elo = 3100
    )
}

data class EngineConfig(
    val preset: EnginePreset = EnginePreset.CLUB,
    val skillLevel: Int = EnginePreset.CLUB.skillLevel,
    val depth: Int = EnginePreset.CLUB.depth,
    val moveTimeMs: Long = EnginePreset.CLUB.moveTimeMs,
    val multiPv: Int = 1,
    val threads: Int = 2,
    val hashMb: Int = 32,
    val limitStrength: Boolean = EnginePreset.CLUB.limitStrength,
    val elo: Int = EnginePreset.CLUB.elo,
    val ponderEnabled: Boolean = false,
    val showWdl: Boolean = false,
    val analyseMode: Boolean = false,
    val moveOverheadMs: Int = 30
)

data class WdlStats(
    val winPermille: Int,
    val drawPermille: Int,
    val lossPermille: Int
)

data class PvLine(
    val multipvIndex: Int = 1,
    val scoreCp: Int? = null,
    val mateIn: Int? = null,
    val wdl: WdlStats? = null,
    val pvMovesUci: List<String> = emptyList()
)

data class EngineAnalysis(
    val bestMoveUci: String? = null,
    val ponderMoveUci: String? = null,
    val scoreCp: Int? = null,
    val mateIn: Int? = null,
    val wdl: WdlStats? = null,
    val depthReached: Int = 0,
    val selDepthReached: Int = 0,
    val nodesSearched: Long = 0L,
    val nps: Long = 0L,
    val lines: List<PvLine> = emptyList(),
    val isFromEngine: Boolean = false,
    val rawLastInfo: String? = null
)

data class PerftResult(
    val depth: Int,
    val totalNodes: Long,
    val elapsedMs: Long,
    val rawLines: List<String>
)

data class ChessTopicInfo(
    val titleAr: String,
    val summaryAr: String,
    val pointsAr: List<String>
)

object ChessOverviewData {
    val chessIntroduction: List<ChessTopicInfo> = listOf(
        ChessTopicInfo(
            titleAr = "ما هي لعبة الشطرنج؟",
            summaryAr = "لعبة ذهنية استراتيجية وتكتيكية بين طرفين (الأبيض والأسود) على رقعة مربعة من 64 مربعاً (8×8)، يبدأ فيها كل لاعب بـ 16 قطعة.",
            pointsAr = listOf(
                "الهدف الأساسي هو إماتة ملك الخصم (Checkmate) بحيث يكون مهدداً بالأخذ ولا توجد أي نقلة قانونية لإنقاذه.",
                "يبدأ الأبيض دائماً النقلة الأولى، ويتبادل الطرفان الأدوار.",
                "تجمع اللعبة بين التخطيط طويل المدى (الاستراتيجية) والحساب المباشر (التكتيك)."
            )
        ),
        ChessTopicInfo(
            titleAr = "حركة القطع والقواعد الخاصة",
            summaryAr = "لكل قطعة نمط حركة خاص وقيمة تقريبية تساعد في التقييم الحسابي: البيدق (1)، الحصان (3)، الفيل (3)، القلعة (5)، والوزير (9).",
            pointsAr = listOf(
                "التبييت (Castling): نقلة دفاعية مميزة للملك والقلعة معاً بشرط عدم تحرك أي منهما سابقاً وعدم مرور الملك بمربع مهدد.",
                "الأخذ بالتجاوز (En Passant): أخذ بيدق الخصم الذي تقدّم مربعين من صفه الأساسي ليصبح بجانب بيدقك فوراً.",
                "الترقية (Promotion): عند وصول البيدق إلى الصف الأخير يترقى إلى وزير أو قلعة أو فيل أو حصان."
            )
        ),
        ChessTopicInfo(
            titleAr = "مراحل الدور الثلاث",
            summaryAr = "يتطوّر دور الشطرنج عبر ثلاث مراحل رئيسية، ولكل مرحلة أولويات مختلفة عن الأخرى:",
            pointsAr = listOf(
                "الافتتاح (Opening): السيطرة على المركز، نشر القطع الخفيفة (الأحصنة والفيلة)، وتأمين الملك بالتبييت وربط القلاع.",
                "منتصف الدور (Middlegame): بناء الخطط الهجومية أو الدفاعية، استغلال الأعمدة والأقطار والمربعات الضعيفة، وتنفيذ التكتيكات.",
                "نهاية الدور (Endgame): تفعيل الملك كقطعة هجومية ودفاعية، دفع البيادق للترقية، وتطبيق تقنيات النهايات الدقيقة."
            )
        ),
        ChessTopicInfo(
            titleAr = "الكش، الكش مات، والتعادل",
            summaryAr = "معرفة حالات نهاية الدور ضرورية لتفادي إهدار فوز محقق أو معرفة متى ينتهي الدور بالتعادل.",
            pointsAr = listOf(
                "الكش (Check): تهديد مباشر لملك الخصم ويجب إزالته في النقلة التالية.",
                "الكش مات (Checkmate): كش لا يمكن الهروب منه ولا صده ولا أخذ القطعة المهاجمة.",
                "الردع / التعادل (Stalemate): عندما لا يكون هناك كش على الملك ولكن اللاعب ليس لديه أي نقلة قانونية، أو عبر تكرار الوضعية أو قاعدة 50 نقلة أو نقص العتاد."
            )
        ),
        ChessTopicInfo(
            titleAr = "رموز تدوين النقلات (SAN)",
            summaryAr = "تُكتب النقلات في سجل الدور برموز قياسية مختصرة وسهلة القراءة:",
            pointsAr = listOf(
                "رموز القطع: K للملك، Q للوزير، R للقلعة، B للفيل، N للحصان، بينما البيدق يُذكر بمربعه فقط (مثل e4).",
                "x تعني أخذ قطعة (مثل Nxf7 أو exd5)، و = تعني الترقية (مثل e8=Q).",
                "+ تعني كش، و # تعني كش مات، و O-O للتبييت القصير، و O-O-O للتبييت الطويل."
            )
        ),
        ChessTopicInfo(
            titleAr = "دليل مصطلحات وإعدادات Stockfish",
            summaryAr = "إليك معنى أهم الإعدادات والمؤشرات التي يوفّرها محرك Stockfish داخل التطبيق:",
            pointsAr = listOf(
                "Depth: عمق البحث الحسابي؛ كلما زاد غالباً زادت دقة الحساب واحتاج وقتاً أطول.",
                "Skill Level و UCI_Elo: للتحكم في قوة خصم المحرك وجعل اللعب واقعياً أو تدريبياً حسب مستواك.",
                "Centipawns (cp): وحدة قياس التقييم (100cp تعادل تقريباً بيدقاً واحداً)؛ القيم الموجبة تميل للأبيض والسالبة للأسود.",
                "MultiPV: عرض أكثر من خط أفضل في الوقت نفسه لمقارنة الخيارات التكتيكية والموضعية.",
                "Hash و Threads: حجم الذاكرة المخصصة لجدول التحليل وعدد خيوط المعالجة المتاحة."
            )
        )
    )
}

class StockfishEngine(private val binaryFile: File?) {
    private var process: Process? = null
    private var reader: BufferedReader? = null
    private var writer: BufferedWriter? = null
    private var currentConfig: EngineConfig = EngineConfig()
    private val recentEngineLogs = ArrayDeque<String>(80)
    private val optionLines = linkedSetOf<String>()

    @Volatile
    private var isInitialized: Boolean = false

    fun isAvailable(): Boolean {
        val file = binaryFile ?: return false
        if (!file.exists() || !file.isFile || file.length() <= 0L) return false
        if (!file.canExecute()) {
            try {
                file.setExecutable(true, true)
            } catch (_: SecurityException) {
                return false
            } catch (_: Exception) {
                return false
            }
        }
        return file.canExecute()
    }

    @Synchronized
    fun startIfNeeded(): Boolean {
        if (!isAvailable()) return false
        if (process != null && isAlive()) {
            if (!isInitialized) {
                return initializeUci()
            }
            return true
        }
        stop()
        return try {
            val file = binaryFile ?: return false
            val processBuilder = ProcessBuilder(file.absolutePath)
            processBuilder.redirectErrorStream(true)
            val startedProcess = processBuilder.start()
            process = startedProcess
            reader = BufferedReader(InputStreamReader(startedProcess.inputStream, Charsets.UTF_8))
            writer = BufferedWriter(OutputStreamWriter(startedProcess.outputStream, Charsets.UTF_8))
            isInitialized = false
            optionLines.clear()
            val initialized = initializeUci()
            if (initialized) {
                applyConfig(currentConfig)
            } else {
                stop()
            }
            initialized
        } catch (_: Exception) {
            stop()
            false
        }
    }

    private fun isAlive(): Boolean {
        val p = process ?: return false
        return try {
            p.exitValue()
            false
        } catch (_: IllegalThreadStateException) {
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun recordLog(line: String) {
        if (recentEngineLogs.size >= 80) {
            recentEngineLogs.removeFirst()
        }
        recentEngineLogs.addLast(line)
    }

    @Synchronized
    fun getRecentLogs(): List<String> = recentEngineLogs.toList()

    @Synchronized
    fun getSupportedOptionLines(): List<String> = optionLines.toList()

    @Synchronized
    fun sendRawCommand(command: String): Boolean {
        val cleanCommand = command.trim()
        if (cleanCommand.isEmpty()) return false
        if (!startIfNeeded()) return false
        return sendCommand(cleanCommand)
    }

    private fun sendCommand(command: String): Boolean {
        val out = writer ?: return false
        if (!isAlive()) return false
        return try {
            out.write(command)
            out.newLine()
            out.flush()
            recordLog("> $command")
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun buildPositionCommand(fen: String, movesUci: List<String>): String {
        val cleanFen = fen.trim()
        val validMoves = movesUci.mapNotNull { move ->
            val cleaned = move.trim()
            if (cleaned.isEmpty()) null else cleaned
        }
        return if (validMoves.isEmpty()) {
            "position fen $cleanFen"
        } else {
            "position fen $cleanFen moves ${validMoves.joinToString(" ")}"
        }
    }

    private fun initializeUci(): Boolean {
        if (!sendCommand("uci")) return false
        val deadline = System.currentTimeMillis() + 6000L
        while (System.currentTimeMillis() < deadline) {
            val remaining = (deadline - System.currentTimeMillis()).coerceAtLeast(50L)
            val line = readLineWithTimeout(minOf(400L, remaining)) ?: continue
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            recordLog(trimmed)
            if (trimmed.startsWith("option ")) {
                optionLines.add(trimmed)
            } else if (trimmed == "uciok") {
                isInitialized = true
                return waitReady(3500L)
            }
        }
        return false
    }

    fun waitReady(timeoutMs: Long = 3000L): Boolean {
        if (!sendCommand("isready")) return false
        val safeTimeout = timeoutMs.coerceIn(100L, 15000L)
        val deadline = System.currentTimeMillis() + safeTimeout
        while (System.currentTimeMillis() < deadline) {
            val remaining = (deadline - System.currentTimeMillis()).coerceAtLeast(50L)
            val line = readLineWithTimeout(minOf(350L, remaining)) ?: continue
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            recordLog(trimmed)
            if (trimmed == "readyok") {
                return true
            }
        }
        return false
    }

    @Synchronized
    fun applyConfig(config: EngineConfig): Boolean {
        val safeSkill = config.skillLevel.coerceIn(0, 20)
        val safeDepth = config.depth.coerceIn(1, 30)
        val safeMoveTime = config.moveTimeMs.coerceIn(50L, 60000L)
        val safeMultiPv = config.multiPv.coerceIn(1, 5)
        val safeThreads = config.threads.coerceIn(1, 8)
        val safeHash = config.hashMb.coerceIn(1, 512)
        val safeElo = config.elo.coerceIn(1100, 3190)
        val safeOverhead = config.moveOverheadMs.coerceIn(0, 5000)

        val normalized = config.copy(
            skillLevel = safeSkill,
            depth = safeDepth,
            moveTimeMs = safeMoveTime,
            multiPv = safeMultiPv,
            threads = safeThreads,
            hashMb = safeHash,
            elo = safeElo,
            moveOverheadMs = safeOverhead
        )
        currentConfig = normalized

        if (!startIfNeeded()) return false

        sendCommand("setoption name Threads value $safeThreads")
        sendCommand("setoption name Hash value $safeHash")
        sendCommand("setoption name MultiPV value $safeMultiPv")
        sendCommand("setoption name Move Overhead value $safeOverhead")
        sendCommand("setoption name Ponder value ${if (normalized.ponderEnabled) "true" else "false"}")
        sendCommand("setoption name UCI_LimitStrength value ${if (normalized.limitStrength) "true" else "false"}")
        sendCommand("setoption name UCI_AnalyseMode value ${if (normalized.analyseMode) "true" else "false"}")
        if (normalized.limitStrength) {
            sendCommand("setoption name UCI_Elo value $safeElo")
        } else {
            sendCommand("setoption name Skill Level value $safeSkill")
        }
        sendCommand("setoption name UCI_ShowWDL value ${if (normalized.showWdl) "true" else "false"}")
        return waitReady(2500L)
    }

    @Synchronized
    fun setSearchLimits(depth: Int, moveTimeMs: Long): Boolean {
        currentConfig = currentConfig.copy(
            depth = depth.coerceIn(1, 30),
            moveTimeMs = moveTimeMs.coerceIn(50L, 60000L)
        )
        return true
    }

    fun getCurrentConfig(): EngineConfig = currentConfig

    @Synchronized
    fun clearHash(): Boolean {
        if (!startIfNeeded()) return false
        if (!sendCommand("setoption name Clear Hash")) return false
        return waitReady(2000L)
    }

    @Synchronized
    fun newGame(): Boolean {
        if (!startIfNeeded()) return false
        if (!sendCommand("ucinewgame")) return false
        return waitReady(2500L)
    }

    @Synchronized
    fun stopSearch() {
        if (isAlive()) {
            sendCommand("stop")
        }
    }

    @Synchronized
    fun requestBoardDisplay(fen: String, movesUci: List<String> = emptyList()): List<String> {
        if (fen.isBlank() || !startIfNeeded()) return emptyList()
        val posCmd = buildPositionCommand(fen, movesUci)
        if (!sendCommand(posCmd)) return emptyList()
        if (!sendCommand("d")) return emptyList()
        val output = mutableListOf<String>()
        val deadline = System.currentTimeMillis() + 1500L
        while (System.currentTimeMillis() < deadline) {
            val remaining = (deadline - System.currentTimeMillis()).coerceAtLeast(30L)
            val line = readLineWithTimeout(minOf(250L, remaining)) ?: break
            val trimmed = line.trim()
            if (trimmed.isNotEmpty()) {
                recordLog(trimmed)
                output.add(trimmed)
            }
        }
        return output
    }

    @Synchronized
    fun runPerft(
        fen: String,
        perftDepth: Int = 2,
        movesUci: List<String> = emptyList()
    ): PerftResult? {
        if (fen.isBlank() || !startIfNeeded()) return null
        val clampedDepth = perftDepth.coerceIn(1, 5)
        val posCmd = buildPositionCommand(fen, movesUci)
        if (!sendCommand(posCmd)) return null
        if (!waitReady(1500L)) return null
        val startTime = System.currentTimeMillis()
        if (!sendCommand("go perft $clampedDepth")) return null
        var totalNodes = 0L
        val collected = mutableListOf<String>()
        val deadline = startTime + 12000L
        while (System.currentTimeMillis() < deadline) {
            val remaining = (deadline - System.currentTimeMillis()).coerceAtLeast(50L)
            val line = readLineWithTimeout(minOf(350L, remaining)) ?: continue
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            recordLog(trimmed)
            collected.add(trimmed)
            if (trimmed.startsWith("Nodes searched:")) {
                val numPart = trimmed
                    .substringAfter("Nodes searched:")
                    .trim()
                    .split(Regex("\\s+"))
                    .firstOrNull()
                totalNodes = numPart?.toLongOrNull() ?: 0L
                break
            }
        }
        val elapsed = (System.currentTimeMillis() - startTime).coerceAtLeast(1L)
        return PerftResult(
            depth = clampedDepth,
            totalNodes = totalNodes,
            elapsedMs = elapsed,
            rawLines = collected
        )
    }

    @Synchronized
    fun startInfiniteSearch(fen: String, movesUci: List<String> = emptyList()): Boolean {
        if (fen.isBlank() || !startIfNeeded()) return false
        sendCommand("stop")
        val posCmd = buildPositionCommand(fen, movesUci)
        if (!sendCommand(posCmd)) return false
        if (!waitReady(1500L)) return false
        return sendCommand("go infinite")
    }

    @Synchronized
    fun evaluatePositionQuick(fen: String, moveTimeMs: Long = 250L, depth: Int = 8): EngineAnalysis {
        return analyzePosition(fen = fen, moveTimeMs = moveTimeMs, depth = depth)
    }

    @Synchronized
    fun getHintMove(fen: String, movesUci: List<String> = emptyList(), depth: Int = 10): EngineAnalysis {
        return analyzeByDepth(fen = fen, targetDepth = depth, movesUci = movesUci)
    }

    @Synchronized
    fun analyzeForWhitePerspective(
        fen: String,
        isWhiteTurn: Boolean,
        movesUci: List<String> = emptyList(),
        moveTimeMs: Long? = null,
        depth: Int? = null
    ): EngineAnalysis {
        val raw = analyzePosition(
            fen = fen,
            movesUci = movesUci,
            moveTimeMs = moveTimeMs,
            depth = depth
        )
        if (!raw.isFromEngine || isWhiteTurn) return raw
        val sign = -1
        val adjustedCp = raw.scoreCp?.times(sign)
        val adjustedMate = raw.mateIn?.times(sign)
        val adjustedLines = raw.lines.map { pv ->
            pv.copy(
                scoreCp = pv.scoreCp?.times(sign),
                mateIn = pv.mateIn?.times(sign)
            )
        }
        return raw.copy(
            scoreCp = adjustedCp,
            mateIn = adjustedMate,
            lines = adjustedLines
        )
    }

    @Synchronized
    fun analyzeByDepth(fen: String, targetDepth: Int, movesUci: List<String> = emptyList()): EngineAnalysis {
        val clampedDepth = targetDepth.coerceIn(1, 30)
        return analyzePosition(
            fen = fen,
            movesUci = movesUci,
            moveTimeMs = maxOf(currentConfig.moveTimeMs, 1500L),
            depth = clampedDepth
        )
    }

    @Synchronized
    fun getBestMove(
        fen: String,
        movesUci: List<String> = emptyList(),
        moveTimeMs: Long? = null,
        depth: Int? = null
    ): String? {
        return analyzePosition(
            fen = fen,
            movesUci = movesUci,
            moveTimeMs = moveTimeMs,
            depth = depth
        ).bestMoveUci
    }

    @Synchronized
    fun analyzePosition(
        fen: String,
        movesUci: List<String> = emptyList(),
        moveTimeMs: Long? = null,
        depth: Int? = null
    ): EngineAnalysis {
        if (fen.isBlank() || !startIfNeeded()) {
            return EngineAnalysis(isFromEngine = false)
        }
        val targetMoveTime = (moveTimeMs ?: currentConfig.moveTimeMs).coerceIn(50L, 60000L)
        val targetDepth = (depth ?: currentConfig.depth).coerceIn(1, 30)

        sendCommand("stop")
        val positionCmd = buildPositionCommand(fen, movesUci)
        if (!sendCommand(positionCmd)) {
            return EngineAnalysis(isFromEngine = false)
        }
        if (!waitReady(2000L)) {
            return EngineAnalysis(isFromEngine = false)
        }

        val goCmd = "go depth $targetDepth movetime $targetMoveTime"
        if (!sendCommand(goCmd)) {
            return EngineAnalysis(isFromEngine = false)
        }

        var bestMove: String? = null
        var ponderMove: String? = null
        var mainScoreCp: Int? = null
        var mainMateIn: Int? = null
        var mainWdl: WdlStats? = null
        var maxDepth = 0
        var maxSelDepth = 0
        var lastNodes = 0L
        var lastNps = 0L
        var lastInfoLine: String? = null
        val pvByIndex = mutableMapOf<Int, PvLine>()

        val deadline = System.currentTimeMillis() + targetMoveTime + 7000L
        while (System.currentTimeMillis() < deadline) {
            val remaining = (deadline - System.currentTimeMillis()).coerceAtLeast(50L)
            val line = readLineWithTimeout(minOf(450L, remaining)) ?: continue
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            recordLog(trimmed)

            if (trimmed.startsWith("info ")) {
                lastInfoLine = trimmed
                val tokens = trimmed.split(Regex("\\s+"))
                var pvIdx = 1
                val multipvPos = tokens.indexOf("multipv")
                if (multipvPos != -1 && multipvPos + 1 < tokens.size) {
                    pvIdx = (tokens[multipvPos + 1].toIntOrNull() ?: 1).coerceAtLeast(1)
                }

                val depthPos = tokens.indexOf("depth")
                val lineDepth = if (depthPos != -1 && depthPos + 1 < tokens.size) {
                    tokens[depthPos + 1].toIntOrNull() ?: 0
                } else {
                    0
                }
                if (lineDepth > maxDepth) maxDepth = lineDepth

                val selDepthPos = tokens.indexOf("seldepth")
                if (selDepthPos != -1 && selDepthPos + 1 < tokens.size) {
                    tokens[selDepthPos + 1].toIntOrNull()?.let {
                        if (it > maxSelDepth) maxSelDepth = it
                    }
                }

                val nodesPos = tokens.indexOf("nodes")
                if (nodesPos != -1 && nodesPos + 1 < tokens.size) {
                    tokens[nodesPos + 1].toLongOrNull()?.let { lastNodes = it }
                }

                val npsPos = tokens.indexOf("nps")
                if (npsPos != -1 && npsPos + 1 < tokens.size) {
                    tokens[npsPos + 1].toLongOrNull()?.let { lastNps = it }
                }

                var lineCp: Int? = null
                var lineMate: Int? = null
                val scorePos = tokens.indexOf("score")
                if (scorePos != -1 && scorePos + 2 < tokens.size) {
                    when (tokens[scorePos + 1]) {
                        "cp" -> {
                            lineCp = tokens[scorePos + 2].toIntOrNull()
                            if (pvIdx == 1) {
                                mainScoreCp = lineCp
                                mainMateIn = null
                            }
                        }
                        "mate" -> {
                            lineMate = tokens[scorePos + 2].toIntOrNull()
                            if (pvIdx == 1) {
                                mainMateIn = lineMate
                                mainScoreCp = null
                            }
                        }
                    }
                }

                var lineWdl: WdlStats? = null
                val wdlPos = tokens.indexOf("wdl")
                if (wdlPos != -1 && wdlPos + 3 < tokens.size) {
                    val w = tokens[wdlPos + 1].toIntOrNull()
                    val d = tokens[wdlPos + 2].toIntOrNull()
                    val l = tokens[wdlPos + 3].toIntOrNull()
                    if (w != null && d != null && l != null) {
                        lineWdl = WdlStats(w, d, l)
                        if (pvIdx == 1) {
                            mainWdl = lineWdl
                        }
                    }
                }

                val pvMoves = mutableListOf<String>()
                val pvPos = tokens.indexOf("pv")
                if (pvPos != -1 && pvPos + 1 < tokens.size) {
                    for (i in (pvPos + 1) until tokens.size) {
                        val moveToken = tokens[i]
                        if (moveToken.isNotEmpty()) {
                            pvMoves.add(moveToken)
                        }
                    }
                }

                if (pvMoves.isNotEmpty() || lineCp != null || lineMate != null || lineWdl != null) {
                    pvByIndex[pvIdx] = PvLine(
                        multipvIndex = pvIdx,
                        scoreCp = lineCp,
                        mateIn = lineMate,
                        wdl = lineWdl,
                        pvMovesUci = pvMoves
                    )
                }
            } else if (trimmed.startsWith("bestmove ")) {
                val parts = trimmed.split(Regex("\\s+"))
                if (parts.size >= 2 && parts[1] != "(none)") {
                    bestMove = parts[1]
                }
                val ponderPos = parts.indexOf("ponder")
                if (ponderPos != -1 && ponderPos + 1 < parts.size && parts[ponderPos + 1] != "(none)") {
                    ponderMove = parts[ponderPos + 1]
                }
                break
            }
        }

        return EngineAnalysis(
            bestMoveUci = bestMove,
            ponderMoveUci = ponderMove,
            scoreCp = mainScoreCp,
            mateIn = mainMateIn,
            wdl = mainWdl,
            depthReached = maxDepth,
            selDepthReached = maxSelDepth,
            nodesSearched = lastNodes,
            nps = lastNps,
            lines = pvByIndex.values.sortedBy { it.multipvIndex },
            isFromEngine = bestMove != null || maxDepth > 0,
            rawLastInfo = lastInfoLine
        )
    }

    private fun readLineWithTimeout(timeoutMs: Long): String? {
        val r = reader ?: return null
        val safeTimeout = timeoutMs.coerceIn(10L, 15000L)
        val deadline = System.currentTimeMillis() + safeTimeout
        while (System.currentTimeMillis() < deadline) {
            try {
                if (r.ready()) {
                    return r.readLine()
                }
                val waitSlice = minOf(25L, (deadline - System.currentTimeMillis()).coerceAtLeast(1L))
                Thread.sleep(waitSlice)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                return null
            } catch (_: Exception) {
                return null
            }
        }
        return null
    }

    @Synchronized
    fun stop() {
        val currentProcess = process
        val currentReader = reader
        val currentWriter = writer

        process = null
        reader = null
        writer = null
        isInitialized = false

        if (currentProcess != null && isProcessAlive(currentProcess)) {
            try {
                currentWriter?.write("stop\nquit\n")
                currentWriter?.flush()
            } catch (_: Exception) {
            }
            try {
                currentProcess.waitFor(300L, TimeUnit.MILLISECONDS)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            } catch (_: Exception) {
            }
        }

        try {
            currentReader?.close()
        } catch (_: Exception) {
        }
        try {
            currentWriter?.close()
        } catch (_: Exception) {
        }
        try {
            currentProcess?.destroyForcibly()
        } catch (_: Exception) {
        }
    }

    private fun isProcessAlive(target: Process): Boolean {
        return try {
            target.exitValue()
            false
        } catch (_: IllegalThreadStateException) {
            true
        } catch (_: Exception) {
            false
        }
    }
}
