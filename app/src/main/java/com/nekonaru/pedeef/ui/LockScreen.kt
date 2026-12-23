package com.nekonaru.pedeef.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.nekonaru.pedeef.data.AppLock
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.ui.theme.CaveatBrand

@Composable
fun LockScreen(onUnlocked: () -> Unit) {
  val s = LocalPedeefStrings.current
  val context = androidx.compose.ui.platform.LocalContext.current
  var pin by remember { mutableStateOf("") }
  var error by remember { mutableStateOf("") }
  var checking by remember { mutableStateOf(false) }
  val scope = androidx.compose.runtime.rememberCoroutineScope()

  Column(
    Modifier.fillMaxSize().padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
    Text("Pedeef", style = CaveatBrand, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 16.dp))
    Text(s.appLock, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    OutlinedTextField(
      value = pin,
      onValueChange = { raw -> pin = raw.filter { it.isDigit() }.take(8); error = "" },
      singleLine = true,
      visualTransformation = PasswordVisualTransformation(),
      keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
      label = { Text(s.enterPin) },
      supportingText = { Text(if (error.isNotEmpty()) error else s.pinDigits) },
      isError = error.isNotEmpty(),
      modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
    )
    Button(
      onClick = {
        if (checking) return@Button
        checking = true
        scope.launch {
          val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { AppLock.verify(context, pin) }
          checking = false
          if (ok) onUnlocked() else error = if (AppLock.lockedOut(context)) s.pinLocked else s.pinWrong
        }
      },
      modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
      enabled = pin.length in 4..8 && !checking,
    ) { Text(s.open) }
  }
}
