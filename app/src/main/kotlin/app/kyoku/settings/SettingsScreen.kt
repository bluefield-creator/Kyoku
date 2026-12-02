package app.kyoku.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kyoku.R
import app.kyoku.booru.Booru
import app.kyoku.store.CustomSource
import app.kyoku.store.SettingsStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    boorus: List<Booru>,
    settings: SettingsStore,
    probeSource: suspend (CustomSource) -> Unit,
    onCheckSource: (url: String, source: CustomSource) -> Unit,
    onBack: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val background = MaterialTheme.colorScheme.background
    Scaffold(
        containerColor = background,
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    FilledTonalIconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = background, scrolledContainerColor = background),
            )
        },
    ) { padding ->
        SettingsContent(
            boorus = boorus,
            settings = settings,
            probeSource = probeSource,
            onCheckSource = onCheckSource,
            contentPadding = padding,
        )
    }
}

@Composable
private fun SettingsContent(
    boorus: List<Booru>,
    settings: SettingsStore,
    probeSource: suspend (CustomSource) -> Unit,
    onCheckSource: (url: String, source: CustomSource) -> Unit,
    contentPadding: PaddingValues,
) {
    val booruId by settings.booruId.collectAsStateWithLifecycle()
    val ratings by settings.ratings.collectAsStateWithLifecycle()
    val display by settings.display.collectAsStateWithLifecycle()
    val blacklist by settings.blacklist.collectAsStateWithLifecycle()
    val booru = boorus.firstOrNull { it.id == booruId } ?: boorus.first()
    val credentials by remember(booru.id) { settings.credentialsFlow(booru.id) }.collectAsStateWithLifecycle()

    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
    ) {
        SourceSection(
            boorus = boorus,
            selectedId = booruId,
            onSelect = settings::setBooru,
            probeSource = probeSource,
            onAddSource = {
                settings.addSource(it)
                settings.setBooru(it.id)
            },
            onCheckSource = onCheckSource,
            onRemoveSource = settings::removeSource,
        )
        RatingSection(selected = ratings, onChange = settings::setRatings)
        BlacklistSection(entries = blacklist, onChange = settings::setBlacklist)
        DisplaySection(display = display, onChange = settings::setDisplay)
        VideoSection(display = display, onChange = settings::setDisplay)
        AccountSection(
            booru = booru,
            credentials = credentials,
            onSignIn = { settings.signIn(booru.id, it) },
            onSignOut = { settings.signOut(booru.id) },
        )
        AboutSection(booruName = booru.name)
    }
}
