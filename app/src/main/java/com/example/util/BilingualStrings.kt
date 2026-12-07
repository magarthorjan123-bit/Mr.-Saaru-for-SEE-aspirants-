package com.example.util

import com.example.model.AppLanguage

object Strings {
    fun appTitle(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "SEE विज्ञान मास्टर" else "SEE Science Master"

    fun welcomeMessage(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "तपाईंको SEE विज्ञान सिकाइ यात्रामा स्वागत छ!" else "Welcome to Your SEE Science Learning Journey!"

    fun subtitleCdc(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "कक्षा १० • पाठ्यक्रम विकास केन्द्र (CDC) नेपाल • १९ अध्याय" else "Grade 10 • Nepal CDC Curriculum • 19 Chapters"

    fun onlineLabel(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "अनलाइन (अफलाइन तयार)" else "Online (Offline Ready)"

    fun offlineLabel(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "अफलाइन मोड सक्रिय" else "Offline Mode Active"

    fun navHome(lang: AppLanguage) = if (lang == AppLanguage.NE) "गृह" else "Home"
    fun navChapters(lang: AppLanguage) = if (lang == AppLanguage.NE) "अध्याय" else "Chapters"
    fun navPractice(lang: AppLanguage) = if (lang == AppLanguage.NE) "अभ्यास" else "Practice"
    fun navAnalytics(lang: AppLanguage) = if (lang == AppLanguage.NE) "विश्लेषण" else "Analytics"
    fun navRevision(lang: AppLanguage) = if (lang == AppLanguage.NE) "समीक्षा" else "Revision"

    fun chaptersCountLabel(lang: AppLanguage) = if (lang == AppLanguage.NE) "कुल अध्याय" else "Total Chapters"
    fun totalQuestionsLabel(lang: AppLanguage) = if (lang == AppLanguage.NE) "उपलब्ध प्रश्न" else "Total Questions"
    fun overallProgressLabel(lang: AppLanguage) = if (lang == AppLanguage.NE) "समग्र प्रगति" else "Overall Progress"
    fun attemptedLabel(lang: AppLanguage) = if (lang == AppLanguage.NE) "प्रयास गरिएको" else "Attempted"
    fun correctLabel(lang: AppLanguage) = if (lang == AppLanguage.NE) "सही उत्तर" else "Correct"
    fun incorrectLabel(lang: AppLanguage) = if (lang == AppLanguage.NE) "गलत उत्तर" else "Incorrect"
    fun averageScoreLabel(lang: AppLanguage) = if (lang == AppLanguage.NE) "औसत अङ्क" else "Average Score"
    fun dailyProgressLabel(lang: AppLanguage) = if (lang == AppLanguage.NE) "दैनिक सिकाइ प्रगति" else "Daily Learning Progress"
    fun continueLearning(lang: AppLanguage) = if (lang == AppLanguage.NE) "सिकाइ निरन्तरता दिनुहोस्" else "Continue Learning"

    fun chapterSelection(lang: AppLanguage) = if (lang == AppLanguage.NE) "अध्याय छनोट (१९ अध्याय)" else "Chapter Selection (19 Chapters)"
    fun bloomMode(lang: AppLanguage) = if (lang == AppLanguage.NE) "ब्लूमको वर्गीकरण मोड" else "Bloom's Taxonomy Mode"
    fun randomQuizMode(lang: AppLanguage) = if (lang == AppLanguage.NE) "अनियमित क्विज मोड" else "Random Quiz Mode"
    fun mockTestMode(lang: AppLanguage) = if (lang == AppLanguage.NE) "पूर्ण SEE नमुना परीक्षा" else "Full SEE Mock Test"
    fun performanceAnalysis(lang: AppLanguage) = if (lang == AppLanguage.NE) "प्रदर्शन विश्लेषण" else "Performance Analysis"
    fun bookmarkedQuestions(lang: AppLanguage) = if (lang == AppLanguage.NE) "बुकमार्क र समीक्षा" else "Bookmarks & Revision"
    fun offlinePackTitle(lang: AppLanguage) = if (lang == AppLanguage.NE) "अफलाइन सामग्री प्याक" else "Offline Content Pack"

    fun questionOf(current: Int, total: Int, lang: AppLanguage) =
        if (lang == AppLanguage.NE) "प्रश्न $current / $total" else "Question $current of $total"

    fun submitAnswer(lang: AppLanguage) = if (lang == AppLanguage.NE) "उत्तर पेश गर्नुहोस्" else "Submit Answer"
    fun nextQuestion(lang: AppLanguage) = if (lang == AppLanguage.NE) "अर्को प्रश्न" else "Next"
    fun previousQuestion(lang: AppLanguage) = if (lang == AppLanguage.NE) "अघिल्लो" else "Previous"
    fun finishQuiz(lang: AppLanguage) = if (lang == AppLanguage.NE) "समाप्त गर्नुहोस्" else "Finish"
    fun submitTest(lang: AppLanguage) = if (lang == AppLanguage.NE) "परीक्षा बुझाउनुहोस्" else "Submit Test"
    fun exitQuiz(lang: AppLanguage) = if (lang == AppLanguage.NE) "बाहिर निस्कनुहोस्" else "Exit Quiz"

    fun correctFeedback(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "सही उत्तर! उत्कृष्ट प्रयास।" else "Correct! Great scientific reasoning."

    fun incorrectFeedback(correctOpt: String, lang: AppLanguage) =
        if (lang == AppLanguage.NE) "गलत उत्तर। सही विकल्प $correctOpt हो।" else "Incorrect. The correct answer is Option $correctOpt."

    fun explanationTitle(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "वैज्ञानिक व्याख्या" else "Scientific Explanation"

    fun contextLabel(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "व्यावहारिक सन्दर्भ" else "Real-life Context"

    fun retryIncorrect(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "गलत प्रश्नहरू पुनः अभ्यास" else "Retry Incorrect Questions"

    fun shareResults(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "नतिजा सेयर गर्नुहोस्" else "Share Results"

    fun resetProgress(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "प्रगति रिसेट गर्नुहोस्" else "Reset Progress"

    fun searchPlaceholder(lang: AppLanguage) =
        if (lang == AppLanguage.NE) "अंग्रेजी वा नेपालीमा प्रश्न खोज्नुहोस्..." else "Search questions in English or Nepali..."
}
