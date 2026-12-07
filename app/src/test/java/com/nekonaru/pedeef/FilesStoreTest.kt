package com.nekonaru.pedeef

import com.nekonaru.pedeef.data.FilesStore
import org.junit.Assert.assertEquals
import org.junit.Test

class FilesStoreTest {
  @Test
  fun sanitizeName_stripsSeparatorsAndIllegalCharacters() {
    assertEquals(".._.._report", FilesStore.sanitizeName("../../report"))
    assertEquals("a_b_c", FilesStore.sanitizeName("a/b\\c"))
    assertEquals("a_b_c_", FilesStore.sanitizeName("a:b*c?"))
  }

  @Test
  fun sanitizeName_keepsOrdinaryNames() {
    assertEquals("report 2026.pdf", FilesStore.sanitizeName("report 2026.pdf"))
    assertEquals("Meeting Notes", FilesStore.sanitizeName("Meeting Notes"))
  }

  @Test
  fun sanitizeName_rejectsDotsOnly() {
    assertEquals("", FilesStore.sanitizeName(".."))
    assertEquals("", FilesStore.sanitizeName("..."))
  }

  @Test
  fun sanitizeName_truncatesLongNames() {
    val long = "a".repeat(500)
    assertEquals(120, FilesStore.sanitizeName(long).length)
  }

  @Test
  fun sanitizeName_stripsControlCharacters() {
    // Control characters are replaced with underscore, and a trailing control char in the raw input is trimmed away.
    assertEquals("a_b_c", FilesStore.sanitizeName("a\u0000b\u0001c\u001F"))
  }

  @Test
  fun listReportsFolderSizeAndFileCount() {
    val root = java.nio.file.Files.createTempDirectory("pedeef-test").toFile()
    try {
      val folder = java.io.File(root, "Batch").apply { mkdirs() }
      java.io.File(folder, "a.pdf").writeBytes(ByteArray(10))
      java.io.File(folder, "b.pdf").writeBytes(ByteArray(5))
      java.io.File(root, "single.pdf").writeBytes(ByteArray(7))
      val entries = FilesStore.list(root)
      val dir = entries.first { it.isDir }
      val file = entries.first { !it.isDir }
      assertEquals("Batch", dir.name)
      assertEquals(15L, dir.size)
      assertEquals(2, dir.count)
      assertEquals(7L, file.size)
      assertEquals(0, file.count)
    } finally {
      root.deleteRecursively()
    }
  }
}
