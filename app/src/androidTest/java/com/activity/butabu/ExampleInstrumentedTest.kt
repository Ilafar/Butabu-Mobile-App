package com.activity.butabu

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.activity.butabu.dataclasses.Words
import com.activity.butabu.objects.FireStoreRepository
import com.activity.butabu.objects.GameProperties
import com.google.firebase.FirebaseApp
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    @Test
    fun useAppContextAndFirebaseConfig() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.activity.butabu", appContext.packageName)

        val firebaseApp = FirebaseApp.getInstance()
        assertEquals("green-guest-462418", firebaseApp.options.projectId)
        assertEquals("green-guest-462418.firebasestorage.app", firebaseApp.options.storageBucket)

        GameProperties.loadSettings(appContext)
        assertTrue(GameProperties.time >= 5)
        assertTrue(GameProperties.roundTotal >= 1)
    }

    @Test
    fun repositoryFetchesAndWritesCleanly() {
        val repo = FireStoreRepository()

        val latch1 = CountDownLatch(1)
        repo.fetchData("difficulty", "sade") { latch1.countDown() }
        assertTrue("fetchData(difficulty) timed out", latch1.await(10, TimeUnit.SECONDS))
        assertTrue("wordList should not be empty", FireStoreRepository.wordList.isNotEmpty())

        val latch2 = CountDownLatch(1)
        repo.fetchData("category", "Heyvan") { latch2.countDown() }
        assertTrue("fetchData(category) timed out", latch2.await(10, TimeUnit.SECONDS))
        assertTrue("category wordList should not be empty", FireStoreRepository.wordList.isNotEmpty())

        val latch3 = CountDownLatch(1)
        repo.fetchDataForSolo { latch3.countDown() }
        assertTrue("fetchDataForSolo timed out", latch3.await(10, TimeUnit.SECONDS))
        assertTrue("wordListSolo should not be empty", FireStoreRepository.wordListSolo.isNotEmpty())

        val latch4 = CountDownLatch(1)
        repo.writeData(
            Words("TestSöz", "Əşya", "sade", "azerbaycan", listOf("Bir", "İki", "Üç", "Dörd"))
        ) { _, _ -> latch4.countDown() }
        assertTrue("writeData callback timed out", latch4.await(6, TimeUnit.SECONDS))
    }

    @Test
    fun mainFlowScreensNavigateWithoutCrashing() {
        ActivityScenario.launch(MainActivity::class.java).use {
            // Menu screen visible
            onView(withId(R.id.play)).check(matches(isDisplayed()))
            onView(withId(R.id.solo_game)).check(matches(isDisplayed()))
            onView(withId(R.id.category)).check(matches(isDisplayed()))
            onView(withId(R.id.setting)).check(matches(isDisplayed()))
            onView(withId(R.id.info)).check(matches(isDisplayed()))

            // Info -> Back
            onView(withId(R.id.info)).perform(click())
            onView(withId(R.id.back_back)).check(matches(isDisplayed())).perform(click())

            // Settings -> Teams -> Save -> Save
            onView(withId(R.id.setting)).perform(click())
            onView(withId(R.id.goTeams)).perform(scrollTo(), click())
            onView(withId(R.id.bitdi)).perform(scrollTo(), click())
            onView(withId(R.id.save_settings)).perform(scrollTo(), click())

            // Play -> Difficulty -> Sade -> Game -> Actions -> Quit
            onView(withId(R.id.play)).perform(click())
            onView(withId(R.id.sade)).check(matches(isDisplayed())).perform(click())
            Thread.sleep(1500)
            onView(withId(R.id.main_word)).check(matches(isDisplayed()))
            onView(withId(R.id.done)).perform(click())
            onView(withId(R.id.cancel)).perform(click())
            onView(withId(R.id.next)).perform(click())
            onView(withId(R.id.pause)).perform(click())
            onView(withId(R.id.play)).perform(click())
            onView(withId(R.id.back_back)).perform(click())
            onView(withId(R.id.yes)).check(matches(isDisplayed())).perform(click())

            // Back from Difficulty to Menu
            onView(withId(R.id.geri)).check(matches(isDisplayed())).perform(click())

            // Category -> AddWord -> Back -> Heyvan -> Game -> Quit -> Back
            onView(withId(R.id.category)).perform(click())
            onView(withId(R.id.add_word)).check(matches(isDisplayed())).perform(click())
            onView(withId(R.id.back_back)).check(matches(isDisplayed())).perform(click())
            onView(withId(R.id.animal)).check(matches(isDisplayed())).perform(click())
            Thread.sleep(1500)
            onView(withId(R.id.main_word)).check(matches(isDisplayed()))
            onView(withId(R.id.back_back)).perform(click())
            onView(withId(R.id.yes)).check(matches(isDisplayed())).perform(click())
            onView(withId(R.id.geri)).check(matches(isDisplayed())).perform(click())

            // Solo Game -> Hint -> Cancel -> Quit
            onView(withId(R.id.solo_game)).perform(click())
            Thread.sleep(1500)
            onView(withId(R.id.text_container)).check(matches(isDisplayed()))
            onView(withId(R.id.hint)).perform(click())
            onView(withId(R.id.cancel_solo)).perform(click())
            onView(withId(R.id.back_solo)).perform(click())
            onView(withId(R.id.yes)).check(matches(isDisplayed())).perform(click())
            onView(withId(R.id.play)).check(matches(isDisplayed()))
        }
    }
}
