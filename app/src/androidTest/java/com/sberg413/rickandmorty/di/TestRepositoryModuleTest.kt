package com.sberg413.rickandmorty.di

import com.sberg413.rickandmorty.data.repository.CharacterRepository
import com.sberg413.rickandmorty.data.repository.LocationRepository
import com.sberg413.rickandmorty.data.repository.TestCharacterRepositoryImpl
import com.sberg413.rickandmorty.data.repository.TestLocationRepositoryImpl
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class TestRepositoryModuleTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject lateinit var characters: CharacterRepository
    @Inject lateinit var locations: LocationRepository

    @Test
    fun injectsTestRepositories() {
        hiltRule.inject()

        assertTrue(characters is TestCharacterRepositoryImpl)
        assertTrue(locations is TestLocationRepositoryImpl)
    }
}
