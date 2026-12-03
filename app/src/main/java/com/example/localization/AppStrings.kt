package com.example.localization

import com.example.engine.Difficulty
import com.example.engine.GameMode
import com.example.engine.HintResult
import com.example.engine.HintTechnique
import com.example.storage.AchievementId
import com.example.storage.AppLanguage
import com.example.storage.ColorTheme
import com.example.storage.NumberStyle
import com.example.storage.ThemeMode

data class AppStrings(
    val isArabic: Boolean,
    val appTitle: String,
    val appSubtitle: String,
    val continueGame: String,
    val newGame: String,
    val dailyChallenge: String,
    val dailyCompletedToday: String,
    val dailyPlayNow: String,
    val dailyRewardHint: String,
    val streakDaysLabel: (Int) -> String,
    val statistics: String,
    val appearance: String,
    val settings: String,
    val aboutDeveloper: String,
    val chooseModeTitle: String,
    val chooseDifficultyTitle: String,
    val bestTimeLabel: String,
    val noBestYet: String,
    val startPlaying: String,
    val confirmOverwriteTitle: String,
    val confirmOverwriteBody: String,
    val confirm: String,
    val cancel: String,
    val mistakesLabel: (Int, Int) -> String,
    val mistakesUnlimited: (Int) -> String,
    val hintsRemaining: (Int) -> String,
    val undo: String,
    val redo: String,
    val erase: String,
    val notes: String,
    val autoNotes: String,
    val hint: String,
    val hintBannerTitle: String,
    val dismissHint: String,
    val applyHint: String,
    val noHintsLeft: String,
    val pausedTitle: String,
    val resumeGame: String,
    val backHome: String,
    val winTitle: String,
    val winSubtitle: String,
    val newBestTimeBadge: String,
    val timeLabel: String,
    val starsEarnedLabel: (Int) -> String,
    val unlockedAchievementsLabel: String,
    val playAgain: String,
    val gameOverTitle: String,
    val gameOverBody: String,
    val tryNewGame: String,
    val keepPlayingNoLimit: String,
    val gamesPlayed: String,
    val winRate: String,
    val avgTime: String,
    val currentStreak: String,
    val bestStreak: String,
    val totalStars: String,
    val bestTimesByMode: String,
    val achievementsTitle: String,
    val unlockedLabel: String,
    val lockedLabel: String,
    val noStatsYet: String,
    val themeModeTitle: String,
    val colorThemeTitle: String,
    val numberStyleTitle: String,
    val livePreviewTitle: String,
    val languageTitle: String,
    val languageArabicEg: String,
    val languageEnglish: String,
    val gameplaySection: String,
    val highlightErrorsTitle: String,
    val highlightErrorsDesc: String,
    val mistakeLimitTitle: String,
    val mistakeLimitDesc: String,
    val showTimerTitle: String,
    val showTimerDesc: String,
    val audioSection: String,
    val soundEffectsTitle: String,
    val ambientMusicTitle: String,
    val vibrationTitle: String,
    val resetStatsTitle: String,
    val resetStatsConfirmTitle: String,
    val resetStatsConfirmBody: String,
    val resetDoneToast: String,
    val developerTitle: String,
    val developerName: String,
    val developerEmail: String,
    val offlineBadgeTitle: String,
    val offlineBadgeDesc: String,
    val howToPlayTitle: String,
    val howToPlayBody: String,
    val versionLabel: String,
    val back: String,
    val soundOn: String,
    val soundOff: String,
    val musicOn: String,
    val musicOff: String,
    val hapticsOn: String,
    val hapticsOff: String
) {
    fun modeName(mode: GameMode): String = when (mode) {
        GameMode.CLASSIC_9X9 -> if (isArabic) "9×9 كلاسيك" else "Classic 9×9"
        GameMode.MINI_6X6 -> if (isArabic) "6×6 للمبتدئين" else "Mini 6×6"
        GameMode.KILLER_9X9 -> if (isArabic) "Killer Sudoku" else "Killer Sudoku"
    }

    fun modeDescription(mode: GameMode): String = when (mode) {
        GameMode.CLASSIC_9X9 -> if (isArabic) "اللعبة الأصلية بمربعات 3×3 وأرقام من 1 لـ 9" else "Original 9×9 grid with 3×3 boxes"
        GameMode.MINI_6X6 -> if (isArabic) "لوحة سريعة وخفيفة بمربعات 2×3 من 1 لـ 6" else "Quick 6×6 grid with 2×3 boxes"
        GameMode.KILLER_9X9 -> if (isArabic) "أقفاص متقطعة بمجاميع محددة من غير تكرار جوا القفص" else "Dotted cages with target sums & unique digits"
    }

    fun difficultyName(diff: Difficulty): String = when (diff) {
        Difficulty.EASY -> if (isArabic) "سهل" else "Easy"
        Difficulty.MEDIUM -> if (isArabic) "متوسط" else "Medium"
        Difficulty.HARD -> if (isArabic) "صعب" else "Hard"
        Difficulty.EXPERT -> if (isArabic) "خبير" else "Expert"
        Difficulty.DEVILISH -> if (isArabic) "شيطاني" else "Devilish"
    }

    fun themeModeName(mode: ThemeMode): String = when (mode) {
        ThemeMode.LIGHT -> if (isArabic) "فاتح" else "Light"
        ThemeMode.DARK -> if (isArabic) "غامق" else "Dark"
        ThemeMode.AUTO -> if (isArabic) "تلقائي" else "Auto"
    }

    fun colorThemeName(theme: ColorTheme): String = when (theme) {
        ColorTheme.EMERALD -> if (isArabic) "أخضر زمردي" else "Emerald"
        ColorTheme.OCEAN -> if (isArabic) "أزرق محيطي" else "Ocean"
        ColorTheme.AMETHYST -> if (isArabic) "بنفسجي" else "Amethyst"
        ColorTheme.SUNSET -> if (isArabic) "برتقالي دافي" else "Sunset"
        ColorTheme.ROSE -> if (isArabic) "وردي" else "Rose"
        ColorTheme.SLATE -> if (isArabic) "رمادي فخم" else "Slate"
    }

    fun numberStyleName(style: NumberStyle): String = when (style) {
        NumberStyle.MODERN -> if (isArabic) "عصري" else "Modern"
        NumberStyle.CLASSIC -> if (isArabic) "كلاسيك" else "Classic"
        NumberStyle.MONO -> if (isArabic) "رقمي" else "Mono"
        NumberStyle.ARABIC_INDIC -> if (isArabic) "عربي (١-٩)" else "Eastern (١-٩)"
    }

    fun achievementTitle(id: AchievementId): String = when (id) {
        AchievementId.FIRST_WIN -> if (isArabic) "أول انتصار" else "First Victory"
        AchievementId.NO_MISTAKES -> if (isArabic) "من غير ولا غلطة" else "Flawless"
        AchievementId.NO_HINTS -> if (isArabic) "بدماغك لوحدك" else "Pure Logic"
        AchievementId.SPEED_DEMON -> if (isArabic) "سريع البرق" else "Speed Demon"
        AchievementId.TEN_WINS -> if (isArabic) "بطل الـ 10 ألغاز" else "10 Wins Club"
        AchievementId.STREAK_3 -> if (isArabic) "سلسلة 3 أيام" else "3-Day Streak"
        AchievementId.STREAK_7 -> if (isArabic) "أسبوع متواصل" else "7-Day Streak"
        AchievementId.KILLER_MASTER -> if (isArabic) "محترف Killer" else "Killer Master"
        AchievementId.DEVILISH_CONQUEROR -> if (isArabic) "قاهر الشيطاني" else "Devilish Conqueror"
        AchievementId.DAILY_HERO -> if (isArabic) "بطل اليوم" else "Daily Hero"
    }

    fun achievementDesc(id: AchievementId): String = when (id) {
        AchievementId.FIRST_WIN -> if (isArabic) "كسبت أول لعبة سودوكو" else "Win your very first puzzle"
        AchievementId.NO_MISTAKES -> if (isArabic) "خلّصت لعبة من غير ولا خطأ" else "Complete a game with 0 mistakes"
        AchievementId.NO_HINTS -> if (isArabic) "فزت من غير استخدام أي تلميح" else "Win without using any hints"
        AchievementId.SPEED_DEMON -> if (isArabic) "حلّيت لغز في وقت قياسي" else "Finish a puzzle in record time"
        AchievementId.TEN_WINS -> if (isArabic) "كسبت 10 ألغاز كاملة" else "Win 10 Sudoku puzzles"
        AchievementId.STREAK_3 -> if (isArabic) "لعبت وفزت 3 أيام ورا بعض" else "Win puzzles 3 days in a row"
        AchievementId.STREAK_7 -> if (isArabic) "حافظت على سلسلة 7 أيام متتالية" else "Maintain a 7-day win streak"
        AchievementId.KILLER_MASTER -> if (isArabic) "كسبت لغز Killer Sudoku" else "Solve a Killer Sudoku puzzle"
        AchievementId.DEVILISH_CONQUEROR -> if (isArabic) "هزمت المستوى الشيطاني" else "Conquer a Devilish puzzle"
        AchievementId.DAILY_HERO -> if (isArabic) "كسبت التحدي اليومي" else "Complete a Daily Challenge"
    }

    fun formatHintExplanation(hint: HintResult, gridSize: Int, numberStyle: NumberStyle): String {
        val row = (hint.cellIndex / gridSize) + 1
        val col = (hint.cellIndex % gridSize) + 1
        val numStr = formatDigit(hint.value, numberStyle)
        val rowStr = formatNumber(row, numberStyle)
        val colStr = formatNumber(col, numberStyle)

        return if (isArabic) {
            when (hint.technique) {
                HintTechnique.FIX_ERROR ->
                    "الرقم اللي في الصف $rowStr والعمود $colStr مش متوافق مع الحل الصحيح؛ المفروض مكانه يبقى $numStr."
                HintTechnique.KILLER_CAGE_SINGLE ->
                    "القفص ده مجموعه ${formatNumber(hint.cageSum, numberStyle)} وفاضل فيه خانة واحدة بس! عشان نكمّل المجموع، الرقم الصح هنا هو $numStr."
                HintTechnique.NAKED_SINGLE ->
                    "الرقم $numStr هو الوحيد الممكن في الخانة دي (صف $rowStr، عمود $colStr) لأن باقي الأرقام موجودة في نفس الصف أو العمود أو المربع."
                HintTechnique.HIDDEN_SINGLE_BOX ->
                    "في المربع ده، الخانة دي هي المكان الوحيد اللي ينفع يتحط فيه الرقم $numStr من غير ما يتعارض مع الصفوف والأعمدة."
                HintTechnique.HIDDEN_SINGLE_ROW ->
                    "في الصف رقم $rowStr، مفيش ولا خانة تانية ينفع يتحط فيها الرقم $numStr غير الخانة دي."
                HintTechnique.HIDDEN_SINGLE_COL ->
                    "في العمود رقم $colStr، الخانة دي هي الوحيدة المتاحة للرقم $numStr حسب قواعد السودوكو."
                HintTechnique.POINTING_PAIR ->
                    "تقنية الزوج الموجّه (Pointing Pair): الرقم ${formatDigit(hint.cageSum, numberStyle)} في المربع المتظلّل محصور في صف/عمود واحد بس، فبالتالي يتمسح من باقي الصف/العمود وده يفتح لنا إن الخانة (صف $rowStr، عمود $colStr) تبقى $numStr."
                HintTechnique.LOGICAL_DEDUCTION ->
                    "بالاستبعاد المنطقي للاحتمالات المتاحة في الشبكة، الخانة في الصف $rowStr والعمود $colStr قيمتها الصح هي $numStr."
            }
        } else {
            when (hint.technique) {
                HintTechnique.FIX_ERROR ->
                    "The value at Row $rowStr, Column $colStr conflicts with the valid solution. It should be $numStr."
                HintTechnique.KILLER_CAGE_SINGLE ->
                    "This cage sums to ${formatNumber(hint.cageSum, numberStyle)} and has only one empty cell left—so it must be $numStr."
                HintTechnique.NAKED_SINGLE ->
                    "Naked Single: $numStr is the only possible digit left for Row $rowStr, Column $colStr after eliminating peers."
                HintTechnique.HIDDEN_SINGLE_BOX ->
                    "Hidden Single: Within this box, Row $rowStr Column $colStr is the only valid spot for $numStr."
                HintTechnique.HIDDEN_SINGLE_ROW ->
                    "Hidden Single: In Row $rowStr, $numStr cannot go anywhere else except Column $colStr."
                HintTechnique.HIDDEN_SINGLE_COL ->
                    "Hidden Single: In Column $colStr, $numStr has no other valid cell except Row $rowStr."
                HintTechnique.POINTING_PAIR ->
                    "Pointing Pair: ${formatDigit(hint.cageSum, numberStyle)} in the highlighted box is locked to one line, eliminating it elsewhere and revealing $numStr at Row $rowStr, Column $colStr."
                HintTechnique.LOGICAL_DEDUCTION ->
                    "By logical elimination across candidates, Row $rowStr Column $colStr resolves to $numStr."
            }
        }
    }
}

fun formatDigit(digit: Int, style: NumberStyle): String {
    if (digit <= 0) return ""
    return if (style == NumberStyle.ARABIC_INDIC) {
        val eastern = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        digit.toString().map { ch ->
            if (ch in '0'..'9') eastern[ch - '0'] else ch
        }.joinToString("")
    } else {
        digit.toString()
    }
}

fun formatNumber(num: Int, style: NumberStyle): String {
    return if (style == NumberStyle.ARABIC_INDIC) {
        val eastern = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        num.toString().map { ch ->
            if (ch in '0'..'9') eastern[ch - '0'] else ch
        }.joinToString("")
    } else {
        num.toString()
    }
}

fun formatTime(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(mins, secs)
}

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.EGYPTIAN_ARABIC -> EgyptianArabicStrings
    AppLanguage.ENGLISH -> EnglishStrings
}

private val EgyptianArabicStrings = AppStrings(
    isArabic = true,
    appTitle = "سودوكو",
    appSubtitle = "تحدّي العقل والتركيز • أوفلاين بالكامل",
    continueGame = "كمّل اللعبة",
    newGame = "لعبة جديدة",
    dailyChallenge = "التحدي اليومي",
    dailyCompletedToday = "خلّصت تحدي النهارده! برافو",
    dailyPlayNow = "العب تحدي النهارده واكسب نجوم إضافية",
    dailyRewardHint = "لغز موحّد كل يوم +2 نجوم مكافأة",
    streakDaysLabel = { days -> if (days == 1) "سلسلة: يوم واحد" else "سلسلة: $days أيام" },
    statistics = "الإحصائيات",
    appearance = "المظهر",
    settings = "الإعدادات",
    aboutDeveloper = "عن المطور",
    chooseModeTitle = "اختار نمط اللعب",
    chooseDifficultyTitle = "اختار مستوى الصعوبة",
    bestTimeLabel = "أفضل وقت",
    noBestYet = "مفيش وقت مسجل لسه",
    startPlaying = "ابدأ اللعب",
    confirmOverwriteTitle = "تبدأ لعبة جديدة؟",
    confirmOverwriteBody = "عندك لعبة شغالة دلوقتي ومحفوظة. لو بدأت لعبة جديدة، اللعبة الحالية هتروح. متأكد؟",
    confirm = "أيوه، ابدأ",
    cancel = "لا، خلّيني",
    mistakesLabel = { current, max -> "الأخطاء: $current/$max" },
    mistakesUnlimited = { current -> "الأخطاء: $current" },
    hintsRemaining = { count -> "باقي $count" },
    undo = "تراجع",
    redo = "إعادة",
    erase = "مسح",
    notes = "ملاحظات",
    autoNotes = "ملء الملاحظات",
    hint = "تلميح",
    hintBannerTitle = "تلميح ذكي",
    dismissHint = "فهمت",
    applyHint = "حط الرقم",
    noHintsLeft = "خلصت كل التلميحات في اللعبة دي",
    pausedTitle = "اللعبة متوقفة",
    resumeGame = "كمّل اللعب",
    backHome = "الرئيسية",
    winTitle = "عاش! كسبت اللعبة 🎉",
    winSubtitle = "تركيزك عالي وحليت اللغز باحتراف",
    newBestTimeBadge = "رقم قياسي جديد!",
    timeLabel = "الوقت",
    starsEarnedLabel = { stars -> "+$stars نجوم" },
    unlockedAchievementsLabel = "إنجازات جديدة فتحتها:",
    playAgain = "لعبة جديدة",
    gameOverTitle = "خلصت الفرص!",
    gameOverBody = "عملت 3 أخطاء المرة دي. تقدر تكمّل من غير حد أخطاء أو تبدأ لغز جديد.",
    tryNewGame = "لعبة جديدة",
    keepPlayingNoLimit = "كمّل اللعبة",
    gamesPlayed = "عدد الألعاب",
    winRate = "نسبة الفوز",
    avgTime = "متوسط الوقت",
    currentStreak = "السلسلة الحالية",
    bestStreak = "أطول سلسلة",
    totalStars = "مجموع النجوم",
    bestTimesByMode = "أفضل وقت لكل مستوى ونمط",
    achievementsTitle = "الإنجازات والشارات",
    unlockedLabel = "مفتوح",
    lockedLabel = "مقفول",
    noStatsYet = "العب أول لعبة عشان إحصائياتك تظهر هنا!",
    themeModeTitle = "وضع الإضاءة",
    colorThemeTitle = "لون اللعبة",
    numberStyleTitle = "شكل الأرقام",
    livePreviewTitle = "معاينة حية للوحة",
    languageTitle = "اللغة / Language",
    languageArabicEg = "العربية (المصرية)",
    languageEnglish = "English",
    gameplaySection = "قواعد اللعب",
    highlightErrorsTitle = "تنبيه الأخطاء بالأحمر",
    highlightErrorsDesc = "يلوّن الرقم الغلط أو المتعارض باللون الأحمر فورًا",
    mistakeLimitTitle = "عدّاد الأخطاء (3 فرص)",
    mistakeLimitDesc = "اللعبة تنتهي لو عملت 3 أخطاء في نفس اللغز",
    showTimerTitle = "إظهار المؤقت",
    showTimerDesc = "عرض عداد الوقت أثناء اللعب",
    audioSection = "الصوت والاهتزاز",
    soundEffectsTitle = "الأصوات التفاعلية",
    ambientMusicTitle = "موسيقى هادية في الخلفية",
    vibrationTitle = "اهتزاز خفيف عند اللمس",
    resetStatsTitle = "مسح كل الإحصائيات",
    resetStatsConfirmTitle = "تمسح كل الإحصائيات؟",
    resetStatsConfirmBody = "كل سجل الفوز وأفضل الأوقات والإنجازات هيتمسح نهائيًا من الجهاز.",
    resetDoneToast = "تم مسح الإحصائيات",
    developerTitle = "عن المطور والتطبيق",
    developerName = "Abdelrahman Samy",
    developerEmail = "abdelrahman1055@gmail.com",
    offlineBadgeTitle = "أوفلاين 100% وخصوصية تامة",
    offlineBadgeDesc = "كل الألغاز بتتولد على جهازك لحظيًا، وكل بياناتك محفوظة محليًا من غير إنترنت ولا حسابات.",
    howToPlayTitle = "إزاي تلعب؟",
    howToPlayBody = "• املأ كل صف وعمود ومربع بالأرقام من 1 لـ 9 (أو 1 لـ 6 في النمط المصغر) من غير تكرار.\n• في Killer Sudoku، الأرقام جوا كل قفص متقطع لازم مجموعها يساوي الرقم المكتوب في الزاوية ومن غير تكرار.\n• استخدم وضع الملاحظات بالقلم عشان تكتب الاحتمالات، واللعبة هتمسحها تلقائيًا لما تثبت رقم نهائي.",
    versionLabel = "الإصدار 1.0",
    back = "رجوع",
    soundOn = "الصوت شغال",
    soundOff = "الصوت مكتوم",
    musicOn = "الموسيقى شغالة",
    musicOff = "الموسيقى مكتومة",
    hapticsOn = "الاهتزاز شغال",
    hapticsOff = "الاهتزاز مقفول"
)

private val EnglishStrings = AppStrings(
    isArabic = false,
    appTitle = "Sudoku",
    appSubtitle = "Pure Logic & Focus • 100% Offline",
    continueGame = "Continue Game",
    newGame = "New Game",
    dailyChallenge = "Daily Challenge",
    dailyCompletedToday = "Today's Challenge Complete!",
    dailyPlayNow = "Play today's puzzle & earn bonus stars",
    dailyRewardHint = "Same puzzle daily +2 bonus stars",
    streakDaysLabel = { days -> if (days == 1) "Streak: 1 day" else "Streak: $days days" },
    statistics = "Statistics",
    appearance = "Appearance",
    settings = "Settings",
    aboutDeveloper = "About Developer",
    chooseModeTitle = "Select Game Mode",
    chooseDifficultyTitle = "Select Difficulty",
    bestTimeLabel = "Best Time",
    noBestYet = "No record yet",
    startPlaying = "Start Playing",
    confirmOverwriteTitle = "Start a new game?",
    confirmOverwriteBody = "You have an active saved game in progress. Starting a new puzzle will replace it.",
    confirm = "Start New",
    cancel = "Keep Current",
    mistakesLabel = { current, max -> "Mistakes: $current/$max" },
    mistakesUnlimited = { current -> "Mistakes: $current" },
    hintsRemaining = { count -> "$count left" },
    undo = "Undo",
    redo = "Redo",
    erase = "Erase",
    notes = "Notes",
    autoNotes = "Auto Notes",
    hint = "Hint",
    hintBannerTitle = "Smart Hint",
    dismissHint = "Got it",
    applyHint = "Fill Cell",
    noHintsLeft = "No hints left for this puzzle",
    pausedTitle = "Game Paused",
    resumeGame = "Resume",
    backHome = "Home",
    winTitle = "Puzzle Solved!",
    winSubtitle = "Sharp focus and clean logic",
    newBestTimeBadge = "New Best Time!",
    timeLabel = "Time",
    starsEarnedLabel = { stars -> "+$stars Stars" },
    unlockedAchievementsLabel = "Unlocked Achievements:",
    playAgain = "Play Again",
    gameOverTitle = "Out of Chances",
    gameOverBody = "You reached 3 mistakes on this puzzle. You can keep playing without limit or start fresh.",
    tryNewGame = "New Game",
    keepPlayingNoLimit = "Keep Playing",
    gamesPlayed = "Games Played",
    winRate = "Win Rate",
    avgTime = "Average Time",
    currentStreak = "Current Streak",
    bestStreak = "Best Streak",
    totalStars = "Total Stars",
    bestTimesByMode = "Best Times by Mode & Difficulty",
    achievementsTitle = "Achievements & Stars",
    unlockedLabel = "Unlocked",
    lockedLabel = "Locked",
    noStatsYet = "Play your first game to see your stats here!",
    themeModeTitle = "Theme Mode",
    colorThemeTitle = "Color Palette",
    numberStyleTitle = "Number Style",
    livePreviewTitle = "Live Board Preview",
    languageTitle = "Language / اللغة",
    languageArabicEg = "العربية (المصرية)",
    languageEnglish = "English",
    gameplaySection = "Gameplay",
    highlightErrorsTitle = "Highlight Errors in Red",
    highlightErrorsDesc = "Immediately highlights conflicting or wrong entries",
    mistakeLimitTitle = "Mistake Counter (3 Lives)",
    mistakeLimitDesc = "Ends the round if you make 3 mistakes",
    showTimerTitle = "Show Timer",
    showTimerDesc = "Display elapsed time while playing",
    audioSection = "Sound & Haptics",
    soundEffectsTitle = "Sound Effects",
    ambientMusicTitle = "Calm Ambient Music",
    vibrationTitle = "Tactile Haptics",
    resetStatsTitle = "Reset All Statistics",
    resetStatsConfirmTitle = "Reset all statistics?",
    resetStatsConfirmBody = "All match history, best times, streaks, and achievements will be permanently cleared.",
    resetDoneToast = "Statistics cleared",
    developerTitle = "About Developer",
    developerName = "Abdelrahman Samy",
    developerEmail = "abdelrahman1055@gmail.com",
    offlineBadgeTitle = "100% Offline & Private",
    offlineBadgeDesc = "Every puzzle is generated algorithmically on-device and saved locally with zero internet or accounts.",
    howToPlayTitle = "How to Play",
    howToPlayBody = "• Fill every row, column, and box with digits 1–9 (or 1–6 in Mini mode) without repeats.\n• In Killer Sudoku, digits inside each dashed cage must sum to the corner target without repeating.\n• Use Pencil Notes to track candidates; notes auto-clear from peers when you place a final digit.",
    versionLabel = "Version 1.0",
    back = "Back",
    soundOn = "Sound On",
    soundOff = "Sound Muted",
    musicOn = "Music On",
    musicOff = "Music Muted",
    hapticsOn = "Haptics On",
    hapticsOff = "Haptics Off"
)
