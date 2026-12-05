package io.github.aapunain.neetrevision.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import io.github.aapunain.neetrevision.presentation.ConnectState
import io.github.aapunain.neetrevision.ui.theme.NeetCodeColors

private const val CREATE_TOKEN_URL = "https://github.com/settings/personal-access-tokens/new"

@Composable
fun ConfirmNewRevisionDialog(
    nextNumber: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start Revision $nextNumber?") },
        text = {
            Text(
                "Every question will be reset to not done for the new revision. " +
                    "The current revision is kept as read-only history, but you can no longer change it.",
            )
        },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = NeetCodeColors.Hard)) {
                Text("Reset and start")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun ConnectDialog(
    state: ConnectState.Open,
    onConnect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val token = rememberTextFieldState()
    val uriHandler = LocalUriHandler.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Connect GitHub to save progress") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Progress is committed to data/progress.json in the aapunain/neet-code-revision repository. " +
                        "Create a fine-grained token for that repository only, with \"Contents: Read and write\" " +
                        "permission, and paste it here. It is stored only in this browser.",
                )
                TextButton(onClick = { uriHandler.openUri(CREATE_TOKEN_URL) }) { Text("Create a token on GitHub") }
                OutlinedSecureTextField(
                    state = token,
                    label = { Text("Fine-grained token") },
                    modifier = Modifier.fillMaxWidth(),
                )
                state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = { onConnect(token.text.toString()) }, enabled = !state.isVerifying) {
                if (state.isVerifying) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp) else Text("Connect")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
