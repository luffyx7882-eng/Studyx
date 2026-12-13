package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AcademicCatalog
import com.example.data.model.PdfDocument
import com.example.data.model.StudyNote
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.state.StudyViewModel
import com.example.ui.theme.ErrorRose
import kotlinx.coroutines.delay

@Composable
fun NotesAndPdfTab(viewModel: StudyViewModel) {
    val context = LocalContext.current
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val pdfDocs by viewModel.pdfDocs.collectAsStateWithLifecycle()

    var showPdfMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var subjectFilter by remember { mutableStateOf("All") }
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }
    var previewingPdf by remember { mutableStateOf<PdfDocument?>(null) }
    var pendingPdfMeta by remember { mutableStateOf<Triple<Uri, String, Pair<Long, Long>>?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Some providers don't support persistable permissions; still inspect metadata
            }
            var displayName = "Study_Document.pdf"
            var sizeBytes = 0L
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                    if (sizeIdx >= 0) sizeBytes = cursor.getLong(sizeIdx)
                }
            }
            var pageCount = 0L
            try {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        pageCount = renderer.pageCount.toLong()
                    }
                }
            } catch (_: Exception) {
            }
            pendingPdfMeta = Triple(uri, displayName.removeSuffix(".pdf"), pageCount to sizeBytes)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showPdfMode,
                onClick = { showPdfMode = false },
                label = { Text("Personal Notes (${notes.size})") },
                modifier = Modifier.testTag("notes_mode_chip")
            )
            FilterChip(
                selected = showPdfMode,
                onClick = { showPdfMode = true },
                label = { Text("PDF Library (${pdfDocs.size})") },
                modifier = Modifier.testTag("pdf_mode_chip")
            )
        }

        if (!showPdfMode) {
            val subjects = listOf("All") + AcademicCatalog.allSubjects.take(6)
            val filteredNotes = remember(notes, searchQuery, subjectFilter) {
                notes.filter { n ->
                    (subjectFilter == "All" || n.subject == subjectFilter) &&
                        (searchQuery.isBlank() ||
                            n.title.contains(searchQuery, ignoreCase = true) ||
                            n.content.contains(searchQuery, ignoreCase = true) ||
                            n.chapterName.contains(searchQuery, ignoreCase = true))
                }.sortedByDescending { it.pinned }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SectionHeader(
                        title = "Personal Study Notes",
                        subtitle = "Auto-saved to your private cloud notebook",
                        actionLabel = "+ New Note",
                        onActionClick = {
                            editingNote = StudyNote(subject = "Physics", chapterName = "General")
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search notes...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(subjects) { s ->
                            FilterChip(selected = subjectFilter == s, onClick = { subjectFilter = s }, label = { Text(s) })
                        }
                    }
                }

                if (filteredNotes.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.AutoMirrored.Filled.NoteAdd,
                            title = "No Study Notes Yet",
                            message = "Create subject and chapter-organized notes with automatic saving and pinning.",
                            actionLabel = "Create Note",
                            onAction = { editingNote = StudyNote(subject = "Physics", chapterName = "General") }
                        )
                    }
                } else {
                    items(filteredNotes, key = { it.id }) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { editingNote = note },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(note.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${note.subject} • ${note.chapterName}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            viewModel.saveNote(note.copy(pinned = !note.pinned))
                                        }) {
                                            Icon(
                                                Icons.Filled.PushPin,
                                                contentDescription = "Pin note",
                                                tint = if (note.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { viewModel.deleteNote(note.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete note", tint = ErrorRose)
                                        }
                                    }
                                }
                                if (note.content.isNotBlank()) {
                                    Text(
                                        note.content,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 3
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeader(
                        title = "PDF Study Library",
                        subtitle = "Zero-permission device PDF picker with built-in page viewer"
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_pdf_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Import PDF from Device")
                    }
                }

                if (pdfDocs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.PictureAsPdf,
                            title = "No PDFs Imported Yet",
                            message = "Add NCERT chapters, formula PDFs, or sample papers from your device and preview them right inside StudyX."
                        )
                    }
                } else {
                    items(pdfDocs, key = { it.id }) { doc ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { previewingPdf = doc },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        Icons.Filled.PictureAsPdf,
                                        contentDescription = "PDF",
                                        tint = ErrorRose,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(doc.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${doc.subject} • ${doc.chapterName} • ${doc.pageCount} pages",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { viewModel.deletePdfDocument(doc.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete PDF", tint = ErrorRose)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Note Editor Dialog with Auto-Save debounce
    editingNote?.let { initialNote ->
        var noteId by remember(initialNote) { mutableStateOf(initialNote.id) }
        var title by remember(initialNote) { mutableStateOf(initialNote.title) }
        var content by remember(initialNote) { mutableStateOf(initialNote.content) }
        var subject by remember(initialNote) { mutableStateOf(initialNote.subject) }
        var chapter by remember(initialNote) { mutableStateOf(initialNote.chapterName) }
        var pinned by remember(initialNote) { mutableStateOf(initialNote.pinned) }
        var autoSaveStatus by remember { mutableStateOf("") }

        // Debounced auto-save for existing notes or titled new notes
        LaunchedEffect(title, content, subject, chapter, pinned) {
            if (title.isBlank()) return@LaunchedEffect
            delay(1200L)
            autoSaveStatus = "Saving..."
            viewModel.saveNote(
                StudyNote(
                    id = noteId,
                    title = title,
                    content = content,
                    subject = subject,
                    chapterName = chapter,
                    pinned = pinned
                )
            ) { savedId ->
                noteId = savedId
                autoSaveStatus = "Auto-saved"
            }
        }

        AlertDialog(
            onDismissRequest = { editingNote = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (noteId.isBlank()) "New Note" else "Edit Note")
                    if (autoSaveStatus.isNotBlank()) {
                        Text(
                            autoSaveStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AcademicCatalog.allSubjects.take(6)) { s ->
                            FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
                        }
                    }
                    OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter") }, singleLine = true)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Note Title") }, singleLine = true)
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Content") }, minLines = 5)
                    FilterChip(selected = pinned, onClick = { pinned = !pinned }, label = { Text("Pin Important Note") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        viewModel.saveNote(
                            StudyNote(
                                id = noteId,
                                title = title,
                                content = content,
                                subject = subject,
                                chapterName = chapter,
                                pinned = pinned
                            )
                        )
                    }
                    editingNote = null
                }) { Text("Done") }
            },
            dismissButton = { TextButton(onClick = { editingNote = null }) { Text("Close") } }
        )
    }

    // PDF Import Metadata Dialog
    pendingPdfMeta?.let { (uri, defaultTitle, metricsPair) ->
        var title by remember(uri) { mutableStateOf(defaultTitle) }
        var subject by remember { mutableStateOf("Physics") }
        var chapter by remember { mutableStateOf("General Reference") }

        AlertDialog(
            onDismissRequest = { pendingPdfMeta = null },
            title = { Text("Organize Imported PDF") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Document Title") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AcademicCatalog.allSubjects.take(6)) { s ->
                            FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
                        }
                    }
                    OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter") }, singleLine = true)
                    Text(
                        "Pages: ${metricsPair.first} • Size: ${metricsPair.second / 1024} KB",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addPdfDocument(
                        PdfDocument(
                            title = title.ifBlank { "Study Document" },
                            subject = subject,
                            chapterName = chapter,
                            uriString = uri.toString(),
                            pageCount = metricsPair.first,
                            sizeBytes = metricsPair.second
                        )
                    )
                    pendingPdfMeta = null
                }) { Text("Save PDF") }
            },
            dismissButton = { OutlinedButton(onClick = { pendingPdfMeta = null }) { Text("Cancel") } }
        )
    }

    // Built-in Native PdfRenderer Preview Dialog
    previewingPdf?.let { doc ->
        PdfPreviewDialog(
            doc = doc,
            onDismiss = { previewingPdf = null }
        )
    }
}

@Composable
private fun PdfPreviewDialog(
    doc: PdfDocument,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var pageIndex by remember { mutableIntStateOf(0) }
    var totalPages by remember { mutableIntStateOf(0) }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var renderError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(doc.uriString, pageIndex) {
        var pfd = try {
            context.contentResolver.openFileDescriptor(Uri.parse(doc.uriString), "r")
        } catch (e: Exception) {
            renderError = "Unable to access this PDF URI (${e.localizedMessage ?: "permission expired"})."
            null
        }
        var renderer: PdfRenderer? = null
        try {
            if (pfd != null) {
                renderer = PdfRenderer(pfd)
                totalPages = renderer.pageCount
                if (totalPages > 0) {
                    val safeIdx = pageIndex.coerceIn(0, totalPages - 1)
                    renderer.openPage(safeIdx).use { page ->
                        val bmp = Bitmap.createBitmap(
                            (page.width * 2).coerceAtMost(1400),
                            (page.height * 2).coerceAtMost(1900),
                            Bitmap.Config.ARGB_8888
                        )
                        bmp.eraseColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        renderedBitmap = bmp
                        renderError = null
                    }
                }
            }
        } catch (e: Exception) {
            renderError = "Failed to render PDF page: ${e.localizedMessage ?: "Unsupported file"}"
        }
        onDispose {
            try {
                renderer?.close()
            } catch (_: Exception) {
            }
            try {
                pfd?.close()
            } catch (_: Exception) {
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(doc.title, maxLines = 1) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (renderError != null) {
                    Text(renderError!!, style = MaterialTheme.typography.bodySmall, color = ErrorRose)
                } else if (renderedBitmap != null) {
                    Image(
                        bitmap = renderedBitmap!!.asImageBitmap(),
                        contentDescription = "PDF page preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                    )
                } else {
                    Text("Loading PDF page...", style = MaterialTheme.typography.bodySmall)
                }
                if (totalPages > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (pageIndex > 0) pageIndex-- }, enabled = pageIndex > 0) {
                            Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous page")
                        }
                        Text("Page ${pageIndex + 1} / $totalPages", fontWeight = FontWeight.Medium)
                        IconButton(onClick = { if (pageIndex < totalPages - 1) pageIndex++ }, enabled = pageIndex < totalPages - 1) {
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Next page")
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
