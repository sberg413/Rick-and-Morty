package com.sberg413.rickandmorty.di

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

// Hilt implements this interface. The feature sees only the bindings exposed here.
@EntryPoint
@InstallIn(SingletonComponent::class)
interface PortalDependencies {
    fun retrofit(): Retrofit
}
