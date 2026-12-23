package com.nekonaru.pedeef.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.data.AppLock
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.ui.kit.Btn
import com.nekonaru.pedeef.ui.theme.CaveatBrand
import com.nekonaru.pedeef.ui.theme.Dimens
import com.nekonaru.pedeef.ui.theme.LocalMotionSpec
import kotlinx.coroutines.launch

@Composable
fun LockScreen(onUnlocked: () -> Unit) {
  val s = LocalPedeefStrings.current
  val context = androidx.compose.ui.platform.LocalContext.current
  var pin by remember { mutableStateOf("") }
  var error by remember { mutableStateOf("") }
  var checking by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()
  val motion = LocalMotionSpec.current
  // A wrong PIN is answered with a short shake, not a dialog.
  val shake = remember { Animatable(0f) }
  LaunchedEffect(error) {
    if (error.isEmpty() || motion.reduced) return@LaunchedEffect
    shake.animateTo(
      0f,
      keyframes {
        durationMillis = 360
        0f at 0
        -14f at 55
        14f at 115
        -9f at 180
        9f at 240
        -4f at 300
        0f at 360
      },
    )
  }
  val ring = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)

  Column(
    Modifier.fillMaxSize().padding(Dimens.Xxl),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      Modifier
        .size(104.dp)
        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
        .graphicsLayer { translationX = shake.value },
      contentAlignment = Alignment.Center,
    ) {
      // A dashed stamp ring around the lock: the print-shop motif, once.
      Canvas(Modifier.fillMaxSize()) {
        drawCircle(
          color = ring,
          radius = size.minDimension / 2f - 6.dp.toPx(),
          style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
          ),
        )
      }
      Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
    }
    Text("Pedeef", style = CaveatBrand, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = Dimens.Lg))
    Text(
      s.appLock,
      style = MaterialTheme.typography.headlineMedium,
      fontWeight = FontWeight.SemiBold,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(top = Dimens.Xs),
    )
    OutlinedTextField(
      value = pin,
      onValueChange = { raw -> pin = raw.filter { it.isDigit() }.take(8); error = "" },
      singleLine = true,
      visualTransformation = PasswordVisualTransformation(),
      keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
      label = { Text(s.enterPin) },
      supportingText = { Text(if (error.isNotEmpty()) error else s.pinDigits) },
      isError = error.isNotEmpty(),
      shape = RoundedCornerShape(Dimens.ControlRadius),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = Dimens.Xl)
        .graphicsLayer { translationX = shake.value },
    )
    Btn(
      text = s.open,
      onClick = {
        if (checking) return@Btn
        checking = true
        scope.launch {
          val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { AppLock.verify(context, pin) }
          checking = false
          if (ok) onUnlocked() else error = if (AppLock.lockedOut(context)) s.pinLocked else s.pinWrong
        }
      },
      modifier = Modifier.fillMaxWidth().padding(top = Dimens.Lg),
      enabled = pin.length in 4..8,
      busy = checking,
    )
  }
}
