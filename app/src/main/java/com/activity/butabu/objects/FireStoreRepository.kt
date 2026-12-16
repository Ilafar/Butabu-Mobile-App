package com.activity.butabu.objects

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.activity.butabu.dataclasses.Words
import com.activity.butabu.dataclasses.WordsSolo
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

class FireStoreRepository {
    companion object {
        private const val TAG = "FireStoreRepository"
        private const val COLLECTION_MAIN_WORDS = "MainWords"
        private const val COLLECTION_SOLO_WORDS = "SoloMainWords"
        private const val FETCH_TIMEOUT_MS = 5000L

        var wordList = ArrayList<Words>()
        var wordListSolo = ArrayList<WordsSolo>()
        val usedWordList = ArrayList<Words>()
        val localAddedWords = ArrayList<Words>()

        @Volatile
        private var mainWordsSeedAttempted = false

        @Volatile
        private var soloWordsSeedAttempted = false
    }

    private fun buildDocId(vararg parts: String): String {
        val raw = parts.joinToString("_") { it.trim().lowercase(Locale.ROOT) }
        val sanitized = raw.replace(Regex("[^\\p{L}\\p{N}_-]"), "_")
        return sanitized.ifBlank { "word_${System.currentTimeMillis()}" }
    }

    private fun mergeLocalWords(target: MutableList<Words>, searchWith: String, searchValue: String) {
        val existingKeys = target.map { it.mainWord.trim().lowercase(Locale.ROOT) }.toMutableSet()
        for (word in localAddedWords) {
            val matches = when (searchWith) {
                "difficulty" -> word.difficulty.equals(searchValue, ignoreCase = true)
                "category" -> word.category.equals(searchValue, ignoreCase = true)
                else -> true
            }
            val key = word.mainWord.trim().lowercase(Locale.ROOT)
            if (matches && key.isNotEmpty() && existingKeys.add(key)) {
                target.add(word)
            }
        }
    }

    private fun seedMainWordsToFirestore() {
        if (mainWordsSeedAttempted) return
        mainWordsSeedAttempted = true
        try {
            val db = Firebase.firestore
            val batch = db.batch()
            for (word in Objects.defaultMainWords) {
                val docId = buildDocId(word.category, word.difficulty, word.mainWord)
                val ref = db.collection(COLLECTION_MAIN_WORDS).document(docId)
                batch.set(ref, word)
            }
            batch.commit()
                .addOnSuccessListener {
                    Log.d(TAG, "Seeded ${Objects.defaultMainWords.size} default MainWords to Firestore")
                }
                .addOnFailureListener { e ->
                    Log.w(TAG, "Could not seed default MainWords to Firestore: ${e.message}")
                }
        } catch (e: Exception) {
            Log.w(TAG, "Exception seeding MainWords: ${e.message}")
        }
    }

    private fun seedSoloWordsToFirestore() {
        if (soloWordsSeedAttempted) return
        soloWordsSeedAttempted = true
        try {
            val db = Firebase.firestore
            val batch = db.batch()
            for (word in Objects.defaultSoloWords) {
                val docId = buildDocId("solo", word.mainWord)
                val ref = db.collection(COLLECTION_SOLO_WORDS).document(docId)
                batch.set(ref, word)
            }
            batch.commit()
                .addOnSuccessListener {
                    Log.d(TAG, "Seeded ${Objects.defaultSoloWords.size} default SoloMainWords to Firestore")
                }
                .addOnFailureListener { e ->
                    Log.w(TAG, "Could not seed default SoloMainWords to Firestore: ${e.message}")
                }
        } catch (e: Exception) {
            Log.w(TAG, "Exception seeding SoloMainWords: ${e.message}")
        }
    }

    fun fetchDataForSolo(onFetchComplete: () -> Unit) {
        val completed = AtomicBoolean(false)
        val mainHandler = Handler(Looper.getMainLooper())

        fun finishWith(words: List<WordsSolo>) {
            if (completed.compareAndSet(false, true)) {
                mainHandler.removeCallbacksAndMessages(null)
                wordListSolo.clear()
                wordListSolo.addAll(words.ifEmpty { Objects.defaultSoloWords })
                mainHandler.post { onFetchComplete() }
            }
        }

        mainHandler.postDelayed({
            if (!completed.get()) {
                Log.w(TAG, "Solo words Firestore fetch timed out; using local fallback words")
                finishWith(Objects.defaultSoloWords)
            }
        }, FETCH_TIMEOUT_MS)

        try {
            val db = Firebase.firestore
            db.collection(COLLECTION_SOLO_WORDS)
                .get()
                .addOnSuccessListener { result ->
                    val fetched = ArrayList<WordsSolo>()
                    for (document in result) {
                        val word = document.toObject(WordsSolo::class.java)
                        if (word.mainWord.isNotBlank() && word.spoilers.isNotEmpty()) {
                            fetched.add(word)
                        }
                    }
                    Log.d(TAG, "Fetched ${fetched.size} solo words from Firestore")
                    if (fetched.isEmpty()) {
                        seedSoloWordsToFirestore()
                        finishWith(Objects.defaultSoloWords)
                    } else {
                        finishWith(fetched)
                    }
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Error fetching solo words from Firestore: ${exception.message}", exception)
                    finishWith(Objects.defaultSoloWords)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Firestore exception while fetching solo words: ${e.message}", e)
            finishWith(Objects.defaultSoloWords)
        }
    }

    fun fetchData(searchWith: String, searchValue: String, onFetchComplete: () -> Unit) {
        val completed = AtomicBoolean(false)
        val mainHandler = Handler(Looper.getMainLooper())

        fun finishWith(words: List<Words>) {
            if (completed.compareAndSet(false, true)) {
                mainHandler.removeCallbacksAndMessages(null)
                val finalWords = ArrayList<Words>(
                    words.ifEmpty {
                        Objects.getDefaultMainWordsFiltered(searchWith, searchValue)
                            .ifEmpty { Objects.defaultMainWords }
                    }
                )
                mergeLocalWords(finalWords, searchWith, searchValue)
                wordList.clear()
                wordList.addAll(finalWords)
                mainHandler.post { onFetchComplete() }
            }
        }

        mainHandler.postDelayed({
            if (!completed.get()) {
                Log.w(TAG, "MainWords Firestore fetch timed out ($searchWith=$searchValue); using local fallback")
                finishWith(Objects.getDefaultMainWordsFiltered(searchWith, searchValue))
            }
        }, FETCH_TIMEOUT_MS)

        try {
            val db = Firebase.firestore
            db.collection(COLLECTION_MAIN_WORDS)
                .whereEqualTo(searchWith, searchValue)
                .get()
                .addOnSuccessListener { result ->
                    val fetched = ArrayList<Words>()
                    for (document in result) {
                        val word = document.toObject(Words::class.java)
                        if (word.mainWord.isNotBlank() && word.prohibitedWords.isNotEmpty()) {
                            fetched.add(word)
                        }
                    }
                    Log.d(TAG, "Fetched ${fetched.size} words for $searchWith=$searchValue from Firestore")
                    if (fetched.isEmpty()) {
                        seedMainWordsToFirestore()
                        finishWith(Objects.getDefaultMainWordsFiltered(searchWith, searchValue))
                    } else {
                        finishWith(fetched)
                    }
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Error fetching words ($searchWith=$searchValue): ${exception.message}", exception)
                    finishWith(Objects.getDefaultMainWordsFiltered(searchWith, searchValue))
                }
        } catch (e: Exception) {
            Log.e(TAG, "Firestore exception ($searchWith=$searchValue): ${e.message}", e)
            finishWith(Objects.getDefaultMainWordsFiltered(searchWith, searchValue))
        }
    }

    fun writeData(word: Words, onResult: ((Boolean, String?) -> Unit)? = null) {
        val key = word.mainWord.trim().lowercase(Locale.ROOT)
        if (localAddedWords.none { it.mainWord.trim().lowercase(Locale.ROOT) == key }) {
            localAddedWords.add(word)
        }

        val completed = AtomicBoolean(false)
        val mainHandler = Handler(Looper.getMainLooper())
        fun finish(success: Boolean, error: String?) {
            if (completed.compareAndSet(false, true)) {
                mainHandler.removeCallbacksAndMessages(null)
                mainHandler.post { onResult?.invoke(success, error) }
            }
        }

        mainHandler.postDelayed({
            if (!completed.get()) {
                Log.w(TAG, "Firestore write timed out for '${word.mainWord}'; saved locally")
                finish(false, "timeout")
            }
        }, 3000L)

        try {
            val db = FirebaseFirestore.getInstance()
            val docId = buildDocId(word.category, word.difficulty, word.mainWord)
            db.collection(COLLECTION_MAIN_WORDS)
                .document(docId)
                .set(word)
                .addOnSuccessListener {
                    Log.d(TAG, "Word '${word.mainWord}' saved to Firestore with ID: $docId")
                    finish(true, null)
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Error saving word '${word.mainWord}' to Firestore: ${e.message}", e)
                    finish(false, e.message)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Exception saving word to Firestore: ${e.message}", e)
            finish(false, e.message)
        }
    }

    fun writeDataForSolo(word: WordsSolo, onResult: ((Boolean, String?) -> Unit)? = null) {
        try {
            val db = FirebaseFirestore.getInstance()
            val docId = buildDocId("solo", word.mainWord)
            db.collection(COLLECTION_SOLO_WORDS)
                .document(docId)
                .set(word)
                .addOnSuccessListener {
                    Log.d(TAG, "Solo word '${word.mainWord}' saved to Firestore with ID: $docId")
                    onResult?.invoke(true, null)
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Error saving solo word '${word.mainWord}': ${e.message}", e)
                    onResult?.invoke(false, e.message)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Exception saving solo word: ${e.message}", e)
            onResult?.invoke(false, e.message)
        }
    }
}
