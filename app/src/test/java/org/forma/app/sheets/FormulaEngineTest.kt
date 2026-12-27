package org.forma.app.sheets

import org.junit.Assert.assertEquals
import org.junit.Test

class FormulaEngineTest {
    private fun sheet(vararg cells: Pair<String, CellValue>): Worksheet {
        var result = Worksheet("s1", "Sheet1")
        cells.forEach { (address, value) ->
            result = result.withCell(CellAddress.parse(address), CellRecord(value))
        }
        return result
    }

    private fun result(vararg cells: Pair<String, CellValue>, target: String): CellValue =
        FormulaEngine(sheet(*cells)).evaluate(CellAddress.parse(target))

    @Test fun evaluatesArithmeticWithPrecedenceAndParentheses() {
        assertEquals(CellValue.Number(14.0), result("A1" to CellValue.Formula("=2+3*4"), target = "A1"))
        assertEquals(CellValue.Number(20.0), result("A1" to CellValue.Formula("=(2+3)*4"), target = "A1"))
    }

    @Test fun resolvesCellReferencesAndDetectsCircularReferences() {
        assertEquals(
            CellValue.Number(12.0),
            result("A1" to CellValue.Number(5.0), "A2" to CellValue.Formula("=A1+7"), target = "A2")
        )
        assertEquals(
            CellValue.Error(ErrorCode.CIRCULAR),
            result("A1" to CellValue.Formula("=A2"), "A2" to CellValue.Formula("=A1"), target = "A1")
        )
    }

    @Test fun evaluatesCommonFunctionsAndLazyIf() {
        assertEquals(
            CellValue.Number(10.0),
            result("A1" to CellValue.Formula("=SUM(2,3,5)"), target = "A1")
        )
        assertEquals(
            CellValue.Text("ok"),
            result("A1" to CellValue.Formula("=IF(1=1,\"ok\",1/0)"), target = "A1")
        )
        assertEquals(
            CellValue.Number(2.5),
            result("A1" to CellValue.Formula("=ROUND(2.46,1)"), target = "A1")
        )
    }

    @Test fun aggregatesBoundedCellRanges() {
        assertEquals(
            CellValue.Number(9.0),
            result(
                "A1" to CellValue.Number(2.0),
                "A2" to CellValue.Number(3.0),
                "A3" to CellValue.Number(4.0),
                "B1" to CellValue.Formula("=SUM(A1:A3)"),
                target = "B1"
            )
        )
    }

    @Test fun returnsDeterministicErrorsForUnsupportedAndInvalidExpressions() {
        assertEquals(CellValue.Error(ErrorCode.NAME), result("A1" to CellValue.Formula("=UNKNOWN(1)"), target = "A1"))
        assertEquals(CellValue.Error(ErrorCode.DIV_ZERO), result("A1" to CellValue.Formula("=1/0"), target = "A1"))
        assertEquals(CellValue.Error(ErrorCode.VALUE), result("A1" to CellValue.Formula("=1+"), target = "A1"))
    }

    @Test fun usesExcelStyleRoundHalfAwayFromZeroAndValidatesArguments() {
        assertEquals(
            CellValue.Number(-3.0),
            result("A1" to CellValue.Formula("=ROUND(-2.5,0)"), target = "A1")
        )
        assertEquals(
            CellValue.Error(ErrorCode.VALUE),
            result("A1" to CellValue.Formula("=ABS(2,3)"), target = "A1")
        )
        assertEquals(
            CellValue.Error(ErrorCode.VALUE),
            result("A1" to CellValue.Formula("=ROUND(\"text\",1)"), target = "A1")
        )
    }

    @Test fun evaluatesLogicalAndTextFunctions() {
        assertEquals(CellValue.BooleanValue(true), result("A1" to CellValue.Formula("=AND(1=1,NOT(FALSE))"), target = "A1"))
        assertEquals(CellValue.BooleanValue(false), result("A1" to CellValue.Formula("=OR(FALSE,NOT(TRUE))"), target = "A1"))
        assertEquals(CellValue.Text("FORMA"), result("A1" to CellValue.Formula("=CONCATENATE(\"FOR\",\"MA\")"), target = "A1"))
        assertEquals(CellValue.Text("FOR"), result("A1" to CellValue.Formula("=LEFT(\"FORMA\",3)"), target = "A1"))
        assertEquals(CellValue.Text("MA"), result("A1" to CellValue.Formula("=RIGHT(\"FORMA\",2)"), target = "A1"))
        assertEquals(CellValue.Text("ORM"), result("A1" to CellValue.Formula("=MID(\"FORMA\",2,3)"), target = "A1"))
        assertEquals(CellValue.Number(5.0), result("A1" to CellValue.Formula("=LEN(\"FORMA\")"), target = "A1"))
    }

    @Test fun usesIfErrorFallbackOnlyForErrorValues() {
        assertEquals(CellValue.Text("safe"), result("A1" to CellValue.Formula("=IFERROR(1/0,\"safe\")"), target = "A1"))
        assertEquals(CellValue.Number(4.0), result("A1" to CellValue.Formula("=IFERROR(2+2,0)"), target = "A1"))
    }

    @Test fun tokenizesNotEqualComparisonOperator() {
        assertEquals(
            CellValue.BooleanValue(true),
            result("A1" to CellValue.Formula("=4<>5"), target = "A1")
        )
        assertEquals(
            CellValue.BooleanValue(false),
            result("A1" to CellValue.Formula("=4<>4"), target = "A1")
        )
    }

    @Test fun supportsStringConcatenationAndComparisons() {
        assertEquals(
            CellValue.Text("FORMAsheets"),
            result("A1" to CellValue.Formula("=\"FORMA\"&\"sheets\""), target = "A1")
        )
        assertEquals(
            CellValue.BooleanValue(true),
            result("A1" to CellValue.Formula("=4>=4"), target = "A1")
        )
    }

    @Test fun evaluatesAdditionalBoundedMathAndTextFunctions() {
        assertEquals(CellValue.Number(24.0), result("A1" to CellValue.Formula("=PRODUCT(2,3,4)"), target = "A1"))
        assertEquals(CellValue.Number(1.0), result("A1" to CellValue.Formula("=MOD(-5,2)"), target = "A1"))
        assertEquals(CellValue.Number(-1.0), result("A1" to CellValue.Formula("=MOD(5,-2)"), target = "A1"))
        assertEquals(CellValue.Number(3.0), result("A1" to CellValue.Formula("=SQRT(9)"), target = "A1"))
        assertEquals(CellValue.Error(ErrorCode.NUM), result("A1" to CellValue.Formula("=SQRT(-1)"), target = "A1"))
        assertEquals(CellValue.Number(8.0), result("A1" to CellValue.Formula("=POWER(2,3)"), target = "A1"))
        assertEquals(CellValue.Number(-3.0), result("A1" to CellValue.Formula("=INT(-2.1)"), target = "A1"))
        assertEquals(CellValue.Number(-2.45), result("A1" to CellValue.Formula("=TRUNC(-2.456,2)"), target = "A1"))
        assertEquals(CellValue.Text("FORMA"), result("A1" to CellValue.Formula("=UPPER(\"forma\")"), target = "A1"))
        assertEquals(CellValue.Text("forma"), result("A1" to CellValue.Formula("=LOWER(\"FORMA\")"), target = "A1"))
        assertEquals(CellValue.Text("FORMA sheets"), result("A1" to CellValue.Formula("=TRIM(\"  FORMA   sheets  \")"), target = "A1"))
    }

    @Test fun rejectsInvalidArgumentsForAdditionalFunctions() {
        assertEquals(CellValue.Error(ErrorCode.DIV_ZERO), result("A1" to CellValue.Formula("=MOD(1,0)"), target = "A1"))
        assertEquals(CellValue.Error(ErrorCode.NUM), result("A1" to CellValue.Formula("=POWER(10,10000)"), target = "A1"))
        assertEquals(CellValue.Error(ErrorCode.VALUE), result("A1" to CellValue.Formula("=SQRT(\"text\")"), target = "A1"))
        assertEquals(CellValue.Error(ErrorCode.NUM), result("A1" to CellValue.Formula("=TRUNC(1,16)"), target = "A1"))
    }

    @Test fun boundsConcatenatedRangeOutputBeforeLargeAllocation() {
        val oversizedText = "x".repeat(WorkbookLimits.MAX_CELL_TEXT_LENGTH)
        val worksheet = sheet(
            "A1" to CellValue.Text(oversizedText),
            "A2" to CellValue.Text(oversizedText),
            "B1" to CellValue.Formula("=CONCAT(A1:A2)")
        )
        assertEquals(
            CellValue.Error(ErrorCode.VALUE),
            FormulaEngine(worksheet).evaluate(CellAddress.parse("B1"))
        )
    }
    @Test fun boundsConcatenationOperatorOutputToCellTextLimit() {
        val oversizedText = "x".repeat(WorkbookLimits.MAX_CELL_TEXT_LENGTH)
        val worksheet = sheet(
            "A1" to CellValue.Text(oversizedText),
            "A2" to CellValue.Text(oversizedText),
            "B1" to CellValue.Formula("=A1&A2")
        )
        assertEquals(
            CellValue.Error(ErrorCode.VALUE),
            FormulaEngine(worksheet).evaluate(CellAddress.parse("B1"))
        )
    }

    @Test fun rejectsDeeplyNestedFormulasWithoutStackOverflow() {
        val formula = "=" + "(".repeat(200) + "1" + ")".repeat(200)
        assertEquals(
            CellValue.Error(ErrorCode.NUM),
            result("A1" to CellValue.Formula(formula), target = "A1")
        )
    }

    @Test fun rejectsExcessivelyLongCellReferenceChainsWithoutStackOverflow() {
        var worksheet = Worksheet("s1", "Sheet1")
        for (row in 1..150) {
            val value = if (row == 150) CellValue.Number(1.0)
            else CellValue.Formula("=A${row + 1}")
            worksheet = worksheet.withCell(CellAddress(row, 1), CellRecord(value))
        }
        assertEquals(
            CellValue.Error(ErrorCode.NUM),
            FormulaEngine(worksheet).evaluate(CellAddress(1, 1))
        )
    }

    @Test
    fun evaluatesConditionalAggregateFunctions() {
        val worksheet = sheet(
            "A1" to CellValue.Number(1.0),
            "A2" to CellValue.Number(3.0),
            "A3" to CellValue.Number(4.0),
            "A4" to CellValue.Text("5"),
            "A5" to CellValue.Blank,
            "B1" to CellValue.Number(10.0),
            "B2" to CellValue.Number(20.0),
            "B3" to CellValue.Number(30.0),
            "B4" to CellValue.Number(40.0),
            "B5" to CellValue.Number(50.0),
            "C1" to CellValue.Formula("=COUNTIF(A1:A5,\">=3\")"),
            "C2" to CellValue.Formula("=SUMIF(A1:A5,\">=3\",B1:B5)"),
            "C3" to CellValue.Formula("=AVERAGEIF(A1:A5,\">=3\",B1:B5)")
        )
        val engine = FormulaEngine(worksheet)
        assertEquals(CellValue.Number(3.0), engine.evaluate(CellAddress.parse("C1")))
        assertEquals(CellValue.Number(90.0), engine.evaluate(CellAddress.parse("C2")))
        assertEquals(CellValue.Number(30.0), engine.evaluate(CellAddress.parse("C3")))
    }

    @Test
    fun supportsConditionalCriteriaWildcardsAndEscapes() {
        val worksheet = sheet(
            "A1" to CellValue.Text("Apple"),
            "A2" to CellValue.Text("apricot"),
            "A3" to CellValue.Text("banana"),
            "A4" to CellValue.Text("*star"),
            "A5" to CellValue.Blank,
            "B1" to CellValue.Text("x"),
            "B2" to CellValue.Text("x"),
            "B3" to CellValue.Text("x"),
            "B4" to CellValue.Text("x"),
            "B5" to CellValue.Text("x"),
            "C1" to CellValue.Formula("=COUNTIF(A1:A5,\"ap*\")"),
            "C2" to CellValue.Formula("=COUNTIF(A1:A5,\"~*star\")"),
            "C3" to CellValue.Formula("=COUNTIFS(A1:A5,\"ap*\",B1:B5,\"x\")")
        )
        val engine = FormulaEngine(worksheet)
        assertEquals(CellValue.Number(2.0), engine.evaluate(CellAddress.parse("C1")))
        assertEquals(CellValue.Number(1.0), engine.evaluate(CellAddress.parse("C2")))
        assertEquals(CellValue.Number(2.0), engine.evaluate(CellAddress.parse("C3")))
    }

    @Test
    fun evaluatesSumIfsAverageIfsAndCountBlank() {
        val worksheet = sheet(
            "A1" to CellValue.Number(1.0),
            "A2" to CellValue.Number(2.0),
            "A3" to CellValue.Number(3.0),
            "A4" to CellValue.Blank,
            "B1" to CellValue.Text("x"),
            "B2" to CellValue.Text("y"),
            "B3" to CellValue.Text("x"),
            "B4" to CellValue.Text("x"),
            "C1" to CellValue.Number(10.0),
            "C2" to CellValue.Number(20.0),
            "C3" to CellValue.Number(30.0),
            "C4" to CellValue.Number(40.0),
            "D1" to CellValue.Formula("=SUMIFS(C1:C4,A1:A4,\">1\",B1:B4,\"x\")"),
            "D2" to CellValue.Formula("=AVERAGEIFS(C1:C4,A1:A4,\">=2\",B1:B4,\"x\")"),
            "D3" to CellValue.Formula("=COUNTBLANK(A1:A4)")
        )
        val engine = FormulaEngine(worksheet)
        assertEquals(CellValue.Number(30.0), engine.evaluate(CellAddress.parse("D1")))
        assertEquals(CellValue.Number(30.0), engine.evaluate(CellAddress.parse("D2")))
        assertEquals(CellValue.Number(1.0), engine.evaluate(CellAddress.parse("D3")))
    }

    @Test
    fun rejectsMismatchedConditionalAggregateRanges() {
        assertEquals(
            CellValue.Error(ErrorCode.VALUE),
            result(
                "A1" to CellValue.Number(1.0),
                "A2" to CellValue.Number(2.0),
                "A3" to CellValue.Number(3.0),
                "B1" to CellValue.Number(10.0),
                "B2" to CellValue.Number(20.0),
                "C1" to CellValue.Formula("=SUMIF(A1:A3,\">0\",B1:B2)"),
                target = "C1"
            )
        )
        assertEquals(
            CellValue.Error(ErrorCode.VALUE),
            result(
                "A1" to CellValue.Number(1.0),
                "A2" to CellValue.Number(2.0),
                "A3" to CellValue.Number(3.0),
                "B1" to CellValue.Text("x"),
                "B2" to CellValue.Text("x"),
                "C1" to CellValue.Formula("=COUNTIFS(A1:A3,\">0\",B1:B2,\"x\")"),
                target = "C1"
            )
        )
    }

    @Test
    fun countIfEmptyCriteriaMatchesOnlyBlankAndEmptyTextCells() {
        val worksheet = sheet(
            "A1" to CellValue.Blank,
            "A2" to CellValue.Text(""),
            "A3" to CellValue.Number(0.0),
            "B1" to CellValue.Formula("=COUNTIF(A1:A3,\"\")"),
            "B2" to CellValue.Formula("=COUNTIF(A1:A3,\"<>\")")
        )
        val engine = FormulaEngine(worksheet)
        assertEquals(CellValue.Number(2.0), engine.evaluate(CellAddress.parse("B1")))
        assertEquals(CellValue.Number(1.0), engine.evaluate(CellAddress.parse("B2")))
    }

    @Test
    fun conditionalFunctionsRequireMatchingRangeDimensionsNotOnlyCellCounts() {
        assertEquals(
            CellValue.Error(ErrorCode.VALUE),
            result(
                "A1" to CellValue.Number(1.0),
                "B1" to CellValue.Number(10.0),
                "A2" to CellValue.Number(2.0),
                "C1" to CellValue.Formula("=SUMIF(A1:B1,\">0\",A1:A2)"),
                target = "C1"
            )
        )
    }

}
