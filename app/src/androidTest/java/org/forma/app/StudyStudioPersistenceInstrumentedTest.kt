package org.forma.app

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StudyStudioPersistenceInstrumentedTest {
    @Test
    fun studySetsNotesAndFlashcardsRoundTripThroughEncryptedStorage() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("forma_study_sets", Context.MODE_PRIVATE)
        check(preferences.edit().clear().commit())

        try {
            val set = StudySet(
                id = UUID.randomUUID().toString(),
                title = "Biology study set",
                notes = "Mitochondria produce cellular energy.",
                flashcards = listOf(
                    StudyFlashcard(
                        id = UUID.randomUUID().toString(),
                        prompt = "What is the mitochondrion?",
                        answer = "An organelle involved in cellular energy production."
                    )
                )
            )

            StudySetStore.save(context, listOf(set))

            assertEquals(listOf(set), StudySetStore.load(context))
            val encryptedValue = preferences.getString("study_sets_encrypted_v1", null)
            assertNotNull(encryptedValue)
            assertFalse(encryptedValue.orEmpty().contains(set.title))
            assertFalse(encryptedValue.orEmpty().contains(set.notes))
            assertFalse(encryptedValue.orEmpty().contains(set.flashcards.single().answer))
        } finally {
            check(preferences.edit().clear().commit())
        }
    }
}
