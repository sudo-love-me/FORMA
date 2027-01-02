package org.forma.app

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.RadioButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun BackupRestorePanel(
    documents: List<RecentDocument>,
    starredUris: Set<String>,
    collections: List<FormaCollection>,
    onOpenFiles: () -> Unit,
    onRestoreCompleted: (List<RestoredDocument>, List<RestoredCollection>) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val motionEnabled = rememberFormaMotionEnabled()
    val defaultOutputDirectory = LocalFormaDefaultOutputDirectory.current
    val requestDefaultOutputDirectory = LocalFormaRequestDefaultOutputDirectory.current
    val scope = rememberCoroutineScope()
    var dialogAction by remember { mutableStateOf<String?>(null) }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmationVisible by remember { mutableStateOf(false) }
    var pendingPassword by remember { mutableStateOf<CharArray?>(null) }
    var pendingBackupEncrypted by remember { mutableStateOf(true) }
    var encryptedBackup by remember { mutableStateOf(true) }
    var unencryptedAcknowledged by remember { mutableStateOf(false) }
    var restoreSource by remember { mutableStateOf<Uri?>(null) }
    var busy by remember { mutableStateOf(false) }
    val uniqueFileReferenceCount = (documents.map { it.uri } + collections.flatMap { it.documentUris }).distinct().size

    val createBackup = rememberLauncherForActivityResult(
        FormaCreateDocumentContract()
    ) { destination ->
        val secret = pendingPassword
        pendingPassword = null
        if (destination == null || (pendingBackupEncrypted && secret == null)) {
            secret?.fill('\u0000')
            Toast.makeText(context, "Backup cancelled. Your original files were not changed.", Toast.LENGTH_LONG).show()
        } else {
            busy = true
            scope.launch {
                try {
                    val backupDocumentsByUri = linkedMapOf<String, RecentDocument>()
                    documents.forEach { document ->
                        backupDocumentsByUri[document.uri] = document
                    }
                    collections.forEach { collection ->
                        collection.documentNames.forEach { (uri, displayName) ->
                            if (uri !in backupDocumentsByUri && RecentDocumentStore.hasReadAccess(context, uri)) {
                                backupDocumentsByUri[uri] = RecentDocument(uri, displayName)
                            }
                        }
                    }
                    val items = backupDocumentsByUri.values.map { document ->
                        BackupDocument(
                            uri = document.uri,
                            displayName = document.displayName,
                            mimeType = context.contentResolver.getType(Uri.parse(document.uri))
                                ?: "application/octet-stream",
                            starred = document.uri in starredUris
                        )
                    }
                    val result = withContext(Dispatchers.IO) {
                        FormaBackupRestore.createBackup(
                            context,
                            items,
                            destination,
                            secret,
                            collections.map { collection ->
                                BackupCollection(
                                    name = collection.name,
                                    icon = collection.icon,
                                    documentUris = collection.documentUris
                                )
                            }
                        )
                    }
                    Toast.makeText(
                        context,
                        "${if (pendingBackupEncrypted) "Encrypted" else "Unencrypted"} backup created: ${result.backedUp} files and ${collections.size} collections, ${result.bytes / 1_048_576} MB.",
                        Toast.LENGTH_LONG
                    ).show()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    logFormaFileFailure("FormaBackup", "Backup operation", failure)
                    secret?.fill('\u0000')
                    Toast.makeText(
                        context,
                        safeFormaFileError(failure, "FORMA could not create the backup."),
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    secret?.fill('\u0000')
                    busy = false
                }
            }
        }
    }

    val chooseDestination = rememberLauncherForActivityResult(
        FormaOpenDocumentTreeContract()
    ) { destination ->
        val source = restoreSource
        val secret = pendingPassword
        restoreSource = null
        pendingPassword = null
        if (source == null || destination == null) {
            secret?.fill('\u0000')
            Toast.makeText(context, "Restore cancelled. No files were changed.", Toast.LENGTH_LONG).show()
        } else {
            busy = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.takePersistableUriPermission(
                            destination,
                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        )
                    }
                    val result = withContext(Dispatchers.IO) {
                        FormaBackupRestore.restoreBackup(context, source, destination, secret)
                    }
                    if (result.restoredDocuments.isNotEmpty() || result.restoredCollections.isNotEmpty()) {
                        onRestoreCompleted(result.restoredDocuments, result.restoredCollections)
                    }
                    val message = if (result.failedNames.isEmpty()) {
                        "Restored ${result.restored} files and ${result.restoredCollections.size} collections."
                    } else {
                        "Restored ${result.restored} files and ${result.restoredCollections.size} collections; failed ${result.failedNames.size} files. Check the destination for completed files."
                    }
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    logFormaFileFailure("FormaBackup", "Backup operation", failure)
                    secret?.fill('\u0000')
                    Toast.makeText(
                        context,
                        safeFormaFileError(failure, "The backup could not be restored. Check the destination folder before retrying."),
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    secret?.fill('\u0000')
                    withContext(NonCancellable + Dispatchers.IO) {
                        try {
                            SafTreeStore.releaseTreeGrantIfUnused(
                                context.applicationContext,
                                destination
                            )
                        } catch (_: Exception) {
                            // Retain any grant whose remaining references cannot be verified.
                        }
                    }
                    busy = false
                }
            }
        }
    }

    val chooseBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { source ->
        if (source == null) {
            Toast.makeText(context, "Restore cancelled. No files were changed.", Toast.LENGTH_SHORT).show()
        } else {
            busy = true
            scope.launch {
                try {
                    val mode = withContext(Dispatchers.IO) {
                        FormaBackupRestore.inspectBackupEncryption(context, source)
                    }
                    restoreSource = source
                    password = ""
                    confirmation = ""
                    passwordVisible = false
                    confirmationVisible = false
                    unencryptedAcknowledged = false
                    dialogAction = if (mode == BackupEncryptionMode.ENCRYPTED) "restore" else "restore_unencrypted"
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    logFormaFileFailure("FormaBackup", "Backup identification", failure)
                    Toast.makeText(context, safeFormaFileError(failure, "FORMA could not identify this backup."), Toast.LENGTH_LONG).show()
                } finally {
                    busy = false
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Back up the actual contents of files in Your Document Library together with your Collections and their organization. Choose whether to protect the backup with a password. Both formats can be restored on another device.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            "${uniqueFileReferenceCount} unique file references and ${collections.size} collections are available for backup. Files outside Your Document Library and Collections are not scanned. Keep the password somewhere safe; FORMA cannot recover it.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (documents.isEmpty() && collections.isEmpty()) {
            Text(
                "Your Document Library and Collections are empty. Add a file or create a collection before making a backup.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onOpenFiles, modifier = Modifier.fillMaxWidth()) {
                Text("Open FORMA Files")
            }
        } else if (documents.isEmpty()) {
            Text(
                "No files are in the recent list. Accessible files referenced by Collections will also be included; empty Collections are preserved.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Button(
            onClick = {
                dialogAction = "backup"
                password = ""
                confirmation = ""
                passwordVisible = false
                confirmationVisible = false
            },
            enabled = !busy && (documents.isNotEmpty() || collections.isNotEmpty()),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Create backup") }
        TextButton(
            onClick = {
                pendingPassword?.fill('\u0000')
                pendingPassword = null
                password = ""
                confirmation = ""
                unencryptedAcknowledged = false
                chooseBackup.launch(arrayOf("application/vnd.forma.backup", "application/octet-stream", "*/*"))
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Restore from backup") }
        androidx.compose.animation.AnimatedVisibility(
            visible = busy,
            enter = if (motionEnabled) {
                androidx.compose.animation.fadeIn(
                    androidx.compose.animation.core.tween(FormaMotionPolicy.SHORT_DURATION_MS)
                )
            } else {
                androidx.compose.animation.EnterTransition.None
            },
            exit = if (motionEnabled) {
                androidx.compose.animation.fadeOut(
                    androidx.compose.animation.core.tween(FormaMotionPolicy.MICRO_DURATION_MS)
                )
            } else {
                androidx.compose.animation.ExitTransition.None
            }
        ) {
            Text("Processing backup securely…", color = MaterialTheme.colorScheme.primary)
        }
        Text(
            "Restore verifies encrypted archive authentication or the unencrypted archive checksum, plus the manifest, file sizes and SHA-256 hashes, before creating files in the folder you select. It does not delete existing files. Unencrypted backups can be read by anyone who obtains the archive. The selected storage provider may sync the backup.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (dialogAction != null) {
        val isBackup = dialogAction == "backup"
        val isUnencryptedRestore = dialogAction == "restore_unencrypted"
        val needsPassword = (isBackup && encryptedBackup) || dialogAction == "restore"
        AlertDialog(
            onDismissRequest = {
                dialogAction = null
                restoreSource = null
                pendingPassword?.fill('\u0000')
                pendingPassword = null
                password = ""
                confirmation = ""
                passwordVisible = false
                confirmationVisible = false
                unencryptedAcknowledged = false
            },
            title = {
                Text(
                    when {
                        isBackup -> "Create backup"
                        isUnencryptedRestore -> "Restore unencrypted backup"
                        else -> "Unlock encrypted backup"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isBackup) {
                        Text("Choose how this backup should be stored.")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = encryptedBackup, onClick = {
                                encryptedBackup = true
                                unencryptedAcknowledged = false
                            })
                            Column {
                                Text("Encrypted (recommended)", style = MaterialTheme.typography.bodyMedium)
                                Text("Requires your password to restore. FORMA cannot recover a forgotten password.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = !encryptedBackup, onClick = {
                                encryptedBackup = false
                                password = ""
                                confirmation = ""
                                passwordVisible = false
                                confirmationVisible = false
                                unencryptedAcknowledged = false
                            })
                            Column {
                                Text("Unencrypted", style = MaterialTheme.typography.bodyMedium)
                                Text("No password needed to restore. Anyone who obtains this file may read or modify its contents. Its checksum detects accidental corruption, not deliberate tampering.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else if (isUnencryptedRestore) {
                        Text("This backup is not encrypted. Anyone who obtains it may read or modify its contents. Its checksum detects accidental corruption, not deliberate tampering. Continue only if you trust this file.")
                    } else {
                        Text("Enter the password used when this encrypted FORMA backup was created.")
                    }

                    if (needsPassword) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it.take(128) },
                            label = { Text("Backup password") },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Text(if (passwordVisible) "Hide" else "Show")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (isBackup && password.length in 1 until 12) {
                            Text("Use at least 12 characters.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (isBackup && encryptedBackup) {
                        OutlinedTextField(
                            value = confirmation,
                            onValueChange = { confirmation = it.take(128) },
                            label = { Text("Confirm password") },
                            singleLine = true,
                            visualTransformation = if (confirmationVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                TextButton(onClick = { confirmationVisible = !confirmationVisible }) {
                                    Text(if (confirmationVisible) "Hide" else "Show")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (confirmation.isNotEmpty() && password != confirmation) {
                            Text("The passwords do not match.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        } else if (password.length >= 12 && confirmation.isEmpty()) {
                            Text("Re-enter the same password to confirm it.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if ((isBackup && !encryptedBackup) || isUnencryptedRestore) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = unencryptedAcknowledged, onCheckedChange = { unencryptedAcknowledged = it })
                            Text(
                                if (isBackup) "I understand this backup will not be encrypted."
                                else "I understand this backup is not encrypted.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                val canContinue = when {
                    isBackup && encryptedBackup -> password.length >= 12 && password.length <= 128 && password == confirmation
                    isBackup -> unencryptedAcknowledged
                    isUnencryptedRestore -> unencryptedAcknowledged
                    else -> password.length >= 12 && password.length <= 128
                }
                TextButton(
                    enabled = canContinue && !busy,
                    onClick = {
                        pendingPassword?.fill('\u0000')
                        pendingPassword = when {
                            isBackup && encryptedBackup -> password.toCharArray()
                            dialogAction == "restore" -> password.toCharArray()
                            else -> null
                        }
                        if (isBackup) {
                            pendingBackupEncrypted = encryptedBackup
                            launchFormaCreateDocument(createBackup, FormaCreateDocumentRequest("application/vnd.forma.backup", "FORMA-backup.forma", defaultOutputDirectory), defaultOutputDirectory, requestDefaultOutputDirectory)
                        } else {
                            chooseDestination.launch(defaultOutputDirectory)
                        }
                        password = ""
                        confirmation = ""
                        passwordVisible = false
                        confirmationVisible = false
                        unencryptedAcknowledged = false
                        dialogAction = null
                    }
                ) {
                    Text(if (isBackup) "Choose backup location" else "Choose restore folder")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    dialogAction = null
                    restoreSource = null
                    pendingPassword?.fill('\u0000')
                    pendingPassword = null
                    password = ""
                    confirmation = ""
                    passwordVisible = false
                    confirmationVisible = false
                    unencryptedAcknowledged = false
                }) { Text("Cancel") }
            }
        )
    }
}
