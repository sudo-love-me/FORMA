package org.forma.app.sheets

internal data class FormulaFunctionInfo(
    val name: String,
    val category: String,
    val syntax: String
)

/**
 * Single source of truth for the functions exposed by the Sheets UI.
 * The evaluator remains the authority for execution; catalog entries are
 * kept in sync with FormulaEngineTest coverage.
 */
internal object FormulaFunctionCatalog {
    val all: List<FormulaFunctionInfo> = listOf(
        FormulaFunctionInfo("SUM", "Math & Trig", "SUM(number1, [number2], …)"),
        FormulaFunctionInfo("AVERAGE", "Statistical", "AVERAGE(number1, [number2], …)"),
        FormulaFunctionInfo("MIN", "Statistical", "MIN(number1, [number2], …)"),
        FormulaFunctionInfo("MAX", "Statistical", "MAX(number1, [number2], …)"),
        FormulaFunctionInfo("COUNT", "Statistical", "COUNT(value1, [value2], …)"),
        FormulaFunctionInfo("COUNTA", "Statistical", "COUNTA(value1, [value2], …)"),
        FormulaFunctionInfo("COUNTBLANK", "Statistical", "COUNTBLANK(range)"),
        FormulaFunctionInfo("COUNTIF", "Statistical", "COUNTIF(range, criteria)"),
        FormulaFunctionInfo("COUNTIFS", "Statistical", "COUNTIFS(criteria_range1, criteria1, …)"),
        FormulaFunctionInfo("SUMIF", "Math & Trig", "SUMIF(range, criteria, [sum_range])"),
        FormulaFunctionInfo("SUMIFS", "Math & Trig", "SUMIFS(sum_range, criteria_range1, criteria1, …)"),
        FormulaFunctionInfo("AVERAGEIF", "Statistical", "AVERAGEIF(range, criteria, [average_range])"),
        FormulaFunctionInfo("AVERAGEIFS", "Statistical", "AVERAGEIFS(average_range, criteria_range1, criteria1, …)"),
        FormulaFunctionInfo("PRODUCT", "Math & Trig", "PRODUCT(number1, [number2], …)"),
        FormulaFunctionInfo("ABS", "Math & Trig", "ABS(number)"),
        FormulaFunctionInfo("MOD", "Math & Trig", "MOD(number, divisor)"),
        FormulaFunctionInfo("SQRT", "Math & Trig", "SQRT(number)"),
        FormulaFunctionInfo("POWER", "Math & Trig", "POWER(number, power)"),
        FormulaFunctionInfo("INT", "Math & Trig", "INT(number)"),
        FormulaFunctionInfo("TRUNC", "Math & Trig", "TRUNC(number, [num_digits])"),
        FormulaFunctionInfo("ROUND", "Math & Trig", "ROUND(number, [num_digits])"),
        FormulaFunctionInfo("IF", "Logical", "IF(logical_test, value_if_true, [value_if_false])"),
        FormulaFunctionInfo("IFERROR", "Logical", "IFERROR(value, value_if_error)"),
        FormulaFunctionInfo("AND", "Logical", "AND(logical1, [logical2], …)"),
        FormulaFunctionInfo("OR", "Logical", "OR(logical1, [logical2], …)"),
        FormulaFunctionInfo("NOT", "Logical", "NOT(logical)"),
        FormulaFunctionInfo("LEN", "Text", "LEN(text)"),
        FormulaFunctionInfo("LEFT", "Text", "LEFT(text, [num_chars])"),
        FormulaFunctionInfo("RIGHT", "Text", "RIGHT(text, [num_chars])"),
        FormulaFunctionInfo("MID", "Text", "MID(text, start_num, num_chars)"),
        FormulaFunctionInfo("CONCAT", "Text", "CONCAT(text1, [text2], …)"),
        FormulaFunctionInfo("CONCATENATE", "Text", "CONCATENATE(text1, [text2], …)"),
        FormulaFunctionInfo("UPPER", "Text", "UPPER(text)"),
        FormulaFunctionInfo("LOWER", "Text", "LOWER(text)"),
        FormulaFunctionInfo("TRIM", "Text", "TRIM(text)")
    )

    val quickAccessNames: List<String> = listOf("SUM", "AVERAGE", "MIN", "MAX", "COUNT", "IF")

    val quickAccess: List<FormulaFunctionInfo> = quickAccessNames.mapNotNull { name ->
        all.firstOrNull { it.name == name }
    }
}
