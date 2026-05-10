package com.example.healthtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import java.time.LocalDate
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.platform.LocalContext
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.sp

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction

data class FoodItem(
    val name: String,
    val unitType: String, // "count", "grams", "cup"
    val defaultQty: Int,
    val caloriesPerUnit: Double,
    val protein: Double,
    val fiber: Double
)

val slotFoodMap = mapOf(
    "Morning" to listOf("Egg", "Tea", "Chapati", "Moong"),
    "Afternoon" to listOf("Chapati", "Moong", "Veg Pulao", "Egg Rice"),
    "Evening" to listOf("Tea", "Chana", "Peanuts"),
    "Night" to listOf("Poha", "Upma", "Noodles")
)


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MainApp()
        }
    }
}

@Composable
fun MainApp() {

    var selectedTab by remember { mutableStateOf(0) }


    val selectedDate = remember { mutableStateOf(LocalDate.now().toString()) }
    val dataByDate = remember {
        mutableStateMapOf<String, MutableMap<String, MutableList<LogItem>>>()
    }
    val currentDayData = dataByDate.getOrPut(selectedDate.value) {
        mutableMapOf(
            "Morning" to mutableStateListOf(),
            "Afternoon" to mutableStateListOf(),
            "Evening" to mutableStateListOf(),
            "Night" to mutableStateListOf()
        )
    }

    val dailyTotal =
        currentDayData.values.flatten().sumOf { it.calories }
    val weeklyData = remember { mutableStateListOf<Int>() }
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Dashboard") },
                    icon = {}
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Log") },
                    icon = {}
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    label = { Text("Insights") },
                    icon = {}
                )
            }
        }
    ) { padding ->

        when (selectedTab) {
            0 -> MainScreen(dailyTotal, selectedDate, dataByDate)
            1 -> LogScreen(
                currentDayData["Morning"]!!,
                currentDayData["Afternoon"]!!,
                currentDayData["Evening"]!!,
                currentDayData["Night"]!!,
                padding,
                selectedDate
            )
            2 -> InsightsScreen()
        }
    }
}

@Composable
fun MainScreen(
    dailyTotal: Int,
    selectedDate: MutableState<String>,
    dataByDate: MutableMap<String, MutableMap<String, MutableList<LogItem>>>
) {
    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
    val context = LocalContext.current
    val targetCalories = 1600
    val remaining = targetCalories - dailyTotal
    val progress = dailyTotal.toFloat() / targetCalories

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(16.dp)
    ) {

        Column {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Dashboard",
                    style = MaterialTheme.typography.headlineMedium
                )

                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Select Date",
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable {

                            val today = LocalDate.now()

                            val datePicker = android.app.DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->

                                    val selected = LocalDate.of(year, month + 1, dayOfMonth)
                                    selectedDate.value = selected.toString()

                                },
                                today.year,
                                today.monthValue - 1,
                                today.dayOfMonth
                            )

                            datePicker.show()
                        }
                )
            }

            Text(
                text = LocalDate.parse(selectedDate.value).format(formatter),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Row {

            Button(onClick = {
                selectedDate.value = LocalDate.now().minusDays(1).toString()
            }) {
                Text("Yesterday")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = {
                selectedDate.value = LocalDate.now().toString()
            }) {
                Text("Today")
            }
        }

        // 🔥 Calories Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                Text("Calories", style = MaterialTheme.typography.titleMedium)

                Spacer(modifier = Modifier.height(8.dp))

                Text("$dailyTotal / $targetCalories kcal")

                Spacer(modifier = Modifier.height(8.dp))

                val progressColor =
                    if (dailyTotal >= targetCalories)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.primary

                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    color = progressColor,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (remaining > 0)
                        "$remaining kcal remaining"
                    else
                        "Limit reached",
                    color = if (remaining > 0)
                        MaterialTheme.colorScheme.onSurface
                    else
                        MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Protein placeholder (future)
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Protein")
                Text("Coming soon")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))


        Spacer(modifier = Modifier.height(16.dp))

        val last7Days = (0..6).map {
            LocalDate.now().minusDays(it.toLong()).toString()
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {

                Text(
                    text = "Last 7 Days",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                last7Days.forEach { date ->

                    val total = dataByDate[date]?.values?.flatten()?.sumOf { it.calories } ?: 0

                    val formattedDate = LocalDate.parse(date).format(formatter)
                    Text("$formattedDate : $total kcal")
                }
            }
        }


    }
}

data class LogItem(
    val name: String,
    val quantity: Int,
    val calories: Int,

)
@Composable
fun LogScreen(
    morningList: MutableList<LogItem>,
    afternoonList: MutableList<LogItem>,
    eveningList: MutableList<LogItem>,
    nightList: MutableList<LogItem>,
    padding: PaddingValues,
    selectedDate: MutableState<String>
) {

    val dailyTotal =
        morningList.sumOf { it.calories } +
                afternoonList.sumOf { it.calories } +
                eveningList.sumOf { it.calories } +
                nightList.sumOf { it.calories }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {
                Text(
                    text = "Daily Log",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = selectedDate.value,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            val context = LocalContext.current

            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = "Select Date",
                modifier = Modifier
                    .padding(8.dp)
                    .clickable {

                        val today = LocalDate.now()

                        val datePicker = android.app.DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->

                                val selected = LocalDate.of(year, month + 1, dayOfMonth)
                                selectedDate.value = selected.toString()

                            },
                            today.year,
                            today.monthValue - 1,
                            today.dayOfMonth
                        )

                        datePicker.show()
                    }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val dailyTotal =
            morningList.sumOf { it.calories } +
                    afternoonList.sumOf { it.calories } +
                    eveningList.sumOf { it.calories } +
                    nightList.sumOf { it.calories }

        TimeSlot(MealSlot.BREAKFAST, items = morningList)
        TimeSlot(MealSlot.LUNCH, items = afternoonList)
        TimeSlot(MealSlot.SNACK, items = eveningList)
        TimeSlot(MealSlot.DINNER, items = nightList)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = "Daily Total: $dailyTotal kcal",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}
@Composable
fun TimeSlot(
    slot: MealSlot,
    items: MutableList<LogItem>
) {

    var showInput by remember { mutableStateOf(false) }
    var isDeleteMode by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("") }
    val context = LocalContext.current
    val foods = FoodRepository.getFoodsForSlot(context, slot)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable {
                if (!showInput) {
                    showInput = true
                    isDeleteMode = false
                }
            }
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = slot.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Row {

                    // 🗑 Delete mode toggle
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete Mode",
                        modifier = Modifier
                            .padding(8.dp)
                            .clickable {
                                isDeleteMode = !isDeleteMode
                            }
                    )

                    // ➕ Add button (hide when input open)
                    if (!showInput) {
                        Text(
                            text = "+ Add",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(8.dp)
                                .clickable {
                                    showInput = true
                                    isDeleteMode = false
                                }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (showInput) {

                var manualInput by remember { mutableStateOf("") }

                Column {

                    // 🔹 Manual Entry
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            TextField(
                                value = manualInput,
                                onValueChange = { manualInput = it },
                                placeholder = { Text("Enter calories") },
                                modifier = Modifier.weight(1f),
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable {
                                        val cal = manualInput.toIntOrNull()
                                        if (cal != null) {
                                            items.add(LogItem("Manual", 1, cal))
                                            manualInput = ""
                                        }
                                    }
                                    .padding(8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 🔹 Food Buttons
                    val foods = FoodRepository.getFoodsForSlot(context, slot)
                    FoodTileSection(foods, items)

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            showInput = false
                            isDeleteMode = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Done")
                    }
                }
            }

            val total = items.sumOf { it.calories }

            if (items.isEmpty()) {
                Text("No items added")
            } else {
                items.forEach { item ->

                    Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            ) {

                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Column {

                                    val isGram = false

                                    Text(
                                        if (isGram)
                                            "${item.name} ${item.quantity} g"
                                        else
                                            "${item.name} × ${item.quantity}"
                                    )

                                    Text(
                                        "${item.calories} kcal",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                            if (isDeleteMode) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.clickable {
                                        items.remove(item)
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = "Total: $total kcal",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
fun FoodItemRowNew(
    food: FoodItem,
    items: MutableList<LogItem>
) {

    var qtyText by remember { mutableStateOf(
        if (food.unitType == "count") "1" else "100"
    ) }
    var isEditing by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable {
                val qty = qtyText.toDoubleOrNull()

                if (qty != null) {
                    val calories = qty * food.caloriesPerUnit

                    val existing = items.find { it.name == food.name }

                    if (existing != null) {
                        val updatedQty = existing.quantity + qty.toInt()
                        val updatedCalories = updatedQty * food.caloriesPerUnit

                        items.remove(existing)
                        items.add(
                            LogItem(food.name, updatedQty, updatedCalories.toInt())
                        )
                    } else {
                        items.add(
                            LogItem(food.name, qty.toInt(), calories.toInt())
                        )
                    }
                }

                isEditing = false
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(food.name)

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isEditing) {

                    TextField(
                        value = qtyText,
                        onValueChange = { qtyText = it },
                        modifier = Modifier
                            .width(80.dp)
                            .focusRequester(focusRequester),
                        singleLine = true,


                    )
                    LaunchedEffect(isEditing) {
                        if (isEditing) {
                            focusRequester.requestFocus()
                        }
                    }
                } else {

                    Text(
                        text = if (food.unitType == "grams")
                            "$qtyText"
                        else
                            qtyText,
                        modifier = Modifier
                            .clickable { isEditing = true }
                            .padding(horizontal = 8.dp)
                    )
                }


                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    if (food.unitType == "grams") "g" else ""
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Add",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable {
                            val qty = qtyText.toDoubleOrNull()

                            if (qty != null) {
                                val calories = qty * food.caloriesPerUnit

                                val existing = items.find { it.name == food.name }

                                if (existing != null) {
                                    val updatedQty = existing.quantity + qty.toInt()
                                    val updatedCalories = updatedQty * food.caloriesPerUnit

                                    items.remove(existing)
                                    items.add(
                                        LogItem(food.name, updatedQty, updatedCalories.toInt())
                                    )
                                } else {
                                    items.add(
                                        LogItem(food.name, qty.toInt(), calories.toInt())
                                    )
                                }
                            }

                            isEditing = false
                        }
                        .padding(8.dp)
                )
            }
        }
    }
}

@Composable
fun FoodTileSection(
    foods: List<FoodItemModel>,
    items: MutableList<LogItem>
) {

    var selectedFood by remember { mutableStateOf<FoodItemModel?>(null) }
    var qtyText by remember { mutableStateOf("1") }

    Column {

        // 🔹 Tiles Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            foods.take(4).forEach { food ->

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clickable {
                            selectedFood = food
                            qtyText = "1"
                        },
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedFood == food)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = food.name,
                            fontSize = 12.sp,
                            color = if (selectedFood == food)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 🔹 Selected Food Input
        selectedFood?.let { food ->

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(food.name)

                TextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    modifier = Modifier.width(80.dp),
                    singleLine = true
                )

                if (food.unit == "grams") {
                    Text("g")
                }

                Button(onClick = {

                    val qty = qtyText.toDoubleOrNull()

                    if (qty != null) {

                        val calories = (qty * food.calories).toInt()

                        val existing = items.find { it.name == food.name }

                        if (existing != null) {
                            val updatedQty = existing.quantity + qty.toInt()
                            val updatedCalories = updatedQty * food.calories

                            items.remove(existing)
                            items.add(
                                LogItem(food.name, updatedQty, updatedCalories.toInt())
                            )
                        } else {
                            items.add(
                                LogItem(food.name, qty.toInt(), calories.toInt())
                            )
                        }
                    }

                    selectedFood = null
                }) {
                    Text("Add")
                }
            }
        }
    }
}
@Composable
fun FoodItemRow(
    name: String,
    caloriesPerUnit: Int,
    defaultQty: Int,
    items: MutableList<LogItem>
) {

    var qty by remember { mutableStateOf(defaultQty) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(name)

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text("-", modifier = Modifier
                    .padding(8.dp)
                    .clickable { if (qty > 1) qty-- })

                Text("$qty", modifier = Modifier.padding(horizontal = 8.dp))

                Text("+", modifier = Modifier
                    .padding(8.dp)
                    .clickable { qty++ })

                Spacer(modifier = Modifier.width(12.dp))

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable {
                            val existing = items.find { it.name == name }

                            if (existing != null) {
                                val updated = existing.copy(
                                    quantity = existing.quantity + qty,
                                    calories = (existing.quantity + qty) * caloriesPerUnit
                                )
                                items.remove(existing)
                                items.add(updated)
                            } else {
                                items.add(LogItem(name, qty, qty * caloriesPerUnit))
                            }
                        }
                        .padding(8.dp)
                )
            }
        }
    }
}
@Composable
fun InsightsScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Text("Insights Screen")
    }
}