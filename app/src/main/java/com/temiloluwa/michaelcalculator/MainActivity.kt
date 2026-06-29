package com.temiloluwa.michaelcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
                ScientificCalculatorScreen()
            }
        }
    }
}

@Composable
fun ScientificCalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var formula by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
    ) {
        // Top Display Section (Blue Header)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.25f)
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E88E5), Color(0xFF1565C0))
                    )
                )
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                // Secondary formula display
                Text(
                    text = formula,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Primary Result display
                Text(
                    text = display,
                    color = Color.White,
                    fontSize = if (display.length > 10) 32.sp else 48.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.End,
                    lineHeight = if (display.length > 10) 40.sp else 56.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Button Section
        Column(
            modifier = Modifier
                .weight(0.75f)
                .padding(bottom = 16.dp, start = 12.dp, end = 12.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val buttons = listOf(
                listOf("nPr", "nCr", "!", "e"),
                listOf("sin", "cos", "tan", "π"),
                listOf("log", "ln", "√", "∛"),
                listOf("AC", "C", "(", ")"),
                listOf("7", "8", "9", "/"),
                listOf("4", "5", "6", "*"),
                listOf("1", "2", "3", "-"),
                listOf("0", ".", "^", "%", "+", "=")
            )

            buttons.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { label ->
                        ScientificButton(
                            label = label,
                            modifier = Modifier.weight(if (label == "=" && row.size < 4) 2f else 1f),
                            onClick = {
                                when (label) {
                                    "AC" -> {
                                        display = "0"
                                        formula = ""
                                    }
                                    "C" -> {
                                        display = if (display.length > 1) {
                                            display.substring(0, display.length - 1)
                                        } else {
                                            "0"
                                        }
                                    }
                                    "=" -> {
                                        formula = display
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
}

@Composable
fun ScientificButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isOperator = label in listOf("/", "*", "-", "+", "=", "^", "%")
    val isSpecial = label in listOf("AC", "C")
    val isFunction = label in listOf("sin", "cos", "tan", "log", "ln", "√", "∛", "nPr", "nCr", "!", "(", ")", "π", "e")
    
    val backgroundColor = when {
        label == "=" -> Color(0xFF1565C0)
        isOperator || isSpecial -> Color(0xFFE3F2FD)
        isFunction -> Color(0xFFF5F9FF)
        else -> Color.White
    }

    val contentColor = when {
        label == "=" -> Color.White
        isSpecial -> Color(0xFFD32F2F)
        else -> Color(0xFF1565C0)
    }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = Color(0xFFBBDEFB).copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = if (label.length > 3) 12.sp else if (label in listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9")) 24.sp else 20.sp,
            fontWeight = if (label in "0123456789") FontWeight.Normal else FontWeight.Bold
        )
    }
}

fun append(current: String, value: String): String {
    if ((value == ".") && current.contains(".")) {
        val parts = current.split(Regex("[+\\-*/^()%PC]"))
        if (parts.last().contains(".")) return current
    }
    
    val toAppend = when (value) {
        "π" -> "π"
        "e" -> "e"
        "nPr" -> "P"
        "nCr" -> "C"
        "!" -> "!"
        "sin", "cos", "tan", "log", "ln", "√", "∛" -> {
            when (value) {
                "√" -> "√("
                "∛" -> "∛("
                else -> "$value("
            }
        }
        else -> value
    }

    val isReplacingZero = (current == "0") && (value != ".") && (value != "+") && (value != "-") && (value != "*") && (value != "/") && (value != "^") && (value != "%")
    
    return if (isReplacingZero) {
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
            } else if ((ch >= 'a'.code) && (ch <= 'z'.code)) {
                while ((ch >= 'a'.code) && (ch <= 'z'.code)) {
                    nextChar()
                }
                val func = processedExpr.substring(startPos, pos)
                if (func == "nPr") { 
                    x = parseFactor()
                } else {
                    x = parseFactor()
                    x = when (func) {
                        "sqrt" -> sqrt(x)
                        "sin" -> sin((x * PI) / 180.0)
                        "cos" -> cos((x * PI) / 180.0)
                        "tan" -> {
                            val radians = (x * PI) / 180.0
                            if (abs(cos(radians)) < 1e-10) Double.NaN else tan(radians)
                        }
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
            if (eat('!'.code)) x = factorial(x.toInt())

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
