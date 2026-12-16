package com.grandmasterchess.app

enum class AcademyCategory(
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String
) {
    OPENINGS(
        titleAr = "الافتتاحيات الكلاسيكية والحديثة",
        titleEn = "Openings",
        descriptionAr = "افتتاحيات الأبيض والأسود للسيطرة على المركز ونشر القطع وتأمين الملك."
    ),
    DEFENCES(
        titleAr = "الدفاعات الكبرى (بمراحل متدرجة)",
        titleEn = "Defences",
        descriptionAr = "أنظمة الدفاع المضاد للأسود مقسّمة إلى مراحل متدرجة من الأساسيات حتى التفرعات العميقة."
    ),
    GAMBITS(
        titleAr = "الغامبيتات (مراحل ودروس متتابعة)",
        titleEn = "Gambits",
        descriptionAr = "تضحيات البيدق المنظمة في مراحل ودروس متتابعة مع خطوات النقلات والأفكار."
    ),
    TACTICS(
        titleAr = "التكتيكات والأنماط (مراحل متدرجة)",
        titleEn = "Tactics & Motifs",
        descriptionAr = "الوسائل التكتيكية مقسّمة إلى مراحل متدرجة مع خطوات تطبيقية واضحة."
    ),
    ENDGAMES(
        titleAr = "نهايات الدور",
        titleEn = "Endgames",
        descriptionAr = "تقنيات تحويل الأفضلية أو إنقاذ الأدوار الصعبة في المراحل الأخيرة."
    ),
    TRAPS(
        titleAr = "الأفخاخ الشطرنجية (مراحل ودروس)",
        titleEn = "Opening Traps",
        descriptionAr = "فخاخ الافتتاح مرتبة في مراحل ودروس مع خطوات النقلات وكيفية تفاديها."
    )
}

enum class DifficultyLevel(val labelAr: String, val stageOrder: Int) {
    BEGINNER("مبتدئ", 1),
    INTERMEDIATE("متوسط", 2),
    ADVANCED("متقدم", 3),
    MASTER("أستاذ", 4)
}

data class AcademyLessonStep(
    val moveNumber: Int,
    val uci: String,
    val san: String,
    val side: PieceColor,
    val explanationAr: String
)

data class ChessLesson(
    val id: String,
    val category: AcademyCategory,
    val stageLabelAr: String,
    val nameAr: String,
    val nameEn: String,
    val ecoCode: String,
    val difficulty: DifficultyLevel,
    val summaryAr: String,
    val keyIdeasAr: List<String>,
    val watchOutAr: List<String>,
    val fenStart: String = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
    val steps: List<AcademyLessonStep>
)

data class ChessGlossaryEntry(
    val termAr: String,
    val termEn: String,
    val definitionAr: String
)

data class ChessRuleSection(
    val code: String,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val rulesAr: List<String>
)

object ChessCompleteRulesData {
    val allRules: List<ChessRuleSection> = listOf(
        ChessRuleSection(
            code = "RULE-01",
            titleAr = "الرقعة، ترتيب القطع، وبدء اللعب",
            titleEn = "Board Setup & First Move",
            summaryAr = "تُضبط الرقعة والقطع وفق النظام القياسي قبل بدء أي نقلة، ويبدأ الأبيض الدور دائماً.",
            rulesAr = listOf(
                "تتكون الرقعة من 64 مربعاً (8 أعمدة من a إلى h و8 صفوف من 1 إلى 8) بالتناوب بين المربعات الفاتحة والداكنة.",
                "تُوضع الرقعة بحيث يكون المربع الفاتح (الأبيض) في الزاوية اليمنى القريبة لكل لاعب.",
                "يبدأ الأبيض بالنقلة الأولى، ثم يتناوب اللاعبان نقلة تلو الأخرى (لا يجوز للاعب تمرير دوره أو ترك نقلة دون لعب).",
                "في الصف الأول للأبيض (والثامن للأسود): القلعتان في الزاويتين، ثم الحصانان، ثم الفيلان، والوزير على لونه (أبيض على مربع فاتح والأسود على مربع داكن)، والملك على المربع المتبقي، وتُصف البيادق في الصف الثاني للأبيض والسابع للأسود."
            )
        ),
        ChessRuleSection(
            code = "RULE-02",
            titleAr = "قوانين حركة القطع وأخذ القطع",
            titleEn = "Piece Movement & Captures",
            summaryAr = "لا تستطيع أي قطعة تجاوز قطعة أخرى في طريقها باستثناء الحصان، ولا يُسمح بأخذ قطعة من لونك نفسه.",
            rulesAr = listOf(
                "البيدق (Pawn): يتحرك للأمام فقط؛ خطوة واحدة في كل دور، أو خطوتين من صفه الابتدائي (2 للأبيض و7 للأسود) بشرط خلو المربعين، ويأكل مائلاً مربعاً واحداً للأمام يميناً أو يساراً.",
                "القلعة / الرخ (Rook): تتحرك أفقياً أو عمودياً أي عدد من المربعات المفتوحة.",
                "الفيل (Bishop): يتحرك قطرياً أي عدد من المربعات المفتوحة ويبقى طوال الدور على مربعات بنفس اللون.",
                "الحصان (Knight): يتحرك على شكل حرف L (مربعان في اتجاه ومربع واحد متعامد) وهو القطعة الوحيدة التي تقفز فوق القطع الأخرى.",
                "الوزير (Queen): يجمع بين حركة القلعة والفيل أفقياً وعمودياً وقطرياً أي عدد من المربعات المفتوحة.",
                "الملك (King): يتحرك مربعاً واحداً في أي اتجاه، ولا يجوز قانوناً أن ينتقل إلى مربع مهدد بقطعة للخصم."
            )
        ),
        ChessRuleSection(
            code = "RULE-03",
            titleAr = "قانون التبييت (Castling)",
            titleEn = "Castling Rules",
            summaryAr = "نقلة خاصة مزدوجة بين الملك والقلعة لتعزيز أمان الملك وتفعيل القلعة، وتخضع لشروط صارمة.",
            rulesAr = listOf(
                "ينتقل الملك مربعين نحو قلعة من لونه لم تتحرك سابقاً، وتنتقل تلك القلعة لتقفز فوق الملك إلى المربع المجاور له من الجهة الأخرى.",
                "يشترط ألا يكون الملك قد تحرك من مكانه الأصلي طوال الدور، وألا تكون القلعة المحددة قد تحركت سابقاً.",
                "يشترط خلو جميع المربعات الواقعة بين الملك والقلعة من أي قطع من أي لون.",
                "لا يجوز التبييت والملك في حالة كش، ولا يجوز أن يمر الملك عبر مربع يهاجمه الخصم أو يستقر في مربع مهدد."
            )
        ),
        ChessRuleSection(
            code = "RULE-04",
            titleAr = "الأخذ بالتجاوز والترقية (En Passant & Promotion)",
            titleEn = "En Passant & Promotion",
            summaryAr = "قاعدتان خاصتان بالبيادق تغيّران ديناميكية الصفوف المتقدمة ونهايات الدور.",
            rulesAr = listOf(
                "الأخذ بالتجاوز (En Passant): إذا تقدّم بيدق خصم خطوتين من صفه الأساسي ليستقر بجانب بيدقك على نفس الصف، يحق لك أخذه كما لو كان قد تقدّم خطوة واحدة فقط، وذلك في نقلة الاستجابة الفورية التالية فقط؛ وإذا لم تنفّذها فوراً يسقط حقك فيها.",
                "الترقية (Promotion): عندما يصل بيدق إلى أبعد صف في الرقعة (الصف الثامن للأبيض أو الأول للأسود)، يجب ترقيته في النقلة ذاتها إلى وزير أو قلعة أو فيل أو حصان من نفس اللون.",
                "لا تعتمد الترقية على وجود قطعة مفقودة أو مأخوذة؛ يمكنك ترقية بيدق إلى وزير ثانٍ أو ثالث مثلاً."
            )
        ),
        ChessRuleSection(
            code = "RULE-05",
            titleAr = "الكش، الكش مات، والردع (Check, Checkmate & Stalemate)",
            titleEn = "Check, Checkmate & Stalemate",
            summaryAr = "تحدّد هذه القواعد التهديد المباشر للملك ومتى ينتهي الدور بفوز أو تعادل فوري.",
            rulesAr = listOf(
                "الكش (Check): وضع ملك الخصم تحت تهديد أخذ مباشر؛ ويجب على اللاعب المهدد إزالة الكش في النقلة التالية فوراً.",
                "طرق رفع الكش: تحريك الملك إلى مربع آمن، أخذ القطعة المهاجمة، أو وضع قطعة بين المهاجم والملك (في الكش المزدوج لا يوجد سوى تحريك الملك).",
                "الكش مات (Checkmate): عندما يكون الملك في كش ولا توجد أي نقلة قانونية لإزالته؛ وبذلك يفوز الطرف الموجّه للكش مات.",
                "الردع / الخنق (Stalemate): عندما لا يكون الملك في كش ولكن اللاعب الذي عليه الدور لا يملك أي نقلة قانونية؛ وينتهي الدور بالتعادل فوراً."
            )
        ),
        ChessRuleSection(
            code = "RULE-06",
            titleAr = "قواعد التعادل وحالات إنهاء الدور بالتعادل",
            titleEn = "Draw Rules & Conditions",
            summaryAr = "لا ينتهي كل دور بفوز أو خسارة؛ توجد حالات محددة للتعادل التلقائي أو القابل للمطالبة أو بالاتفاق.",
            rulesAr = listOf(
                "الردع (Stalemate) ونقص العتاد الكافي للإماتة (Insufficient Material) مثل ملك ضد ملك، أو ملك وفيل/حصان ضد ملك.",
                "التكرار الثلاثي للوضعية (Threefold Repetition): إذا تكررت الوضعية نفسها ثلاث مرات بنفس الدور وحقوق التبييت والأخذ وإمكانية التجاوز.",
                "قاعدة الخمسين نقلة (50-Move Rule): إذا نفّذ كل لاعب 50 نقلة متتالية دون تحريك أي بيدق ودون أخذ أي قطعة (وتمتد إلى 75 نقلة في بعض الحالات التلقائية بقوانين FIDE).",
                "التعادل بالاتفاق بين اللاعبين وفق قواعد البطولة أو المنصة."
            )
        ),
        ChessRuleSection(
            code = "RULE-07",
            titleAr = "قوانين لمس القطعة، السلوك، والساعات",
            titleEn = "Touch-Move, Conduct & Clocks",
            summaryAr = "تنظم هذه القواعد الانضباط والعدالة والوقت في المباريات المنظمة والرقمية.",
            rulesAr = listOf(
                "قاعدة لمس القطعة (Touch-Move): إذا لمست قطعة من قطعك بقصد التحريك وجب عليك نقلها إن كان لها نقلة قانونية، وإذا لمست قطعة للخصم وجب عليك أخذها إن أمكن قانونياً.",
                "تعديل وضع القطعة (J'adoube / Adjust): يجب إعلان نية تعديل القطعة في الرقعة قبل لمسها في اللعب الفعلي.",
                "الساعات والوقت: إذا نفد وقت أحد اللاعبين وكان لدى الخصم إمكانية نظرية للإماتة (حتى عبر تسلسل قانوني للقطع المتبقية) يخسر من نفد وقته، وإلا يُعد الدور تعادلاً.",
                "اللعب النظيف (Fair Play): يُمنع استخدام المحركات أو المساعدات الخارجية أثناء اللعب التنافسي ضد البشر أو التحديات المحددة."
            )
        )
    )
}

object ChessHistoryAndDefinitions {
    val timelineAndGlossary: List<ChessGlossaryEntry> = listOf(
        ChessGlossaryEntry(
            termAr = "الجذور القديمة وشاتورانغا (Chaturanga)",
            termEn = "Ancient Roots & Chaturanga",
            definitionAr = "تعود جذور ألعاب الشطرنج الأولى إلى الهند القديمة (مثل شاتورانغا التي تعني أقسام الجيش الأربعة: المشاة، الفرسان، الفيلة، والمركبات)، ثم انتقلت إلى بلاد فارس باسم شترنج ثم إلى العالم الإسلامي باسم الشطرنج."
        ),
        ChessGlossaryEntry(
            termAr = "التحول إلى الشطرنج الحديث وتصميم ستونتون",
            termEn = "Modern Rules & Staunton Set",
            definitionAr = "شهدت اللعبة تحولات كبرى في قواعد حركة الوزير والفيل والتبييت والأخذ بالتجاوز في أوروبا خلال القرن الخامس عشر، ثم استقر الشكل القياسي للقطع مع تصميم ستونتون في القرن التاسع عشر وتأسيس الاتحاد الدولي للشطرنج (FIDE)."
        ),
        ChessGlossaryEntry(
            termAr = "عصر المحركات والذكاء الاصطناعي حتى 2026",
            termEn = "Engine & Modern Era (up to 2026)",
            definitionAr = "تطوّر تحليل الشطرنج عبر محركات قوية مثل Stockfish وبروتوكول UCI وأدوات التدريب الرقمية على الهواتف والأجهزة الذكية، مما جعل تعلّم الافتتاحيات والغامبيتات والتكتيكات ونهايات الدور متاحاً ومباشراً في أي وقت."
        ),
        ChessGlossaryEntry(
            termAr = "المبادرة (Initiative)",
            termEn = "Initiative",
            definitionAr = "امتلاك زمام التهديد أو فرض خطتك على الخصم بحيث يُجبر على الرد بدلاً من تنفيذ خططه الخاصة."
        ),
        ChessGlossaryEntry(
            termAr = "الهيكل البيادقي (Pawn Structure)",
            termEn = "Pawn Structure",
            definitionAr = "توزيع البيادق على الرقعة (مثل البيادق المعزولة، المضاعفة، المتأخرة، أو السالكة Passed Pawns) وهو الذي يحدّد طبيعة الدور وخطط الطرفين."
        ),
        ChessGlossaryEntry(
            termAr = "العمود المفتوح ونصف المفتوح",
            termEn = "Open & Half-Open File",
            definitionAr = "العمود المفتوح خالٍ تماماً من بيادق الطرفين، ونصف المفتوح يخلو من بيدقك؛ وكلاهما مربع مثالي لتمركز القلاع والوزير."
        ),
        ChessGlossaryEntry(
            termAr = "التعادل بالتكرار وقاعدة 50 نقلة",
            termEn = "Threefold Repetition & 50-Move Rule",
            definitionAr = "يمكن طلب التعادل إذا تكررت الوضعية نفسها ثلاث مرات بنفس الدور وحقوق التبييت والأخذ، أو إذا مرت 50 نقلة متتالية لكل لاعب دون تحريك بيدق أو أخذ قطعة."
        )
    )
}

object ChessAcademyData {

    val allLessons: List<ChessLesson> by lazy {
        openings + defences + gambits + tactics + endgames + traps
    }

    fun lessonsByCategory(category: AcademyCategory): List<ChessLesson> {
        return allLessons.filter { it.category == category }
    }

    fun lessonsByDifficulty(difficulty: DifficultyLevel): List<ChessLesson> {
        return allLessons.filter { it.difficulty == difficulty }
    }

    fun searchLessons(query: String): List<ChessLesson> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allLessons
        return allLessons.filter { lesson ->
            lesson.nameAr.lowercase().contains(q) ||
                lesson.nameEn.lowercase().contains(q) ||
                lesson.stageLabelAr.lowercase().contains(q) ||
                lesson.ecoCode.lowercase().contains(q) ||
                lesson.summaryAr.lowercase().contains(q) ||
                lesson.keyIdeasAr.any { it.lowercase().contains(q) }
        }
    }

    val openings: List<ChessLesson> = listOf(
        ChessLesson(
            id = "open_ruy_lopez",
            category = AcademyCategory.OPENINGS,
            stageLabelAr = "المرحلة 1 — الدرس 1",
            nameAr = "الافتتاح الإسباني (روي لوبيز)",
            nameEn = "Ruy Lopez (Spanish Opening)",
            ecoCode = "C60–C99",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "من أعرق وأعمق الافتتاحيات في تاريخ الشطرنج؛ يضغط الأبيض على حصان c6 المدافع عن بيدق e5 تمهيداً للسيطرة على المركز وفتح اللعب.",
            keyIdeasAr = listOf(
                "الضغط غير المباشر على e5 عبر مهاجمة الحصان المدافع في c6.",
                "التبييت القصير المبكر وتحضير d4 أو c3 لدعم مركز البيادق.",
                "توظيف الفيل الأبيض على محور a2-g8 أو نقلته إلى c2 ثم g3."
            ),
            watchOutAr = listOf(
                "تجنّب التسرع في أخذ بيدق e5 فوراً دون حساب هجوم الأسود المضاد (مثل ...Qd4 أو ...Qg5).",
                "انتبه لخطة الأسود الكلاسيكية ...Na5 و...c5 لكسر مركز الأبيض."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح المركز ونشر الفيل والوزير."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "مقابلة المركز بالمثل وتثبيت نقطة اشتباك في المنتصف."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "نشر الحصان نحو المركز ومهاجمة بيدق e5."),
                AcademyLessonStep(2, "b8c6", "Nc6", PieceColor.BLACK, "الدفاع عن بيدق e5 وتطوير الحصان."),
                AcademyLessonStep(3, "f1b5", "Bb5", PieceColor.WHITE, "نقلة روي لوبيز الأساسية للضغط على حامي e5 وتحضير التبييت.")
            )
        ),
        ChessLesson(
            id = "open_italian",
            category = AcademyCategory.OPENINGS,
            stageLabelAr = "المرحلة 1 — الدرس 2",
            nameAr = "الافتتاح الإيطالي (Giuoco Piano)",
            nameEn = "Italian Game",
            ecoCode = "C50–C54",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "افتتاح مباشر وسريع النشر يوجّه الفيل الأبيض نحو أضعف مربع في معسكر الأسود قبل التبييت وهو f7.",
            keyIdeasAr = listOf(
                "توجيه الفيل إلى c4 للضغط على مربع f7.",
                "التبييت السريع وربط القلعتين مع التحضير لـ c3 وd4 أو d3.",
                "الحصول على لعب مفتوح أو تكتيكي حيوي في الوسط والملك."
            ),
            watchOutAr = listOf(
                "احذر من التباطؤ في تأمين الملك إذا فتح الأسود خط الوسط.",
                "راقب استجابات الأسود القوية مثل ...Nf6 أو ...Bc5 أو ...d6."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "السيطرة على مربع مركزي مهم وفتح الأقطار."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "منافسة الأبيض على السيطرة المركزية."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "تطوير الحصان والضغط على e5."),
                AcademyLessonStep(2, "b8c6", "Nc6", PieceColor.BLACK, "حماية بيدق e5 وتطوير الحصان."),
                AcademyLessonStep(3, "f1c4", "Bc4", PieceColor.WHITE, "نشر الفيل نحو مربع f7 الضعيف وتحضير التبييت القصير.")
            )
        ),
        ChessLesson(
            id = "open_scotch",
            category = AcademyCategory.OPENINGS,
            stageLabelAr = "المرحلة 2 — الدرس 1",
            nameAr = "الافتتاح الإسكتلندي",
            nameEn = "Scotch Game",
            ecoCode = "C45",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "يفتح الأبيض قلب الرقعة مبكراً عبر d4 ليحصل على أفضلية مساحة واضحة في المركز وسرعة انتشار للقطع.",
            keyIdeasAr = listOf(
                "كسر مركز الأسود مبكراً عبر d4.",
                "استغلال حرية انتشار الفيلة والوزير بعد فتح الخطوط.",
                "تجنّب الجمود الاستراتيجي والانتقال إلى تكتيكات واضحة."
            ),
            watchOutAr = listOf(
                "بعد تبادل البيادق في d4، انتبه لنشر وزير الأسود المبكر ومحاولة مضايقته.",
                "احرص على إكمال تطوير الجناح الملكي قبل شن هجمات جانبية."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية مركزية كلاسيكية."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد متوازن في المركز."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "نشر الحصان ومهاجمة e5."),
                AcademyLessonStep(2, "b8c6", "Nc6", PieceColor.BLACK, "حماية e5."),
                AcademyLessonStep(3, "d2d4", "d4", PieceColor.WHITE, "كسر المركز فوراً وتحدي بيدق e5.")
            )
        ),
        ChessLesson(
            id = "open_four_knights",
            category = AcademyCategory.OPENINGS,
            stageLabelAr = "المرحلة 2 — الدرس 2",
            nameAr = "افتتاح الأحصنة الأربعة",
            nameEn = "Four Knights Game",
            ecoCode = "C46–C49",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "نشر متناظر وسريع للأحصنة الأربعة يركز على أساسيات التطوير وتجنّب الفوضى المبكرة.",
            keyIdeasAr = listOf(
                "تطوير جميع الأحصنة إلى أفضل مربعاتها خلال النقلات الأولى.",
                "الانتقال السلس نحو التبييت وتطوير الفيلة.",
                "بناء تفوق موضعي هادئ ودقيق."
            ),
            watchOutAr = listOf(
                "التناظر المفرط قد يؤدي إلى أدوار متوازنة إذا لم يخلق أحد الطرفين خطة نشطة."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح الوسط."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "الرد المركزي."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "تطوير الحصان الملكي."),
                AcademyLessonStep(2, "b8c6", "Nc6", PieceColor.BLACK, "تطوير الحصان الوزيري."),
                AcademyLessonStep(3, "b1c3", "Nc3", PieceColor.WHITE, "تطوير الحصان الوزيري للأبيض."),
                AcademyLessonStep(3, "g8f6", "Nf6", PieceColor.BLACK, "تطوير الحصان الملكي للأسود.")
            )
        ),
        ChessLesson(
            id = "open_english",
            category = AcademyCategory.OPENINGS,
            stageLabelAr = "المرحلة 3 — الدرس 1",
            nameAr = "الافتتاح الإنجليزي",
            nameEn = "English Opening",
            ecoCode = "A10–A39",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "افتتاح مرن جداً يبدأ بـ c4 للسيطرة على مربع d5 من الجناح وغالباً ما يتحول إلى أنماط صقلية معكوسة أو أنظمة مغلقة عميقة.",
            keyIdeasAr = listOf(
                "السيطرة على مربع d5 دون إشغال عمود d بيدقاً.",
                "نشر الفيل على g2 (Fianchetto) لتعزيز القطر الطويل a8-h1.",
                "المرونة العالية في تحويل شكل البيادق حسب رد الأسود."
            ),
            watchOutAr = listOf(
                "يتطلب فهماً جيداً لهياكل البيادق لأن النقلات تكون غالباً غير مباشرة في البداية."
            ),
            steps = listOf(
                AcademyLessonStep(1, "c2c4", "c4", PieceColor.WHITE, "السيطرة على d5 من الجناح والبدء بمرونة عالية."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "أخذ مساحة في المركز."),
                AcademyLessonStep(2, "b1c3", "Nc3", PieceColor.WHITE, "تطوير الحصان ودعم مربع d5.")
            )
        ),
        ChessLesson(
            id = "open_reti",
            category = AcademyCategory.OPENINGS,
            stageLabelAr = "المرحلة 3 — الدرس 2",
            nameAr = "افتتاح ريتي (Hypermodern)",
            nameEn = "Réti Opening",
            ecoCode = "A04–A09",
            difficulty = DifficultyLevel.ADVANCED,
            summaryAr = "مدرسة فوق-حديثة تراقب المركز وتهاجمه بالقطع والأحصنة والفيلة أولاً قبل دفع البيادق إلى الوسط.",
            keyIdeasAr = listOf(
                "مراقبة مربعات e5 وd4 بالحصان والفيل قبل تثبيت مركز بيادقي.",
                "توظيف الفيل على g2 ودعم الجناح الملكي والوزيري بمرونة.",
                "دعوة الخصم لبناء مركز بيادقي قد يصبح هدفاً للهجوم لاحقاً."
            ),
            watchOutAr = listOf(
                "إذا تقدمت بيادق الخصم بقوة في المركز، يجب اختيار التوقيت الدقيق لكسرها."
            ),
            steps = listOf(
                AcademyLessonStep(1, "g1f3", "Nf3", PieceColor.WHITE, "نشر الحصان والسيطرة على d4 وe5."),
                AcademyLessonStep(1, "d7d5", "d5", PieceColor.BLACK, "بناء مركز كلاسيكي بالبيدق."),
                AcademyLessonStep(2, "c2c4", "c4", PieceColor.WHITE, "الضغط على مركز الأسود من الجناح.")
            )
        ),
        ChessLesson(
            id = "open_kia",
            category = AcademyCategory.OPENINGS,
            stageLabelAr = "المرحلة 3 — الدرس 3",
            nameAr = "هجوم الهندي للملك (King's Indian Attack)",
            nameEn = "King's Indian Attack (KIA)",
            ecoCode = "A07–A08",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "نظام مرن للأبيض يعتمد على Nf3 وg3 وBg2 وO-O وd3 وe4 لبناء هجوم منظم على جناح الملك دون التقيد بنقلة واحدة جامدة.",
            keyIdeasAr = listOf(
                "التبييت السريع وتطوير الفيل إلى g2 ودعم نقطة e4.",
                "إطلاق هجوم على جناح الملك عبر نقلات مثل Re1 وQh4 وNg5 وf4.",
                "تطبيق نفس الفكرة الهيكلية أمام عدة ردود مختلفة للأسود."
            ),
            watchOutAr = listOf(
                "لا تعتمد على الهجوم الأعمى إذا فتح الأسود المركز بسرعة؛ احمِ مركزك أولاً."
            ),
            steps = listOf(
                AcademyLessonStep(1, "g1f3", "Nf3", PieceColor.WHITE, "بداية مرنة ونشر الحصان."),
                AcademyLessonStep(1, "d7d5", "d5", PieceColor.BLACK, "رد مركزي للأسود."),
                AcademyLessonStep(2, "g2g3", "g3", PieceColor.WHITE, "تحضير فيانكيتو الفيل إلى g2.")
            )
        ),
        ChessLesson(
            id = "open_bird",
            category = AcademyCategory.OPENINGS,
            stageLabelAr = "المرحلة 3 — الدرس 4",
            nameAr = "افتتاح بيرد (Bird's Opening)",
            nameEn = "Bird's Opening",
            ecoCode = "A02–A03",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "يبدأ بـ 1.f4 للسيطرة على مربع e5 ومحاولة بناء هجوم على جناح الملك أو التحول إلى أنماط هولندية مقلوبة.",
            keyIdeasAr = listOf(
                "السيطرة المباشرة على مربع e5 المبكر.",
                "إمكانية التوجه لهجوم على جناح الملك أو تبديل النظام حسب رد الأسود."
            ),
            watchOutAr = listOf(
                "دفع f4 يضعف مؤقتاً قطر e1-h4 للملك الأبيض، لذا احذر من التسرع إذا لعب الأسود ...e5."
            ),
            steps = listOf(
                AcademyLessonStep(1, "f2f4", "f4", PieceColor.WHITE, "مراقبة e5 والبدء بنظام جانبي هجومي.")
            )
        )
    )

    val defences: List<ChessLesson> = listOf(
        ChessLesson(
            id = "def_s1_caro_kann",
            category = AcademyCategory.DEFENCES,
            stageLabelAr = "المرحلة 1 — الدرس 1",
            nameAr = "دفاع كارو-كان (Caro-Kann)",
            nameEn = "Caro-Kann Defence",
            ecoCode = "B10–B19",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "المرحلة الأولى للدفاعات الصلبة؛ يتيح للأسود إخراج فيله الأبيض إلى خارج سلسلة البيادق قبل لعب ...e6 مع بنية بيادق متماسكة.",
            keyIdeasAr = listOf(
                "تطوير الفيل إلى f5 أو g4 قبل إغلاق سلسلة البيادق بـ ...e6.",
                "الحفاظ على بنية بيادق سليمة وتجنّب نقاط الضعف الهيكلية.",
                "التحول السلس إلى هجوم مضاد عبر ...c5."
            ),
            watchOutAr = listOf(
                "قد يمنح الأبيض مساحة إضافية في البداية، لذا يحتاج الأسود لدقة في توقيت كسر المركز."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "نقلة افتتاحية شائعة."),
                AcademyLessonStep(1, "c7c6", "c6", PieceColor.BLACK, "تحضير ...d5 مع الحفاظ على مرونة الفيل."),
                AcademyLessonStep(2, "d2d4", "d4", PieceColor.WHITE, "توسيع المركز."),
                AcademyLessonStep(2, "d7d5", "d5", PieceColor.BLACK, "مهاجمة e4 وتثبيت الهيكل.")
            )
        ),
        ChessLesson(
            id = "def_s1_scandinavian",
            category = AcademyCategory.DEFENCES,
            stageLabelAr = "المرحلة 1 — الدرس 2",
            nameAr = "الدفاع الإسكندنافي",
            nameEn = "Scandinavian Defence",
            ecoCode = "B01",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "تحدٍ مباشر وفوري لبيدق e4 عبر ...d5 لإزالة بيدق الوسط المبكر وتبسيط الهيكل المركزي.",
            keyIdeasAr = listOf(
                "كسر مركز الأبيض في النقلة الأولى للأسود.",
                "تطوير سريع للقطع دون تعقيدات نظرية طويلة.",
                "التمسك بمساحة جيدة بعد استعادة البيدق بأمان."
            ),
            watchOutAr = listOf(
                "إخراج الوزير مبكراً قد يعرّضه لهجمات من أحصنة وبيادق الأبيض إذا لم يُوضع في مربع آمن مثل Qd6 أو Qa5."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "نقلة افتتاحية قياسية."),
                AcademyLessonStep(1, "d7d5", "d5", PieceColor.BLACK, "مهاجمة بيدق e4 فوراً.")
            )
        ),
        ChessLesson(
            id = "def_s2_sicilian",
            category = AcademyCategory.DEFENCES,
            stageLabelAr = "المرحلة 2 — الدرس 1",
            nameAr = "الدفاع الصقلي (Sicilian Defence)",
            nameEn = "Sicilian Defence",
            ecoCode = "B20–B99",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية للدفاعات الحادة؛ يخلق عدم تماثل في الرقعة حيث يهاجم الأبيض على جناح الملك والأسود على جناح الوزير وعمود c.",
            keyIdeasAr = listOf(
                "السيطرة على مربع d4 بعمود c المفتوح بعد تبادل بيدق c مع بيدق d الأبيض.",
                "شن هجوم مضاد سريع على جناح الوزير بينما يهاجم الأبيض جناح الملك.",
                "تجنّب الأدوار المتماثلة الهادئة والبحث عن الفوز بالثلاث نقاط."
            ),
            watchOutAr = listOf(
                "تأخر الأسود في أمان الملك أو فتح خطوط أمام ملكه قد يؤدي لهجمات خاطفة من الأبيض."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية الأبيض القياسية."),
                AcademyLessonStep(1, "c7c5", "c5", PieceColor.BLACK, "الدفاع الصقلي لكسر التماثل ومراقبة d4.")
            )
        ),
        ChessLesson(
            id = "def_s2_french",
            category = AcademyCategory.DEFENCES,
            stageLabelAr = "المرحلة 2 — الدرس 2",
            nameAr = "الدفاع الفرنسي",
            nameEn = "French Defence",
            ecoCode = "C00–C19",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "دفاع صلب واستراتيجي يبني سلسلة بيادق قوية (e6 + d5) ويضغط باستمرار على قاعدة سلسلة بيادق الأبيض في d4.",
            keyIdeasAr = listOf(
                "بناء مركز بيادقي متماسك عبر ...e6 ثم ...d5.",
                "مهاجمة بيدق d4 عبر ...c5 و...Nc6 و...Qb6.",
                "استغلال المساحات في نهايات الدور أو الهجوم المضاد المنظم."
            ),
            watchOutAr = listOf(
                "فيل الأسود في c8 يكون غالباً محبوساً خلف سلسلة البيادق (French Light-Squared Bishop) ويحتاج لخطة لتحريره أو استبداله."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية الأبيض."),
                AcademyLessonStep(1, "e7e6", "e6", PieceColor.BLACK, "تحضير ...d5 وبناء دفاع فرنسي صلب."),
                AcademyLessonStep(2, "d2d4", "d4", PieceColor.WHITE, "تشكيل مركز بيادق قوي."),
                AcademyLessonStep(2, "d7d5", "d5", PieceColor.BLACK, "تحدي مركز الأبيض مباشرة.")
            )
        ),
        ChessLesson(
            id = "def_s2_pirc",
            category = AcademyCategory.DEFENCES,
            stageLabelAr = "المرحلة 2 — الدرس 3",
            nameAr = "دفاع بيرك والحديث (Pirc & Modern)",
            nameEn = "Pirc Defence",
            ecoCode = "B07–B09",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "نظام مرن يضع الفيل على g7 ويدعمه بـ ...d6 و...Nf6 لمهاجمة مركز الأبيض لاحقاً من بعيد.",
            keyIdeasAr = listOf(
                "فيانكيتو الفيل على g7 وتأمين جناح الملك.",
                "مهاجمة مركز الأبيض عبر ...c5 أو ...e5 في التوقيت المناسب."
            ),
            watchOutAr = listOf(
                "تجنّب السماح للأبيض بتثبيت مركزه بسهولة مع شن هجوم كاسح على جناح الملك دون رد مضاد."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية قوية في الوسط."),
                AcademyLessonStep(1, "d7d6", "d6", PieceColor.BLACK, "بداية مرنة لدعم ...Nf6 و...g6.")
            )
        ),
        ChessLesson(
            id = "def_s3_kings_indian",
            category = AcademyCategory.DEFENCES,
            stageLabelAr = "المرحلة 3 — الدرس 1",
            nameAr = "الدفاع الهندي للملك (King's Indian Defence)",
            nameEn = "King's Indian Defence",
            ecoCode = "E60–E99",
            difficulty = DifficultyLevel.ADVANCED,
            summaryAr = "المرحلة الثالثة للدفاعات الديناميكية؛ يسمح للأبيض ببناء مركز بيادق عريض بينما يضع الأسود فيله على g7 ويعد لهجوماً كاسحاً على جناح الملك.",
            keyIdeasAr = listOf(
                "فيانكيتو الفيل على g7 والتبييت القصير المبكر.",
                "توجيه الهجوم نحو جناح الملك عبر ...f5 و...g5 و...f4 عندما يغلق المركز.",
                "تحويل التفوق المركزي للأبيض إلى هدف هجومي."
            ),
            watchOutAr = listOf(
                "يمنح الأبيض مساحة كبيرة في البداية؛ أي تباطؤ في الهجوم المضاد قد يجعل هجوم الأسود متأخراً."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "بداية بيدق الوزير."),
                AcademyLessonStep(1, "g8f6", "Nf6", PieceColor.BLACK, "تطوير الحصان ومراقبة e4 وd5."),
                AcademyLessonStep(2, "c2c4", "c4", PieceColor.WHITE, "تعزيز السيطرة على d5."),
                AcademyLessonStep(2, "g7g6", "g6", PieceColor.BLACK, "تحضير وضع الفيل على g7.")
            )
        ),
        ChessLesson(
            id = "def_s3_nimzo_indian",
            category = AcademyCategory.DEFENCES,
            stageLabelAr = "المرحلة 3 — الدرس 2",
            nameAr = "الدفاع الهندي النيمزوي (Nimzo-Indian)",
            nameEn = "Nimzo-Indian Defence",
            ecoCode = "E20–E59",
            difficulty = DifficultyLevel.ADVANCED,
            summaryAr = "من أرقى الدفاعات الكلاسيكية الحديثة؛ يربط فيل الأسود حصان الأبيض في c3 للسيطرة على مربع e4 وتقويض التماسك المركزي.",
            keyIdeasAr = listOf(
                "ربط حصان c3 ومنع أو تأخير دفعة e4 السهلة.",
                "إلحاق بيادق مضاعفة بالأبيض إذا أخذ الفيل في c3، أو كسب الزمن ومواصلة التطوير.",
                "الضغط على الوسط عبر ...c5 و...d6 و...Nc6."
            ),
            watchOutAr = listOf(
                "يتطلب فهماً عميقاً لتوازن زوج الفيلة مقابل هيكل البيادق."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "بداية بيدق الوزير."),
                AcademyLessonStep(1, "g8f6", "Nf6", PieceColor.BLACK, "تطوير الحصان."),
                AcademyLessonStep(2, "c2c4", "c4", PieceColor.WHITE, "توسيع السيطرة المركزية."),
                AcademyLessonStep(2, "e7e6", "e6", PieceColor.BLACK, "تطوير الفيل وتحضير ...Bb4."),
                AcademyLessonStep(3, "b1c3", "Nc3", PieceColor.WHITE, "تطوير الحصان وتحضير e4."),
                AcademyLessonStep(3, "f8b4", "Bb4", PieceColor.BLACK, "ربط الحصان والسيطرة على مربع e4.")
            )
        ),
        ChessLesson(
            id = "def_s3_alekhine",
            category = AcademyCategory.DEFENCES,
            stageLabelAr = "المرحلة 3 — الدرس 3",
            nameAr = "دفاع أليخين (Alekhine's Defence)",
            nameEn = "Alekhine's Defence",
            ecoCode = "B02–B05",
            difficulty = DifficultyLevel.ADVANCED,
            summaryAr = "يستدرج الأسود بيادق الأبيض للتقدم ومهاجمة حصانه في e5 ليحاول لاحقاً تقويض هذا المركز المتقدم.",
            keyIdeasAr = listOf(
                "دعوة الأبيض لبناء مركز بيادق قد يصبح مفرطاً في التقدم.",
                "الضغط على e4 وd4 عبر ...d6 و...c5 و...Nb6."
            ),
            watchOutAr = listOf(
                "إذا لم يحسن الأسود الضغط على المركز، قد يحصل الأبيض على مساحة واسعة جداً."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية مركزية."),
                AcademyLessonStep(1, "g8f6", "Nf6", PieceColor.BLACK, "استدراج المركز والضغط على e4.")
            )
        ),
        ChessLesson(
            id = "def_s3_slav",
            category = AcademyCategory.DEFENCES,
            stageLabelAr = "المرحلة 3 — الدرس 4",
            nameAr = "الدفاع السلافي (Slav Defence)",
            nameEn = "Slav Defence",
            ecoCode = "D10–D19",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "يدعم الأسود مركزه في d5 عبر ...c6 مع الحفاظ على حرية فيله في c8 وعدم إغلاق قطره كما في الدفاع السلافي/الفرنسي.",
            keyIdeasAr = listOf(
                "حماية d5 مع إمكانية إخراج الفيل إلى f5 أو g4.",
                "بنية بيادق متينة جداً مع إمكانية كسر الوسط عبر ...c5 أو ...e5."
            ),
            watchOutAr = listOf(
                "تجنّب التردد الطويل في تطوير جناح الملك بعد ...c6 و...d5."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "بداية بيدق الوزير."),
                AcademyLessonStep(1, "d7d5", "d5", PieceColor.BLACK, "دعم المركز."),
                AcademyLessonStep(2, "c2c4", "c4", PieceColor.WHITE, "تحدي d5."),
                AcademyLessonStep(2, "c7c6", "c6", PieceColor.BLACK, "الدفاع السلافي لحماية d5 مع إبقاء الفيل حراً.")
            )
        ),
        ChessLesson(
            id = "def_s3_queens_indian",
            category = AcademyCategory.DEFENCES,
            stageLabelAr = "المرحلة 3 — الدرس 5",
            nameAr = "الدفاع الهندي للملكة (Queen's Indian Defence)",
            nameEn = "Queen's Indian Defence",
            ecoCode = "E12–E19",
            difficulty = DifficultyLevel.ADVANCED,
            summaryAr = "يضع الأسود فيله على b7 للسيطرة على مربعات e4 وd5 الحيوية بعد 1.d4 Nf6 2.c4 e6 3.Nf3 b6.",
            keyIdeasAr = listOf(
                "الضغط طويل المدى على القطر الطويل h1-a8.",
                "مراقبة مربع e4 ومنع توسع الأبيض بسهولة في الوسط."
            ),
            watchOutAr = listOf(
                "احذر من التهاون في تطوير جناح الملك إذا شن الأبيض هجوماً مركزياً سريعاً."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "بداية بيدق الوزير."),
                AcademyLessonStep(1, "g8f6", "Nf6", PieceColor.BLACK, "تطوير الحصان."),
                AcademyLessonStep(2, "c2c4", "c4", PieceColor.WHITE, "توسيع السيطرة."),
                AcademyLessonStep(2, "e7e6", "e6", PieceColor.BLACK, "تحضير الانتشار."),
                AcademyLessonStep(3, "g1f3", "Nf3", PieceColor.WHITE, "نشر الحصان."),
                AcademyLessonStep(3, "b7b6", "b6", PieceColor.BLACK, "الدفاع الهندي للملكة لمراقبة e4 وd5.")
            )
        )
    )

    val gambits: List<ChessLesson> = listOf(
        ChessLesson(
            id = "gambit_s1_d1_queens",
            category = AcademyCategory.GAMBITS,
            stageLabelAr = "المرحلة 1 — الدرس 1",
            nameAr = "غامبيت الوزير (Queen's Gambit)",
            nameEn = "Queen's Gambit",
            ecoCode = "D06–D69",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "المرحلة الأولى — الدرس الأول: يقدّم الأبيض بيدق c4 للضغط على مركز الأسود، وإذا قبله الأسود يستعيده الأبيض غالباً أو يحصل على تفوق مركزي واضح.",
            keyIdeasAr = listOf(
                "السيطرة على وسط الرقعة ببيادق d4 وe4 لاحقاً.",
                "استعادة بيدق c4 بسهولة عبر نقلات مثل Qa4 أو e3 ثم Bxc4.",
                "الضغط على عمود c أو الجناح الوزيري."
            ),
            watchOutAr = listOf(
                "في غامبيت الوزير المقبول (...dxc4)، لا تحاول التمسك بالبيدق الإضافي بكل ثمن على حساب التطوير."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "السيطرة على المركز."),
                AcademyLessonStep(1, "d7d5", "d5", PieceColor.BLACK, "دعم المركز."),
                AcademyLessonStep(2, "c2c4", "c4", PieceColor.WHITE, "عرض بيدق الجناح لتفكيك مركز الأسود.")
            )
        ),
        ChessLesson(
            id = "gambit_s1_d2_kings",
            category = AcademyCategory.GAMBITS,
            stageLabelAr = "المرحلة 1 — الدرس 2",
            nameAr = "غامبيت الملك (King's Gambit)",
            nameEn = "King's Gambit",
            ecoCode = "C30–C39",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الأولى — الدرس الثاني: يضحّي الأبيض ببيدق f4 لفتح عمود f أمام القلعة وإضعاف جناح الملك الأسود.",
            keyIdeasAr = listOf(
                "فتح عمود f وتوجيه القلعة نحو مربع f7 الضعيف.",
                "السيطرة السريعة على المركز بـ d4.",
                "خلق هجمات سريعة على الملك الأسود."
            ),
            watchOutAr = listOf(
                "يفتح جناح الملك للأبيض أيضاً، لذا يتطلب دقة عالية في التبييت وحساب الهجمات المضادة للأسود."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح الوسط."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد متوازن."),
                AcademyLessonStep(2, "f2f4", "f4", PieceColor.WHITE, "غامبيت الملك لفتح عمود f والضغط على جناح الملك.")
            )
        ),
        ChessLesson(
            id = "gambit_s2_d1_evans",
            category = AcademyCategory.GAMBITS,
            stageLabelAr = "المرحلة 2 — الدرس 1",
            nameAr = "غامبيت إيفانز (Evans Gambit)",
            nameEn = "Evans Gambit",
            ecoCode = "C51–C52",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية — الدرس الأول: يضحّي الأبيض ببيدق b4 لكسب الزمن وبناء مركز بيادق قوي بـ c3 وd4 مع فتح الأقطار للفيلة.",
            keyIdeasAr = listOf(
                "كسب زمن مهم لمهاجمة فيل الأسود في c5 أو سحبه.",
                "بناء مركز قوي بـ d4 وفتح القطر a3-f8 للفيل الأبيض.",
                "شن هجوم سريع على الملك قبل أن يرتب الأسود صفوفه."
            ),
            watchOutAr = listOf(
                "إذا لم يستثمر الأبيض المبادرة بسرعة، قد يصبح البيدق الإضافي عاملاً حاسماً لصالح الأسود."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية كلاسيكية."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "نشر الحصان."),
                AcademyLessonStep(2, "b8c6", "Nc6", PieceColor.BLACK, "حماية e5."),
                AcademyLessonStep(3, "f1c4", "Bc4", PieceColor.WHITE, "توجيه الفيل نحو f7."),
                AcademyLessonStep(3, "f8c5", "Bc5", PieceColor.BLACK, "نشر فيل الأسود بنشاط."),
                AcademyLessonStep(4, "b2b4", "b4", PieceColor.WHITE, "غامبيت إيفانز لكسب الزمن وفتح المركز.")
            )
        ),
        ChessLesson(
            id = "gambit_s2_d2_smith_morra",
            category = AcademyCategory.GAMBITS,
            stageLabelAr = "المرحلة 2 — الدرس 2",
            nameAr = "غامبيت سميث-مورا (Smith-Morra Gambit)",
            nameEn = "Smith-Morra Gambit",
            ecoCode = "B21",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية — الدرس الثاني: غامبيت هجومي ضد الدفاع الصقلي يقدّم فيه الأبيض بيدق d4 وc3 للحصول على سرعة انتشار هائلة وأعمدة مفتوحة للهجوم على الملك.",
            keyIdeasAr = listOf(
                "تطوير سريع جداً للأحصنة والفيلة والقلع على الأعمدة المفتوحة.",
                "الضغط المباشر على عمود d والقطر a2-g8.",
                "إرباك الأسود في تفرعات الصقلي الحادة."
            ),
            watchOutAr = listOf(
                "الأسود يستطيع رفض الغامبيت أو إرجاع البيدق في الوقت المناسب لتهدئة اللعب."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية الأبيض."),
                AcademyLessonStep(1, "c7c5", "c5", PieceColor.BLACK, "الدفاع الصقلي."),
                AcademyLessonStep(2, "d2d4", "d4", PieceColor.WHITE, "عرض بيدق المركزي."),
                AcademyLessonStep(2, "c5d4", "cxd4", PieceColor.BLACK, "قبول البيدق."),
                AcademyLessonStep(3, "c2c3", "c3", PieceColor.WHITE, "تضحية البيدق الثانية لتسريع الانتشار وفتح الخطوط.")
            )
        ),
        ChessLesson(
            id = "gambit_s2_d3_bishops",
            category = AcademyCategory.GAMBITS,
            stageLabelAr = "المرحلة 2 — الدرس 3",
            nameAr = "غامبيت الأسقف / الفيل (Bishop's Gambit)",
            nameEn = "Bishop's Gambit",
            ecoCode = "C33",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية — الدرس الثالث: تفرع من غامبيت الملك يلعب فيه الأبيض 3.Bc4 لتركيز الضغط على مربع f7 الضعيف وتجنّب إخراج الحصان إلى f3 مبكراً.",
            keyIdeasAr = listOf(
                "تركيز الضغط المباشر على مربع f7 مع الحفاظ على حرية حركة بيدق f.",
                "فتح خطوط هجومية حادة على جناح الملك."
            ),
            watchOutAr = listOf(
                "يتطلب حساباً دقيقاً جداً لأن الأسود قد يبحث عن كشات مبكرة مثل ...Qh4+."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح الوسط."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي."),
                AcademyLessonStep(2, "f2f4", "f4", PieceColor.WHITE, "غامبيت الملك."),
                AcademyLessonStep(2, "e5f4", "exf4", PieceColor.BLACK, "قبول البيدق."),
                AcademyLessonStep(3, "f1c4", "Bc4", PieceColor.WHITE, "نشر الفيل لمهاجمة f7.")
            )
        ),
        ChessLesson(
            id = "gambit_s3_d1_benko",
            category = AcademyCategory.GAMBITS,
            stageLabelAr = "المرحلة 3 — الدرس 1",
            nameAr = "غامبيت بينكو (Benko Gambit)",
            nameEn = "Benko Gambit",
            ecoCode = "A57–A59",
            difficulty = DifficultyLevel.ADVANCED,
            summaryAr = "المرحلة الثالثة — الدرس الأول: غامبيت استراتيجي للأسود يقدّم فيه بيدق b5 مقابل فتح عمودي a وb للقلع والضغط المستمر طويل الأمد على جناح الوزير الأبيض.",
            keyIdeasAr = listOf(
                "فتح عمودي a وb للقلعتين والفيانكيتو على g7.",
                "ضغط مستمر مزعج على بيادق جناح الوزير الأبيض.",
                "تعويض طويل المدى دون الحاجة لهجوم خاطف فوري."
            ),
            watchOutAr = listOf(
                "إذا تمكن الأبيض من تثبيت جناح الوزير وتبادل القطع الكبيرة بأمان، تصبح الأفضلية المادية للأبيض حاسمة."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "بداية بيدق الوزير."),
                AcademyLessonStep(1, "g8f6", "Nf6", PieceColor.BLACK, "تطوير الحصان."),
                AcademyLessonStep(2, "c2c4", "c4", PieceColor.WHITE, "توسيع المركز."),
                AcademyLessonStep(2, "c7c5", "c5", PieceColor.BLACK, "مهاجمة المركز."),
                AcademyLessonStep(3, "d4d5", "d5", PieceColor.WHITE, "غلق المركز مؤقتاً."),
                AcademyLessonStep(3, "b7b5", "b5", PieceColor.BLACK, "غامبيت بينكو لفتح أعمدة جناح الوزير.")
            )
        ),
        ChessLesson(
            id = "gambit_s3_d2_budapest",
            category = AcademyCategory.GAMBITS,
            stageLabelAr = "المرحلة 3 — الدرس 2",
            nameAr = "غامبيت بودابست (Budapest Gambit)",
            nameEn = "Budapest Gambit",
            ecoCode = "A51–A52",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثالثة — الدرس الثاني: يضحّي الأسود ببيدق مقابل نشاط سريع للقطع والضغط على مركز الأبيض بعد 1.d4 Nf6 2.c4 e5.",
            keyIdeasAr = listOf(
                "الحصول على انتشار حيوي ومباشر للقطع الخفيفة.",
                "الضغط على بيدق e4 أو d4 واستعادة البيدق في وضعية نشطة."
            ),
            watchOutAr = listOf(
                "إذا لعب الأبيض بدقة وحافظ على البيدق مع نشر قطعه بأمان، يجب على الأسود الحفاظ على المبادرة."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "بداية بيدق الوزير."),
                AcademyLessonStep(1, "g8f6", "Nf6", PieceColor.BLACK, "تطوير الحصان."),
                AcademyLessonStep(2, "c2c4", "c4", PieceColor.WHITE, "توسيع السيطرة."),
                AcademyLessonStep(2, "e7e5", "e5", PieceColor.BLACK, "غامبيت بودابست لخلق لعب حيوي.")
            )
        ),
        ChessLesson(
            id = "gambit_s3_d3_bmg",
            category = AcademyCategory.GAMBITS,
            stageLabelAr = "المرحلة 3 — الدرس 3",
            nameAr = "غامبيت بلاكمار-ديمر (Blackmar-Diemer Gambit)",
            nameEn = "Blackmar-Diemer Gambit",
            ecoCode = "D00",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثالثة — الدرس الثالث: غامبيت هجومي مباشر يبدأ بـ 1.d4 d5 2.e4 لفتح الأقطار والأعمدة وتسريع الهجوم على جناح الملك.",
            keyIdeasAr = listOf(
                "تطوير سريع للفيلة والأحصنة وفتح عمود e أو f.",
                "شن هجمات مباشرة على الملك الأسود."
            ),
            watchOutAr = listOf(
                "يتطلب دقة وحساباً جيداً لأن التضحية بالبيدق يجب أن تُقابل بمبادرة فعلية."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "بداية مركزية."),
                AcademyLessonStep(1, "d7d5", "d5", PieceColor.BLACK, "دعم المركز."),
                AcademyLessonStep(2, "e2e4", "e4", PieceColor.WHITE, "غامبيت بلاكمار-ديمر لفتح اللعب.")
            )
        ),
        ChessLesson(
            id = "gambit_s3_d4_rousseau",
            category = AcademyCategory.GAMBITS,
            stageLabelAr = "المرحلة 3 — الدرس 4",
            nameAr = "غامبيت روسو المضاد (Rousseau Gambit)",
            nameEn = "Rousseau Gambit",
            ecoCode = "C50",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثالثة — الدرس الرابع: غامبيت مضاد للأسود في الافتتاح الإيطالي عبر 3...f5 لكسر مركز الأبيض مبكراً وفتح عمود f.",
            keyIdeasAr = listOf(
                "تحدي مركز الأبيض فوراً وإرباك تفرعات الإيطالي الهادئة.",
                "فتح خطوط أمام جناح الملك الأبيض إذا قُبل البيدق."
            ),
            watchOutAr = listOf(
                "يترك جناح الملك الأسود بحاجة لحذر إضافي، لذا يجب الانتشار السريع بعد ...f5."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح الوسط."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "نشر الحصان."),
                AcademyLessonStep(2, "b8c6", "Nc6", PieceColor.BLACK, "حماية e5."),
                AcademyLessonStep(3, "f1c4", "Bc4", PieceColor.WHITE, "الضغط على f7."),
                AcademyLessonStep(3, "f7f5", "f5", PieceColor.BLACK, "غامبيت روسو المضاد لكسر المركز.")
            )
        ),
        ChessLesson(
            id = "gambit_s3_d5_wing",
            category = AcademyCategory.GAMBITS,
            stageLabelAr = "المرحلة 3 — الدرس 5",
            nameAr = "غامبيت الجناح (Wing Gambit)",
            nameEn = "Wing Gambit",
            ecoCode = "A30",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثالثة — الدرس الخامس: تضحية بيدق الجناح (مثل 2.b4 ضد الدفاع الصقلي أو الإنجليزي) لفتح عمود b واستغلال المربعات المركزية.",
            keyIdeasAr = listOf(
                "فتح عمود b للقلعة وإضعاف جناح الوزير للخصم.",
                "التركيز السريع على السيطرة المركزية وانتشار القطع."
            ),
            watchOutAr = listOf(
                "لا تعتمد على الغامبيت دون استثمار السرعة في الوسط وتأمين الملك."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية مركزية."),
                AcademyLessonStep(1, "c7c5", "c5", PieceColor.BLACK, "الدفاع الصقلي."),
                AcademyLessonStep(2, "b2b4", "b4", PieceColor.WHITE, "غامبيت الجناح لفتح عمود b وكسب المساحة.")
            )
        )
    )

    val tactics: List<ChessLesson> = listOf(
        ChessLesson(
            id = "tac_s1_d1_fork",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 1 — الدرس 1",
            nameAr = "الشوكة (Fork / Double Attack)",
            nameEn = "Fork",
            ecoCode = "TAC-01",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "المرحلة الأولى — الدرس الأول: هجوم قطعة واحدة على قطعتين أو أكثر للخصم في الوقت نفسه، مما يجعل من المستحيل إنقاذ كلتيهما بدون خسارة.",
            keyIdeasAr = listOf(
                "حصان الشطرنج أداة مثالية للشوكة لأنه لا يمكن صده بالقطع المتداخلة.",
                "الجمع بين تهديد قطعة ثمينة وتهديد كش أو مات يزيد من فعالية الشوكة.",
                "البحث عن المربعات التي تتقاطع عندها خطوط أو قفزات القطع."
            ),
            watchOutAr = listOf(
                "تأكّد قبل تنفيذ الشوكة من أن المربع المستهدف غير محمي أو أن خسارتك لن تكون أكبر."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح الوسط وتحضير نشر القطع."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد في المركز."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "نشر الحصان نحو مربعات هجومية وسطية."),
                AcademyLessonStep(2, "b8c6", "Nc6", PieceColor.BLACK, "نشر الحصان والدفاع عن e5.")
            )
        ),
        ChessLesson(
            id = "tac_s1_d2_pin",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 1 — الدرس 2",
            nameAr = "التكبيل / الربط (Pin)",
            nameEn = "Pin",
            ecoCode = "TAC-02",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "المرحلة الأولى — الدرس الثاني: تقييد قطعة للخصم بحيث لا تستطيع التحرك لأن تحريكها يعرّض قطعة أكثر قيمة خلفها (أو الملك) للهجوم.",
            keyIdeasAr = listOf(
                "التكبيل المطلق (Absolute Pin) يكون أمام الملك ولا يجوز قانوناً تحريك القطعة المكبّلة.",
                "التكبيل النسبي يكون أمام قطعة ثمينة كالوزير أو القلعة.",
                "الضغط على القطعة المكبّلة بقطع إضافية لكسبها."
            ),
            watchOutAr = listOf(
                "احذر من تكبيل قطعك أمام ملكك أو وزيرك عبر الأقطار والأعمدة المفتوحة."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح القطر والعمود."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد في المركز."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "نشر الحصان."),
                AcademyLessonStep(2, "b8c6", "Nc6", PieceColor.BLACK, "حماية e5."),
                AcademyLessonStep(3, "f1b5", "Bb5", PieceColor.WHITE, "توجيه الفيل للضغط على الحصان المثبّت لعمود/مركز الأسود.")
            )
        ),
        ChessLesson(
            id = "tac_s1_d3_remove_defender",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 1 — الدرس 3",
            nameAr = "إزالة المدافع (Removing the Defender)",
            nameEn = "Removing the Defender",
            ecoCode = "TAC-03",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "المرحلة الأولى — الدرس الثالث: أخذ أو طرد القطعة المسؤولة عن حماية قطعة أو مربع مهم في معسكر الخصم.",
            keyIdeasAr = listOf(
                "البحث عن القطع غير المحمية أو المحمية بقطعة واحدة فقط.",
                "إزالة الحامي قبل أخذ الهدف الرئيسي."
            ),
            watchOutAr = listOf(
                "احسب التبادلات في المربع المستهدف للتأكد من أنك ستكسب المادة أو المبادرة."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح اللعب."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "مهاجمة بيدق e5.")
            )
        ),
        ChessLesson(
            id = "tac_s1_d4_back_rank",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 1 — الدرس 4",
            nameAr = "مات الصف الأخير (Back-Rank Mate)",
            nameEn = "Back-Rank Mate",
            ecoCode = "TAC-04",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "المرحلة الأولى — الدرس الرابع: إماتة الملك على صفه الأخير عندما تحبسه بيادقه المتقدمة في الصف الثاني/السابع ولا يجد مربع هروب.",
            keyIdeasAr = listOf(
                "إنشاء نافذة هروب للملك (Loft) مثل h3 أو g3 قبل نهاية الدور.",
                "السيطرة على الصف الأخير بالوزير أو القلعة."
            ),
            watchOutAr = listOf(
                "من أخطر الأخطاء الشائعة عدم وجود مخرج للملك بعد التبييت."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح اللعب."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي.")
            )
        ),
        ChessLesson(
            id = "tac_s2_d1_skewer",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 2 — الدرس 1",
            nameAr = "السيخ / الاختراق (Skewer)",
            nameEn = "Skewer",
            ecoCode = "TAC-05",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية — الدرس الأول: عكس التكبيل تقريباً؛ تهاجم قطعة ثمينة (مثل الملك أو الوزير) فتُجبر على التحرك لتنكشف خلفها قطعة أقل قيمة فتُؤخذ.",
            keyIdeasAr = listOf(
                "تعمل بفاعلية عالية مع الفيلة والقلع والوزير على الخطوط المستقيمة أو الأقطار.",
                "تُستخدم بكثرة في نهايات الدور لكسب القلاع أو البيادق."
            ),
            watchOutAr = listOf(
                "تجنّب اصطفاف الملك والوزير على خط واحد أو قطر واحد أمام قطع الخصم الطويلة."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "فتح الأقطار."),
                AcademyLessonStep(1, "d7d5", "d5", PieceColor.BLACK, "رد مركزي.")
            )
        ),
        ChessLesson(
            id = "tac_s2_d2_discovered_attack",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 2 — الدرس 2",
            nameAr = "الهجوم المكشوف والكش المزدوج (Discovered & Double Check)",
            nameEn = "Discovered Attack",
            ecoCode = "TAC-06",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية — الدرس الثاني: تحريك قطعة لكشف خط هجوم قطعة أخرى خلفها؛ وإذا نتج عن ذلك كش من القطعتين معاً يُسمى كشاً مزدوجاً يُجبر الملك على التحرك.",
            keyIdeasAr = listOf(
                "الكش المزدوج لا يمكن صده بوضع قطعة أو أخذ قطعة واحدة؛ يجب تحريك الملك.",
                "تتيح القطعة المتحركة هجوماً إضافياً أو أخذ قطعة في مسارها."
            ),
            watchOutAr = listOf(
                "انتبه دائماً للقطع التي تقف على نفس الخط أو القطر خلف قطعك أمام قطع الخصم."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية هجومية."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي.")
            )
        ),
        ChessLesson(
            id = "tac_s2_d3_deflection",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 2 — الدرس 3",
            nameAr = "الإبعاد / الإزاحة (Deflection)",
            nameEn = "Deflection",
            ecoCode = "TAC-07",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية — الدرس الثالث: إجبار قطعة للخصم على مغادرة مربع أو خط دفاعي حيوي عبر تهديد أو تضحية.",
            keyIdeasAr = listOf(
                "تحديد القطعة الوحيدة التي تحمي نقطة حاسمة أو تمنع إماتة.",
                "استغلال غياب هذه الحماية فوراً بعد إبعاد القطعة."
            ),
            watchOutAr = listOf(
                "تأكّد من أن القطعة المبعدة لا تستطيع العودة للدفاع في النقلة التالية."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح الخطوط."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي.")
            )
        ),
        ChessLesson(
            id = "tac_s2_d4_decoy",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 2 — الدرس 4",
            nameAr = "الاستدراج (Decoy)",
            nameEn = "Decoy",
            ecoCode = "TAC-08",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية — الدرس الرابع: جذب ملك أو قطعة للخصم إلى مربع محدد يكون فيه عرضة لشوكة أو كش أو إماتة.",
            keyIdeasAr = listOf(
                "اختيار مربع استدراج يفتح طريقاً لتكتيك مباشر.",
                "غالباً ما يترافق الاستدراج مع تضحية محسوبة."
            ),
            watchOutAr = listOf(
                "احسب رد الخصم بدقة قبل استدراجه إلى المربع المستهدف."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "بداية مركزية."),
                AcademyLessonStep(1, "d7d5", "d5", PieceColor.BLACK, "رد مركزي.")
            )
        ),
        ChessLesson(
            id = "tac_s2_d5_smothered",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 2 — الدرس 5",
            nameAr = "المات الخانق (Smothered Mate)",
            nameEn = "Smothered Mate",
            ecoCode = "TAC-09",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية — الدرس الخامس: إماتة ملك الخصم بواسطة حصان بينما تحيط به قطعه الخاصة وتمنعه من الهروب.",
            keyIdeasAr = listOf(
                "يظهر غالباً في الزوايا بعد التبييت عندما تحاصر القطع الملك.",
                "قد يتطلب تضحية وزير لفتح مجال الإماتة بالحصان."
            ),
            watchOutAr = listOf(
                "انتبه لمربعات الهروب حول الملك المحصّن بقطعه."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح اللعب."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي.")
            )
        ),
        ChessLesson(
            id = "tac_s2_d6_sacrifice",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 2 — الدرس 6",
            nameAr = "التضحية (Sacrifice)",
            nameEn = "Sacrifice",
            ecoCode = "TAC-10",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية — الدرس السادس: تقديم قطعة أو عتاد طواعية مقابل مبادرة هجومية، كشف الملك، أو تفوق حاسم.",
            keyIdeasAr = listOf(
                "التضحية السليمة (Sound Sacrifice) تعتمد على حساب دقيق يؤدي لمكسب أو إماتة.",
                "تُستخدم لفتح خطوط أو تفكيك دفاعات الخصم."
            ),
            watchOutAr = listOf(
                "لا تضحّ لمجرد الهجوم دون رؤية نتيجة واضحة أو تعويض ملموس."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية هجومية."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي.")
            )
        ),
        ChessLesson(
            id = "tac_s3_d1_interference",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 3 — الدرس 1",
            nameAr = "التداخل وقطع الخطوط (Interference)",
            nameEn = "Interference",
            ecoCode = "TAC-11",
            difficulty = DifficultyLevel.ADVANCED,
            summaryAr = "المرحلة الثالثة — الدرس الأول: وضع قطعة في مسار قطعة أخرى للخصم لقطع اتصالها أو منعها من الدفاع أو الهجوم.",
            keyIdeasAr = listOf(
                "الاستفادة من التداخل بين الفيلة والقلع والوزير.",
                "غالباً ما يكون التداخل تضحية مؤقتة تفتح تكتيكاً حاسماً."
            ),
            watchOutAr = listOf(
                "تأكد من أن القطعة المتداخلة لن تُؤخذ دون تعويض كافٍ."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية هجومية."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي.")
            )
        ),
        ChessLesson(
            id = "tac_s3_d2_zugzwang",
            category = AcademyCategory.TACTICS,
            stageLabelAr = "المرحلة 3 — الدرس 2",
            nameAr = "الزوغزوانغ (Zugzwang)",
            nameEn = "Zugzwang",
            ecoCode = "TAC-12",
            difficulty = DifficultyLevel.ADVANCED,
            summaryAr = "المرحلة الثالثة — الدرس الثاني: وضعية يكون فيها دور اللاعب عبئاً عليه لأن أي نقلة قانونية يقوم بها تضعف موقفه أو تخسره.",
            keyIdeasAr = listOf(
                "شائع جداً في نهايات الدور والبيادق.",
                "نقلات الانتظار الدقيقة (Waiting Moves) لوضع الخصم في الزوغزوانغ."
            ),
            watchOutAr = listOf(
                "تنبّه لمن يكون عليه الدور في النهايات الدقيقة لتجنّب الوقوع في الزوغزوانغ."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "بداية نهاية الدور."),
                AcademyLessonStep(1, "d7d5", "d5", PieceColor.BLACK, "رد مركزي.")
            )
        )
    )

    val endgames: List<ChessLesson> = listOf(
        ChessLesson(
            id = "end_opposition",
            category = AcademyCategory.ENDGAMES,
            stageLabelAr = "المرحلة 1 — الدرس 1",
            nameAr = "التقابل والمواجهة (The Opposition)",
            nameEn = "King Opposition",
            ecoCode = "END-01",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "مفهوم أساسي في نهايات الملك والبيادق؛ عندما يقف الملكان متقابلين ويفصل بينهما مربع واحد، فالطرف الذي لا يكون عليه الدور يملك الأفضلية غالباً.",
            keyIdeasAr = listOf(
                "استخدام الملك لمرافقة البيدق وفتح الطريق أمامه للترقية.",
                "التقابل المباشر والتقابل البعيد والحساب الدقيق للمربعات الحاسمة (Key Squares)."
            ),
            watchOutAr = listOf(
                "في نهايات الملك ضد الملك والبيدق، قد يحوّل خطأ واحد في المقابلة الفوز إلى تعادل فوري."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية لبناء بنية النهاية."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد متوازن.")
            )
        ),
        ChessLesson(
            id = "end_lucena",
            category = AcademyCategory.ENDGAMES,
            stageLabelAr = "المرحلة 2 — الدرس 1",
            nameAr = "وضعية لوسينا (Lucena Position)",
            nameEn = "Lucena Position",
            ecoCode = "END-02",
            difficulty = DifficultyLevel.ADVANCED,
            summaryAr = "الوضعية الفائزة الكلاسيكية في نهايات القلعة والبيدق ضد القلعة؛ تعتمد على بناء جسر لصد كشات قلعة الخصم والسماح للملك والقلعة بترقية البيدق.",
            keyIdeasAr = listOf(
                "بناء الجسر (Building the Bridge) بوضع القلعة على الصف الرابع لاعتراض الكشات العمودية.",
                "إخراج الملك من أمام البيدق لتمكينه من التقدم والترقية."
            ),
            watchOutAr = listOf(
                "إذا لم يُبنَ الجسر بشكل صحيح، قد تستمر كشات قلعة الخصم وتمنع الترقية."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "بداية نهاية الدور."),
                AcademyLessonStep(1, "d7d5", "d5", PieceColor.BLACK, "رد متوازن.")
            )
        ),
        ChessLesson(
            id = "end_philidor",
            category = AcademyCategory.ENDGAMES,
            stageLabelAr = "المرحلة 2 — الدرس 2",
            nameAr = "وضعية فيليدور (Philidor Position)",
            nameEn = "Philidor Position",
            ecoCode = "END-03",
            difficulty = DifficultyLevel.ADVANCED,
            summaryAr = "تقنية الدفاع الكلاسيكية الأشهر في نهايات القلعة ضد القلعة والبيدق لتحقيق التعادل عبر إبقاء القلعة على الصف السادس/الثالث ثم مهاجمة الملك من الخلف.",
            keyIdeasAr = listOf(
                "منع ملك الخصم من الوصول إلى مربع الترقية عبر القلعة على الصف السادس (للأسود).",
                "الانتقال إلى الصف الخلفي لتوجيه كشات متواصلة عندما يتقدم بيدق الخصم."
            ),
            watchOutAr = listOf(
                "الدقة في توقيت الانتقال من الصف الدفاعي إلى الكش الخلفي هي مفتاح التعادل."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية الدور."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد متوازن.")
            )
        ),
        ChessLesson(
            id = "end_key_squares",
            category = AcademyCategory.ENDGAMES,
            stageLabelAr = "المرحلة 1 — الدرس 2",
            nameAr = "المربعات المفتاحية في نهايات البيادق (Key Squares)",
            nameEn = "Key Squares",
            ecoCode = "END-04",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "مربعات محددة أمام البيدق؛ إذا وصل ملك البيدق إلى أحدها غالباً ما يضمن ترقية البيدق والفوز.",
            keyIdeasAr = listOf(
                "تحديد المربعات المفتاحية حسب موقع البيدق والصف الذي يقف عليه.",
                "إبعاد ملك الخصم عن هذه المربعات قبل دفع البيدق."
            ),
            watchOutAr = listOf(
                "دفع البيدق قبل الأوان قد يضيّع المربعات المفتاحية أو يسبب ردعاً."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية الدور."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد متوازن.")
            )
        ),
        ChessLesson(
            id = "end_rook_7th",
            category = AcademyCategory.ENDGAMES,
            stageLabelAr = "المرحلة 2 — الدرس 3",
            nameAr = "القلعة على الصف السابع / الثاني (Rook on the 7th)",
            nameEn = "Rook on the 7th Rank",
            ecoCode = "END-05",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "وضع القلعة على الصف السابع (للأبيض) أو الثاني (للأسود) يقطع ملك الخصم ويهاجم بيادقه من الخلف ويخلق ضغطاً مستمراً.",
            keyIdeasAr = listOf(
                "حبس ملك الخصم في صفه الأخير ومهاجمة البيادق غير المحمية.",
                "الجمع بين القلعة على الصف السابع وبيدق متقدم أو فيل/حصان."
            ),
            watchOutAr = listOf(
                "انتبه من الكش الدائم إذا لم يكن ملكك آمناً في نهاية الدور."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية الدور."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد متوازن.")
            )
        )
    )

    val traps: List<ChessLesson> = listOf(
        ChessLesson(
            id = "trap_s1_d1_legals_mate",
            category = AcademyCategory.TRAPS,
            stageLabelAr = "المرحلة 1 — الدرس 1",
            nameAr = "فخ ومات ليغال (Legal's Mate)",
            nameEn = "Legal's Trap",
            ecoCode = "TRP-01",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "المرحلة الأولى — الدرس الأول: فخ تكتيكي شهير يضحّي فيه الأبيض بوزيره ظاهرياً ليوجّه إماتة مفاجئة بالحصان والفيل بعد طمع الخصم في أخذ الوزير.",
            keyIdeasAr = listOf(
                "استغلال انكشاف الملك وتغطية الحصان والفيل لمربعات الهروب.",
                "الحذر من قبول تضحية الوزير دون فحص التهديدات التكتيكية التالية."
            ),
            watchOutAr = listOf(
                "إذا لم يأخذ الخصم الوزير، يظل الأبيض في وضع جيد ومطور."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "فتح الوسط."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "نشر الحصان."),
                AcademyLessonStep(2, "d7d6", "d6", PieceColor.BLACK, "دعم e5 بنقلة هادئة."),
                AcademyLessonStep(3, "f1c4", "Bc4", PieceColor.WHITE, "الضغط على f7."),
                AcademyLessonStep(3, "c8g4", "Bg4", PieceColor.BLACK, "ربط الحصان.")
            )
        ),
        ChessLesson(
            id = "trap_s1_d2_englund",
            category = AcademyCategory.TRAPS,
            stageLabelAr = "المرحلة 1 — الدرس 2",
            nameAr = "فخ إنغلوند (Englund Trap)",
            nameEn = "Englund Trap",
            ecoCode = "TRP-02",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "المرحلة الأولى — الدرس الثاني: فخ مفاجئ للأسود ضد 1.d4 عبر 1...e5 يهدف لاستدراج الأبيض نحو أخذ بيدق e5 والضغط على جناح الملك أو الوزير.",
            keyIdeasAr = listOf(
                "مفاجأة الخصم غير المستعد أمام 1.d4.",
                "استغلال التسرع في أخذ البيادق على حساب تطوير القطع."
            ),
            watchOutAr = listOf(
                "أمام اللعب الدقيق من الأبيض، يظل الأبيض بأفضلية واضحة."
            ),
            steps = listOf(
                AcademyLessonStep(1, "d2d4", "d4", PieceColor.WHITE, "بداية بيدق الوزير."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "مفاجأة 1...e5 ومحاولة نصب فخ إنغلوند.")
            )
        ),
        ChessLesson(
            id = "trap_s2_d1_fishing_pole",
            category = AcademyCategory.TRAPS,
            stageLabelAr = "المرحلة 2 — الدرس 1",
            nameAr = "فخ صنارة الصيد (Fishing Pole Trap)",
            nameEn = "Fishing Pole Trap",
            ecoCode = "TRP-03",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية — الدرس الأول: فخ هجومي للأسود يتقدم فيه بحصان g4 وحصانه الآخر وفيله لفتح عمود h على الملك الأبيض بعد أخذ الحصان.",
            keyIdeasAr = listOf(
                "استدراج أخذ الحصان لفتح عمود h أمام القلعة والوزير.",
                "توجيه هجوم سريع نحو جناح الملك المكشوف."
            ),
            watchOutAr = listOf(
                "قبل أخذ حصان متقدم في g4، تأكد من أمان جناح ملكك وخطوط الهجوم المفتوحة."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية كلاسيكية."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "تطوير الحصان."),
                AcademyLessonStep(2, "b8c6", "Nc6", PieceColor.BLACK, "تطوير الحصان."),
                AcademyLessonStep(3, "f1b5", "Bb5", PieceColor.WHITE, "الافتتاح الإسباني."),
                AcademyLessonStep(3, "g8f6", "Nf6", PieceColor.BLACK, "تطوير الحصان ومهاجمة e4.")
            )
        ),
        ChessLesson(
            id = "trap_s2_d2_stafford",
            category = AcademyCategory.TRAPS,
            stageLabelAr = "المرحلة 2 — الدرس 2",
            nameAr = "فخ ستافورد (Stafford Trap)",
            nameEn = "Stafford Trap",
            ecoCode = "TRP-04",
            difficulty = DifficultyLevel.INTERMEDIATE,
            summaryAr = "المرحلة الثانية — الدرس الثاني: غامبيت وفخ حاد للأسود يبدأ بعد 1.e4 e5 2.Nf3 Nf6 3.Nxe5 Nc6 لفتح الخطوط ونصب فخاخ تكتيكية سريعة على جناح الملك.",
            keyIdeasAr = listOf(
                "تقديم بيدق مبكر مقابل فتح الأعمدة والأقطار أمام القطع السوداء.",
                "الاستفادة من أي تهاون دفاعي من الأبيض بعد التبييت أو نشر القطع."
            ),
            watchOutAr = listOf(
                "أمام اللعب الدقيق والمنضبط، يملك الأبيض أفضلية مادية واضحة."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية كلاسيكية."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي."),
                AcademyLessonStep(2, "g1f3", "Nf3", PieceColor.WHITE, "نشر الحصان."),
                AcademyLessonStep(2, "g8f6", "Nf6", PieceColor.BLACK, "دفاع بتروف.")
            )
        ),
        ChessLesson(
            id = "trap_s3_d1_elephant",
            category = AcademyCategory.TRAPS,
            stageLabelAr = "المرحلة 3 — الدرس 1",
            nameAr = "فخ الفيل (Elephant Trap)",
            nameEn = "Elephant Trap",
            ecoCode = "TRP-05",
            difficulty = DifficultyLevel.BEGINNER,
            summaryAr = "المرحلة الثالثة — الدرس الأول: فخ كلاسيكي في افتتاحات e4 يعتمد على تضحية بيدق d5 لفتح خطوط الهجوم على مركز الأبيض ووزيره.",
            keyIdeasAr = listOf(
                "جذب بيدق الأبيض نحو مربع قد يضعف تماسكه المركزي.",
                "الضغط السريع على الوسط."
            ),
            watchOutAr = listOf(
                "الأبيض يمكنه تفادي الفخ بسهولة عبر الحفاظ على التطوير والهدوء التكتيكي."
            ),
            steps = listOf(
                AcademyLessonStep(1, "e2e4", "e4", PieceColor.WHITE, "بداية كلاسيكية."),
                AcademyLessonStep(1, "e7e5", "e5", PieceColor.BLACK, "رد مركزي.")
            )
        )
    )
}
