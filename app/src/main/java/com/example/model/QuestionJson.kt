package com.example.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class QuestionJson(
    @Json(name = "question_id") val questionId: String,
    @Json(name = "chapter_id") val chapterId: Int,
    @Json(name = "chapter_name_ne") val chapterNameNe: String,
    @Json(name = "chapter_name_en") val chapterNameEn: String,
    @Json(name = "bloom_level") val bloomLevel: String,
    @Json(name = "question_ne") val questionNe: String,
    @Json(name = "question_en") val questionEn: String,
    @Json(name = "option_a_ne") val optionANe: String,
    @Json(name = "option_a_en") val optionAEn: String,
    @Json(name = "option_b_ne") val optionBNe: String,
    @Json(name = "option_b_en") val optionBEn: String,
    @Json(name = "option_c_ne") val optionCNe: String,
    @Json(name = "option_c_en") val optionCEn: String,
    @Json(name = "option_d_ne") val optionDNe: String,
    @Json(name = "option_d_en") val optionDEn: String,
    @Json(name = "correct_answer") val correctAnswer: String,
    @Json(name = "explanation_ne") val explanationNe: String,
    @Json(name = "explanation_en") val explanationEn: String,
    @Json(name = "question_type") val questionType: String,
    @Json(name = "difficulty_level") val difficultyLevel: String,
    @Json(name = "real_life_context") val realLifeContext: String,
    @Json(name = "source_or_curriculum_reference") val sourceOrCurriculumReference: String,
)
