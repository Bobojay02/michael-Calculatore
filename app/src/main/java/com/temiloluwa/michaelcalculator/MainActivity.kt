package com.temiloluwa.michaelcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.temiloluwa.michaelcalculator.ui.theme.MichaelCalculatorTheme
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MichaelCalculatorTheme(darkTheme = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Basic", "Scientific", "Matrix")

    Column(modifier = Modifier.fillMaxSize().padding(top = 32.dp)) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }
        when (selectedTab) {
            0 -> CalculatorScreen(isScientific = false)
            1 -> CalculatorScreen(isScientific = true)
            2 -> MatrixScreen()
        }
    }
}

@Composable
fun CalculatorScreen(isScientific: Boolean) {
    var display by remember { mutableStateOf("0") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = display,
                fontSize = if (display.length > 10) 32.sp else 48.sp,
                color = Color(0xFF212121),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
                lineHeight = 56.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        val buttons = if (isScientific) {
            listOf(
                listOf("sinh", "cosh", "tanh", "e"),
                listOf("nPr", "nCr", "!", "ln"),
                listOf("(", ")", "%", "AC"),
                listOf("sin", "cos", "tan", "C"),
                listOf("log", "√", "∛", "π"),
                listOf("7", "8", "9", "/"),
                listOf("4", "5", "6", "*"),
                listOf("1", "2", "3", "-"),
                listOf("0", ".", "=", "+")
            )
        } else {
            listOf(
                listOf("(", ")", "%", "AC"),
                listOf("7", "8", "9", "/"),
                listOf("4", "5", "6", "*"),
                listOf("1", "2", "3", "-"),
                listOf("0", ".", "=", "+")
            )
        }

        buttons.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 1.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row.forEach { label ->
                    CalcButton(
                        text = label,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            when (label) {
                                "AC" -> display = "0"
                                "C" -> {
                                    display = if (display.length > 1) {
                                        display.substring(0, display.length - 1)
                                    } else {
                                        "0"
                                    }
                                }
                                "=" -> {
                                    display = try {
                                        evaluate(display).toString().let {
                                            if (it.endsWith(".0")) it.substring(0, it.length - 2) else it
                                        }
                                    } catch (_: Exception) {
                                        "Error"
                                    }
                                }
                                else -> display = append(display, label)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MatrixScreen() {
    var size by remember { mutableIntStateOf(2) }
    var matrix by remember(size) { mutableStateOf(List(size) { MutableList(size) { "0" } }) }
    var result by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Matrix Size: ${size}x${size}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (2..4).forEach { s ->
                Button(onClick = { size = s }, colors = ButtonDefaults.buttonColors(
                    containerColor = if (size == s) MaterialTheme.colorScheme.primary else Color.LightGray
                )) {
                    Text(s.toString())
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Matrix Input Grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 0 until size) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (j in 0 until size) {
                        OutlinedTextField(
                            value = matrix[i][j],
                            onValueChange = { newValue ->
                                val newMatrix = matrix.map { it.toMutableList() }
                                newMatrix[i][j] = newValue
                                matrix = newMatrix
                            },
                            modifier = Modifier.weight(1f).height(56.dp),
                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                            singleLine = true
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                result = try {
                    "Det: ${calculateDeterminant(matrix.map { row -> row.map { it.toDoubleOrNull() ?: 0.0 } })}"
                } catch (e: Exception) {
                    "Error"
                }
            }) { Text("Det") }
            
            Button(onClick = {
                result = try {
                    val inv = invertMatrix(matrix.map { row -> row.map { it.toDoubleOrNull() ?: 0.0 } })
                    "Inverse:\n" + inv.joinToString("\n") { row -> row.joinToString("  ") { "%.2f".format(it) } }
                } catch (e: Exception) {
                    "Error or Singular"
                }
            }) { Text("Inv") }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(result, fontSize = 16.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun CalcButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isOperator = text in listOf("/", "*", "-", "+", "=", "^", "%", "nPr", "nCr")
    val isFunction = text in listOf("sin", "cos", "tan", "sinh", "cosh", "tanh", "log", "ln", "C", "AC", "√", "∛", "(", ")", "π", "e", "!")

    val containerColor = when {
        isOperator -> Color(0xFFFF9800)
        isFunction -> Color(0xFFE0E0E0)
        else -> Color(0xFFF5F5F5)
    }

    val contentColor = when {
        isOperator -> Color.White
        text == "AC" -> Color(0xFFD32F2F)
        else -> Color.Black
    }

    Button(
        onClick = onClick,
        modifier = modifier.aspectRatio(1.2f),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            fontSize = if (text.length > 3) 10.sp else 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun append(current: String, value: String): String {
    if (value == "." && current.contains(".")) {
        val parts = current.split(Regex("[+\\-*/^()%PC]"))
        if (parts.last().contains(".")) return current
    }
    
    val toAppend = when (value) {
        "π" -> "π"
        "e" -> "e"
        "nPr" -> "P"
        "nCr" -> "C"
        "!" -> "!"
        "sin", "cos", "tan", "sinh", "cosh", "tanh", "log", "ln" -> "$value("
        else -> value
    }

    return if (current == "0" && value !in listOf(".", "(", "sin", "cos", "tan", "sinh", "cosh", "tanh", "log", "ln", "√", "∛")) {
        toAppend
    } else {
        current + toAppend
    }
}

fun evaluate(expression: String): Double {
    val processedExpr = expression
        .replace("π", PI.toString())
        .replace("e", E.toString())
        .replace("√", "sqrt")
        .replace("∛", "cbrt")

    return object : Any() {
        var pos = -1
        var ch = 0

        fun nextChar() {
            ch = if (++pos < processedExpr.length) processedExpr[pos].code else -1
        }

        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < processedExpr.length) throw RuntimeException("Unexpected: " + ch.toChar())
            return x
        }

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                if (eat('+'.code)) x += parseTerm()
                else if (eat('-'.code)) x -= parseTerm()
                else return x
            }
        }

        fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                if (eat('*'.code)) x *= parseFactor()
                else if (eat('/'.code)) x /= parseFactor()
                else if (eat('%'.code)) x %= parseFactor()
                else if (eat('P'.code)) {
                    val r = parseFactor()
                    x = nPr(x, r)
                } else if (eat('C'.code)) {
                    val r = parseFactor()
                    x = nCr(x, r)
                } else return x
            }
        }

        fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()

            var x: Double
            val startPos = pos
            if (eat('('.code)) {
                x = parseExpression()
                eat(')'.code)
            } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
                while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                x = processedExpr.substring(startPos, pos).toDouble()
            } else if (ch >= 'a'.code && ch <= 'z'.code) {
                while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                val func = processedExpr.substring(startPos, pos)
                if (func == "nPr") { // Special handling for infix nPr if needed, but we handle 'P' and 'C'
                    x = parseFactor()
                } else {
                    x = parseFactor()
                    x = when (func) {
                        "sqrt" -> sqrt(x)
                        "sin" -> sin(x * PI / 180.0)
                        "cos" -> cos(x * PI / 180.0)
                        "tan" -> tan(x * PI / 180.0)
                        "sinh" -> sinh(x)
                        "cosh" -> cosh(x)
                        "tanh" -> tanh(x)
                        "log" -> log10(x)
                        "ln" -> ln(x)
                        "cbrt" -> x.pow(1.0 / 3.0)
                        else -> throw RuntimeException("Unknown function: $func")
                    }
                }
            } else {
                throw RuntimeException("Unexpected: " + ch.toChar())
            }

            if (eat('^'.code)) x = x.pow(parseFactor())
            if (eat('!'.code)) x = factorial(x.toInt()).toDouble()

            return x
        }
    }.parse()
}

fun factorial(n: Int): Double {
    if (n < 0) return 0.0
    var res = 1.0
    for (i in 1..n) res *= i
    return res
}

fun nPr(n: Double, r: Double): Double {
    if (n < r) return 0.0
    return factorial(n.toInt()) / factorial((n - r).toInt())
}

fun nCr(n: Double, r: Double): Double {
    if (n < r) return 0.0
    return factorial(n.toInt()) / (factorial(r.toInt()) * factorial((n - r).toInt()))
}

// Matrix Utilities
fun calculateDeterminant(matrix: List<List<Double>>): Double {
    val size = matrix.size
    if (size == 1) return matrix[0][0]
    if (size == 2) return matrix[0][0] * matrix[1][1] - matrix[0][1] * matrix[1][0]
    
    var det = 0.0
    for (i in 0 until size) {
        val subMatrix = matrix.filterIndexed { index, _ -> index != 0 }
            .map { row -> row.filterIndexed { index, _ -> index != i } }
        det += (if (i % 2 == 0) 1 else -1) * matrix[0][i] * calculateDeterminant(subMatrix)
    }
    return det
}

fun invertMatrix(matrix: List<List<Double>>): List<List<Double>> {
    val det = calculateDeterminant(matrix)
    if (det == 0.0) throw Exception("Singular matrix")
    val size = matrix.size
    val adj = List(size) { i ->
        List(size) { j ->
            val subMatrix = matrix.filterIndexed { rowIdx, _ -> rowIdx != j }
                .map { row -> row.filterIndexed { colIdx, _ -> colIdx != i } }
            (if ((i + j) % 2 == 0) 1 else -1) * calculateDeterminant(subMatrix)
        }
    }
    return adj.map { row -> row.map { it / det } }
}
