package com.workflowtamizha.sappadustory

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.*

// Sappadu Story for Android — original free recipe book. Own name, design and code.
// No login, no payments, no network, no tracking. Data stays on device.

data class Recipe(
    val title: String,
    val category: String,
    val minutes: Int,
    val servings: Int,
    val ingredients: List<String>,
    val steps: List<String>,
    var favourite: Boolean = false,
    val custom: Boolean = false
)

data class ShopItem(val name: String, var done: Boolean = false)

class MainActivity : Activity() {
    private val recipes = mutableListOf<Recipe>()
    private val shop = mutableListOf<ShopItem>()
    private val filterCategories = listOf("All", "Breakfast", "Lunch", "Dinner", "Snacks", "Sweets")
    private val recipeCategories = listOf("Breakfast", "Lunch", "Dinner", "Snacks", "Sweets")
    private var screen = "home"
    private var selectedCategory = "All"
    private var searchText = ""
    private var detailIndex = -1
    private var detailServings = 2

    private lateinit var content: LinearLayout
    private lateinit var searchInput: EditText

    private val handler = Handler(Looper.getMainLooper())
    private var timerTotal = 600
    private var timerRemaining = 600
    private var timerRunning = false
    private var timerLabel: TextView? = null
    private var timerBar: ProgressBar? = null
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (timerRunning && timerRemaining > 0) {
                timerRemaining--
                if (timerRemaining == 0) timerRunning = false
                updateTimerUi()
            }
            if (timerRunning) handler.postDelayed(this, 1000)
        }
    }

    private val bgColor = Color.rgb(0x3B, 0x12, 0x08)
    private val cardColor = Color.rgb(0x24, 0x10, 0x0C)
    private val cardColor2 = Color.rgb(0x38, 0x1E, 0x14)
    private val accent = Color.rgb(0xC2, 0x3C, 0x0C)
    private val accentDark = Color.rgb(0x9A, 0x2C, 0x06)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        load()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgColor)
        }
        val scroll = ScrollView(this)
        scroll.addView(root)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(content)

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 12, 16, 16)
            setBackgroundColor(Color.rgb(0x2A, 0x0D, 0x05))
        }
        val navItems = listOf("Recipes" to "home", "Favourites" to "fav", "Shopping" to "shop", "Timer" to "timer", "+ Add" to "add")
        for ((label, target) in navItems) {
            val btn = Button(this).apply {
                text = label
                textSize = 13f
                setTextColor(Color.WHITE)
                background = roundedBg(accentDark, 24)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = 8
                }
                setOnClickListener {
                    screen = target
                    render()
                }
            }
            nav.addView(btn)
        }
        root.addView(nav)
        setContentView(scroll)
        render()
    }

    private fun roundedBg(color: Int, radius: Int): GradientDrawable {
        val d = GradientDrawable()
        d.setColor(color)
        d.cornerRadius = radius.toFloat()
        return d
    }

    private fun gradientBg(): GradientDrawable {
        val d = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.rgb(0x6B, 0x1A, 0x06), Color.rgb(0xC2, 0x3C, 0x0C), Color.rgb(0xE8, 0x7A, 0x1F))
        )
        d.cornerRadius = 0f
        return d
    }

    private fun label(text: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
    }

    private fun header(title: String, subtitle: String): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 56, 48, 40)
            background = gradientBg()
        }
        box.addView(label(title, 30f, Color.WHITE, true))
        box.addView(label(subtitle, 15f, Color.rgb(0xFF, 0xE3, 0xCC)))
        return box
    }

    private fun card(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 28, 36, 28)
            background = roundedBg(cardColor, 36)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                setMargins(32, 16, 32, 8)
            }
        }
    }

    private fun bigButton(text: String, color: Int = accent): Button {
        return Button(this).apply {
            this.text = text
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = roundedBg(color, 28)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                setMargins(32, 12, 32, 8)
            }
        }
    }

    private fun render() {
        content.removeAllViews()
        when (screen) {
            "home" -> renderHome(false)
            "fav" -> renderHome(true)
            "shop" -> renderShop()
            "timer" -> renderTimer()
            "add" -> renderAdd()
            "detail" -> renderDetail()
            else -> renderHome(false)
        }
    }

    private fun renderHome(favouritesOnly: Boolean) {
        content.addView(header(if (favouritesOnly) "Favourites" else "Sappadu Story",
            "Free recipe book • No login • No payments"))
        if (!favouritesOnly) {
            searchInput = EditText(this).apply {
                hint = "Search recipes..."
                textSize = 17f
                setTextColor(Color.WHITE)
                setHintTextColor(Color.rgb(0xFF, 0xD9, 0xB8))
                inputType = InputType.TYPE_CLASS_TEXT
                setPadding(24, 16, 24, 16)
                setOnEditorActionListener { _, _, _ ->
                    searchText = text.toString().trim()
                    render()
                    true
                }
            }
            val searchCard = card()
            searchCard.addView(searchInput)
            content.addView(searchCard)

            val chips = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(32, 12, 32, 4)
            }
            val chipScroll = HorizontalScrollView(this)
            chipScroll.addView(chips)
            for (cat in filterCategories) {
                val chip = Button(this).apply {
                    text = cat
                    textSize = 14f
                    setTextColor(Color.WHITE)
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    background = roundedBg(if (cat == selectedCategory) accentDark else cardColor2, 48)
                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                        marginEnd = 16
                    }
                    setOnClickListener {
                        selectedCategory = cat
                        render()
                    }
                }
                chips.addView(chip)
            }
            content.addView(chipScroll)
        }

        val list = recipes.filter { r ->
            (!favouritesOnly || r.favourite) &&
                (favouritesOnly || selectedCategory == "All" || r.category == selectedCategory) &&
                (favouritesOnly || searchText.isEmpty() || r.title.lowercase().contains(searchText.lowercase()))
        }
        if (list.isEmpty()) {
            val empty = card()
            empty.addView(label(if (favouritesOnly) "No favourites yet. Recipe open panni heart tap pannunga." else "No recipes found. Try another search.", 17f))
            content.addView(empty)
        }
        for (recipe in list) {
            val idx = recipes.indexOf(recipe)
            val c = card()
            val titleRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            titleRow.addView(label(recipe.title, 21f, Color.WHITE, true))
            if (recipe.favourite) {
                titleRow.addView(label("  ♥", 21f, Color.rgb(0xFF, 0x5C, 0x8A), true))
            }
            c.addView(titleRow)
            c.addView(label("${recipe.category}  •  ${recipe.minutes} mins  •  Serves ${recipe.servings}", 15f, Color.rgb(0xFF, 0xDC, 0xC2), true))
            if (recipe.ingredients.isNotEmpty()) {
                c.addView(label(recipe.ingredients.first(), 15f, Color.rgb(0xFF, 0xEE, 0xDD)))
            }
            c.setOnClickListener {
                detailIndex = idx
                detailServings = recipe.servings
                screen = "detail"
                render()
            }
            content.addView(c)
        }
        content.addView(label("", 10f))
    }

    private fun scaledIngredient(ingredient: String, factor: Double): String {
        var i = 0
        while (i < ingredient.length && ingredient[i] == ' ') i++
        var j = i
        while (j < ingredient.length && (ingredient[j].isDigit() || ingredient[j] == '.')) j++
        if (j == i) return ingredient
        val value = ingredient.substring(i, j).toDoubleOrNull() ?: return ingredient
        val scaled = value * factor
        val formatted = if (scaled == Math.floor(scaled)) scaled.toInt().toString() else String.format("%.1f", scaled)
        return formatted + ingredient.substring(j)
    }

    private fun renderDetail() {
        if (detailIndex < 0 || detailIndex >= recipes.size) {
            screen = "home"
            renderHome(false)
            return
        }
        val recipe = recipes[detailIndex]
        content.addView(header(recipe.title, "${recipe.category}  •  ${recipe.minutes} mins"))

        val back = bigButton("← Back to Recipes", cardColor2)
        back.setOnClickListener { screen = "home"; render() }
        content.addView(back)

        val favBtn = bigButton(if (recipe.favourite) "♥ Favourited" else "♡ Favourite", Color.rgb(0xB8, 0x29, 0x4D))
        favBtn.setOnClickListener {
            recipe.favourite = !recipe.favourite
            saveRecipes()
            render()
        }
        content.addView(favBtn)

        val shopBtn = bigButton("Add all ingredients to Shopping")
        shopBtn.setOnClickListener {
            for (ing in recipe.ingredients) {
                if (shop.none { it.name.equals(ing, ignoreCase = true) }) {
                    shop.add(ShopItem(ing))
                }
            }
            saveShop()
            Toast.makeText(this, "Shopping list la add ayiduchu", Toast.LENGTH_SHORT).show()
        }
        content.addView(shopBtn)

        val ingCard = card()
        val servRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        servRow.addView(label("Ingredients", 22f, Color.WHITE, true))
        val minus = Button(this).apply {
            text = "−"
            textSize = 20f
            setTextColor(Color.WHITE)
            background = roundedBg(accentDark, 40)
            setOnClickListener {
                if (detailServings > 1) { detailServings--; render() }
            }
        }
        val plus = Button(this).apply {
            text = "+"
            textSize = 20f
            setTextColor(Color.WHITE)
            background = roundedBg(accentDark, 40)
            setOnClickListener {
                if (detailServings < 20) { detailServings++; render() }
            }
        }
        servRow.addView(minus)
        servRow.addView(label(" Serves $detailServings ", 17f, Color.WHITE, true))
        servRow.addView(plus)
        ingCard.addView(servRow)
        val factor = detailServings.toDouble() / Math.max(recipe.servings, 1).toDouble()
        for (ing in recipe.ingredients) {
            val cb = CheckBox(this).apply {
                text = scaledIngredient(ing, factor)
                textSize = 16f
                setTextColor(Color.WHITE)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            }
            ingCard.addView(cb)
        }
        content.addView(ingCard)

        val stepCard = card()
        stepCard.addView(label("Steps", 22f, Color.WHITE, true))
        recipe.steps.forEachIndexed { i, step ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 12, 0, 12)
            }
            row.addView(label("${i + 1}. ", 17f, Color.rgb(0xFF, 0xB3, 0x6B), true))
            row.addView(label(step, 17f, Color.WHITE))
            stepCard.addView(row)
        }
        content.addView(stepCard)
    }

    private fun renderAdd() {
        content.addView(header("Add your recipe", "Ungaloda own recipe add pannunga"))
        val c = card()
        val titleInput = EditText(this).apply { hint = "Recipe name"; setHintTextColor(Color.rgb(0xFF, 0xD9, 0xB8)); setTextColor(Color.WHITE); textSize = 17f }
        val catSpinner = Spinner(this)
        catSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, recipeCategories)
        val timeInput = EditText(this).apply { hint = "Minutes (e.g. 20)"; setHintTextColor(Color.rgb(0xFF, 0xD9, 0xB8)); setTextColor(Color.WHITE); textSize = 17f; inputType = InputType.TYPE_CLASS_NUMBER }
        val servingsInput = EditText(this).apply { hint = "Serves (e.g. 3)"; setHintTextColor(Color.rgb(0xFF, 0xD9, 0xB8)); setTextColor(Color.WHITE); textSize = 17f; inputType = InputType.TYPE_CLASS_NUMBER }
        val ingInput = EditText(this).apply {
            hint = "Ingredients — one per line"
            setHintTextColor(Color.rgb(0xFF, 0xD9, 0xB8)); setTextColor(Color.WHITE); textSize = 16f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 4
        }
        val stepInput = EditText(this).apply {
            hint = "Steps — one per line"
            setHintTextColor(Color.rgb(0xFF, 0xD9, 0xB8)); setTextColor(Color.WHITE); textSize = 16f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 4
        }
        c.addView(titleInput)
        c.addView(label("Category", 16f, Color.WHITE, true))
        c.addView(catSpinner)
        c.addView(timeInput)
        c.addView(servingsInput)
        c.addView(label("Ingredients (one per line)", 16f, Color.WHITE, true))
        c.addView(ingInput)
        c.addView(label("Steps (one per line)", 16f, Color.WHITE, true))
        c.addView(stepInput)
        content.addView(c)

        val saveBtn = bigButton("Save Recipe")
        saveBtn.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val ings = ingInput.text.toString().lines().map { it.trim() }.filter { it.isNotEmpty() }
            val steps = stepInput.text.toString().lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (title.isEmpty() || ings.isEmpty() || steps.isEmpty()) {
                Toast.makeText(this, "Name, ingredients, steps ellame podunga", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val mins = timeInput.text.toString().toIntOrNull() ?: 20
            val servs = servingsInput.text.toString().toIntOrNull() ?: 3
            recipes.add(0, Recipe(title, catSpinner.selectedItem.toString(), mins, servs, ings, steps, false, true))
            saveRecipes()
            screen = "home"
            render()
            Toast.makeText(this, "Recipe save ayiduchu", Toast.LENGTH_SHORT).show()
        }
        content.addView(saveBtn)
    }

    private fun renderShop() {
        content.addView(header("Shopping List", "Recipe-la irundhu ingredients add pannalam"))
        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 20, 32, 8)
        }
        val itemInput = EditText(this).apply {
            hint = "Add item..."
            setHintTextColor(Color.rgb(0xFF, 0xD9, 0xB8)); setTextColor(Color.WHITE); textSize = 17f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val addBtn = Button(this).apply {
            text = "Add"
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = roundedBg(accent, 24)
            setOnClickListener {
                val name = itemInput.text.toString().trim()
                if (name.isNotEmpty()) {
                    shop.add(ShopItem(name))
                    saveShop()
                    render()
                }
            }
        }
        inputRow.addView(itemInput)
        inputRow.addView(addBtn)
        content.addView(inputRow)

        if (shop.isEmpty()) {
            val c = card()
            c.addView(label("List empty. Recipe detail-la irundhu ingredients add pannunga.", 17f))
            content.addView(c)
        } else {
            val listCard = card()
            for ((i, item) in shop.withIndex()) {
                val cb = CheckBox(this).apply {
                    text = item.name
                    isChecked = item.done
                    textSize = 17f
                    setTextColor(Color.WHITE)
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setOnCheckedChangeListener { _, checked ->
                        shop[i].done = checked
                        saveShop()
                    }
                }
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                row.addView(cb)
                val del = Button(this).apply {
                    text = "✕"
                    textSize = 16f
                    setTextColor(Color.WHITE)
                    background = roundedBg(cardColor2, 40)
                    setOnClickListener {
                        shop.removeAt(i)
                        saveShop()
                        render()
                    }
                }
                row.addView(del)
                listCard.addView(row)
            }
            content.addView(listCard)
            val clearBtn = bigButton("Clear ticked items", cardColor2)
            clearBtn.setOnClickListener {
                shop.removeAll { it.done }
                saveShop()
                render()
            }
            content.addView(clearBtn)
        }
    }

    private fun renderTimer() {
        content.addView(header("Cook Timer", "Pick a time, press Start"))
        val c = card()
        timerLabel = label(formatTime(timerRemaining), 52f, Color.WHITE, true)
        timerLabel?.gravity = android.view.Gravity.CENTER
        c.addView(timerLabel)
        timerBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 20, 0, 20)
            }
        }
        c.addView(timerBar)
        content.addView(c)

        val presets = listOf(5, 10, 15, 20, 30, 45, 60)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 16, 32, 8)
        }
        val presetScroll = HorizontalScrollView(this)
        presetScroll.addView(row)
        for (mins in presets) {
            val b = Button(this).apply {
                text = mins.toString()
                textSize = 16f
                setTextColor(Color.WHITE)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                background = roundedBg(if (mins * 60 == timerTotal) accentDark else cardColor2, 24)
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = 16
                }
                setOnClickListener {
                    timerTotal = mins * 60
                    timerRemaining = timerTotal
                    timerRunning = false
                    handler.removeCallbacks(timerRunnable)
                    render()
                }
            }
            row.addView(b)
        }
        content.addView(presetScroll)
        content.addView(label("Minutes choose pannunga", 15f, Color.rgb(0xFF, 0xDC, 0xC2), true).apply {
            setPadding(48, 4, 48, 8)
        })

        val startBtn = bigButton(if (timerRunning) "Pause" else "Start")
        startBtn.setOnClickListener {
            if (timerRemaining == 0) timerRemaining = timerTotal
            timerRunning = !timerRunning
            handler.removeCallbacks(timerRunnable)
            if (timerRunning) handler.post(timerRunnable)
            render()
        }
        content.addView(startBtn)
        val resetBtn = bigButton("Reset", cardColor2)
        resetBtn.setOnClickListener {
            timerRunning = false
            timerRemaining = timerTotal
            handler.removeCallbacks(timerRunnable)
            render()
        }
        content.addView(resetBtn)
        updateTimerUi()
    }

    private fun formatTime(totalSeconds: Int): String {
        return String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60)
    }

    private fun updateTimerUi() {
        timerLabel?.text = formatTime(timerRemaining)
        val done = if (timerTotal == 0) 0 else ((timerTotal - timerRemaining) * 100 / timerTotal)
        timerBar?.progress = done
    }

    override fun onDestroy() {
        handler.removeCallbacks(timerRunnable)
        super.onDestroy()
    }

    private fun prefs() = getSharedPreferences("sappadu-story", Context.MODE_PRIVATE)

    private fun saveRecipes() {
        val arr = org.json.JSONArray()
        for (r in recipes) {
            val o = org.json.JSONObject()
            o.put("title", r.title)
            o.put("category", r.category)
            o.put("minutes", r.minutes)
            o.put("servings", r.servings)
            o.put("ingredients", org.json.JSONArray(r.ingredients))
            o.put("steps", org.json.JSONArray(r.steps))
            o.put("favourite", r.favourite)
            o.put("custom", r.custom)
            arr.put(o)
        }
        prefs().edit().putString("recipes", arr.toString()).apply()
    }

    private fun saveShop() {
        val arr = org.json.JSONArray()
        for (s in shop) {
            val o = org.json.JSONObject()
            o.put("name", s.name)
            o.put("done", s.done)
            arr.put(o)
        }
        prefs().edit().putString("shop", arr.toString()).apply()
    }

    private fun load() {
        val p = prefs()
        val recipesJson = p.getString("recipes", null)
        if (recipesJson == null) {
            recipes.addAll(seedRecipes())
            saveRecipes()
        } else {
            try {
                val arr = org.json.JSONArray(recipesJson)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    recipes.add(
                        Recipe(
                            o.optString("title"),
                            o.optString("category"),
                            o.optInt("minutes", 20),
                            o.optInt("servings", 3),
                            jsonToList(o.optJSONArray("ingredients")),
                            jsonToList(o.optJSONArray("steps")),
                            o.optBoolean("favourite", false),
                            o.optBoolean("custom", false)
                        )
                    )
                }
            } catch (e: Exception) {
                recipes.addAll(seedRecipes())
            }
        }
        val shopJson = p.getString("shop", null)
        if (shopJson != null) {
            try {
                val arr = org.json.JSONArray(shopJson)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    shop.add(ShopItem(o.optString("name"), o.optBoolean("done", false)))
                }
            } catch (e: Exception) {
                // empty shopping list is fine
            }
        }
    }

    private fun jsonToList(arr: org.json.JSONArray?): List<String> {
        val out = mutableListOf<String>()
        if (arr != null) {
            for (i in 0 until arr.length()) out.add(arr.optString(i))
        }
        return out
    }

    private fun seedRecipes(): List<Recipe> {
        return listOf(
            Recipe("Tomato Rasam", "Lunch", 20, 3,
                listOf("3 tomatoes, chopped", "1 tsp tamarind paste", "2 cups water", "0.5 tsp turmeric powder", "1 tsp rasam powder", "6 curry leaves", "2 tsp oil", "Salt to taste"),
                listOf("Boil tomatoes and tamarind in water for 8 minutes.", "Add turmeric, rasam powder and salt. Simmer 5 minutes.", "Temper mustard seeds, cumin and curry leaves in oil.", "Pour tempering over rasam. Serve hot with rice.")),
            Recipe("Lemon Rice", "Lunch", 25, 4,
                listOf("2 cups cooked rice", "2 lemons, juiced", "2 tsp oil", "0.5 tsp mustard seeds", "8 peanuts", "6 curry leaves", "0.5 tsp turmeric powder", "Salt to taste"),
                listOf("Heat oil and temper mustard seeds, peanuts and curry leaves.", "Add turmeric and switch off the flame.", "Mix lemon juice and salt into the rice.", "Fold in the tempering. Rest 5 minutes before serving.")),
            Recipe("Ven Pongal", "Breakfast", 30, 4,
                listOf("1 cup rice", "0.5 cup moong dal", "4 cups water", "1 tsp cumin seeds", "8 black peppercorns", "2 tsp ghee", "6 cashew nuts", "Salt to taste"),
                listOf("Dry roast dal until lightly golden.", "Pressure cook rice, dal and water for 3 whistles.", "Heat ghee, fry cashews, cumin and pepper.", "Mix tempering into pongal. Serve with coconut chutney.")),
            Recipe("Urulai Fry", "Dinner", 25, 3,
                listOf("4 potatoes, cubed", "1 onion, sliced", "1 tsp chilli powder", "0.5 tsp turmeric powder", "1 tsp coriander powder", "2 tbsp oil", "Salt to taste"),
                listOf("Shallow fry potatoes until crisp at the edges.", "Add onion and cook until soft.", "Add spices and salt. Toss on high flame for 2 minutes.", "Serve with curd rice or chapati.")),
            Recipe("Sambar", "Lunch", 35, 5,
                listOf("1 cup toor dal", "2 tomatoes, chopped", "2 carrots, cubed", "2 tbsp sambar powder", "1 tsp tamarind paste", "1 tsp mustard seeds", "8 curry leaves", "Salt to taste"),
                listOf("Cook dal until soft and mash lightly.", "Boil vegetables with sambar powder and tamarind.", "Combine dal and vegetables. Simmer 10 minutes.", "Temper mustard seeds and curry leaves. Add and serve.")),
            Recipe("Banana Payasam", "Sweets", 20, 4,
                listOf("3 ripe bananas", "1 cup jaggery", "1 cup coconut milk", "0.5 tsp cardamom powder", "1 tsp ghee", "6 cashew nuts", "4 raisins"),
                listOf("Melt jaggery with a little water and strain.", "Mash bananas and cook in jaggery syrup for 5 minutes.", "Add coconut milk and cardamom. Do not boil hard.", "Fry cashews and raisins in ghee. Garnish and serve warm."))
        )
    }
}
