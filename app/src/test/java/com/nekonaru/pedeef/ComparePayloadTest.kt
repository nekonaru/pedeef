package com.nekonaru.pedeef

import com.nekonaru.pedeef.ui.compare.ComparePayload
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ComparePayloadTest {
  @Test
  fun setAndClear() {
    ComparePayload.set("a.pdf", byteArrayOf(1, 2), "b.pdf", byteArrayOf(3))
    assertEquals("a.pdf", ComparePayload.firstName)
    assertArrayEquals(byteArrayOf(1, 2), ComparePayload.firstBytes)
    assertEquals("b.pdf", ComparePayload.secondName)
    ComparePayload.clear()
    assertNull(ComparePayload.firstBytes)
    assertNull(ComparePayload.secondBytes)
  }
}
