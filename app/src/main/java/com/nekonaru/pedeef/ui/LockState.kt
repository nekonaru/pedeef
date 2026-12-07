package com.nekonaru.pedeef.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * Survives rotation and theme changes, unlike plain composition state, but not process death,
 * so a fresh process always starts locked.
 */
class LockState : ViewModel() {
  var unlocked by mutableStateOf(false)
  var lastStop: Long = 0L
}
