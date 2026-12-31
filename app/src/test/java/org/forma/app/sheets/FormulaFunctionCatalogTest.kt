package org.forma.app.sheets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormulaFunctionCatalogTest {
    @Test
    fun catalogNamesAreUniqueAndHaveSyntax() {
        val names = FormulaFunctionCatalog.all.map { it.name }
        assertEquals(names.size, names.toSet().size)
        assertTrue(FormulaFunctionCatalog.all.all { it.syntax.isNotBlank() && it.category.isNotBlank() })
    }

    @Test
    fun exposesConditionalAggregateFunctions() {
        val names = FormulaFunctionCatalog.all.map { it.name }.toSet()
        assertTrue(
            names.containsAll(
                setOf("COUNTBLANK", "COUNTIF", "COUNTIFS", "SUMIF", "SUMIFS", "AVERAGEIF", "AVERAGEIFS")
            )
        )
    }

    @Test
    fun quickAccessEntriesArePresentInTheFullCatalog() {
        assertTrue(FormulaFunctionCatalog.quickAccess.all { it in FormulaFunctionCatalog.all })
    }
}
