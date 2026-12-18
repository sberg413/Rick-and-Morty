package com.sberg413.rickandmorty.data.local.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sberg413.rickandmorty.TestDto
import com.sberg413.rickandmorty.data.local.entity.RemoteKey
import com.sberg413.rickandmorty.data.toEntity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    @Test
    fun opensPopulatedVersionOneDatabaseWithoutMigration() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = context.getDatabasePath("compatibility.db")
        file.parentFile?.mkdirs()
        // Room 2.6.1 after a refresh with testCharacterDTO1 and a link to page 2.
        requireNotNull(AppDatabaseTest::class.java.getResourceAsStream("/room-2.6.1-v1.db")).use { input ->
            file.outputStream().use { input.copyTo(it) }
        }
        val database = Room.databaseBuilder(context, AppDatabase::class.java, file.name)
            .allowMainThreadQueries()
            .build()
        try {
            assertEquals(TestDto.testCharacterDTO1.toEntity(), database.characterDao().getCharacterById(1))
            assertEquals(RemoteKey("", "", null, 2), database.remoteKeyDao().remoteKeyByQuery("", ""))
        } finally {
            database.close()
            context.deleteDatabase(file.name)
        }
    }
}
