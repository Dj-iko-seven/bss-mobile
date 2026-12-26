package bi.bss.mobile.feature.cms

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import bi.bss.mobile.R
import bi.bss.mobile.core.designsystem.BssPicker
import bi.bss.mobile.core.designsystem.BssPrimaryButton
import bi.bss.mobile.core.designsystem.BssStatusBadge
import bi.bss.mobile.core.designsystem.BssTextField
import bi.bss.mobile.core.designsystem.BssUiState
import bi.bss.mobile.core.designsystem.StatusTone

@Composable
fun CmsAdminScreen(
    modifier: Modifier = Modifier,
    viewModel: CmsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showCreate by remember { mutableStateOf(false) }
    var newCode by remember { mutableStateOf("") }
    var newTitle by remember { mutableStateOf("") }
    var editingPageId by remember { mutableStateOf<Long?>(null) }
    var editingCode by remember { mutableStateOf("") }
    var editingTitle by remember { mutableStateOf("") }
    var sectionDialog by remember { mutableStateOf(false) }
    var sectionEditing by remember { mutableStateOf<bi.bss.mobile.core.network.model.SectionReponse?>(null) }
    var sectionCode by remember { mutableStateOf("") }
    var sectionTitle by remember { mutableStateOf("") }
    var sectionContent by remember { mutableStateOf("") }
    var cardDialog by remember { mutableStateOf<Long?>(null) }
    var cardEditing by remember { mutableStateOf<bi.bss.mobile.core.network.model.CarteReponse?>(null) }
    var cardTitle by remember { mutableStateOf("") }
    var cardDesc by remember { mutableStateOf("") }
    var cardLink by remember { mutableStateOf("") }
    var mediaTypeId by remember { mutableStateOf<Long?>(null) }
    var mediaCaption by remember { mutableStateOf("") }
    val context = LocalContext.current
    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val typeId = mediaTypeId
        if (uri != null && typeId != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val fileName = context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            } ?: "image"
            val bytes = runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
            if (bytes != null) viewModel.uploadMedia(typeId, fileName, mime, bytes, mediaCaption)
        }
    }

    editingPageId?.let { pageId ->
        AlertDialog(
            onDismissRequest = { editingPageId = null },
            title = { Text(stringResource(R.string.cms_page_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BssTextField(editingCode, { editingCode = it }, stringResource(R.string.cms_page_code))
                    BssTextField(editingTitle, { editingTitle = it }, stringResource(R.string.cms_page_title))
                }
            },
            confirmButton = {
                TextButton(
                    enabled = editingCode.isNotBlank() && editingTitle.isNotBlank(),
                    onClick = { viewModel.updatePage(pageId, editingCode.trim(), editingTitle.trim()); editingPageId = null }
                ) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { editingPageId = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text(stringResource(R.string.cms_new_page)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BssTextField(newCode, { newCode = it }, stringResource(R.string.cms_page_code))
                    BssTextField(newTitle, { newTitle = it }, stringResource(R.string.cms_page_title))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createPage(newCode, newTitle)
                    newCode = ""; newTitle = ""; showCreate = false
                }, enabled = newCode.isNotBlank() && newTitle.isNotBlank()) { Text(stringResource(R.string.action_submit)) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    sectionDialog.takeIf { it }?.let {
        val pageId = state.preview?.page?.id ?: 0L
        AlertDialog(
            onDismissRequest = { sectionDialog = false },
            title = { Text(stringResource(if (sectionEditing == null) R.string.cms_add_section else R.string.cms_page_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BssTextField(sectionCode, { sectionCode = it }, stringResource(R.string.cms_page_code))
                    BssTextField(sectionTitle, { sectionTitle = it }, stringResource(R.string.cms_page_title))
                    BssTextField(sectionContent, { sectionContent = it }, stringResource(R.string.field_description), singleLine = false)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (pageId > 0) {
                        val existing = sectionEditing
                        if (existing == null) viewModel.addSection(pageId, sectionCode, sectionTitle, sectionContent)
                        else viewModel.updateSection(existing, pageId, existing.estVisible != false, existing.ordreAffichage ?: 0, sectionCode, sectionTitle, sectionContent)
                    }
                    sectionEditing = null
                    sectionCode = ""; sectionTitle = ""; sectionContent = ""; sectionDialog = false
                }, enabled = sectionTitle.isNotBlank()) { Text(stringResource(R.string.action_submit)) }
            },
            dismissButton = { TextButton(onClick = { sectionDialog = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    cardDialog?.let { sectionId ->
        val pageId = state.preview?.page?.id ?: 0L
        AlertDialog(
            onDismissRequest = { cardDialog = null },
            title = { Text(stringResource(if (cardEditing == null) R.string.cms_add_card else R.string.cms_page_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BssTextField(cardTitle, { cardTitle = it }, stringResource(R.string.cms_page_title))
                    BssTextField(cardDesc, { cardDesc = it }, stringResource(R.string.field_description), singleLine = false)
                    BssTextField(cardLink, { cardLink = it }, stringResource(R.string.cms_card_link))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val existing = cardEditing
                    if (existing == null) viewModel.addCard(sectionId, cardTitle, cardDesc, cardLink, pageId)
                    else viewModel.updateCard(existing, cardTitle, cardDesc, cardLink, pageId)
                    cardEditing = null
                    cardTitle = ""; cardDesc = ""; cardLink = ""; cardDialog = null
                }, enabled = cardTitle.isNotBlank()) { Text(stringResource(R.string.action_submit)) }
            },
            dismissButton = { TextButton(onClick = { cardDialog = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.cms_title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.cms_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = viewModel::clearMessage) { Text(stringResource(R.string.action_confirm)) } }
        BssPrimaryButton(text = stringResource(R.string.cms_new_page), onClick = { showCreate = true })
        Text("Médias de la page d'accueil", style = MaterialTheme.typography.titleMedium)
        BssPicker(
            stringResource(R.string.account_document_type),
            state.documentTypes.mapNotNull { it.id?.let { id -> id to (it.libelle ?: it.code ?: id.toString()) } },
            mediaTypeId
        ) { mediaTypeId = it }
        BssTextField(mediaCaption, { mediaCaption = it }, "Légende (facultative)")
        BssPrimaryButton(
            text = "Téléverser une image",
            enabled = mediaTypeId != null && !state.busy,
            loading = state.busy,
            onClick = { mediaPicker.launch("image/*") }
        )
        state.media.forEach { media -> Text("Document #${media.documentId ?: "-"} · ${media.legende.orEmpty()}") }
        state.preview?.let { detail -> CmsPreview(detail, state.versions, viewModel, onAddSection = { sectionDialog = true }, onAddCard = { cardDialog = it }, onEditCard = { card, sectionId ->
            cardEditing = card
            cardTitle = card.titre.orEmpty()
            cardDesc = card.description.orEmpty()
            cardLink = card.lien.orEmpty()
            cardDialog = sectionId
        }, onEditSection = { section ->
            sectionEditing = section
            sectionCode = section.code.orEmpty()
            sectionTitle = section.titre.orEmpty()
            sectionContent = section.contenu.orEmpty()
            sectionDialog = true
        }) }
        BssUiState(state = state.pages, onRetry = viewModel::load) { pages ->
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(pages, key = { it.id }) { page ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${page.code ?: ""} — ${page.title ?: "-"}", style = MaterialTheme.typography.titleSmall)
                            val tone = when (page.status) {
                                "PUBLIE" -> StatusTone.SUCCESS
                                "BROUILLON" -> StatusTone.WARNING
                                "ARCHIVE" -> StatusTone.NEUTRAL
                                else -> StatusTone.INFO
                            }
                            BssStatusBadge(page.status ?: "BROUILLON", tone)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { viewModel.openPage(page.id) }) { Text(stringResource(R.string.cms_preview)) }
                                TextButton(onClick = {
                                    editingPageId = page.id
                                    editingCode = page.code.orEmpty()
                                    editingTitle = page.title.orEmpty()
                                }) { Text(stringResource(R.string.action_edit)) }
                                CmsStatus.entries.forEach { status ->
                                    TextButton(
                                        onClick = { viewModel.changeStatus(page.id, status) },
                                        enabled = page.status != status.apiValue
                                    ) { Text(status.apiValue) }
                                }
                                TextButton(onClick = { viewModel.deletePage(page.id) }) { Text(stringResource(R.string.action_delete)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CmsPreview(
    detail: bi.bss.mobile.core.network.model.PageDetailReponse,
    versions: List<bi.bss.mobile.core.network.model.VersionReponse>,
    viewModel: CmsViewModel,
    onAddSection: () -> Unit,
    onAddCard: (Long) -> Unit,
    onEditCard: (bi.bss.mobile.core.network.model.CarteReponse, Long) -> Unit,
    onEditSection: (bi.bss.mobile.core.network.model.SectionReponse) -> Unit
) {
    val page = detail.page
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.cms_preview), style = MaterialTheme.typography.titleMedium)
            Text("${page?.code ?: ""} — ${page?.titre ?: ""}", style = MaterialTheme.typography.titleSmall)
            TextButton(onClick = viewModel::closePreview) { Text(stringResource(R.string.action_close)) }
            Text(stringResource(R.string.cms_sections), style = MaterialTheme.typography.titleSmall)
            detail.sections.orEmpty().forEachIndexed { index, s ->
                val section = s.section ?: return@forEachIndexed
                Column(Modifier.padding(vertical = 4.dp)) {
                    Text("${section.code ?: ""} · ${section.titre ?: "-"}", style = MaterialTheme.typography.bodyMedium)
                    Text(if (section.estVisible == false) "Masquée" else "Visible", style = MaterialTheme.typography.labelSmall)
                    section.contenu?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 4) }
                    s.cartes.orEmpty().forEach { card ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(card.titre.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                                card.description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                            }
                            TextButton(onClick = { onEditCard(card, section.id ?: 0L) }) { Text(stringResource(R.string.action_edit)) }
                            TextButton(onClick = { card.id?.let { id -> viewModel.deleteCard(id, page?.id ?: 0L) } }) { Text(stringResource(R.string.action_delete)) }
                        }
                    }
                    Row {
                        TextButton(onClick = { section.id?.let(onAddCard) }) { Text(stringResource(R.string.cms_add_card)) }
                        TextButton(onClick = { onEditSection(section) }) { Text(stringResource(R.string.action_edit)) }
                        TextButton(onClick = {
                            page?.id?.let { id -> viewModel.updateSection(section, id, section.estVisible == false, section.ordreAffichage ?: index) }
                        }) { Text(if (section.estVisible == false) "Afficher" else "Masquer") }
                        TextButton(onClick = {
                            page?.id?.let { id -> viewModel.updateSection(section, id, section.estVisible != false, (section.ordreAffichage ?: index) - 1) }
                        }) { Text("↑") }
                        TextButton(onClick = {
                            page?.id?.let { id -> viewModel.updateSection(section, id, section.estVisible != false, (section.ordreAffichage ?: index) + 1) }
                        }) { Text("↓") }
                        TextButton(onClick = { section.id?.let { viewModel.deleteSection(it, page?.id ?: 0L) } }) {
                            Text(stringResource(R.string.action_delete))
                        }
                    }
                }
            }
            TextButton(onClick = onAddSection) { Text(stringResource(R.string.cms_add_section)) }
            Text(stringResource(R.string.cms_versions), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.cms_restore_notice), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            versions.forEach { v ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("v${v.numero ?: "-"} · ${v.statut?.name ?: "-"} · ${v.dateCreation ?: ""}", style = MaterialTheme.typography.bodySmall)
                    Text(v.creePar?.let { " · utilisateur $it" }.orEmpty(), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
