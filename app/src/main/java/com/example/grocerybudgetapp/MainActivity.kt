package com.example.grocerybudgetapp

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.grocerybudgetapp.adapter.GroceryAdapter
import com.example.grocerybudgetapp.auth.AuthManager
import com.example.grocerybudgetapp.storage.StorageService
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var storage: StorageService
    private lateinit var adapter: GroceryAdapter
    private var groceryList = mutableListOf<GroceryItem>()
    private lateinit var totalBudgetText: TextView
    private lateinit var emptyState: View
    private var totalBudget: Double = 0.0

    private var filteredList = mutableListOf<GroceryItem>()

    var spent: Double = 0.0
    private var searchQuery = ""
    private var selectedCategory = "All"

    private val itemEditorLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            groceryList.clear()
            groceryList.addAll(storage.getGroceryList())
            loadBudget()
            updateBudgetUI()
            setupCategoryChips()
            refreshUI()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!AuthManager.isLoggedIn(this)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)
        setSupportActionBar(findViewById(R.id.toolbar))


        totalBudgetText = findViewById(R.id.totalBudget)
        recyclerView = findViewById(R.id.recyclerView)
        emptyState = findViewById(R.id.emptyState)

        val email = AuthManager.getCurrentUserEmail(this)
        storage = StorageService(this, email)
        groceryList = storage.getGroceryList().toMutableList()

        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = GroceryAdapter(
            onDeleteClick = { item -> deleteItem(item) },
            onEditClick = { item, position -> editItem(item, position) },
            onTogglePurchased = { item -> togglePurchased(item) }
        )

        recyclerView.adapter = adapter
        attachSwipeToDelete()

        findViewById<View>(R.id.btnAddItem).setOnClickListener {
            itemEditorLauncher.launch(Intent(this, AddItemActivity::class.java))
        }

        findViewById<View>(R.id.btnSetBudget).setOnClickListener {
            startActivity(Intent(this, BudgetActivity::class.java))
        }
        loadBudget()
        setupCategoryChips()
        setupBottomNav()
    }

    private fun loadBudget() {
        val monthYear = storage.getActiveMonthYear()
        totalBudget = storage.getActiveBudget()

        val tvMonthYear = findViewById<TextView>(R.id.tvMonthYear)
        tvMonthYear.text = if (monthYear != null) {
            "${monthYear.first} ${monthYear.second}"
        } else {
            "No Budget Set"
        }

        totalBudgetText.text = getString(R.string.currency_format, "%,d".format(totalBudget.toInt()))
    }

    private fun updateBudgetUI() {
        spent = groceryList.sumOf { it.price }
        val remaining = totalBudget - spent

        totalBudgetText.text = getString(R.string.currency_format, "%,d".format(totalBudget.toInt()))
        findViewById<TextView>(R.id.remainingBudget).text =
            getString(R.string.currency_format, "%,d".format(remaining.toInt()))
        findViewById<TextView>(R.id.tvSpent).text =
            getString(R.string.currency_format, "%,d".format(spent.toInt()))

        val rawPercent = if (totalBudget > 0) ((spent / totalBudget) * 100).toInt() else 0
        findViewById<TextView>(R.id.tvPercentUsed).text = "SPENT ($rawPercent%)"

        val progress = rawPercent.coerceIn(0, 100)

        val progressBar = findViewById<LinearProgressIndicator>(R.id.budgetProgressBar)
        progressBar.setProgressCompat(progress, true)

        val indicatorColorRes = when {
            totalBudget == 0.0 -> R.color.white
            spent > totalBudget -> R.color.budget_critical
            remaining <= totalBudget * 0.2 -> R.color.budget_warning
            else -> R.color.white
        }
        progressBar.setIndicatorColor(ContextCompat.getColor(this, indicatorColorRes))

        val warningText = findViewById<TextView>(R.id.txtWarning)

        when {
            totalBudget == 0.0 -> {
                warningText.text = "Set your budget first"
                warningText.visibility = View.VISIBLE
            }
            spent > totalBudget -> {
                warningText.text = "⚠ Budget Exceeded!"
                warningText.visibility = View.VISIBLE
            }
            remaining <= totalBudget * 0.2 -> {
                warningText.text = "⚠ Low Budget Warning!"
                warningText.visibility = View.VISIBLE
            }
            else -> {
                warningText.text = ""
                warningText.visibility = View.GONE
            }
        }
        if (spent > totalBudget && totalBudget > 0) {
            if (!storage.isBudgetWarningShown()) {
                AlertDialog.Builder(this)
                    .setTitle("Budget Exceeded")
                    .setMessage("You have exceeded your budget by PKR ${"%,d".format((spent - totalBudget).toInt())}. Do you want to increase it?")
                    .setPositiveButton("Increase") { _, _ ->
                        startActivity(Intent(this, BudgetActivity::class.java))
                    }
                    .setNegativeButton("Cancel", null)
                    .show()

                storage.setBudgetWarningShown(true)
            }
        }

    }
    private fun setupBottomNav() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {

                R.id.nav_home -> true

                R.id.nav_budget -> {
                    startActivity(Intent(this, BudgetActivity::class.java))
                    true
                }

                R.id.nav_reports -> {
                    startActivity(Intent(this, ReportsActivity::class.java))
                    true
                }

                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }

                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()

        groceryList.clear()
        groceryList.addAll(storage.getGroceryList())

        loadBudget()
        updateBudgetUI()
        setupCategoryChips()
        refreshUI()

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        bottomNav.post {
            bottomNav.selectedItemId = R.id.nav_home
            bottomNav.menu.findItem(R.id.nav_home).isChecked = true
        }
    }
    private fun setupCategoryChips() {
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupCategories)
        val categories = listOf("All") + storage.getCategories()
        if (!categories.contains(selectedCategory)) selectedCategory = "All"

        chipGroup.setOnCheckedStateChangeListener(null)
        chipGroup.removeAllViews()

        categories.forEach { category ->
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = category
                isCheckable = true
                isChecked = category == selectedCategory
                setChipBackgroundColorResource(R.color.surface)
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                chipStrokeWidth = 2f
                setChipStrokeColorResource(
                    if (category == selectedCategory) R.color.primary else R.color.text_hint
                )
            }
            chipGroup.addView(chip)
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<Chip>(checkedId) ?: return@setOnCheckedStateChangeListener
            selectedCategory = chip.text.toString()
            for (i in 0 until group.childCount) {
                val child = group.getChildAt(i) as? Chip ?: continue
                child.setChipStrokeColorResource(
                    if (child.id == checkedId) R.color.primary else R.color.text_hint
                )
            }
            refreshUI()
        }
    }

    private fun togglePurchased(item: GroceryItem) {
        val index = groceryList.indexOfFirst {
            if (item.id.isNotEmpty()) it.id == item.id else it.addedAt == item.addedAt && it.name == item.name
        }
        if (index == -1) return
        groceryList[index] = groceryList[index].copy(isPurchased = !groceryList[index].isPurchased)
        storage.saveGroceryList(groceryList)
        refreshUI()
    }

    private fun refreshUI() {
        filteredList = groceryList.filter { item ->
            val matchesSearch = searchQuery.isEmpty() || item.name.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
            matchesSearch && matchesCategory
        }.toMutableList()

        adapter.submitItems(filteredList, getOverBudgetIndex())

        val filteredSpent = filteredList.sumOf { it.price }
        findViewById<TextView>(R.id.tvListSummary).text =
            "${filteredList.size} items · PKR ${"%,d".format(filteredSpent.toInt())} spent"

        emptyState.visibility =
            if (filteredList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun attachSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                rv: RecyclerView,
                vh: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION || pos >= filteredList.size) return

                val removedItem = filteredList[pos]
                val originalIndex = groceryList.indexOf(removedItem)
                if (originalIndex == -1) return

                groceryList.removeAt(originalIndex)
                storage.saveGroceryList(groceryList)
                updateBudgetUI()
                refreshUI()

                Snackbar.make(recyclerView, "Removed \"${removedItem.name}\"", Snackbar.LENGTH_LONG)
                    .setAnchorView(findViewById(R.id.bottomNav))
                    .setAction("Undo") {
                        val restoreIndex = originalIndex.coerceIn(0, groceryList.size)
                        groceryList.add(restoreIndex, removedItem)
                        storage.saveGroceryList(groceryList)
                        updateBudgetUI()
                        refreshUI()
                    }
                    .show()
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(recyclerView)
    }

    private fun deleteItem(item: GroceryItem) {

        AlertDialog.Builder(this)
            .setTitle("Delete Item")
            .setMessage("Are you sure?")
            .setPositiveButton("Yes") { _, _ ->

                groceryList.remove(item)
                storage.saveGroceryList(groceryList)

                updateBudgetUI()
                refreshUI()
            }
            .setNegativeButton("No", null)
            .show()
    }
    private fun editItem(item: GroceryItem, position: Int) {

        val intent = Intent(this, AddItemActivity::class.java)

        intent.putExtra("editMode", true)
        intent.putExtra("position", position)

        intent.putExtra("id", item.id)
        intent.putExtra("name", item.name)
        intent.putExtra("price", item.price)
        intent.putExtra("quantity", item.quantity)
        intent.putExtra("category", item.category)
        intent.putExtra("paymentMode", item.paymentMode)
        intent.putExtra("addedAt", item.addedAt)

        itemEditorLauncher.launch(intent)
    }
    private fun sortList(type: String) {

        when (type) {

            "date" -> groceryList.sortByDescending { it.addedAt }

            "az" -> groceryList.sortBy { it.name.lowercase() }

            "low_high" -> groceryList.sortBy { it.price }

            "high_low" -> groceryList.sortByDescending { it.price }
        }

        storage.saveGroceryList(groceryList)

        refreshUI()
    }

    private fun getOverBudgetIndex(): Int {
        var runningTotal = 0.0
        val budget = storage.getActiveBudget()
        if (budget <= 0.0) return -1

        groceryList.forEachIndexed { index, item ->
            runningTotal += item.price
            if (runningTotal > budget) {
                return index
            }
        }
        return -1
    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)

        val searchView = menu?.findItem(R.id.action_search)?.actionView as? SearchView

        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false

            override fun onQueryTextChange(newText: String?): Boolean {
                searchQuery = newText.orEmpty()
                refreshUI()
                return true
            }
        })

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_reports -> {
                startActivity(Intent(this, ReportsActivity::class.java))
                return true
            }

            R.id.sort_date -> {
                sortList("date")
                return true
            }

            R.id.sort_price_high -> {
                sortList("high_low")
                return true
            }

            R.id.sort_price_low -> {
                sortList("low_high")
                return true
            }

            R.id.sort_name -> {
                sortList("az")
                return true
            }


            R.id.action_logout -> {
                AuthManager.logout(this)
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

}