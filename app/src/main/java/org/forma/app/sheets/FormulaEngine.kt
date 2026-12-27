package org.forma.app.sheets

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.pow
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

/**
 * Small, deterministic formula evaluator. It parses formulas into a bounded AST;
 * it never evaluates generated source code or invokes reflection.
 *
 * Initial supported syntax: arithmetic, concatenation, comparisons, cell/range
 * references on the active worksheet, and a documented subset of common functions.
 */
class FormulaEngine(
    private val worksheet: Worksheet,
    private val maxOperations: Int = 20_000,
    private val maxRangeCells: Int = 10_000
) {
    init {
        require(maxOperations in 1..1_000_000)
        require(maxRangeCells in 1..100_000)
    }

    fun evaluate(address: CellAddress): CellValue = evaluateCell(address, linkedSetOf(), OperationBudget(maxOperations))

    private fun evaluateCell(
        address: CellAddress,
        visiting: MutableSet<CellAddress>,
        budget: OperationBudget
    ): CellValue = budget.withDepth {
        budget.consume()
        if (!visiting.add(address)) {
            CellValue.Error(ErrorCode.CIRCULAR)
        } else {
            try {
                when (val value = worksheet.cell(address).value) {
                    is CellValue.Formula -> {
                        try {
                            Parser(value.expression, worksheet, visiting, budget, maxRangeCells, ::evaluateCell).parse()
                        } catch (_: FormulaSyntaxException) {
                            CellValue.Error(ErrorCode.VALUE)
                        } catch (_: FormulaLimitException) {
                            CellValue.Error(ErrorCode.NUM)
                        } catch (_: IllegalArgumentException) {
                            CellValue.Error(ErrorCode.VALUE)
                        }
                    }
                    else -> value
                }
            } finally {
                visiting.remove(address)
            }
        }
    }

    private class OperationBudget(private val limit: Int, private val maxDepth: Int = 128) {
        private var used = 0
        private var depth = 0

        fun consume() {
            used += 1
            if (used > limit) throw FormulaLimitException()
        }

        fun <T> withDepth(block: () -> T): T {
            depth++
            if (depth > maxDepth) {
                depth--
                throw FormulaLimitException()
            }
            return try {
                block()
            } finally {
                depth--
            }
        }
    }

    private class FormulaLimitException : RuntimeException()
    private class FormulaSyntaxException : RuntimeException()

    private sealed interface Node {
        data class Literal(val value: CellValue) : Node
        data class Reference(val address: CellAddress) : Node
        data class Range(val start: CellAddress, val end: CellAddress) : Node
        data class Unary(val operator: String, val operand: Node) : Node
        data class Binary(val operator: String, val left: Node, val right: Node) : Node
        data class Function(val name: String, val arguments: List<Node>) : Node
    }

    private enum class TokenType { NUMBER, STRING, IDENTIFIER, OPERATOR, LEFT_PAREN, RIGHT_PAREN, COMMA, COLON, END }
    private data class Token(val type: TokenType, val text: String)

    private class Lexer(private val source: String) {
        private var index = 0

        fun tokenize(): List<Token> {
            val tokens = ArrayList<Token>()
            while (index < source.length) {
                val char = source[index]
                if (char.isWhitespace()) {
                    index++
                    continue
                }
                when {
                    char.isDigit() || (char == '.' && peek(1)?.isDigit() == true) -> tokens += number()
                    char == '"' -> tokens += string()
                    char.isLetter() || char == '_' || char == '$' -> tokens += identifier()
                    char == '(' -> { tokens += Token(TokenType.LEFT_PAREN, "("); index++ }
                    char == ')' -> { tokens += Token(TokenType.RIGHT_PAREN, ")"); index++ }
                    char == ',' -> { tokens += Token(TokenType.COMMA, ","); index++ }
                    char == ':' -> { tokens += Token(TokenType.COLON, ":"); index++ }
                    char in "+-*/^&=<>" -> tokens += operator()
                    else -> throw FormulaSyntaxException()
                }
                if (tokens.size > 2_000) throw FormulaLimitException()
            }
            tokens += Token(TokenType.END, "")
            return tokens
        }

        private fun number(): Token {
            val start = index
            var decimalSeen = false
            while (index < source.length) {
                val c = source[index]
                if (c.isDigit()) index++
                else if (c == '.' && !decimalSeen) { decimalSeen = true; index++ }
                else break
            }
            if (index < source.length && source[index] in "eE") {
                index++
                if (index < source.length && source[index] in "+-") index++
                val exponentStart = index
                while (index < source.length && source[index].isDigit()) index++
                if (index == exponentStart) throw FormulaSyntaxException()
            }
            return Token(TokenType.NUMBER, source.substring(start, index))
        }

        private fun string(): Token {
            index++
            val result = StringBuilder()
            while (index < source.length) {
                val char = source[index++]
                if (char == '"') {
                    if (index < source.length && source[index] == '"') {
                        result.append('"')
                        index++
                    } else {
                        return Token(TokenType.STRING, result.toString())
                    }
                } else {
                    result.append(char)
                }
                if (result.length > WorkbookLimits.MAX_CELL_TEXT_LENGTH) throw FormulaLimitException()
            }
            throw FormulaSyntaxException()
        }

        private fun identifier(): Token {
            val start = index
            while (index < source.length && (source[index].isLetterOrDigit() || source[index] in "_.$")) index++
            return Token(TokenType.IDENTIFIER, source.substring(start, index))
        }

        private fun operator(): Token {
            val first = source[index++]
            val second = when {
                index < source.length && source[index] == '=' && first in "<>=" -> {
                    index++
                    "="
                }
                first == '<' && index < source.length && source[index] == '>' -> {
                    index++
                    ">"
                }
                else -> ""
            }
            return Token(TokenType.OPERATOR, "$first$second")
        }

        private fun peek(offset: Int): Char? = source.getOrNull(index + offset)
    }

    private class Parser(
        formula: String,
        private val worksheet: Worksheet,
        private val visiting: MutableSet<CellAddress>,
        private val budget: OperationBudget,
        private val maxRangeCells: Int,
        private val resolveCell: (CellAddress, MutableSet<CellAddress>, OperationBudget) -> CellValue
    ) {
        private val tokens: List<Token>
        private var position = 0
        private var parseDepth = 0
        private val maxParseDepth = 128

        init {
            require(formula.length <= WorkbookLimits.MAX_FORMULA_LENGTH)
            tokens = Lexer(formula.removePrefix("=")).tokenize()
        }

        fun parse(): CellValue {
            val node = expression(0)
            if (current().type != TokenType.END) throw FormulaSyntaxException()
            return evaluateNode(node)
        }

        private fun expression(minPrecedence: Int): Node {
            parseDepth++
            if (parseDepth > maxParseDepth) {
                parseDepth--
                throw FormulaLimitException()
            }
            return try {
                budget.consume()
                var left = prefix()
                while (current().type == TokenType.OPERATOR) {
                    val operator = current().text
                    val precedence = precedence(operator)
                    if (precedence < minPrecedence) break
                    advance()
                    val right = expression(precedence + if (operator == "^") 0 else 1)
                    left = Node.Binary(operator, left, right)
                }
                left
            } finally {
                parseDepth--
            }
        }

        private fun prefix(): Node {
            val token = current()
            return when (token.type) {
                TokenType.NUMBER -> {
                    advance()
                    val value = token.text.toDoubleOrNull() ?: throw FormulaSyntaxException()
                    if (!value.isFinite()) throw FormulaSyntaxException()
                    Node.Literal(CellValue.Number(value))
                }
                TokenType.STRING -> { advance(); Node.Literal(CellValue.Text(token.text)) }
                TokenType.OPERATOR -> {
                    if (token.text != "+" && token.text != "-") throw FormulaSyntaxException()
                    advance()
                    Node.Unary(token.text, expression(5))
                }
                TokenType.LEFT_PAREN -> {
                    advance()
                    val value = expression(0)
                    expect(TokenType.RIGHT_PAREN)
                    value
                }
                TokenType.IDENTIFIER -> identifierNode()
                else -> throw FormulaSyntaxException()
            }
        }

        private fun identifierNode(): Node {
            val identifier = current().text
            advance()
            if (current().type == TokenType.LEFT_PAREN) {
                advance()
                val arguments = ArrayList<Node>()
                if (current().type != TokenType.RIGHT_PAREN) {
                    do {
                        arguments += expression(0)
                        if (current().type != TokenType.COMMA) break
                        advance()
                    } while (true)
                }
                expect(TokenType.RIGHT_PAREN)
                if (arguments.size > 255) throw FormulaLimitException()
                return Node.Function(identifier.uppercase(), arguments)
            }
            if (identifier.equals("TRUE", true)) return Node.Literal(CellValue.BooleanValue(true))
            if (identifier.equals("FALSE", true)) return Node.Literal(CellValue.BooleanValue(false))
            val start = CellAddress.parse(identifier)
            if (current().type == TokenType.COLON) {
                advance()
                val endToken = current()
                if (endToken.type != TokenType.IDENTIFIER) throw FormulaSyntaxException()
                advance()
                val end = CellAddress.parse(endToken.text)
                val rowCount = kotlin.math.abs(end.row - start.row) + 1
                val columnCount = kotlin.math.abs(end.column - start.column) + 1
                if (rowCount.toLong() * columnCount.toLong() > maxRangeCells) throw FormulaLimitException()
                return Node.Range(start, end)
            }
            return Node.Reference(start)
        }

        private fun evaluateNode(node: Node): CellValue {
            budget.consume()
            return when (node) {
                is Node.Literal -> node.value
                is Node.Reference -> resolveCell(node.address, visiting, budget)
                is Node.Range -> CellValue.Error(ErrorCode.VALUE)
                is Node.Unary -> {
                    val value = numeric(evaluateNode(node.operand)) ?: return CellValue.Error(ErrorCode.VALUE)
                    number(if (node.operator == "-") -value else value)
                }
                is Node.Binary -> evaluateBinary(node)
                is Node.Function -> evaluateFunction(node)
            }
        }

        private fun evaluateBinary(node: Node.Binary): CellValue {
            val left = evaluateNode(node.left)
            val right = evaluateNode(node.right)
            if (left is CellValue.Error) return left
            if (right is CellValue.Error) return right
            return when (node.operator) {
                "&" -> concatenateText(left, right)
                "=" -> CellValue.BooleanValue(compareValues(left, right) == 0)
                "<>" -> CellValue.BooleanValue(compareValues(left, right) != 0)
                "<" -> CellValue.BooleanValue(compareValues(left, right) < 0)
                ">" -> CellValue.BooleanValue(compareValues(left, right) > 0)
                "<=" -> CellValue.BooleanValue(compareValues(left, right) <= 0)
                ">=" -> CellValue.BooleanValue(compareValues(left, right) >= 0)
                else -> {
                    val a = numeric(left) ?: return CellValue.Error(ErrorCode.VALUE)
                    val b = numeric(right) ?: return CellValue.Error(ErrorCode.VALUE)
                    when (node.operator) {
                        "+" -> number(a + b)
                        "-" -> number(a - b)
                        "*" -> number(a * b)
                        "/" -> if (b == 0.0) CellValue.Error(ErrorCode.DIV_ZERO) else number(a / b)
                        "^" -> number(a.pow(b))
                        else -> CellValue.Error(ErrorCode.VALUE)
                    }
                }
            }
        }

        private fun evaluateFunction(node: Node.Function): CellValue {
            if (node.name == "IF") {
                if (node.arguments.size !in 2..3) return CellValue.Error(ErrorCode.VALUE)
                val conditionValue = evaluateNode(node.arguments[0])
                if (conditionValue is CellValue.Error) return conditionValue
                val condition = truthy(conditionValue) ?: return CellValue.Error(ErrorCode.VALUE)
                return if (condition) evaluateNode(node.arguments[1])
                else node.arguments.getOrNull(2)?.let(::evaluateNode) ?: CellValue.BooleanValue(false)
            }
            if (node.name == "IFERROR") {
                if (node.arguments.size != 2) return CellValue.Error(ErrorCode.VALUE)
                val value = evaluateNode(node.arguments[0])
                return if (value is CellValue.Error) evaluateNode(node.arguments[1]) else value
            }
            if (node.name == "AND" || node.name == "OR") {
                if (node.arguments.isEmpty()) return CellValue.Error(ErrorCode.VALUE)
                for (argument in node.arguments) {
                    val values = collectArgumentValues(argument) ?: return CellValue.Error(ErrorCode.VALUE)
                    for (value in values) {
                        if (value is CellValue.Error) return value
                        val boolean = truthy(value) ?: return CellValue.Error(ErrorCode.VALUE)
                        if (node.name == "AND" && !boolean) return CellValue.BooleanValue(false)
                        if (node.name == "OR" && boolean) return CellValue.BooleanValue(true)
                    }
                }
                return CellValue.BooleanValue(node.name == "AND")
            }
            if (node.name == "NOT") {
                if (node.arguments.size != 1) return CellValue.Error(ErrorCode.VALUE)
                val value = evaluateNode(node.arguments[0])
                if (value is CellValue.Error) return value
                return truthy(value)?.let { CellValue.BooleanValue(!it) } ?: CellValue.Error(ErrorCode.VALUE)
            }
            if (node.name == "LEN") {
                if (node.arguments.size != 1) return CellValue.Error(ErrorCode.VALUE)
                val value = evaluateNode(node.arguments[0])
                if (value is CellValue.Error) return value
                val text = asText(value)
                return number(text.codePointCount(0, text.length).toDouble())
            }
            if (node.name == "LEFT" || node.name == "RIGHT" || node.name == "MID") {
                val validCount = if (node.name == "MID") node.arguments.size == 3 else node.arguments.size in 1..2
                if (!validCount) return CellValue.Error(ErrorCode.VALUE)
                val rawText = evaluateNode(node.arguments[0])
                if (rawText is CellValue.Error) return rawText
                val points = asText(rawText).codePoints().toArray()
                val countNode = if (node.name == "MID") node.arguments[2] else node.arguments.getOrNull(1)
                val count = if (countNode == null) 1 else {
                    val raw = evaluateNode(countNode)
                    if (raw is CellValue.Error) return raw
                    val number = numeric(raw) ?: return CellValue.Error(ErrorCode.VALUE)
                    if (number % 1.0 != 0.0 || number !in 0.0..32767.0) return CellValue.Error(ErrorCode.VALUE)
                    number.toInt()
                }
                val startIndex = if (node.name == "MID") {
                    val raw = evaluateNode(node.arguments[1])
                    if (raw is CellValue.Error) return raw
                    val number = numeric(raw) ?: return CellValue.Error(ErrorCode.VALUE)
                    if (number % 1.0 != 0.0 || number !in 1.0..32768.0) return CellValue.Error(ErrorCode.VALUE)
                    number.toInt() - 1
                } else if (node.name == "LEFT") 0 else (points.size - count).coerceAtLeast(0)
                val endIndex = (startIndex + count).coerceAtMost(points.size)
                val safeStart = startIndex.coerceAtMost(points.size)
                val result = points.copyOfRange(safeStart, endIndex)
                val output = StringBuilder()
                result.forEach { output.appendCodePoint(it) }
                return CellValue.Text(output.toString())
            }
            if (node.name == "CONCAT" || node.name == "CONCATENATE") {
                val values = node.arguments.flatMap { collectArgumentValues(it) ?: return CellValue.Error(ErrorCode.VALUE) }
                values.firstOrNull { it is CellValue.Error }?.let { return it }

                // Enforce the cell text limit while appending. Building the full
                // concatenation before checking its length can allocate hundreds
                // of megabytes from a bounded range of large imported cells.
                val result = StringBuilder()
                for (value in values) {
                    val part = asText(value)
                    if (part.length > WorkbookLimits.MAX_CELL_TEXT_LENGTH - result.length) {
                        return CellValue.Error(ErrorCode.VALUE)
                    }
                    result.append(part)
                }
                return CellValue.Text(result.toString())
            }
            if (node.name == "PRODUCT") {
                val values = node.arguments.flatMap { collectArgumentValues(it) ?: return CellValue.Error(ErrorCode.VALUE) }
                values.firstOrNull { it is CellValue.Error }?.let { return it }
                var product = 1.0
                for (value in values) {
                    val operand = numeric(value) ?: continue
                    product *= operand
                    if (!product.isFinite()) return CellValue.Error(ErrorCode.NUM)
                }
                return number(if (values.isEmpty()) 0.0 else product)
            }
            if (node.name == "MOD") {
                if (node.arguments.size != 2) return CellValue.Error(ErrorCode.VALUE)
                val dividendValue = evaluateNode(node.arguments[0])
                if (dividendValue is CellValue.Error) return dividendValue
                val divisorValue = evaluateNode(node.arguments[1])
                if (divisorValue is CellValue.Error) return divisorValue
                val dividend = numeric(dividendValue) ?: return CellValue.Error(ErrorCode.VALUE)
                val divisor = numeric(divisorValue) ?: return CellValue.Error(ErrorCode.VALUE)
                if (divisor == 0.0) return CellValue.Error(ErrorCode.DIV_ZERO)
                var remainder = dividend % divisor
                if (remainder != 0.0 && (remainder < 0.0) != (divisor < 0.0)) remainder += divisor
                return number(remainder)
            }
            if (node.name == "SQRT") {
                if (node.arguments.size != 1) return CellValue.Error(ErrorCode.VALUE)
                val raw = evaluateNode(node.arguments[0])
                if (raw is CellValue.Error) return raw
                val operand = numeric(raw) ?: return CellValue.Error(ErrorCode.VALUE)
                if (operand < 0.0) return CellValue.Error(ErrorCode.NUM)
                return number(kotlin.math.sqrt(operand))
            }
            if (node.name == "POWER") {
                if (node.arguments.size != 2) return CellValue.Error(ErrorCode.VALUE)
                val baseValue = evaluateNode(node.arguments[0])
                if (baseValue is CellValue.Error) return baseValue
                val exponentValue = evaluateNode(node.arguments[1])
                if (exponentValue is CellValue.Error) return exponentValue
                val base = numeric(baseValue) ?: return CellValue.Error(ErrorCode.VALUE)
                val exponent = numeric(exponentValue) ?: return CellValue.Error(ErrorCode.VALUE)
                return number(base.pow(exponent))
            }
            if (node.name == "INT") {
                if (node.arguments.size != 1) return CellValue.Error(ErrorCode.VALUE)
                val raw = evaluateNode(node.arguments[0])
                if (raw is CellValue.Error) return raw
                val operand = numeric(raw) ?: return CellValue.Error(ErrorCode.VALUE)
                return number(floor(operand))
            }
            if (node.name == "TRUNC") {
                if (node.arguments.size !in 1..2) return CellValue.Error(ErrorCode.VALUE)
                val rawOperand = evaluateNode(node.arguments[0])
                if (rawOperand is CellValue.Error) return rawOperand
                val operand = numeric(rawOperand) ?: return CellValue.Error(ErrorCode.VALUE)
                val digits = if (node.arguments.size == 1) 0 else {
                    val rawDigits = evaluateNode(node.arguments[1])
                    if (rawDigits is CellValue.Error) return rawDigits
                    val value = numeric(rawDigits) ?: return CellValue.Error(ErrorCode.VALUE)
                    if (value % 1.0 != 0.0 || value !in -15.0..15.0) return CellValue.Error(ErrorCode.NUM)
                    value.toInt()
                }
                return number(BigDecimal.valueOf(operand).setScale(digits, RoundingMode.DOWN).toDouble())
            }
            if (node.name == "UPPER" || node.name == "LOWER" || node.name == "TRIM") {
                if (node.arguments.size != 1) return CellValue.Error(ErrorCode.VALUE)
                val raw = evaluateNode(node.arguments[0])
                if (raw is CellValue.Error) return raw
                val value = asText(raw)
                val transformed = when (node.name) {
                    "UPPER" -> value.uppercase(Locale.ROOT)
                    "LOWER" -> value.lowercase(Locale.ROOT)
                    else -> {
                        val result = StringBuilder(value.length)
                        var pendingSpace = false
                        for (character in value) {
                            if (character == ' ') {
                                if (result.isNotEmpty()) pendingSpace = true
                            } else {
                                if (pendingSpace) result.append(' ')
                                result.append(character)
                                pendingSpace = false
                            }
                        }
                        result.toString()
                    }
                }
                return try {
                    CellValue.Text(transformed)
                } catch (_: IllegalArgumentException) {
                    CellValue.Error(ErrorCode.VALUE)
                }
            }
            if (node.name == "ABS") {
                if (node.arguments.size != 1) return CellValue.Error(ErrorCode.VALUE)
                val raw = evaluateNode(node.arguments[0])
                if (raw is CellValue.Error) return raw
                val operand = numeric(raw) ?: return CellValue.Error(ErrorCode.VALUE)
                return number(abs(operand))
            }
            if (node.name == "ROUND") {
                if (node.arguments.size !in 1..2) return CellValue.Error(ErrorCode.VALUE)
                val rawOperand = evaluateNode(node.arguments[0])
                if (rawOperand is CellValue.Error) return rawOperand
                val operand = numeric(rawOperand) ?: return CellValue.Error(ErrorCode.VALUE)
                val digitsValue = if (node.arguments.size == 1) 0.0 else {
                    val rawDigits = evaluateNode(node.arguments[1])
                    if (rawDigits is CellValue.Error) return rawDigits
                    numeric(rawDigits) ?: return CellValue.Error(ErrorCode.VALUE)
                }
                if (digitsValue % 1.0 != 0.0 || digitsValue !in -15.0..15.0) return CellValue.Error(ErrorCode.NUM)
                val factor = 10.0.pow(digitsValue)
                val rounded = floor(abs(operand) * factor + 0.5) / factor
                return number(if (operand < 0.0) -rounded else rounded)
            }
            if (node.name == "COUNTBLANK") return evaluateCountBlank(node)
            if (node.name == "COUNTIF") return evaluateCountIf(node)
            if (node.name == "SUMIF") return evaluateConditionalAggregate(node, average = false)
            if (node.name == "AVERAGEIF") return evaluateConditionalAggregate(node, average = true)
            if (node.name == "COUNTIFS") return evaluateCountIfs(node)
            if (node.name == "SUMIFS") return evaluateConditionalAggregateIfs(node, average = false)
            if (node.name == "AVERAGEIFS") return evaluateConditionalAggregateIfs(node, average = true)

            val flattened = node.arguments.flatMap { argument ->
                collectArgumentValues(argument) ?: return CellValue.Error(ErrorCode.VALUE)
            }
            flattened.firstOrNull { it is CellValue.Error }?.let { return it }
            val numbers = flattened.mapNotNull(::numeric)
            return when (node.name) {
                "SUM" -> number(numbers.sum())
                "AVERAGE" -> if (numbers.isEmpty()) CellValue.Error(ErrorCode.DIV_ZERO) else number(numbers.average())
                "MIN" -> number(numbers.minOrNull() ?: 0.0)
                "MAX" -> number(numbers.maxOrNull() ?: 0.0)
                "COUNT" -> number(flattened.count { it is CellValue.Number }.toDouble())
                "COUNTA" -> number(flattened.count { it != CellValue.Blank }.toDouble())
                else -> CellValue.Error(ErrorCode.NAME)
            }
        }

        private data class Criteria(
            val operator: String,
            val expected: CellValue,
            val wildcardTokens: List<WildcardToken>?
        )

        private sealed interface WildcardToken {
            data class Literal(val codePoint: Int) : WildcardToken
            data object AnyOne : WildcardToken
            data object AnyMany : WildcardToken
        }

        private fun evaluateCountBlank(node: Node.Function): CellValue {
            if (node.arguments.size != 1) return CellValue.Error(ErrorCode.VALUE)
            val range = collectRangeValues(node.arguments[0]) ?: return CellValue.Error(ErrorCode.VALUE)
            val count = range.values.count { it == CellValue.Blank || (it is CellValue.Text && it.value.isEmpty()) }
            return number(count.toDouble())
        }

        private fun evaluateCountIf(node: Node.Function): CellValue {
            if (node.arguments.size != 2) return CellValue.Error(ErrorCode.VALUE)
            val range = collectRangeValues(node.arguments[0]) ?: return CellValue.Error(ErrorCode.VALUE)
            val rawCriteria = evaluateNode(node.arguments[1])
            if (rawCriteria is CellValue.Error) return rawCriteria
            val criteria = parseCriteria(rawCriteria) ?: return CellValue.Error(ErrorCode.VALUE)
            val count = range.values.count { matchesCriteria(it, criteria) }
            return number(count.toDouble())
        }

        private fun evaluateConditionalAggregate(
            node: Node.Function,
            average: Boolean
        ): CellValue {
            if (node.arguments.size !in 2..3) return CellValue.Error(ErrorCode.VALUE)
            val criteriaRange = collectRangeValues(node.arguments[0]) ?: return CellValue.Error(ErrorCode.VALUE)
            val rawCriteria = evaluateNode(node.arguments[1])
            if (rawCriteria is CellValue.Error) return rawCriteria
            val criteria = parseCriteria(rawCriteria) ?: return CellValue.Error(ErrorCode.VALUE)
            val aggregateRange = if (node.arguments.size == 3) {
                collectRangeValues(node.arguments[2]) ?: return CellValue.Error(ErrorCode.VALUE)
            } else {
                criteriaRange
            }
            if (aggregateRange.rowCount != criteriaRange.rowCount ||
                aggregateRange.columnCount != criteriaRange.columnCount
            ) return CellValue.Error(ErrorCode.VALUE)

            var sum = 0.0
            var numericCount = 0
            for (index in criteriaRange.values.indices) {
                if (!matchesCriteria(criteriaRange.values[index], criteria)) continue
                when (val value = aggregateRange.values[index]) {
                    is CellValue.Error -> return value
                    is CellValue.Number -> {
                        sum += value.value
                        numericCount++
                        if (!sum.isFinite()) return CellValue.Error(ErrorCode.NUM)
                    }
                    else -> Unit
                }
            }
            return if (average) {
                if (numericCount == 0) CellValue.Error(ErrorCode.DIV_ZERO)
                else number(sum / numericCount)
            } else {
                number(sum)
            }
        }

        private fun evaluateCountIfs(node: Node.Function): CellValue {
            if (node.arguments.size < 2 || node.arguments.size % 2 != 0) {
                return CellValue.Error(ErrorCode.VALUE)
            }
            val ranges = ArrayList<RangeValues>(node.arguments.size / 2)
            val criteria = ArrayList<Criteria>(node.arguments.size / 2)
            for (index in node.arguments.indices step 2) {
                val range = collectRangeValues(node.arguments[index]) ?: return CellValue.Error(ErrorCode.VALUE)
                val rawCriteria = evaluateNode(node.arguments[index + 1])
                if (rawCriteria is CellValue.Error) return rawCriteria
                ranges += range
                criteria += parseCriteria(rawCriteria) ?: return CellValue.Error(ErrorCode.VALUE)
            }
            val expectedRows = ranges.first().rowCount
            val expectedColumns = ranges.first().columnCount
            if (ranges.any { it.rowCount != expectedRows || it.columnCount != expectedColumns }) {
                return CellValue.Error(ErrorCode.VALUE)
            }

            var count = 0
            for (index in ranges.first().values.indices) {
                var matchesAll = true
                for (rangeIndex in ranges.indices) {
                    if (!matchesCriteria(ranges[rangeIndex].values[index], criteria[rangeIndex])) {
                        matchesAll = false
                        break
                    }
                }
                if (matchesAll) count++
            }
            return number(count.toDouble())
        }

        private fun evaluateConditionalAggregateIfs(
            node: Node.Function,
            average: Boolean
        ): CellValue {
            if (node.arguments.size < 3 || (node.arguments.size - 1) % 2 != 0) {
                return CellValue.Error(ErrorCode.VALUE)
            }
            val aggregateRange = collectRangeValues(node.arguments[0]) ?: return CellValue.Error(ErrorCode.VALUE)
            val ranges = ArrayList<RangeValues>((node.arguments.size - 1) / 2)
            val criteria = ArrayList<Criteria>((node.arguments.size - 1) / 2)
            for (index in 1 until node.arguments.size step 2) {
                val range = collectRangeValues(node.arguments[index]) ?: return CellValue.Error(ErrorCode.VALUE)
                val rawCriteria = evaluateNode(node.arguments[index + 1])
                if (rawCriteria is CellValue.Error) return rawCriteria
                ranges += range
                criteria += parseCriteria(rawCriteria) ?: return CellValue.Error(ErrorCode.VALUE)
            }
            if (ranges.any {
                    it.rowCount != aggregateRange.rowCount ||
                        it.columnCount != aggregateRange.columnCount
                }
            ) return CellValue.Error(ErrorCode.VALUE)

            var sum = 0.0
            var numericCount = 0
            for (index in aggregateRange.values.indices) {
                var matchesAll = true
                for (rangeIndex in ranges.indices) {
                    if (!matchesCriteria(ranges[rangeIndex].values[index], criteria[rangeIndex])) {
                        matchesAll = false
                        break
                    }
                }
                if (!matchesAll) continue
                when (val value = aggregateRange.values[index]) {
                    is CellValue.Error -> return value
                    is CellValue.Number -> {
                        sum += value.value
                        numericCount++
                        if (!sum.isFinite()) return CellValue.Error(ErrorCode.NUM)
                    }
                    else -> Unit
                }
            }
            return if (average) {
                if (numericCount == 0) CellValue.Error(ErrorCode.DIV_ZERO)
                else number(sum / numericCount)
            } else {
                number(sum)
            }
        }

        private data class RangeValues(
            val rowCount: Int,
            val columnCount: Int,
            val values: List<CellValue>
        )

        private fun collectRangeValues(node: Node): RangeValues? {
            val start: CellAddress
            val end: CellAddress
            when (node) {
                is Node.Reference -> {
                    start = node.address
                    end = node.address
                }
                is Node.Range -> {
                    start = node.start
                    end = node.end
                }
                else -> return null
            }
            val firstRow = min(start.row, end.row)
            val lastRow = max(start.row, end.row)
            val firstColumn = min(start.column, end.column)
            val lastColumn = max(start.column, end.column)
            val count = (lastRow - firstRow + 1).toLong() * (lastColumn - firstColumn + 1).toLong()
            if (count > maxRangeCells) throw FormulaLimitException()
            val result = ArrayList<CellValue>(count.toInt())
            for (row in firstRow..lastRow) {
                for (column in firstColumn..lastColumn) {
                    budget.consume()
                    result += resolveCell(CellAddress(row, column), visiting, budget)
                }
            }
            return RangeValues(lastRow - firstRow + 1, lastColumn - firstColumn + 1, result)
        }

        private fun parseCriteria(value: CellValue): Criteria? {
            if (value is CellValue.Error) return null
            if (value !is CellValue.Text) return Criteria("=", value, null)

            val prefixes = listOf(">=", "<=", "<>", ">", "<", "=")
            val operator = prefixes.firstOrNull { value.value.startsWith(it) } ?: "="
            val raw = if (operator == "=" && !value.value.startsWith("=")) {
                value.value.trim()
            } else {
                value.value.substring(operator.length).trim()
            }
            val wildcardTokens = if (operator == "=" || operator == "<>") parseWildcardTokens(raw) else null
            val unescaped = unescapeCriteriaText(raw)
            val expected = when {
                unescaped.isEmpty() -> CellValue.Blank
                unescaped.equals("TRUE", ignoreCase = true) -> CellValue.BooleanValue(true)
                unescaped.equals("FALSE", ignoreCase = true) -> CellValue.BooleanValue(false)
                else -> unescaped.toDoubleOrNull()
                    ?.takeIf { it.isFinite() }
                    ?.let(CellValue::Number)
                    ?: CellValue.Text(unescaped)
            }
            return Criteria(operator, expected, wildcardTokens)
        }

        private fun parseWildcardTokens(pattern: String): List<WildcardToken>? {
            val points = pattern.uppercase(Locale.ROOT).codePoints().toArray()
            val tokens = ArrayList<WildcardToken>(points.size)
            var hasWildcard = false
            var index = 0
            while (index < points.size) {
                when (val point = points[index]) {
                    '~'.code -> {
                        val next = points.getOrNull(index + 1)
                        if (next == '*'.code || next == '?'.code || next == '~'.code) {
                            tokens += WildcardToken.Literal(next)
                            index += 2
                        } else {
                            tokens += WildcardToken.Literal(point)
                            index++
                        }
                    }
                    '*'.code -> {
                        tokens += WildcardToken.AnyMany
                        hasWildcard = true
                        index++
                    }
                    '?'.code -> {
                        tokens += WildcardToken.AnyOne
                        hasWildcard = true
                        index++
                    }
                    else -> {
                        tokens += WildcardToken.Literal(point)
                        index++
                    }
                }
            }
            return if (hasWildcard) tokens else null
        }

        private fun unescapeCriteriaText(value: String): String {
            val result = StringBuilder(value.length)
            var index = 0
            while (index < value.length) {
                if (value[index] == '~' && index + 1 < value.length &&
                    value[index + 1] in charArrayOf('*', '?', '~')
                ) {
                    result.append(value[index + 1])
                    index += 2
                } else {
                    result.append(value[index])
                    index++
                }
            }
            return result.toString()
        }

        private fun matchesCriteria(value: CellValue, criteria: Criteria): Boolean {
            if (value is CellValue.Error) return false
            if (criteria.expected == CellValue.Blank &&
                (criteria.operator == "=" || criteria.operator == "<>")
            ) {
                val isBlank = value == CellValue.Blank || (value is CellValue.Text && value.value.isEmpty())
                return if (criteria.operator == "=") isBlank else !isBlank
            }
            val wildcardTokens = criteria.wildcardTokens
            if (wildcardTokens != null) {
                val text = (value as? CellValue.Text)?.value ?: return false
                val matched = wildcardMatches(text, wildcardTokens)
                return if (criteria.operator == "<>") !matched else matched
            }

            val comparison = compareCriteriaValues(value, criteria.expected)
            if (comparison == null) return criteria.operator == "<>"
            return when (criteria.operator) {
                "=" -> comparison == 0
                "<>" -> comparison != 0
                ">" -> comparison > 0
                "<" -> comparison < 0
                ">=" -> comparison >= 0
                "<=" -> comparison <= 0
                else -> false
            }
        }

        private fun compareCriteriaValues(actual: CellValue, expected: CellValue): Int? {
            if (actual is CellValue.Error || expected is CellValue.Error) return null
            if (actual is CellValue.Text && expected is CellValue.Text) {
                return actual.value.compareTo(expected.value, ignoreCase = true)
            }
            val actualNumber = criteriaNumber(actual)
            val expectedNumber = criteriaNumber(expected)
            if (actualNumber != null && expectedNumber != null) {
                return actualNumber.compareTo(expectedNumber)
            }
            if (actual is CellValue.BooleanValue && expected is CellValue.BooleanValue) {
                return actual.value.compareTo(expected.value)
            }
            return null
        }

        private fun criteriaNumber(value: CellValue): Double? = when (value) {
            is CellValue.Number -> value.value
            is CellValue.BooleanValue -> if (value.value) 1.0 else 0.0
            CellValue.Blank -> 0.0
            is CellValue.Text -> value.value.toDoubleOrNull()?.takeIf { it.isFinite() }
            else -> null
        }

        private fun wildcardMatches(value: String, tokens: List<WildcardToken>): Boolean {
            val points = value.uppercase(Locale.ROOT).codePoints().toArray()
            var previous = BooleanArray(points.size + 1)
            previous[0] = true
            for (token in tokens) {
                val current = BooleanArray(points.size + 1)
                when (token) {
                    WildcardToken.AnyMany -> {
                        current[0] = previous[0]
                        for (index in 1..points.size) {
                            budget.consume()
                            current[index] = previous[index] || current[index - 1]
                        }
                    }
                    WildcardToken.AnyOne -> {
                        for (index in 1..points.size) {
                            budget.consume()
                            current[index] = previous[index - 1]
                        }
                    }
                    is WildcardToken.Literal -> {
                        for (index in 1..points.size) {
                            budget.consume()
                            current[index] = previous[index - 1] && points[index - 1] == token.codePoint
                        }
                    }
                }
                previous = current
            }
            return previous[points.size]
        }

        private fun collectArgumentValues(node: Node): List<CellValue>? {
            if (node !is Node.Range) {
                val value = evaluateNode(node)
                return if (value is CellValue.Blank) emptyList() else listOf(value)
            }
            val firstRow = min(node.start.row, node.end.row)
            val lastRow = max(node.start.row, node.end.row)
            val firstColumn = min(node.start.column, node.end.column)
            val lastColumn = max(node.start.column, node.end.column)
            val count = (lastRow - firstRow + 1).toLong() * (lastColumn - firstColumn + 1).toLong()
            if (count > maxRangeCells) throw FormulaLimitException()
            val result = ArrayList<CellValue>(count.toInt())
            for (row in firstRow..lastRow) {
                for (column in firstColumn..lastColumn) {
                    budget.consume()
                    val value = resolveCell(CellAddress(row, column), visiting, budget)
                    if (value !is CellValue.Blank) result += value
                }
            }
            return result
        }

        private fun concatenateText(left: CellValue, right: CellValue): CellValue {
            val leftText = asText(left)
            val rightText = asText(right)
            val maxLength = WorkbookLimits.MAX_CELL_TEXT_LENGTH
            if (rightText.length > maxLength - leftText.length) {
                return CellValue.Error(ErrorCode.VALUE)
            }
            return CellValue.Text(leftText + rightText)
        }

        private fun number(value: Double): CellValue =
            if (value.isFinite()) CellValue.Number(value) else CellValue.Error(ErrorCode.NUM)

        private fun numeric(value: CellValue): Double? = when (value) {
            is CellValue.Number -> value.value
            is CellValue.BooleanValue -> if (value.value) 1.0 else 0.0
            CellValue.Blank -> 0.0
            else -> null
        }

        private fun truthy(value: CellValue): Boolean? = when (value) {
            is CellValue.BooleanValue -> value.value
            is CellValue.Number -> value.value != 0.0
            is CellValue.Text -> when (value.value.uppercase()) { "TRUE" -> true; "FALSE" -> false; else -> null }
            else -> null
        }

        private fun asText(value: CellValue): String = when (value) {
            is CellValue.Text -> value.value
            is CellValue.Number -> value.value.toString()
            is CellValue.BooleanValue -> if (value.value) "TRUE" else "FALSE"
            CellValue.Blank -> ""
            is CellValue.Error -> "#${value.code.name}!"
            is CellValue.Formula -> value.expression
        }

        private fun compareValues(left: CellValue, right: CellValue): Int {
            val a = numeric(left)
            val b = numeric(right)
            if (a != null && b != null) return a.compareTo(b)
            return asText(left).compareTo(asText(right), ignoreCase = true)
        }

        private fun precedence(operator: String): Int = when (operator) {
            "=", "<>", "<", ">", "<=", ">=" -> 1
            "&" -> 2
            "+", "-" -> 3
            "*", "/" -> 4
            "^" -> 5
            else -> -1
        }

        private fun current(): Token = tokens[position]
        private fun advance() { if (position < tokens.lastIndex) position++ }
        private fun expect(type: TokenType) {
            if (current().type != type) throw FormulaSyntaxException()
            advance()
        }
    }
}
