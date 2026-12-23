package com.trietng.anuongngunghi.data.export

import com.trietng.anuongngunghi.data.local.ExpenseEntity
import java.io.OutputStream
import java.time.YearMonth
import org.dhatim.fastexcel.BorderStyle
import org.dhatim.fastexcel.Workbook

data class XlsxLabels(
    val dateHeader: String = "Date",
    val dayHeader: String = "Day",
    val descriptionHeader: String = "Description",
    val amountHeader: String = "Amount (VND)",
    val totalLabel: String = "Total",
    val targetLabel: String = "Target",
    val toPayLabel: String = "To Pay"
)

object XlsxExporter {

    private const val HEADER_BG = "128385"
    private const val HEADER_FG = "FFFFFF"
    private const val SUMMARY_BG = "E6F4F3"
    private const val SUMMARY_FG = "0A5E66"
    private const val SUMMARY_BORDER = "B2D8D6"
    private const val VND_FORMAT = "#,##0"
    private const val DATE_FORMAT = "yyyy-MM-dd"
    private val SEMVER_MAJOR_MINOR_REGEX = Regex("""^(\d{1,2})\.(\d{1,4})(?:\.\d+)?(?:[-+].*)?$""")

    /**
     * Converts a SemVer version string (e.g. "1.0.0" or "1.2.3-debug") into the
     * OOXML AppVersion format required by FastExcel ("XX.YYYY", e.g. "1.0" or "1.2").
     */
    internal fun toOoxmlAppVersion(versionName: String?): String? {
        if (versionName.isNullOrBlank()) return null
        val match = SEMVER_MAJOR_MINOR_REGEX.matchEntire(versionName.trim()) ?: return null
        return "${match.groupValues[1]}.${match.groupValues[2]}"
    }

    fun exportMonth(
        yearMonth: YearMonth,
        expenses: List<ExpenseEntity>,
        targetAmountVnd: Long,
        outputStream: OutputStream,
        labels: XlsxLabels = XlsxLabels(),
        appVersion: String? = null
    ) {
        val sortedExpenses = expenses.sortedWith(
            compareBy<ExpenseEntity> { it.dayOfMonth }.thenBy { it.createdAt }
        )

        Workbook(outputStream, "AUNN", toOoxmlAppVersion(appVersion)).use { workbook ->
            val ws = workbook.newWorksheet(yearMonth.toString())

            // Column widths (sized to fit both data and localized headers)
            ws.width(0, maxOf(14.0, labels.dateHeader.length + 4.0))
            ws.width(1, maxOf(10.0, labels.dayHeader.length + 4.0))
            val maxDescriptionLen = sortedExpenses.maxOfOrNull { it.description.length } ?: 0
            ws.width(
                2,
                maxOf(
                    38.0,
                    labels.descriptionHeader.length + 4.0,
                    (maxDescriptionLen + 4.0).coerceAtMost(60.0)
                )
            )
            ws.width(3, maxOf(18.0, labels.amountHeader.length + 4.0))

            // Header row (0-indexed row 0 -> Excel row 1)
            ws.rowHeight(0, 22.0)
            ws.value(0, 0, labels.dateHeader)
            ws.value(0, 1, labels.dayHeader)
            ws.value(0, 2, labels.descriptionHeader)
            ws.value(0, 3, labels.amountHeader)
            ws.range(0, 0, 0, 3).style()
                .bold()
                .fontColor(HEADER_FG)
                .fillColor(HEADER_BG)
                .verticalAlignment("center")
                .set()

            // Expense rows (0-indexed rows 1..N -> Excel rows 2..N+1)
            sortedExpenses.forEachIndexed { index, expense ->
                val row = index + 1
                val safeDay = expense.dayOfMonth.coerceIn(1, yearMonth.lengthOfMonth())
                ws.value(row, 0, yearMonth.atDay(safeDay))
                ws.value(row, 1, safeDay)
                ws.value(row, 2, expense.description)
                ws.value(row, 3, expense.amountVnd)
            }

            if (sortedExpenses.isNotEmpty()) {
                val lastDataRowIdx = sortedExpenses.size
                ws.range(1, 0, lastDataRowIdx, 0).style().format(DATE_FORMAT).set()
                ws.range(1, 1, lastDataRowIdx, 1).style().horizontalAlignment("center").set()
                ws.range(1, 3, lastDataRowIdx, 3).style().format(VND_FORMAT).set()
            }

            // Summary rows after one blank separator row
            val totalRowIdx = sortedExpenses.size + 2
            val targetRowIdx = totalRowIdx + 1
            val toPayRowIdx = targetRowIdx + 1

            // Excel 1-indexed row numbers for formulas
            val lastDataExcelRow = sortedExpenses.size + 1
            val totalExcelRow = totalRowIdx + 1
            val targetExcelRow = targetRowIdx + 1

            ws.value(totalRowIdx, 2, labels.totalLabel)
            if (sortedExpenses.isNotEmpty()) {
                ws.formula(totalRowIdx, 3, "SUM(D2:D$lastDataExcelRow)")
            } else {
                ws.value(totalRowIdx, 3, 0L)
            }

            ws.value(targetRowIdx, 2, labels.targetLabel)
            ws.value(targetRowIdx, 3, targetAmountVnd)

            ws.value(toPayRowIdx, 2, labels.toPayLabel)
            ws.formula(toPayRowIdx, 3, "D$targetExcelRow-D$totalExcelRow")

            ws.range(totalRowIdx, 2, toPayRowIdx, 3).style()
                .bold()
                .fontColor(SUMMARY_FG)
                .fillColor(SUMMARY_BG)
                .borderStyle(BorderStyle.THIN)
                .borderColor(SUMMARY_BORDER)
                .set()
            ws.range(totalRowIdx, 3, toPayRowIdx, 3).style()
                .format(VND_FORMAT)
                .set()
        }
    }
}
