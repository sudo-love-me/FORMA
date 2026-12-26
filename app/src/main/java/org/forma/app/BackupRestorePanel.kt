package org.forma.app

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun BackupRestorePanel(
    documents: List<RecentDocument>,
    starredUris: Set<String>,
    onOpenFiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var dialogAction by remember { mutableStateOf<String?>(null) }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmationVisible by remember { mutableStateOf(false) }
    var pendingPassword by remember { mutableStateOf<CharArray?>(null) }
    var restoreSource by remember { mutableStateOf<Uri?>(null) }
    var busy by remember { mutableStateOf(false) }

    val createBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.forma.backup")
    ) { destination ->
        val secret = pendingPassword
        pendingPassword = null
        if (destination == null || secret == null) {
            secret?.fill('\u0000')
            Toast.makeText(context, "Backup cancelled. Your original files were not changed.", Toast.LENGTH_LONG).show()
        } else {
            busy = true
            scope.launch {
                try {
                    val items = documents.map { document ->
                        BackupDocument(
                            uri = document.uri,
                            displayName = document.displayName,
                            mimeType = context.contentResolver.getType(Uri.parse(document.uri))
                                ?: "application/octet-stream",
                            starred = document.uri in starredUris
                        )
                    }
                    val result = withContext(Dispatchers.IO) {
                        FormaBackupRestore.createBackup(context, items, destination, secret)
                    }
                    Toast.makeText(
                        context,
                        "Encrypted backup created: ${result.backedUp} files, ${result.bytes / 1_048_576} MB.",
                        Toast.LENGTH_LONG
                    ).show()
                } catch (failure: Exception) {
                    secret.fill('\u0000')
                    Toast.makeText(
                        context,
                        failure.message ?: "FORMA could not create the backup.",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    secret.fill('\u0000')
                    busy = false
                }
            }
        }
    }

    val chooseDestination = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { destination ->
        val source = restoreSource
        val secret = pendingPassword
        restoreSource = null
        pendingPassword = null
        if (source == null || destination == null || secret == null) {
            secret?.fill('\u0000')
            Toast.makeText(context, "Restore cancelled. No files were changed.", Toast.LENGTH_LONG).show()
        } else {
            busy = true
            scope.launch {
                try {
                    val result = withContext(Dispatchers.IO) {
                        FormaBackupRestore.restoreBackup(context, source, destination, secret)
                    }
                    val message = if (result.failedNames.isEmpty()) {
                        "Restored ${result.restored} files."
                    } else {
                        "Restored ${result.restored}; failed ${result.failedNames.size}. Check the destination for completed files."
                    }
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                } catch (failure: Exception) {
                    secret.fill('\u0000')
                    Toast.makeText(
                        context,
                        failure.message ?: "The backup could not be restored. Check the destination folder before retrying.",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    secret.fill('\u0000')
                    busy = false
                }
            }
        }
    }

    val chooseBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { source ->
        if (source == null) {
            pendingPassword?.fill('\u0000')
            pendingPassword = null
            Toast.makeText(context, "Restore cancelled. No files were changed.", Toast.LENGTH_SHORT).show()
        } else {
            restoreSource = source
            chooseDestination.launch(null)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Back up the actual contents of files in your FORMA library. The archive is encrypted with a password you choose and can be restored on another device.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            "${documents.size} accessible library files are currently available to back up. Files outside this library are not scanned. Keep the password somewhere safe; FORMA cannot recover it.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (documents.isEmpty()) {
            Text(
                "The backup button is unavailable because your FORMA library is empty. Import at least one file into Files first. Items merely viewed in Device storage are not included until imported.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onOpenFiles, modifier = Modifier.fillMaxWidth()) {
                Text("Open Files to import documents")
            }
        }
        Button(
            onClick = {
                dialogAction = "backup"
                password = ""
                confirmation = ""
                passwordVisible = false
                confirmationVisible = false
            },
            enabled = !busy && documents.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Create encrypted backup") }
        TextButton(
            onClick = {
                dialogAction = "restore"
                password = ""
                confirmation = ""
                passwordVisible = false
                confirmationVisible = false
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Restore from backup") }
        if (busy) {
            Text("Processing backup securely…", color = MaterialTheme.colorScheme.primary)
        }
        Text(
            "Restore verifies the archive's authentication tag, manifest, file sizes and SHA-256 hashes before creating files in the folder you select. It does not delete existing files. If the storage provider fails midway, completed files remain in the destination and failures are reported. Backup archives are encrypted before the selected storage provider receives them; that provider may sync the encrypted archive.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (dialogAction != null) {
        val isBackup = dialogAction == "backup"
        AlertDialog(
            onDismissRequest = {
                dialogAction = null
                password = ""
                confirmation = ""
                passwordVisible = false
                confirmationVisible = false
            },
            title = { Text(if (isBackup) "Protect your backup" else "Unlock backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isBackup) "Choose a password of at least 12 characters. You will need this exact password to restore the archive."
                        else "Enter the password used when this FORMA backup was created."
                    )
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
                        Text("Use at least 12 characters. The location button becomes available when the password is valid and both entries match.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (isBackup) {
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
                }
            },
            confirmButton = {
                TextButton(
                    enabled = password.length >= 12 &&
                        (!isBackup || password == confirmation),
                    onClick = {
                        pendingPassword?.fill('\u0000')
                        pendingPassword = password.toCharArray()
                        password = ""
                        confirmation = ""
                        passwordVisible = false
                        confirmationVisible = false
                        dialogAction = null
                        if (isBackup) {
                            createBackup.launch("FORMA-backup.forma")
                        } else {
                            chooseBackup.launch(arrayOf("application/vnd.forma.backup", "application/octet-stream", "*/*"))
                        }
                    }
                ) { Text(if (isBackup) "Choose backup location" else "Choose backup file") }
            },
            dismissButton = {
                TextButton(onClick = {
                    dialogAction = null
                    password = ""
                    confirmation = ""
                    passwordVisible = false
                    confirmationVisible = false
                }) { Text("Cancel") }
            }
        )
    }
}
