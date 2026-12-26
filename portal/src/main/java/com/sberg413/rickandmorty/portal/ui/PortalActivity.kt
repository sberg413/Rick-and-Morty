package com.sberg413.rickandmorty.portal.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sberg413.rickandmorty.R
import com.sberg413.rickandmorty.di.PortalDependencies
import com.sberg413.rickandmorty.portal.di.DaggerPortalComponent
import com.sberg413.rickandmorty.ui.theme.AppTheme
import dagger.hilt.android.EntryPointAccessors

class PortalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dependencies = EntryPointAccessors.fromApplication(
            applicationContext,
            PortalDependencies::class.java
        )
        val component = DaggerPortalComponent.factory().create(dependencies)
        val host = component.destination().host
        setContent {
            AppTheme {
                PortalScreen(host)
            }
        }
    }
}

@Composable
private fun PortalScreen(host: String) {
    Surface {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            Text(stringResource(R.string.portal_title), style = MaterialTheme.typography.titleMedium)
            Text(host, style = MaterialTheme.typography.headlineSmall)
        }
    }
}
