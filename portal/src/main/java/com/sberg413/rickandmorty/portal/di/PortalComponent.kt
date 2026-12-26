package com.sberg413.rickandmorty.portal.di

import com.sberg413.rickandmorty.di.PortalDependencies
import com.sberg413.rickandmorty.portal.domain.PortalDestination
import dagger.Component

@Component(dependencies = [PortalDependencies::class])
interface PortalComponent {
    fun destination(): PortalDestination

    @Component.Factory
    interface Factory {
        fun create(dependencies: PortalDependencies): PortalComponent
    }
}
