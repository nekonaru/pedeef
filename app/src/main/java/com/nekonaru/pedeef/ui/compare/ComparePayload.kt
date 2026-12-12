package com.nekonaru.pedeef.ui.compare

/** The two documents shown side by side. In memory, so it resets with the process. */
object ComparePayload {
  var firstName: String = "document.pdf"
  var firstBytes: ByteArray? = null
  var secondName: String = "document.pdf"
  var secondBytes: ByteArray? = null

  fun set(aName: String, aBytes: ByteArray, bName: String, bBytes: ByteArray) {
    firstName = aName
    firstBytes = aBytes
    secondName = bName
    secondBytes = bBytes
  }

  /** Drops both documents: they must not outlive the compare screen. */
  fun clear() {
    firstBytes = null
    secondBytes = null
  }
}
