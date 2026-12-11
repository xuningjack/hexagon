package com.example.android_hexagon.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.android_hexagon.R
import com.example.android_hexagon.domain.HexGrid
import com.example.android_hexagon.domain.selectionMessage
import com.example.android_hexagon.ui.theme.HexagonTheme
import com.example.android_hexagon.ui.theme.LocalBoardColors

@Composable
fun HexagonScreen(initialCheckedBits: Long = 0L) {
    val cells = androidx.compose.runtime.remember { HexGrid.cells() }
    var checkedBits by rememberSaveable { mutableLongStateOf(initialCheckedBits) }
    var message by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val colors = LocalBoardColors.current

    fun isChecked(index: Int): Boolean = (checkedBits shr index) and 1L == 1L

    fun toggle(index: Int) {
        val nowChecked = !isChecked(index)
        val bit = 1L shl index
        checkedBits = if (nowChecked) checkedBits or bit else checkedBits and bit.inv()
        val text = selectionMessage(cells[index].label, nowChecked)
        message = text
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    }

    Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
        BoxWithWindow { wide ->
            if (wide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(0.85f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Header()
                        MessagePill(message)
                    }
                    HexagonBoard(
                        cells = cells,
                        isChecked = ::isChecked,
                        onToggle = ::toggle,
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight(),
                    )
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Header(Modifier.padding(horizontal = 24.dp, vertical = 16.dp))
                    HexagonBoard(
                        cells = cells,
                        isChecked = ::isChecked,
                        onToggle = ::toggle,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        MessagePill(message)
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxWithWindow(content: @Composable (wide: Boolean) -> Unit) {
    androidx.compose.foundation.layout.BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        content(maxWidth >= 600.dp)
    }
}

@Composable
private fun Header(modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(R.string.board_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun MessagePill(message: String) {
    if (message.isEmpty()) return
    val colors = LocalBoardColors.current
    Surface(
        shape = RoundedCornerShape(50),
        color = colors.messageFill,
        shadowElevation = 2.dp,
    ) {
        Text(
            text = message,
            color = colors.messageText,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

@Preview(name = "Phone", widthDp = 360, heightDp = 800)
@Composable
private fun PhonePreview() {
    HexagonTheme { HexagonScreen() }
}

@Preview(name = "Phone selected", widthDp = 360, heightDp = 800)
@Composable
private fun SelectedPreview() {
    HexagonTheme { HexagonScreen(initialCheckedBits = 1L shl 6) }
}

@Preview(name = "Tablet", widthDp = 840, heightDp = 600)
@Composable
private fun TabletPreview() {
    HexagonTheme { HexagonScreen(initialCheckedBits = (1L shl 6) or (1L shl 0)) }
}
