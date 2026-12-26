package bi.bss.mobile.feature.landing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import bi.bss.mobile.R
import bi.bss.mobile.core.designsystem.BssPrimaryButton
import bi.bss.mobile.core.designsystem.BssSecondaryButton
import bi.bss.mobile.feature.cms.PublicCmsViewModel

@Composable
fun SplashScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("BSS", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.landing_title), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun LanguageScreen(
    selected: String,
    onSelect: (String) -> Unit,
    onContinue: () -> Unit
) {
    val options = listOf("fr" to R.string.lang_fr, "rn" to R.string.lang_rn, "en" to R.string.lang_en, "sw" to R.string.lang_sw)
    val current = remember(selected) { mutableStateOf(selected) }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text(stringResource(R.string.language_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.language_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        options.forEach { (tag, label) ->
            Row(
                Modifier.fillMaxWidth().selectable(selected = current.value == tag, onClick = { current.value = tag; onSelect(tag) }, role = Role.RadioButton).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = current.value == tag, onClick = null)
                Text(stringResource(label), modifier = Modifier.padding(start = 8.dp))
            }
        }
        Spacer(Modifier.height(24.dp))
        BssPrimaryButton(text = stringResource(R.string.action_continue), onClick = onContinue)
    }
}

@Composable
fun LandingScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    viewModel: PublicCmsViewModel = hiltViewModel()
) {
    val cmsState by viewModel.state.collectAsState()
    val languages = listOf("fr" to R.string.lang_fr, "rn" to R.string.lang_rn, "en" to R.string.lang_en, "sw" to R.string.lang_sw)
    val selectedLabel = languages.firstOrNull { it.first == selectedLanguage }?.second ?: R.string.lang_fr
    val expanded = remember { mutableStateOf(false) }
    val sections = cmsState.detail?.sections.orEmpty().filter { it.section?.estVisible != false }
        .sortedBy { it.section?.ordreAffichage ?: 0 }
    val hero = sections.firstOrNull { it.section?.code?.equals("HERO", ignoreCase = true) == true }?.section
        ?: sections.firstOrNull()?.section
    val contentCards = sections.flatMap { it.cartes.orEmpty() }

    LazyColumn(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { expanded.value = true }) { Text(stringResource(selectedLabel)) }
                DropdownMenu(expanded = expanded.value, onDismissRequest = { expanded.value = false }) {
                    languages.forEach { (tag, label) ->
                        DropdownMenuItem(text = { Text(stringResource(label)) }, onClick = {
                            expanded.value = false
                            onLanguageSelected(tag)
                        })
                    }
                }
            }
            Image(painter = painterResource(R.drawable.logo_bss_app), contentDescription = stringResource(R.string.app_name), modifier = Modifier.height(48.dp))
            Text(stringResource(R.string.landing_title), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(hero?.titre?.takeIf { it.isNotBlank() } ?: stringResource(R.string.landing_welcome), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text(hero?.contenu?.takeIf { it.isNotBlank() } ?: stringResource(R.string.landing_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
            BssPrimaryButton(text = stringResource(R.string.landing_cta_register), onClick = onRegister)
            Spacer(Modifier.height(8.dp))
            BssSecondaryButton(text = stringResource(R.string.landing_cta_login), onClick = onLogin)
            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.landing_about), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.landing_quick_access), style = MaterialTheme.typography.titleMedium)
            if (cmsState.loading) {
                androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp))
            }
        }
        if (contentCards.isEmpty()) {
            val fallbackCards = listOf(
                R.string.landing_services to R.string.landing_services_desc,
                R.string.landing_opportunities to R.string.landing_opportunities_desc,
                R.string.landing_market to R.string.landing_market_desc,
                R.string.landing_map to R.string.landing_map_desc
            )
            items(fallbackCards) { (label, description) ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(label), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(description), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(contentCards) { card ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(card.titre.orEmpty(), style = MaterialTheme.typography.titleMedium)
                        card.description?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
        }
        items(sections.filter { it.section?.id != hero?.id }) { section ->
            section.section?.let { item ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(item.titre.orEmpty(), style = MaterialTheme.typography.titleMedium)
                    item.contenu?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.landing_join), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.landing_about), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    BssPrimaryButton(text = stringResource(R.string.landing_cta_register), onClick = onRegister)
                }
            }
            Text(stringResource(R.string.landing_title), modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun LanguageSelector(
    selected: String,
    onSelect: (String) -> Unit
) {
    val languages = listOf("fr" to R.string.lang_fr, "rn" to R.string.lang_rn, "en" to R.string.lang_en, "sw" to R.string.lang_sw)
    val selectedLabel = languages.firstOrNull { it.first == selected }?.second ?: R.string.lang_fr
    val expanded = remember { mutableStateOf(false) }
    TextButton(onClick = { expanded.value = true }) { Text(stringResource(selectedLabel)) }
    DropdownMenu(expanded = expanded.value, onDismissRequest = { expanded.value = false }) {
        languages.forEach { (tag, label) ->
            DropdownMenuItem(
                text = { Text(stringResource(label)) },
                onClick = {
                    expanded.value = false
                    onSelect(tag)
                }
            )
        }
    }
}
