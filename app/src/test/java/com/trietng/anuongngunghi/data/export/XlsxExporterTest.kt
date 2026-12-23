package com.trietng.anuongngunghi.data.export

import com.trietng.anuongngunghi.data.local.ExpenseEntity
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.charset.StandardCharsets
import java.time.YearMonth
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class XlsxExporterTest {

    @Test
    fun exportMonth_writesValidXlsxWithVietnameseTextAndFormulas() {
        val month = YearMonth.of(2026, 12)
        val expenses = listOf(
            ExpenseEntity(
                id = 1L,
                description = "Phở bò & trà đá",
                amountVnd = 55_000L,
                yearMonth = "2026-12",
                dayOfMonth = 5,
                createdAt = 100L
            ),
            ExpenseEntity(
                id = 2L,
                description = "Cà phê sữa",
                amountVnd = 25_000L,
                yearMonth = "2026-12",
                dayOfMonth = 2,
                createdAt = 200L
            )
        )

        val tempFile = File.createTempFile("aunn-test-", ".xlsx")
        try {
            tempFile.outputStream().use { out ->
                XlsxExporter.exportMonth(
                    yearMonth = month,
                    expenses = expenses,
                    targetAmountVnd = 4_000_000L,
                    outputStream = out,
                    appVersion = "1.0.0-debug"
                )
            }

            val entries = mutableMapOf<String, String>()
            ZipFile(tempFile).use { zip ->
                val enumeration = zip.entries()
                while (enumeration.hasMoreElements()) {
                    val entry = enumeration.nextElement()
                    entries[entry.name] = zip.getInputStream(entry).use { input ->
                        input.readBytes().toString(StandardCharsets.UTF_8)
                    }
                }
            }

            assertTrue(entries.containsKey("[Content_Types].xml"))
            assertTrue(entries.containsKey("xl/workbook.xml"))
            assertTrue(entries.containsKey("xl/styles.xml"))
            assertTrue(entries.containsKey("xl/worksheets/sheet1.xml"))

            val workbook = entries["xl/workbook.xml"]!!
            assertTrue(workbook.contains("name=\"2026-12\""))

            // Parse text nodes via standard XML parser so entity encoding (UTF-8 vs numeric refs) is decoded
            val textValues = extractXmlTextNodes(entries["xl/sharedStrings.xml"].orEmpty()) +
                extractXmlTextNodes(entries["xl/worksheets/sheet1.xml"].orEmpty())
            assertTrue("Expected Vietnamese text with ampersand", "Phở bò & trà đá" in textValues)
            assertTrue("Expected Vietnamese text", "Cà phê sữa" in textValues)
            assertTrue(
                "Expected chronological sort (day 2 before day 5)",
                textValues.indexOf("Cà phê sữa") < textValues.indexOf("Phở bò & trà đá")
            )

            val sheet = entries["xl/worksheets/sheet1.xml"]!!
            assertTrue(sheet.contains("SUM(D2:D3)"))
            assertTrue(sheet.contains("4000000"))
            assertTrue(sheet.contains("D6-D5"))
        } finally {
            tempFile.delete()
        }
    }

    @Test
    fun toOoxmlAppVersion_convertsSemVerAndRejectsMalformed() {
        assertEquals("1.0", XlsxExporter.toOoxmlAppVersion("1.0.0"))
        assertEquals("1.2", XlsxExporter.toOoxmlAppVersion("1.2.3-debug"))
        assertEquals("12.34", XlsxExporter.toOoxmlAppVersion("12.34.5+build.7"))
        assertNull(XlsxExporter.toOoxmlAppVersion(null))
        assertNull(XlsxExporter.toOoxmlAppVersion("v1.0.0"))
        assertNull(XlsxExporter.toOoxmlAppVersion("123.0.0"))
    }

    private fun extractXmlTextNodes(xml: String): List<String> {
        if (xml.isBlank()) return emptyList()
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray(StandardCharsets.UTF_8)))
        val nodes = doc.getElementsByTagName("t")
        return (0 until nodes.length).map { nodes.item(it).textContent }
    }
}
