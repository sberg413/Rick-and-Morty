package com.sberg413.rickandmorty.portal.domain

import javax.inject.Inject
import retrofit2.Retrofit

class PortalDestination @Inject constructor(retrofit: Retrofit) {
    val host: String = retrofit.baseUrl().host
}
