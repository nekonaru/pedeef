package com.nekonaru.pedeef.ui.kit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.nekonaru.pedeef.i18n.LocalPedeefStrings
import com.nekonaru.pedeef.tools.OptDef
import com.nekonaru.pedeef.tools.Opts
import com.nekonaru.pedeef.tools.bool
import com.nekonaru.pedeef.tools.str
import com.nekonaru.pedeef.tools.with
import com.nekonaru.pedeef.ui.theme.Dimens
import com.nekonaru.pedeef.ui.theme.LocalMotionSpec
import com.nekonaru.pedeef.ui.theme.Motion

fun fmtSize(bytes: Long): String = when {
  bytes < 1024 -> "$bytes B"
  bytes < 1024 * 1024 -> "%.0f KB".format(bytes / 1024.0)
  bytes < 1024L * 1024 * 1024 -> "%.1f MB".format(bytes / (1024.0 * 1024))
  else -> "%.2f GB".format(bytes / (1024.0 * 1024 * 1024))
}

/**
 * Compresses a surface while it is pressed. Uses graphicsLayer only, so the press
 * costs no layout pass, and snaps when the system asks for reduced motion.
 */
@Composable
fun Modifier.pressScale(source: MutableInteractionSource, scaleDown: Float = 0.96f): Modifier {
  val pressed by source.collectIsPressedAsState()
  val motion = LocalMotionSpec.current
  val scale by animateFloatAsState(
    targetValue = if (pressed) scaleDown else 1f,
    animationSpec = motion.motion(Motion.press()),
    label = "pressScale",
  )
  return graphicsLayer { scaleX = scale; scaleY = scale }
}

/** Remembers one interaction source for a pressable surface. */
@Composable
fun rememberPressSource(): MutableInteractionSource = remember { MutableInteractionSource() }

/** A tonal paper card: soft fill, hairline outline, no floating shadow. */
@Composable
fun PaperCard(
  modifier: Modifier = Modifier,
  shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(Dimens.CardRadius),
  color: Color = MaterialTheme.colorScheme.surfaceContainerLow,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val source = rememberPressSource()
  val border = BorderStroke(Dimens.Hairline, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
  val body: @Composable () -> Unit = {
    Column(content = content)
  }
  if (onClick != null) {
    Surface(
      onClick = onClick,
      shape = shape,
      color = color,
      border = border,
      interactionSource = source,
      modifier = modifier.pressScale(source),
      content = body,
    )
  } else {
    Surface(shape = shape, color = color, border = border, modifier = modifier, content = body)
  }
}

/**
 * Shared empty state: a drawn paper sheet with a folded corner and the icon stamped on it,
 * so an empty screen still says "documents" instead of showing a generic circle.
 */
@Composable
fun EmptyState(icon: ImageVector, title: String, body: String? = null, modifier: Modifier = Modifier) {
  Column(
    modifier.padding(Dimens.Xl),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    val sheet = MaterialTheme.colorScheme.surfaceContainerHighest
    val front = MaterialTheme.colorScheme.primaryContainer
    val fold = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    val rule = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    Box(Modifier.size(width = 104.dp, height = 96.dp), contentAlignment = Alignment.Center) {
      Canvas(Modifier.fillMaxWidth().height(96.dp)) {
        val w = size.width
        val h = size.height
        val backW = w * 0.62f
        val backH = h * 0.78f
        // A second sheet peeking out behind: the stack, not a single lonely page.
        drawRoundRect(
          color = sheet,
          topLeft = Offset(w * 0.12f, h * 0.06f),
          size = androidx.compose.ui.geometry.Size(backW, backH),
          cornerRadius = CornerRadius(14f, 14f),
        )
        val left = w * 0.2f
        val top = h * 0.12f
        val pageW = w * 0.62f
        val pageH = h * 0.8f
        val foldSize = pageW * 0.24f
        // The page, with the top-right corner squared off so the fold can sit in it.
        drawRoundRect(
          color = front,
          topLeft = Offset(left, top),
          size = androidx.compose.ui.geometry.Size(pageW, pageH),
          cornerRadius = CornerRadius(16f, 16f),
        )
        // Cover that corner with the folded triangle, in a deeper tone.
        drawPath(
          Path().apply {
            moveTo(left + pageW - foldSize, top)
            lineTo(left + pageW - foldSize, top + foldSize)
            lineTo(left + pageW, top + foldSize)
            close()
          },
          fold,
        )
        // Two ruled lines under the stamp: a page with writing on it.
        drawRoundRect(
          color = rule,
          topLeft = Offset(left + pageW * 0.16f, top + pageH * 0.68f),
          size = androidx.compose.ui.geometry.Size(pageW * 0.6f, 6f),
          cornerRadius = CornerRadius(3f, 3f),
        )
        drawRoundRect(
          color = rule,
          topLeft = Offset(left + pageW * 0.16f, top + pageH * 0.76f),
          size = androidx.compose.ui.geometry.Size(pageW * 0.42f, 6f),
          cornerRadius = CornerRadius(3f, 3f),
        )
      }
      Box(
        Modifier.size(44.dp).background(MaterialTheme.colorScheme.surface, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
      }
    }
    Text(
      title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.SemiBold,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(top = Dimens.Md),
    )
    if (body != null) {
      Text(
        body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = Dimens.Xs),
      )
    }
  }
}

@Composable
fun GroupLabel(text: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.padding(start = Dimens.Xs, top = Dimens.LabelTop, bottom = Dimens.LabelBottom),
  ) {
    Box(Modifier.size(5.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
    Text(
      text.uppercase(),
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      letterSpacing = TextUnit(1.1f, TextUnitType.Sp),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(start = Dimens.Sm),
    )
  }
}

@Composable
fun Group(content: @Composable () -> Unit) {
  Surface(
    shape = RoundedCornerShape(Dimens.CardRadius),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(Dimens.Hairline, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
  ) {
    Column(Modifier.padding(Dimens.Xs)) { content() }
  }
}

/** Row with a tinted icon tile, title, optional subtitle and optional trailing slot. */
@Composable
fun ListRow(
  icon: ImageVector?,
  title: String,
  subtitle: String? = null,
  onClick: (() -> Unit)? = null,
  trailing: (@Composable () -> Unit)? = null,
  danger: Boolean = false,
) {
  val source = rememberPressSource()
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .then(
        if (onClick != null) {
          Modifier
            .clickable(interactionSource = source, indication = androidx.compose.material3.ripple(), onClick = onClick)
            .pressScale(source, 0.98f)
        } else Modifier,
      )
      .padding(horizontal = Dimens.Md, vertical = Dimens.Md),
  ) {
    if (icon != null) {
      Box(
        Modifier.size(42.dp).background(
          if (danger) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
          RoundedCornerShape(14.dp),
        ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          icon,
          contentDescription = null,
          tint = if (danger) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(20.dp),
        )
      }
      Box(Modifier.width(Dimens.Md))
    }
    Column(Modifier.weight(1f)) {
      Text(
        title,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (subtitle != null) {
        Text(
          subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    if (trailing != null) {
      Box(Modifier.width(Dimens.Sm))
      trailing()
    } else if (onClick != null) {
      Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
  }
}

@Composable
fun Btn(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, busy: Boolean = false, danger: Boolean = false) {
  val source = rememberPressSource()
  val container = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
  val on = if (danger) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
  Surface(
    onClick = { if (enabled && !busy) onClick() },
    shape = RoundedCornerShape(percent = 50),
    color = container.copy(alpha = if (enabled) 1f else 0.5f),
    interactionSource = source,
    modifier = modifier.height(56.dp).pressScale(source, 0.96f),
  ) {
    Box(Modifier.padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
      if (busy) {
        CircularProgressIndicator(color = on, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
      } else {
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = on)
      }
    }
  }
}

@Composable
fun Spinner() { CircularProgressIndicator(strokeWidth = 2.dp) }

/**
 * Page selector for the page editors: one compact chip per page, a dot when the page
 * already carries marks. The touch target stays 48 dp while the chip itself stays small.
 */
@Composable
fun PageStrip(
  count: Int,
  current: Int,
  marked: (Int) -> Boolean,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  androidx.compose.foundation.lazy.LazyRow(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(Dimens.Sm),
  ) {
    items(count) { i ->
      val selected = i == current
      val dot = MaterialTheme.colorScheme.primary
      Surface(
        onClick = { onSelect(i) },
        shape = RoundedCornerShape(percent = 50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        border = BorderStroke(
          1.dp,
          if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
        ),
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
          modifier = Modifier.padding(horizontal = Dimens.Md, vertical = Dimens.Sm),
        ) {
          Text("${i + 1}", style = MaterialTheme.typography.labelLarge)
          if (marked(i)) {
            Box(
              Modifier
                .padding(start = 5.dp)
                .size(5.dp)
                .background(if (selected) MaterialTheme.colorScheme.onPrimary else dot, CircleShape),
            )
          }
        }
      }
    }
  }
}

/**
 * The one filter chip style for the whole app: fully round, white when idle,
 * solid primary with on-primary content when selected. Keeps Home, Files and
 * tool option rows identical instead of each screen restyling FilterChip.
 */
@Composable
fun PedeefChip(
  selected: Boolean,
  onClick: () -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  trailingIcon: ImageVector? = null,
  trailingIconDescription: String? = null,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    modifier = modifier,
    label = { Text(label, maxLines = 1) },
    leadingIcon = if (leadingIcon != null) {
      { Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(17.dp)) }
    } else null,
    trailingIcon = if (trailingIcon != null) {
      { Icon(trailingIcon, contentDescription = trailingIconDescription, modifier = Modifier.size(16.dp)) }
    } else null,
    shape = RoundedCornerShape(percent = 50),
    colors = FilterChipDefaults.filterChipColors(
      selectedContainerColor = MaterialTheme.colorScheme.primary,
      selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
      selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
      selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimary,
      containerColor = MaterialTheme.colorScheme.surface,
    ),
    border = BorderStroke(
      1.dp,
      if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    ),
  )
}

/** The generic form renderer for a tool's options. */
@Composable
fun Options(defs: List<OptDef>, value: Opts, indonesian: Boolean, onChange: (Opts) -> Unit, positionHint: String? = null) {
  Column(verticalArrangement = Arrangement.spacedBy(Dimens.Md)) {
    for (def in defs) {
      val visible = def.visible?.invoke(value) ?: true
      if (!visible) continue
      when (def) {
        is OptDef.Seg -> {
          Text(
            if (indonesian) def.id else def.en,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.Sm),
            verticalArrangement = Arrangement.spacedBy(Dimens.Sm),
            modifier = Modifier.padding(top = Dimens.Xs),
          ) {
            for ((v, en, id) in def.choices) {
              val selected = value.str(def.key) == v
              FilterChip(
                selected = selected,
                onClick = { onChange(value.with(def.key, v)) },
                label = { Text(if (indonesian) id else en) },
                shape = RoundedCornerShape(percent = 50),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                  containerColor = MaterialTheme.colorScheme.surface,
                ),
                border = BorderStroke(
                  1.dp,
                  if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
              )
            }
          }
        }
        is OptDef.Text -> {
          Text(
            if (indonesian) def.id else def.en,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
          )
          OutlinedTextField(
            value = value.str(def.key),
            onValueChange = { raw ->
              val filtered = def.strip?.let { r -> raw.filterNot { r.matches(it.toString()) } } ?: raw
              onChange(value.with(def.key, filtered))
            },
            placeholder = { Text(if (indonesian && def.placeholderId.isNotEmpty()) def.placeholderId else def.placeholder) },
            singleLine = true,
            shape = RoundedCornerShape(Dimens.ControlRadius),
            visualTransformation = if (def.isPassword) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            modifier = Modifier.fillMaxWidth().padding(top = Dimens.Xs),
          )
          if (positionHint != null && (def.key == "x" || def.key == "y")) {
            Text(positionHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
        is OptDef.Toggle -> {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(if (indonesian) def.id else def.en, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Switch(checked = value.bool(def.key), onCheckedChange = { onChange(value.with(def.key, it)) })
          }
        }
      }
    }
  }
}

@Composable
fun ConfirmDialog(title: String, body: String, confirm: String, dismiss: String, danger: Boolean = false, onConfirm: () -> Unit, onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    shape = MaterialTheme.shapes.extraLarge,
    title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
    text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
    confirmButton = {
      TextButton(onClick = onConfirm) { Text(confirm, fontWeight = FontWeight.SemiBold, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(dismiss) } },
  )
}

@Composable
fun PromptDialog(title: String, initial: String, placeholder: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit, confirm: String? = null) {
  val s = LocalPedeefStrings.current
  var text by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(initial) }
  AlertDialog(
    onDismissRequest = onDismiss,
    shape = MaterialTheme.shapes.extraLarge,
    title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
    text = {
      OutlinedTextField(value = text, onValueChange = { text = it }, placeholder = { Text(placeholder) }, singleLine = true, shape = RoundedCornerShape(Dimens.ControlRadius), modifier = Modifier.fillMaxWidth())
    },
    confirmButton = { TextButton(onClick = { if (text.isNotBlank()) onConfirm(text.trim()) }) { Text(confirm ?: s.ok, fontWeight = FontWeight.SemiBold) } },
    dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
  )
}

@Composable
fun PasswordDialog(title: String, error: String?, onSubmit: (String) -> Unit, onDismiss: () -> Unit) {
  val s = LocalPedeefStrings.current
  var text by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    shape = MaterialTheme.shapes.extraLarge,
    title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
    text = {
      Column {
        OutlinedTextField(
          value = text,
          onValueChange = { text = it },
          singleLine = true,
          shape = RoundedCornerShape(Dimens.ControlRadius),
          visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
          modifier = Modifier.fillMaxWidth(),
        )
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
      }
    },
    confirmButton = { TextButton(onClick = { onSubmit(text) }) { Text(s.unlock, fontWeight = FontWeight.SemiBold) } },
    dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
  )
}

@Composable
fun InfoDialog(title: String, body: String, onDismiss: () -> Unit) {
  val s = LocalPedeefStrings.current
  AlertDialog(
    onDismissRequest = onDismiss,
    shape = MaterialTheme.shapes.extraLarge,
    title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
    text = { Text(body, modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState())) },
    confirmButton = { TextButton(onClick = onDismiss) { Text(s.ok, fontWeight = FontWeight.SemiBold) } },
  )
}

/** One top bar for pushed screens: transparent, title first, back on the leading edge. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedeefTopBar(
  title: String,
  subtitle: String? = null,
  onBack: (() -> Unit)? = null,
  navigationIcon: (@Composable () -> Unit)? = null,
  titleContent: (@Composable () -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
) {
  val s = LocalPedeefStrings.current
  TopAppBar(
    title = {
      if (titleContent != null) {
        titleContent()
      } else {
        Column {
          Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
          if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }
    },
    navigationIcon = {
      when {
        navigationIcon != null -> navigationIcon()
        onBack != null -> IconButton(onClick = onBack, modifier = Modifier.size(Dimens.TouchMin)) {
          Box(
            Modifier.size(40.dp).background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.back, tint = MaterialTheme.colorScheme.onSurface)
          }
        }
      }
    },
    actions = actions,
    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
  )
}
