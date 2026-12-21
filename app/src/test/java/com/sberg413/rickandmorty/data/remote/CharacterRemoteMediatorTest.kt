package com.sberg413.rickandmorty.data.remote

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.MediumTest
import com.sberg413.rickandmorty.TestDto
import com.sberg413.rickandmorty.data.local.db.AppDatabase
import com.sberg413.rickandmorty.data.remote.api.CharacterService
import com.sberg413.rickandmorty.data.remote.dto.CharacterListApi
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@RunWith(AndroidJUnit4::class)
@MediumTest
@OptIn(ExperimentalPagingApi::class)
class CharacterRemoteMediatorTest {

    @Mock
    private lateinit var apiService: CharacterService

    private lateinit var database: AppDatabase

    private lateinit var mediator: CharacterRemoteMediator

    private val pagerConfig = PagingConfig(20)

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        MockitoAnnotations.openMocks(this)

        mediator = CharacterRemoteMediator(apiService, database)
    }

    @After
    fun tearDown() = runTest {
        database.close()
    }

    @Test
    fun refreshLoadsDataFromNetworkAndInsertsIntoDatabase() = runTest {
        val apiResponse = createTestApiResponse(page = 1, nextPage = "https://example.com/?page=2")
        Mockito.`when`(apiService.getCharacterList(1, null, null)).thenReturn(apiResponse)

        val result = mediator.load(LoadType.REFRESH, PagingState(emptyList(), null, pagerConfig, 10))

        assertTrue(result is RemoteMediator.MediatorResult.Success)
        assertFalse((result as RemoteMediator.MediatorResult.Success).endOfPaginationReached)
        assertEquals(apiResponse.results.size, database.characterDao().getAllCharacters().size)
    }

    @Test
    fun appendWithoutRemoteKeyStopsWithoutRequestingAPage() = runTest {
        val result = mediator.load(LoadType.APPEND, PagingState(emptyList(), null, pagerConfig, 0))

        assertTrue((result as RemoteMediator.MediatorResult.Success).endOfPaginationReached)
        Mockito.verifyNoInteractions(apiService)
        assertTrue(database.characterDao().getAllCharacters().isEmpty())
    }

    @Test
    fun failedRefreshPreservesCachedRowsAndRetryDoesNotDuplicateThem() = runTest {
        val response = createTestApiResponse(1, null)
        Mockito.`when`(apiService.getCharacterList(1, null, null))
            .thenReturn(response)
            .thenAnswer { throw IOException("offline") }
            .thenReturn(response)

        suspend fun refresh() = mediator.load(LoadType.REFRESH, PagingState(emptyList(), null, pagerConfig, 0))
        assertTrue(refresh() is RemoteMediator.MediatorResult.Success)
        val cached = database.characterDao().getAllCharacters()
        assertEquals(1, cached.size)
        assertTrue(refresh() is RemoteMediator.MediatorResult.Error)
        assertEquals(cached, database.characterDao().getAllCharacters())
        assertTrue(refresh() is RemoteMediator.MediatorResult.Success)
        assertEquals(cached, database.characterDao().getAllCharacters())
    }

    @Test
    fun failedAppendRetriesSamePageAndStopsAfterLastPage() = runTest {
        Mockito.`when`(apiService.getCharacterList(1, null, null))
            .thenReturn(createTestApiResponse(1, "https://example.com/?page=2"))
        Mockito.`when`(apiService.getCharacterList(2, null, null))
            .thenAnswer { throw IOException("offline") }
            .thenReturn(createTestApiResponse(2, null))

        suspend fun load(type: LoadType) =
            mediator.load(type, PagingState(emptyList(), null, pagerConfig, 0))

        assertTrue(load(LoadType.REFRESH) is RemoteMediator.MediatorResult.Success)
        val firstPage = database.characterDao().getAllCharacters()
        assertEquals(1, firstPage.size)
        assertTrue(load(LoadType.APPEND) is RemoteMediator.MediatorResult.Error)
        assertEquals(firstPage, database.characterDao().getAllCharacters())

        val retry = load(LoadType.APPEND) as RemoteMediator.MediatorResult.Success
        assertTrue(retry.endOfPaginationReached)
        val last = load(LoadType.APPEND) as RemoteMediator.MediatorResult.Success
        assertTrue(last.endOfPaginationReached)
        Mockito.verify(apiService).getCharacterList(1, null, null)
        Mockito.verify(apiService, Mockito.times(2)).getCharacterList(2, null, null)
        Mockito.verifyNoMoreInteractions(apiService)
        val rows = database.characterDao().getAllCharacters()
        assertEquals(2, rows.size)
        assertTrue(rows.containsAll(firstPage))
    }

    @Test
    fun filteredRefreshStartsAtPageOneAndKeepsSeparatePaginationKeys() = runTest {
        Mockito.`when`(apiService.getCharacterList(1, null, null))
            .thenReturn(createTestApiResponse(1, "https://example.com/?page=2"))
        Mockito.`when`(apiService.getCharacterList(1, "Rick", "Alive"))
            .thenReturn(createTestApiResponse(1, null))

        suspend fun refresh() =
            mediator.load(LoadType.REFRESH, PagingState(emptyList(), null, pagerConfig, 0))

        assertTrue(refresh() is RemoteMediator.MediatorResult.Success)
        mediator.queryName = "Rick"
        mediator.queryStatus = "Alive"
        assertTrue((refresh() as RemoteMediator.MediatorResult.Success).endOfPaginationReached)
        Mockito.verify(apiService).getCharacterList(1, "Rick", "Alive")
        val keys = database.remoteKeyDao()
        assertEquals(2, keys.remoteKeyByQuery("", "")?.nextKey)
        assertEquals(null, requireNotNull(keys.remoteKeyByQuery("Rick", "Alive")).nextKey)
    }

    @Test
    fun appendLoadsNextPageFromNetworkAndInsertsIntoDatabase() = runTest {
        val initialApiResponse = createTestApiResponse(page = 1, nextPage = "https://example.com/?page=2")
        Mockito.`when`(apiService.getCharacterList(1, null, null)).thenReturn(initialApiResponse)
        mediator.load(LoadType.REFRESH, PagingState(emptyList(), null, pagerConfig, 10))

        val nextApiResponse = createTestApiResponse(page = 2, nextPage = null)
        Mockito.`when`(apiService.getCharacterList(2, null, null)).thenReturn(nextApiResponse)

        val result = mediator.load(LoadType.APPEND, PagingState(emptyList(), null, pagerConfig, 10))

        assertTrue(result is RemoteMediator.MediatorResult.Success)
        assertTrue((result as RemoteMediator.MediatorResult.Success).endOfPaginationReached)
        assertEquals(
            initialApiResponse.results.size + nextApiResponse.results.size,
            database.characterDao().getAllCharacters().size
        )
    }

    @Test
    fun prependReturnsSuccessWithEndOfPaginationReachedTrue() = runTest {
        val result = mediator.load(LoadType.PREPEND, PagingState(emptyList(), null, pagerConfig, 10))

        assertTrue(result is RemoteMediator.MediatorResult.Success)
        assertTrue((result as RemoteMediator.MediatorResult.Success).endOfPaginationReached)
    }

    @Test
    fun loadReturnsErrorOnIOException() = runTest {
        val exception = IOException("Network error")
        Mockito.`when`(apiService.getCharacterList(1, null, null)).thenAnswer{
            throw exception
        }

        val result = mediator.load(LoadType.REFRESH, PagingState(emptyList(), null, pagerConfig, 10))

        assertTrue(result is RemoteMediator.MediatorResult.Error)
        assertEquals(exception, (result as RemoteMediator.MediatorResult.Error).throwable)
    }

    @Test
    fun loadReturnsErrorOnHttpException() = runTest {
        val exception = HttpException(Response.error<Any>(500, "".toResponseBody()))
        Mockito.`when`(apiService.getCharacterList(1, null, null)).thenThrow(exception)

        val result = mediator.load(LoadType.REFRESH, PagingState(emptyList(), null, pagerConfig, 10))

        assertTrue(result is RemoteMediator.MediatorResult.Error)
        assertEquals(exception, (result as RemoteMediator.MediatorResult.Error).throwable)
    }

    // Helper function to create test API response
    private fun createTestApiResponse(page: Int, nextPage: String?): CharacterListApi {

        val characters = if (page == 1)
            listOf(TestDto.testCharacterDTO1)
        else
            listOf(TestDto.testCharacterDTO2)

        return CharacterListApi(
            info = CharacterListApi.Info(
                count = characters.size,
                pages = if (nextPage == null) page else page + 1,
                next = nextPage,
                prev = if (page == 1) null else "https://example.com/?page=${page - 1}"
            ),
            results = characters
        )
    }
}
