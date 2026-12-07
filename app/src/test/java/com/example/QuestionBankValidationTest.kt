package com.example

import com.example.model.CurriculumCatalog
import com.example.model.QuestionJson
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class QuestionBankValidationTest {

    @Test
    fun validateAll19ChaptersAnd760Questions() {
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val listType = Types.newParameterizedType(List::class.java, QuestionJson::class.java)
        val adapter = moshi.adapter<List<QuestionJson>>(listType)

        // Locate assets/questions relative to either module dir (app/) or project root
        val candidates = listOf(
            File("src/main/assets/questions"),
            File("app/src/main/assets/questions")
        )
        val dir = candidates.firstOrNull { it.exists() && it.isDirectory }
            ?: error("Could not find assets/questions directory from ${File(".").absolutePath}")

        val seenIds = mutableSetOf<String>()
        val seenEn = mutableSetOf<String>()
        val seenNe = mutableSetOf<String>()
        var totalQuestions = 0

        for (chapter in CurriculumCatalog.chapters) {
            val file = File(dir, "ch%02d.json".format(chapter.id))
            assertTrue("Missing file ${file.path}", file.exists())

            val parsed = adapter.fromJson(file.readText(Charsets.UTF_8))
                ?: error("Failed to parse JSON in ${file.name}")

            assertTrue(
                "Chapter ${chapter.id} has only ${parsed.size} questions (need >= 40)",
                parsed.size >= 40
            )

            val bloomCounts = mutableMapOf<String, Int>()
            for (q in parsed) {
                assertEquals("Wrong chapter_id in ${q.questionId}", chapter.id, q.chapterId)
                assertEquals("Wrong chapter_name_en in ${q.questionId}", chapter.titleEn, q.chapterNameEn)
                assertEquals("Wrong chapter_name_ne in ${q.questionId}", chapter.titleNe, q.chapterNameNe)

                assertTrue("Blank question_id", q.questionId.isNotBlank())
                assertTrue("Duplicate question_id: ${q.questionId}", seenIds.add(q.questionId))

                val normEn = q.questionEn.trim().lowercase()
                val normNe = q.questionNe.trim()
                assertTrue("Blank question_en in ${q.questionId}", normEn.isNotBlank())
                assertTrue("Blank question_ne in ${q.questionId}", normNe.isNotBlank())
                assertTrue("Duplicate question_en in ${q.questionId}", seenEn.add(normEn))
                assertTrue("Duplicate question_ne in ${q.questionId}", seenNe.add(normNe))

                assertTrue("Blank option_a_en in ${q.questionId}", q.optionAEn.isNotBlank())
                assertTrue("Blank option_a_ne in ${q.questionId}", q.optionANe.isNotBlank())
                assertTrue("Blank option_b_en in ${q.questionId}", q.optionBEn.isNotBlank())
                assertTrue("Blank option_b_ne in ${q.questionId}", q.optionBNe.isNotBlank())
                assertTrue("Blank option_c_en in ${q.questionId}", q.optionCEn.isNotBlank())
                assertTrue("Blank option_c_ne in ${q.questionId}", q.optionCNe.isNotBlank())
                assertTrue("Blank option_d_en in ${q.questionId}", q.optionDEn.isNotBlank())
                assertTrue("Blank option_d_ne in ${q.questionId}", q.optionDNe.isNotBlank())

                assertTrue(
                    "Invalid correct_answer '${q.correctAnswer}' in ${q.questionId}",
                    q.correctAnswer in setOf("A", "B", "C", "D")
                )
                assertTrue("Blank explanation_en in ${q.questionId}", q.explanationEn.isNotBlank())
                assertTrue("Blank explanation_ne in ${q.questionId}", q.explanationNe.isNotBlank())

                val bloomKey = q.bloomLevel.trim().lowercase()
                assertTrue(
                    "Invalid bloom_level '$bloomKey' in ${q.questionId}",
                    bloomKey in setOf("knowledge", "understanding", "application", "hots")
                )
                bloomCounts[bloomKey] = (bloomCounts[bloomKey] ?: 0) + 1
            }

            for (lvl in listOf("knowledge", "understanding", "application", "hots")) {
                assertTrue(
                    "Chapter ${chapter.id} has ${bloomCounts[lvl] ?: 0} '$lvl' questions (need >= 10)",
                    (bloomCounts[bloomKeyOrExact(lvl)] ?: 0) >= 10
                )
            }
            totalQuestions += parsed.size
        }

        assertTrue("Expected >= 760 total questions, got $totalQuestions", totalQuestions >= 760)
    }

    private fun bloomKeyOrExact(lvl: String): String = lvl
}
