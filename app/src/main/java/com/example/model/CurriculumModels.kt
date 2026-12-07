package com.example.model

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    NE("ne", "नेपाली");

    fun toggled(): AppLanguage = if (this == EN) NE else EN
}

enum class BloomLevel(
    val key: String,
    val labelEn: String,
    val labelNe: String,
    val shortEn: String,
    val shortNe: String,
    val descEn: String,
    val descNe: String,
) {
    KNOWLEDGE(
        key = "knowledge",
        labelEn = "Knowledge / Remembering",
        labelNe = "ज्ञान / स्मरण",
        shortEn = "Knowledge",
        shortNe = "ज्ञान",
        descEn = "Scientific facts, definitions, laws, formulas, units, and terminology",
        descNe = "वैज्ञानिक तथ्य, परिभाषा, नियम, सूत्र, एकाइ र शब्दावली"
    ),
    UNDERSTANDING(
        key = "understanding",
        labelEn = "Understanding",
        labelNe = "बोध",
        shortEn = "Understanding",
        shortNe = "बोध",
        descEn = "Concepts, phenomena explanations, comparisons, and cause-effect relationships",
        descNe = "अवधारणा, घटनाको व्याख्या, तुलना र कारण-असर सम्बन्ध"
    ),
    APPLICATION(
        key = "application",
        labelEn = "Application",
        labelNe = "प्रयोग",
        shortEn = "Application",
        shortNe = "प्रयोग",
        descEn = "Numerical problem-solving, practical observations, and everyday Nepal contexts",
        descNe = "गणितीय समस्या समाधान, प्रयोगात्मक अवलोकन र दैनिक जीवनका सन्दर्भ"
    ),
    HOTS(
        key = "hots",
        labelEn = "Higher Ability (HOTS)",
        labelNe = "उच्च दक्षता (HOTS)",
        shortEn = "Higher Ability",
        shortNe = "उच्च दक्षता",
        descEn = "Analysis, experimental data interpretation, evaluation, and scientific prediction",
        descNe = "विश्लेषण, प्रयोगात्मक तथ्याङ्क व्याख्या, मूल्याङ्कन र वैज्ञानिक पूर्वानुमान"
    );

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.NE) labelNe else labelEn
    fun shortLabel(lang: AppLanguage): String = if (lang == AppLanguage.NE) shortNe else shortEn
    fun description(lang: AppLanguage): String = if (lang == AppLanguage.NE) descNe else descEn

    companion object {
        fun fromKey(key: String): BloomLevel =
            entries.firstOrNull { it.key.equals(key.trim(), ignoreCase = true) } ?: KNOWLEDGE
    }
}

enum class ScienceDomain(val labelEn: String, val labelNe: String) {
    SCIENTIFIC_PROCESS("Scientific Method & ICT", "वैज्ञानिक प्रक्रिया र प्रविधि"),
    BIOLOGY("Biology & Environment", "जीवविज्ञान र वातावरण"),
    PHYSICS("Physics & Astronomy", "भौतिकशास्त्र र खगोल"),
    CHEMISTRY("Chemistry & Daily Chemicals", "रसायनशास्त्र र दैनिक रसायन");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.NE) labelNe else labelEn
}

data class ChapterInfo(
    val id: Int,
    val titleEn: String,
    val titleNe: String,
    val domain: ScienceDomain,
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.NE) titleNe else titleEn
}

object CurriculumCatalog {
    val chapters: List<ChapterInfo> = listOf(
        ChapterInfo(1, "Scientific Learning", "वैज्ञानिक अध्ययन", ScienceDomain.SCIENTIFIC_PROCESS),
        ChapterInfo(2, "Classification of Living Beings", "सजीवहरूको वर्गीकरण", ScienceDomain.BIOLOGY),
        ChapterInfo(3, "Honey Bee", "मौरी", ScienceDomain.BIOLOGY),
        ChapterInfo(4, "Heredity", "वंशानुक्रम", ScienceDomain.BIOLOGY),
        ChapterInfo(5, "Physiological Structure and Life Process", "शारीरिक संरचना र जीवन प्रक्रिया", ScienceDomain.BIOLOGY),
        ChapterInfo(6, "Nature and Environment", "प्रकृति र वातावरण", ScienceDomain.BIOLOGY),
        ChapterInfo(7, "Motion and Force", "गति र बल", ScienceDomain.PHYSICS),
        ChapterInfo(8, "Pressure", "चाप", ScienceDomain.PHYSICS),
        ChapterInfo(9, "Heat", "ताप", ScienceDomain.PHYSICS),
        ChapterInfo(10, "Wave", "तरंग", ScienceDomain.PHYSICS),
        ChapterInfo(11, "Electricity and Magnetism", "विद्युत् र चुम्बकत्व", ScienceDomain.PHYSICS),
        ChapterInfo(12, "Universe", "ब्रह्माण्ड", ScienceDomain.PHYSICS),
        ChapterInfo(13, "Information and Communication Technology", "सूचना र सञ्चार प्रविधि", ScienceDomain.SCIENTIFIC_PROCESS),
        ChapterInfo(14, "Classification of Elements", "तत्वहरूको वर्गीकरण", ScienceDomain.CHEMISTRY),
        ChapterInfo(15, "Chemical Reaction", "रासायनिक प्रतिक्रिया", ScienceDomain.CHEMISTRY),
        ChapterInfo(16, "Gases", "ग्यासहरू", ScienceDomain.CHEMISTRY),
        ChapterInfo(17, "Metals and Non-Metals", "धातु र अधातु", ScienceDomain.CHEMISTRY),
        ChapterInfo(18, "Hydrocarbon and its Compounds", "हाइड्रोकार्बन र यसका यौगिकहरू", ScienceDomain.CHEMISTRY),
        ChapterInfo(19, "Chemicals used in Daily Life", "दैनिक जीवनमा प्रयोग हुने रसायनहरू", ScienceDomain.CHEMISTRY),
    )

    fun getChapter(id: Int): ChapterInfo? = chapters.firstOrNull { it.id == id }
}
