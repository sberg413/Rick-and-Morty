package com.sberg413.rickandmorty.portal.di

import com.sberg413.rickandmorty.di.PortalDependencies
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Retrofit

class PortalComponentTest {
    @Test
    fun destinationUsesHostFromSuppliedDependencies() {
        val dependencies = object : PortalDependencies {
            override fun retrofit(): Retrofit = Retrofit.Builder()
                .baseUrl("https://example.org/api/")
                .build()
        }

        val component = DaggerPortalComponent.factory().create(dependencies)

        assertEquals("example.org", component.destination().host)
    }
}
