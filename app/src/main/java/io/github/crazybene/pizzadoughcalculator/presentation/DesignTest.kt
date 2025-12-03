import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.crazybene.pizzadoughcalculator.R

data class Dough(
    val id: Int,
    val name: String,
    val weight: Int,
    var amount: Int = 0
)

data class Ingredients(
    val mehl: Float,
    val wasser: Float,
    val salz: Float,
    val hefe: Float,
    val oil: Float,
    val zucker: Float
)

@Preview
@Composable
fun PizzaTeigBerechner() {
    var doughs by remember {
        mutableStateOf(listOf(
            Dough(1, "Normal", 180, 0),
            Dough(2, "Groß/Dicker", 200, 0),
            Dough(3, "Blech", 250, 0)
        ))
    }
    var customDoughs by remember { mutableStateOf(listOf(
        Dough(4, "other", 0, 0)
    )) }
    var nextId by remember { mutableStateOf(5) }

    fun calculateIngredients(): Ingredients {
        val totalWeight = (doughs + customDoughs).sumOf { it.weight * it.amount }
        return Ingredients(
            mehl = totalWeight * 0.6f,
            wasser = totalWeight * 0.36f,
            salz = totalWeight * 0.018f,
            hefe = totalWeight * 0.004f,
            oil = totalWeight * 0.018f,
            zucker = totalWeight * 0.004f
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1F2937),
                        Color(0xFF111827),
                        Color(0xFF1F2937)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFF97316), Color(0xFFEF4444))
                        )
                    )
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF111827))
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text("🍕", fontSize = 32.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Pizza Teig Berechner",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                "(für Samstags)",
                fontSize = 14.sp,
                color = Color(0xFF9CA3AF)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Dough Items
            doughs.forEach { dough ->
                DoughRow(
                    dough = dough,
                    onAmountChange = { delta ->
                        doughs = doughs.map {
                            if (it.id == dough.id) it.copy(amount = maxOf(0, it.amount + delta))
                            else it
                        }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Custom Doughs
            customDoughs.forEach { dough ->
                DoughRow(
                    dough = dough,
                    isCustom = true,
                    onAmountChange = { delta ->
                        customDoughs = customDoughs.map {
                            if (it.id == dough.id) it.copy(amount = maxOf(0, it.amount + delta))
                            else it
                        }
                    },
                    onWeightChange = { newWeight ->
                        customDoughs = customDoughs.map {
                            if (it.id == dough.id) it.copy(weight = newWeight)
                            else it
                        }
                    },
                    onDelete = {
                        customDoughs = customDoughs.filter { it.id != dough.id }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Add Custom Button
            OutlinedButton(
                onClick = {
                    customDoughs = customDoughs + Dough(nextId, "other", 0, 0)
                    nextId++
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0xFF1E40AF).copy(alpha = 0.2f)
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6))
                    )
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.add),
                    contentDescription = "Add",
                    tint = Color(0xFF60A5FA)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Ingredients Section
            val ingredients = calculateIngredients()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFF97316).copy(alpha = 0.1f),
                                Color(0xFFEF4444).copy(alpha = 0.1f)
                            )
                        )
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📋", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Zutaten",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    IngredientRow("🌾", "Mehl", ingredients.mehl)
                    Spacer(modifier = Modifier.height(12.dp))
                    IngredientRow("💧", "Wasser", ingredients.wasser)
                    Spacer(modifier = Modifier.height(12.dp))
                    IngredientRow("🧂", "Salz", ingredients.salz)
                    Spacer(modifier = Modifier.height(12.dp))
                    IngredientRow("🦠", "Hefe", ingredients.hefe)
                    Spacer(modifier = Modifier.height(12.dp))
                    IngredientRow("🫒", "Öl", ingredients.oil)
                    Spacer(modifier = Modifier.height(12.dp))
                    IngredientRow("🍬", "Zucker", ingredients.zucker)
                }
            }
        }
    }
}

@Composable
fun DoughRow(
    dough: Dough,
    isCustom: Boolean = false,
    onAmountChange: (Int) -> Unit,
    onWeightChange: ((Int) -> Unit)? = null,
    onDelete: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1F2937), Color(0xFF111827))
                )
            )
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCustom) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFEF4444).copy(alpha = 0.2f))
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.delete),
                                contentDescription = "Delete",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    Column {
                        Text(
                            dough.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )

                        // Weight input for custom doughs
                        if (isCustom && onWeightChange != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = if (dough.weight == 0) "" else dough.weight.toString(),
                                onValueChange = { newValue ->
                                    val weight = newValue.toIntOrNull() ?: 0
                                    onWeightChange(weight)
                                },
                                modifier = Modifier
                                    .width(100.dp)
                                    .height(48.dp),
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 14.sp,
                                    color = Color.White
                                ),
                                suffix = {
                                    Text(
                                        "g",
                                        fontSize = 14.sp,
                                        color = Color(0xFF9CA3AF)
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF6366F1),
                                    unfocusedBorderColor = Color(0xFF4B5563),
                                    cursorColor = Color(0xFF6366F1),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color(0xFF9CA3AF)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )
                        } else {
                            Text(
                                "${dough.weight} g",
                                fontSize = 14.sp,
                                color = Color(0xFF9CA3AF)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = { onAmountChange(-1) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEF4444).copy(alpha = 0.2f))
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.remove),
                            contentDescription = "Decrease amount",
                            tint = Color(0xFFF87171),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        "${dough.amount}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.widthIn(min = 48.dp)
                    )

                    IconButton(
                        onClick = { onAmountChange(1) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF10B981).copy(alpha = 0.2f))
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.add),
                            contentDescription = "Increase amount",
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IngredientRow(emoji: String, name: String, value: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1F2937).copy(alpha = 0.5f))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFD1D5DB)
                )
            }

            Text(
                "${if (value < 10) "%.2f".format(value) else "%.0f".format(value)}g",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}