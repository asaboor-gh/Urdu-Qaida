package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.qaidaDataStore: DataStore<Preferences> by preferencesDataStore(name = "urdu_qaida_progress")

data class QaidaProgress(
    val learnedLetters: Set<String> = emptySet(),
    val tracedLetters: Set<String> = emptySet(),
    val solvedWords: Set<String> = emptySet(),
    val readSentences: Set<String> = emptySet(),
    val readStories: Set<String> = emptySet(),
    val quizStars: Int = 0,
    val soundEnabled: Boolean = true,
    val showAerab: Boolean = true
) {
    val totalStars: Int
        get() = learnedLetters.size + tracedLetters.size + solvedWords.size + readSentences.size + readStories.size + quizStars
}

class ProgressStore(private val context: Context) {

    private object Keys {
        val LEARNED_LETTERS = stringSetPreferencesKey("learned_letters")
        val TRACED_LETTERS = stringSetPreferencesKey("traced_letters")
        val SOLVED_WORDS = stringSetPreferencesKey("solved_words")
        val READ_SENTENCES = stringSetPreferencesKey("read_sentences")
        val READ_STORIES = stringSetPreferencesKey("read_stories")
        val QUIZ_STARS = intPreferencesKey("quiz_stars")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SHOW_AERAB = booleanPreferencesKey("show_aerab")
    }

    val progressFlow: Flow<QaidaProgress> = context.qaidaDataStore.data.map { prefs ->
        QaidaProgress(
            learnedLetters = prefs[Keys.LEARNED_LETTERS] ?: emptySet(),
            tracedLetters = prefs[Keys.TRACED_LETTERS] ?: emptySet(),
            solvedWords = prefs[Keys.SOLVED_WORDS] ?: emptySet(),
            readSentences = prefs[Keys.READ_SENTENCES] ?: emptySet(),
            readStories = prefs[Keys.READ_STORIES] ?: emptySet(),
            quizStars = prefs[Keys.QUIZ_STARS] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            showAerab = prefs[Keys.SHOW_AERAB] ?: true
        )
    }

    suspend fun markLetterLearned(letterId: String) {
        context.qaidaDataStore.edit { prefs ->
            val current = prefs[Keys.LEARNED_LETTERS] ?: emptySet()
            prefs[Keys.LEARNED_LETTERS] = current + letterId
        }
    }

    suspend fun markLetterTraced(letterId: String) {
        context.qaidaDataStore.edit { prefs ->
            val current = prefs[Keys.TRACED_LETTERS] ?: emptySet()
            prefs[Keys.TRACED_LETTERS] = current + letterId
        }
    }

    suspend fun markWordSolved(wordId: String) {
        context.qaidaDataStore.edit { prefs ->
            val current = prefs[Keys.SOLVED_WORDS] ?: emptySet()
            prefs[Keys.SOLVED_WORDS] = current + wordId
        }
    }

    suspend fun markSentenceRead(sentenceId: String) {
        context.qaidaDataStore.edit { prefs ->
            val current = prefs[Keys.READ_SENTENCES] ?: emptySet()
            prefs[Keys.READ_SENTENCES] = current + sentenceId
        }
    }

    suspend fun markStoryRead(storyId: String) {
        context.qaidaDataStore.edit { prefs ->
            val current = prefs[Keys.READ_STORIES] ?: emptySet()
            prefs[Keys.READ_STORIES] = current + storyId
        }
    }

    suspend fun addQuizStar(count: Int = 1) {
        context.qaidaDataStore.edit { prefs ->
            val current = prefs[Keys.QUIZ_STARS] ?: 0
            prefs[Keys.QUIZ_STARS] = current + count
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.qaidaDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setShowAerab(enabled: Boolean) {
        context.qaidaDataStore.edit { prefs ->
            prefs[Keys.SHOW_AERAB] = enabled
        }
    }
}
