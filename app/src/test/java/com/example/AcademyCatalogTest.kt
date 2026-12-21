package com.example

import com.example.model.AcademyCatalog
import com.example.model.AcademyCategory
import com.example.model.AcademyLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AcademyCatalogTest {

    @Test
    fun seedContent_coversAllCategoriesAndLevels() {
        AcademyCategory.entries.forEach { category ->
            assertTrue(
                "category $category has no lessons",
                AcademyCatalog.byCategory(category).isNotEmpty()
            )
        }
        AcademyLevel.entries.forEach { level ->
            assertTrue(
                "level $level has no lessons",
                AcademyCatalog.byLevel(level).isNotEmpty()
            )
        }
        assertTrue(AcademyCatalog.lessons.size >= 12)
    }

    @Test
    fun everyLesson_isSourcedAndQuizValid() {
        val ids = AcademyCatalog.lessons.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        AcademyCatalog.lessons.forEach { lesson ->
            assertTrue("${lesson.id} has no sources", lesson.sources.isNotEmpty())
            assertTrue("${lesson.id} has no sections", lesson.sections.isNotEmpty())
            assertTrue("${lesson.id} quiz too small", lesson.quiz.size >= 2)
            lesson.quiz.forEach { q ->
                assertEquals(q.optionsAr.size, q.optionsEn.size)
                assertTrue(q.correctIndex in q.optionsAr.indices)
                assertTrue(q.explanationAr.isNotBlank())
                assertTrue(q.explanationEn.isNotBlank())
            }
            lesson.ayahRefs.forEach { (surah, ayah) ->
                assertTrue(surah in 1..114)
                assertTrue(ayah >= 1)
            }
        }
    }

    @Test
    fun placementTest_hasSixValidQuestions() {
        assertEquals(6, AcademyCatalog.placementQuestions.size)
        AcademyCatalog.placementQuestions.forEach { q ->
            assertTrue(q.correctIndex in q.optionsAr.indices)
            assertEquals(q.optionsAr.size, q.optionsEn.size)
        }
    }

    @Test
    fun search_findsLessonsByArabicAndEnglish() {
        assertTrue(AcademyCatalog.search("الوضوء").isNotEmpty())
        assertTrue(AcademyCatalog.search("wudu").isNotEmpty() || AcademyCatalog.search("purity").isNotEmpty())
    }
}
