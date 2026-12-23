import SwiftUI

// Sappadu Story — original free recipe book. Own name, design and code.
// No login, no payments, no network, no tracking. Data stays on device.

struct Recipe: Identifiable, Codable, Hashable {
    var id = UUID()
    var title: String
    var category: String
    var minutes: Int
    var servings: Int
    var ingredients: [String]
    var steps: [String]
    var favourite: Bool = false
    var custom: Bool = false
}

struct ShopItem: Identifiable, Codable, Hashable {
    var id = UUID()
    var name: String
    var done: Bool = false
}

let filterCategories = ["All", "Breakfast", "Lunch", "Dinner", "Snacks", "Sweets"]
let recipeCategories = ["Breakfast", "Lunch", "Dinner", "Snacks", "Sweets"]

func seedRecipes() -> [Recipe] {
    [
        Recipe(title: "Tomato Rasam", category: "Lunch", minutes: 20, servings: 3,
               ingredients: ["3 tomatoes, chopped", "1 tsp tamarind paste", "2 cups water", "0.5 tsp turmeric powder", "1 tsp rasam powder", "6 curry leaves", "2 tsp oil", "Salt to taste"],
               steps: ["Boil tomatoes and tamarind in water for 8 minutes.", "Add turmeric, rasam powder and salt. Simmer 5 minutes.", "Temper mustard seeds, cumin and curry leaves in oil.", "Pour tempering over rasam. Serve hot with rice."]),
        Recipe(title: "Lemon Rice", category: "Lunch", minutes: 25, servings: 4,
               ingredients: ["2 cups cooked rice", "2 lemons, juiced", "2 tsp oil", "0.5 tsp mustard seeds", "8 peanuts", "6 curry leaves", "0.5 tsp turmeric powder", "Salt to taste"],
               steps: ["Heat oil and temper mustard seeds, peanuts and curry leaves.", "Add turmeric and switch off the flame.", "Mix lemon juice and salt into the rice.", "Fold in the tempering. Rest 5 minutes before serving."]),
        Recipe(title: "Ven Pongal", category: "Breakfast", minutes: 30, servings: 4,
               ingredients: ["1 cup rice", "0.5 cup moong dal", "4 cups water", "1 tsp cumin seeds", "8 black peppercorns", "2 tsp ghee", "6 cashew nuts", "Salt to taste"],
               steps: ["Dry roast dal until lightly golden.", "Pressure cook rice, dal and water for 3 whistles.", "Heat ghee, fry cashews, cumin and pepper.", "Mix tempering into pongal. Serve with coconut chutney."]),
        Recipe(title: "Urulai Fry", category: "Dinner", minutes: 25, servings: 3,
               ingredients: ["4 potatoes, cubed", "1 onion, sliced", "1 tsp chilli powder", "0.5 tsp turmeric powder", "1 tsp coriander powder", "2 tbsp oil", "Salt to taste"],
               steps: ["Shallow fry potatoes until crisp at the edges.", "Add onion and cook until soft.", "Add spices and salt. Toss on high flame for 2 minutes.", "Serve with curd rice or chapati."]),
        Recipe(title: "Sambar", category: "Lunch", minutes: 35, servings: 5,
               ingredients: ["1 cup toor dal", "2 tomatoes, chopped", "2 carrots, cubed", "2 tbsp sambar powder", "1 tsp tamarind paste", "1 tsp mustard seeds", "8 curry leaves", "Salt to taste"],
               steps: ["Cook dal until soft and mash lightly.", "Boil vegetables with sambar powder and tamarind.", "Combine dal and vegetables. Simmer 10 minutes.", "Temper mustard seeds and curry leaves. Add and serve."]),
        Recipe(title: "Banana Payasam", category: "Sweets", minutes: 20, servings: 4,
               ingredients: ["3 ripe bananas", "1 cup jaggery", "1 cup coconut milk", "0.5 tsp cardamom powder", "1 tsp ghee", "6 cashew nuts", "4 raisins"],
               steps: ["Melt jaggery with a little water and strain.", "Mash bananas and cook in jaggery syrup for 5 minutes.", "Add coconut milk and cardamom. Do not boil hard.", "Fry cashews and raisins in ghee. Garnish and serve warm."])
    ]
}

func scaledIngredient(_ ingredient: String, factor: Double) -> String {
    var j = ingredient.startIndex
    while j < ingredient.endIndex && ingredient[j] == " " {
        j = ingredient.index(after: j)
    }
    var numStr = ""
    var k = j
    while k < ingredient.endIndex && (ingredient[k].isNumber || ingredient[k] == ".") {
        numStr.append(ingredient[k])
        k = ingredient.index(after: k)
    }
    guard let value = Double(numStr), !numStr.isEmpty else { return ingredient }
    let scaled = value * factor
    let formatted = scaled == floor(scaled) ? String(Int(scaled)) : String(format: "%.1f", scaled)
    return formatted + String(ingredient[k...])
}

final class RecipeStore: ObservableObject {
    @Published var recipes: [Recipe] = [] { didSet { saveRecipes() } }
    @Published var shop: [ShopItem] = [] { didSet { saveShop() } }
    private var loading = false
    private let recipesKey = "sappadu-story-recipes-v1"
    private let shopKey = "sappadu-story-shop-v1"

    init() {
        loading = true
        if let data = UserDefaults.standard.data(forKey: recipesKey),
           let decoded = try? JSONDecoder().decode([Recipe].self, from: data) {
            recipes = decoded
        } else {
            recipes = seedRecipes()
        }
        if let data = UserDefaults.standard.data(forKey: shopKey),
           let decoded = try? JSONDecoder().decode([ShopItem].self, from: data) {
            shop = decoded
        }
        loading = false
        saveRecipes()
        saveShop()
    }

    private func saveRecipes() {
        guard !loading else { return }
        if let data = try? JSONEncoder().encode(recipes) {
            UserDefaults.standard.set(data, forKey: recipesKey)
        }
    }

    private func saveShop() {
        guard !loading else { return }
        if let data = try? JSONEncoder().encode(shop) {
            UserDefaults.standard.set(data, forKey: shopKey)
        }
    }

    func addRecipe(_ recipe: Recipe) { recipes.insert(recipe, at: 0) }

    func toggleFavourite(id: UUID) {
        if let i = recipes.firstIndex(where: { $0.id == id }) {
            recipes[i].favourite.toggle()
        }
    }

    func deleteRecipe(id: UUID) {
        recipes.removeAll { $0.id == id }
    }

    func addToShop(_ names: [String]) {
        for name in names where !name.isEmpty {
            if !shop.contains(where: { $0.name.lowercased() == name.lowercased() }) {
                shop.append(ShopItem(name: name))
            }
        }
    }
}

let cardColor = Color(red: 0.15, green: 0.08, blue: 0.07)
let cardColor2 = Color(red: 0.22, green: 0.12, blue: 0.09)
let accentColor = Color(red: 0.85, green: 0.32, blue: 0.08)

func appBackground() -> some View {
    LinearGradient(
        gradient: Gradient(colors: [
            Color(red: 0.42, green: 0.10, blue: 0.04),
            Color(red: 0.78, green: 0.28, blue: 0.08),
            Color(red: 0.92, green: 0.50, blue: 0.14)
        ]),
        startPoint: .top, endPoint: .bottom
    )
    .ignoresSafeArea()
}

struct ContentView: View {
    @StateObject private var store = RecipeStore()

    var body: some View {
        TabView {
            RecipesView().tabItem { Label("Recipes", systemImage: "book.fill") }
            FavouritesView().tabItem { Label("Favourites", systemImage: "heart.fill") }
            ShoppingView().tabItem { Label("Shopping", systemImage: "cart.fill") }
            TimerView().tabItem { Label("Timer", systemImage: "timer") }
        }
        .tint(accentColor)
        .environmentObject(store)
    }
}

struct RecipeCard: View {
    var recipe: Recipe

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Text(recipe.title)
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(.white)
                Spacer()
                if recipe.favourite {
                    Image(systemName: "heart.fill").foregroundColor(.pink)
                }
            }
            Text("\(recipe.category)  •  \(recipe.minutes) mins  •  Serves \(recipe.servings)")
                .font(.system(size: 16, weight: .semibold))
                .foregroundColor(Color.white.opacity(0.9))
            Text(recipe.ingredients.first ?? "")
                .font(.system(size: 15))
                .foregroundColor(Color.white.opacity(0.85))
                .lineLimit(1)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(cardColor)
        .cornerRadius(16)
    }
}

struct RecipesView: View {
    @EnvironmentObject var store: RecipeStore
    @State private var search = ""
    @State private var category = "All"
    @State private var showAdd = false

    var filtered: [Recipe] {
        store.recipes.filter { recipe in
            let matchesCategory = category == "All" || recipe.category == category
            let matchesSearch = search.isEmpty || recipe.title.lowercased().contains(search.lowercased())
            return matchesCategory && matchesSearch
        }
    }

    var body: some View {
        NavigationView {
            ZStack {
                appBackground()
                ScrollView {
                    VStack(alignment: .leading, spacing: 14) {
                        Text("Sappadu Story")
                            .font(.system(size: 32, weight: .bold))
                            .foregroundColor(.white)
                        Text("Free recipe book • No login • No payments")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundColor(Color.white.opacity(0.92))

                        TextField("Search recipes...", text: $search)
                            .textFieldStyle(.roundedBorder)
                            .font(.system(size: 17))

                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 10) {
                                ForEach(filterCategories, id: \.self) { cat in
                                    Button(action: { category = cat }) {
                                        Text(cat)
                                            .font(.system(size: 16, weight: .bold))
                                            .foregroundColor(.white)
                                            .padding(.horizontal, 16)
                                            .padding(.vertical, 10)
                                            .background(category == cat ? Color(red: 0.65, green: 0.20, blue: 0.04) : cardColor2)
                                            .cornerRadius(20)
                                    }
                                }
                            }
                        }

                        ForEach(filtered) { recipe in
                            NavigationLink(destination: RecipeDetailView(recipeId: recipe.id)) {
                                RecipeCard(recipe: recipe)
                            }
                            .buttonStyle(.plain)
                        }

                        if filtered.isEmpty {
                            Text("No recipes found. Try another search.")
                                .font(.system(size: 17, weight: .semibold))
                                .foregroundColor(.white)
                                .padding(.top, 20)
                        }
                    }
                    .padding(16)
                }
            }
            .navigationBarHidden(true)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: { showAdd = true }) {
                        Label("Add Recipe", systemImage: "plus")
                            .font(.system(size: 16, weight: .bold))
                    }
                }
            }
            .sheet(isPresented: $showAdd) {
                AddRecipeView()
            }
        }
    }
}

struct RecipeDetailView: View {
    @EnvironmentObject var store: RecipeStore
    var recipeId: UUID
    @State private var servings: Int = 2
    @State private var checked: Set<Int> = []
    @State private var addedToShop = false

    var recipe: Recipe? {
        store.recipes.first(where: { $0.id == recipeId })
    }

    var body: some View {
        ZStack {
            appBackground()
            if let recipe = recipe {
                ScrollView {
                    VStack(alignment: .leading, spacing: 16) {
                        Text(recipe.title)
                            .font(.system(size: 30, weight: .bold))
                            .foregroundColor(.white)
                        Text("\(recipe.category)  •  \(recipe.minutes) mins")
                            .font(.system(size: 17, weight: .semibold))
                            .foregroundColor(Color.white.opacity(0.92))

                        HStack(spacing: 12) {
                            Button(action: {
                                store.toggleFavourite(id: recipe.id)
                            }) {
                                Label(recipe.favourite ? "Favourited" : "Favourite",
                                      systemImage: recipe.favourite ? "heart.fill" : "heart")
                                    .font(.system(size: 16, weight: .bold))
                                    .foregroundColor(.white)
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 12)
                                    .background(Color(red: 0.72, green: 0.16, blue: 0.30))
                                    .cornerRadius(12)
                            }
                            Button(action: {
                                store.addToShop(recipe.ingredients)
                                addedToShop = true
                            }) {
                                Label(addedToShop ? "Added to Shopping" : "Add to Shopping",
                                      systemImage: "cart.fill")
                                    .font(.system(size: 16, weight: .bold))
                                    .foregroundColor(.white)
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 12)
                                    .background(Color(red: 0.65, green: 0.20, blue: 0.04))
                                    .cornerRadius(12)
                            }
                        }

                        VStack(alignment: .leading, spacing: 10) {
                            HStack {
                                Text("Ingredients")
                                    .font(.system(size: 22, weight: .bold))
                                    .foregroundColor(.white)
                                Spacer()
                                Stepper(value: $servings, in: 1...20) {
                                    Text("Serves \(servings)")
                                        .font(.system(size: 17, weight: .bold))
                                        .foregroundColor(.white)
                                }
                                .tint(.white)
                            }
                            ForEach(Array(recipe.ingredients.enumerated()), id: \.offset) { index, ingredient in
                                let factor = Double(servings) / Double(max(recipe.servings, 1))
                                let text = scaledIngredient(ingredient, factor: factor)
                                Button(action: {
                                    if checked.contains(index) { checked.remove(index) } else { checked.insert(index) }
                                }) {
                                    HStack(alignment: .top, spacing: 10) {
                                        Image(systemName: checked.contains(index) ? "checkmark.square.fill" : "square")
                                            .foregroundColor(.white)
                                            .font(.system(size: 20))
                                        Text(text)
                                            .font(.system(size: 17, weight: .semibold))
                                            .foregroundColor(checked.contains(index) ? Color.white.opacity(0.65) : .white)
                                            .strikethrough(checked.contains(index))
                                            .multilineTextAlignment(.leading)
                                        Spacer()
                                    }
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(16)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(cardColor)
                        .cornerRadius(16)

                        VStack(alignment: .leading, spacing: 12) {
                            Text("Steps")
                                .font(.system(size: 22, weight: .bold))
                                .foregroundColor(.white)
                            ForEach(Array(recipe.steps.enumerated()), id: \.offset) { index, step in
                                HStack(alignment: .top, spacing: 10) {
                                    Text("\(index + 1)")
                                        .font(.system(size: 16, weight: .bold))
                                        .foregroundColor(.white)
                                        .frame(width: 30, height: 30)
                                        .background(accentColor)
                                        .cornerRadius(15)
                                    Text(step)
                                        .font(.system(size: 17, weight: .semibold))
                                        .foregroundColor(.white)
                                        .multilineTextAlignment(.leading)
                                    Spacer()
                                }
                            }
                        }
                        .padding(16)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(cardColor)
                        .cornerRadius(16)
                    }
                    .padding(16)
                    .onAppear { servings = recipe.servings }
                }
            }
        }
        .navigationBarTitleDisplayMode(.inline)
    }
}

struct AddRecipeView: View {
    @EnvironmentObject var store: RecipeStore
    @Environment(\.presentationMode) var presentationMode
    @State private var title = ""
    @State private var category = "Lunch"
    @State private var minutes = 20
    @State private var servings = 3
    @State private var ingredientsText = ""
    @State private var stepsText = ""

    var body: some View {
        ZStack {
            appBackground()
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    Text("Add your recipe")
                        .font(.system(size: 28, weight: .bold))
                        .foregroundColor(.white)

                    TextField("Recipe name", text: $title)
                        .textFieldStyle(.roundedBorder)
                        .font(.system(size: 17))

                    Picker("Category", selection: $category) {
                        ForEach(recipeCategories, id: \.self) { Text($0) }
                    }
                    .pickerStyle(.segmented)

                    Stepper(value: $minutes, in: 1...180) {
                        Text("Time: \(minutes) mins")
                            .font(.system(size: 17, weight: .bold)).foregroundColor(.white)
                    }
                    .tint(.white)

                    Stepper(value: $servings, in: 1...20) {
                        Text("Serves: \(servings)")
                            .font(.system(size: 17, weight: .bold)).foregroundColor(.white)
                    }
                    .tint(.white)

                    Text("Ingredients (one per line)")
                        .font(.system(size: 17, weight: .bold)).foregroundColor(.white)
                    TextEditor(text: $ingredientsText)
                        .frame(height: 120)
                        .cornerRadius(10)

                    Text("Steps (one per line)")
                        .font(.system(size: 17, weight: .bold)).foregroundColor(.white)
                    TextEditor(text: $stepsText)
                        .frame(height: 120)
                        .cornerRadius(10)

                    Button(action: save) {
                        Text("Save Recipe")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 14)
                            .background(Color(red: 0.65, green: 0.20, blue: 0.04))
                            .cornerRadius(12)
                    }
                    Button(action: { presentationMode.wrappedValue.dismiss() }) {
                        Text("Cancel")
                            .font(.system(size: 17, weight: .bold))
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(cardColor2)
                            .cornerRadius(12)
                    }
                }
                .padding(16)
            }
        }
    }

    func save() {
        let ingredients = ingredientsText
            .split(separator: "\n")
            .map { $0.trimmingCharacters(in: .whitespaces) }
            .filter { !$0.isEmpty }
        let steps = stepsText
            .split(separator: "\n")
            .map { $0.trimmingCharacters(in: .whitespaces) }
            .filter { !$0.isEmpty }
        guard !title.trimmingCharacters(in: .whitespaces).isEmpty, !ingredients.isEmpty, !steps.isEmpty else { return }
        let recipe = Recipe(title: title.trimmingCharacters(in: .whitespaces),
                            category: category, minutes: minutes, servings: servings,
                            ingredients: ingredients, steps: steps, favourite: false, custom: true)
        store.addRecipe(recipe)
        presentationMode.wrappedValue.dismiss()
    }
}

struct FavouritesView: View {
    @EnvironmentObject var store: RecipeStore

    var body: some View {
        NavigationView {
            ZStack {
                appBackground()
                ScrollView {
                    VStack(alignment: .leading, spacing: 14) {
                        Text("Favourites")
                            .font(.system(size: 30, weight: .bold))
                            .foregroundColor(.white)
                        let favs = store.recipes.filter { $0.favourite }
                        if favs.isEmpty {
                            Text("No favourites yet. Tap the heart on any recipe.")
                                .font(.system(size: 17, weight: .semibold))
                                .foregroundColor(.white)
                                .padding(.top, 16)
                        }
                        ForEach(favs) { recipe in
                            NavigationLink(destination: RecipeDetailView(recipeId: recipe.id)) {
                                RecipeCard(recipe: recipe)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(16)
                }
            }
            .navigationBarHidden(true)
        }
    }
}

struct ShoppingView: View {
    @EnvironmentObject var store: RecipeStore
    @State private var newItem = ""

    var body: some View {
        NavigationView {
            ZStack {
                appBackground()
                VStack(spacing: 14) {
                    Text("Shopping List")
                        .font(.system(size: 30, weight: .bold))
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity, alignment: .leading)

                    HStack(spacing: 10) {
                        TextField("Add item...", text: $newItem)
                            .textFieldStyle(.roundedBorder)
                            .font(.system(size: 17))
                        Button(action: addItem) {
                            Text("Add")
                                .font(.system(size: 17, weight: .bold))
                                .foregroundColor(.white)
                                .padding(.horizontal, 18)
                                .padding(.vertical, 12)
                                .background(Color(red: 0.65, green: 0.20, blue: 0.04))
                                .cornerRadius(10)
                        }
                    }

                    if store.shop.isEmpty {
                        Text("List empty. Add ingredients from any recipe.")
                            .font(.system(size: 17, weight: .semibold))
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity, alignment: .leading)
                    } else {
                        List {
                            ForEach(store.shop) { item in
                                HStack(spacing: 12) {
                                    Button(action: { toggle(item) }) {
                                        Image(systemName: item.done ? "checkmark.circle.fill" : "circle")
                                            .foregroundColor(item.done ? .green : .white)
                                            .font(.system(size: 22))
                                    }
                                    .buttonStyle(.plain)
                                    Text(item.name)
                                        .font(.system(size: 17, weight: .semibold))
                                        .foregroundColor(item.done ? Color.white.opacity(0.6) : .white)
                                        .strikethrough(item.done)
                                    Spacer()
                                }
                                .listRowBackground(cardColor)
                            }
                            .onDelete { offsets in
                                let ids = offsets.map { store.shop[$0].id }
                                store.shop.removeAll { ids.contains($0.id) }
                            }
                        }
                        .scrollContentBackground(.hidden)
                        .background(cardColor)
                        .cornerRadius(16)

                        Button(action: {
                            store.shop.removeAll { $0.done }
                        }) {
                            Text("Clear ticked items")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(.white)
                                .padding(.horizontal, 18)
                                .padding(.vertical, 12)
                                .background(cardColor2)
                                .cornerRadius(12)
                        }
                    }
                    Spacer()
                }
                .padding(16)
            }
            .navigationBarHidden(true)
        }
    }

    func addItem() {
        let name = newItem.trimmingCharacters(in: .whitespaces)
        guard !name.isEmpty else { return }
        store.shop.append(ShopItem(name: name))
        newItem = ""
    }

    func toggle(_ item: ShopItem) {
        if let i = store.shop.firstIndex(where: { $0.id == item.id }) {
            store.shop[i].done.toggle()
        }
    }
}

struct TimerView: View {
    let presets = [5, 10, 15, 20, 30, 45, 60]
    @State private var selectedMinutes = 10
    @State private var remaining = 600
    @State private var running = false
    private let timer = Timer.publish(every: 1, on: .main, in: .common).autoconnect()

    var total: Int { selectedMinutes * 60 }
    var progress: Double {
        total == 0 ? 0 : Double(total - remaining) / Double(total)
    }

    var timeText: String {
        let m = remaining / 60
        let s = remaining % 60
        return String(format: "%02d:%02d", m, s)
    }

    var body: some View {
        ZStack {
            appBackground()
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    Text("Cook Timer")
                        .font(.system(size: 30, weight: .bold))
                        .foregroundColor(.white)
                    Text("Pick a time, press Start. Done aana screen la perusa theriyum.")
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(Color.white.opacity(0.92))

                    VStack(spacing: 14) {
                        Text(timeText)
                            .font(.system(size: 64, weight: .bold))
                            .foregroundColor(.white)
                        ProgressView(value: progress)
                            .progressViewStyle(.linear)
                            .tint(.white)
                            .scaleEffect(x: 1, y: 2.5, anchor: .center)
                        if remaining == 0 && total > 0 {
                            Text("Time mudinjiduchu! Serve pannunga.")
                                .font(.system(size: 19, weight: .bold))
                                .foregroundColor(.white)
                        }
                    }
                    .padding(20)
                    .frame(maxWidth: .infinity)
                    .background(cardColor)
                    .cornerRadius(16)

                    Text("Minutes")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(.white)
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 10) {
                            ForEach(presets, id: \.self) { mins in
                                Button(action: {
                                    selectedMinutes = mins
                                    remaining = mins * 60
                                    running = false
                                }) {
                                    Text("\(mins)")
                                        .font(.system(size: 17, weight: .bold))
                                        .foregroundColor(.white)
                                        .frame(width: 56, height: 44)
                                        .background(selectedMinutes == mins ? Color(red: 0.65, green: 0.20, blue: 0.04) : cardColor2)
                                        .cornerRadius(12)
                                }
                            }
                        }
                    }

                    HStack(spacing: 12) {
                        Button(action: {
                            if remaining == 0 { remaining = total }
                            running.toggle()
                        }) {
                            Text(running ? "Pause" : "Start")
                                .font(.system(size: 18, weight: .bold))
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 14)
                                .background(Color(red: 0.65, green: 0.20, blue: 0.04))
                                .cornerRadius(12)
                        }
                        Button(action: {
                            running = false
                            remaining = total
                        }) {
                            Text("Reset")
                                .font(.system(size: 18, weight: .bold))
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 14)
                                .background(cardColor2)
                                .cornerRadius(12)
                        }
                    }
                }
                .padding(16)
            }
        }
        .onReceive(timer) { _ in
            if running && remaining > 0 {
                remaining -= 1
                if remaining == 0 { running = false }
            }
        }
        .onAppear { remaining = total }
    }
}
