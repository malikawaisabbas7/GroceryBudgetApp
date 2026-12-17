package com.example.grocerybudgetapp.storage

import android.content.Context
import com.example.grocerybudgetapp.BudgetHistory
import com.example.grocerybudgetapp.GroceryItem
import com.example.grocerybudgetapp.ItemCategory
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class StorageService(private val context: Context, private val email: String) {

    private val prefs = context.getSharedPreferences(
        "GroceryPrefs_$email",
        Context.MODE_PRIVATE
    )

    private val gson = Gson()
    private val KEY = "GroceryList"

    // ===================== GROCERY LIST =====================

    fun saveGroceryList(list: List<GroceryItem>) {
        val json = gson.toJson(list)
        prefs.edit().putString(KEY, json).apply()
    }

    fun getGroceryList(): MutableList<GroceryItem> {
        val json = prefs.getString(KEY, null)

        return if (!json.isNullOrEmpty()) {
            val type = object : TypeToken<MutableList<GroceryItem>>() {}.type
            gson.fromJson(json, type) ?: mutableListOf()
        } else {
            mutableListOf()
        }
    }

    // ===================== CATEGORIES =====================

    fun getCategories(): MutableList<String> {
        val set = prefs.getStringSet("categories", null)

        return if (set.isNullOrEmpty()) {
            mutableListOf(
                ItemCategory.FOOD,
                ItemCategory.BEVERAGES,
                ItemCategory.HOUSEHOLD,
                ItemCategory.PERSONAL_CARE
            )
        } else {
            set.toMutableList()
        }
    }

    fun saveCategories(list: List<String>) {
        prefs.edit()
            .putStringSet("categories", list.toSet())
            .apply()
    }

    // ===================== PER-USER BUDGET & HISTORY =====================

    private fun migrateLegacyBudgetIfNeeded() {
        if (prefs.contains("last_month") && prefs.contains("last_year")) return
        val legacy = context.getSharedPreferences("BUDGET_DATA", Context.MODE_PRIVATE)
        val month = legacy.getString("last_month", null) ?: return
        val year = legacy.getString("last_year", null) ?: return
        val amount = legacy.getFloat("budget_${month}_${year}", 0f).toDouble()
        prefs.edit()
            .putString("last_month", month)
            .putString("last_year", year)
            .putString("budget_${month}_${year}", amount.toString())
            .apply()
    }

    fun saveActiveBudget(month: String, year: String, amount: Double) {
        prefs.edit()
            .putString("budget_${month}_${year}", amount.toString())
            .putString("last_month", month)
            .putString("last_year", year)
            .putBoolean("budget_warning_shown", false)
            .apply()
    }

    fun getActiveMonthYear(): Pair<String, String>? {
        migrateLegacyBudgetIfNeeded()
        val month = prefs.getString("last_month", null)
        val year = prefs.getString("last_year", null)
        return if (month != null && year != null) month to year else null
    }

    fun getActiveBudget(): Double {
        val (month, year) = getActiveMonthYear() ?: return 0.0
        val strVal = prefs.getString("budget_${month}_${year}", null)
        if (strVal != null) return strVal.toDoubleOrNull() ?: 0.0
        return prefs.getFloat("budget_${month}_${year}", 0f).toDouble()
    }

    fun isBudgetWarningShown(): Boolean = prefs.getBoolean("budget_warning_shown", false)

    fun setBudgetWarningShown(shown: Boolean) {
        prefs.edit().putBoolean("budget_warning_shown", shown).apply()
    }

    fun addBudgetHistory(entry: BudgetHistory) {
        val list = getBudgetHistory()
        list.add(entry)
        prefs.edit().putString("budget_history_list", gson.toJson(list)).apply()
    }

    fun getBudgetHistory(): MutableList<BudgetHistory> {
        var json = prefs.getString("budget_history_list", null)
        if (json.isNullOrEmpty()) {
            val legacy = context.getSharedPreferences("BUDGET_HISTORY", Context.MODE_PRIVATE)
            val legacyJson = legacy.getString("history_list", null)
            if (!legacyJson.isNullOrEmpty() && legacyJson != "[]") {
                prefs.edit().putString("budget_history_list", legacyJson).apply()
                json = legacyJson
            }
        }
        if (json.isNullOrEmpty()) return mutableListOf()
        val type = object : TypeToken<MutableList<BudgetHistory>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    fun saveMonthlyBudget(monthYear: String, amount: Double) {
        prefs.edit()
            .putFloat("budget_$monthYear", amount.toFloat())
            .apply()
    }

    fun getMonthlyBudget(monthYear: String): Double {
        return prefs.getFloat("budget_$monthYear", 0f).toDouble()
    }

    fun getAllBudgets(): Map<String, Double> {
        val result = mutableMapOf<String, Double>()
        for ((key, value) in prefs.all) {
            if (key.startsWith("budget_") && value is Float) {
                result[key.removePrefix("budget_")] = value.toDouble()
            }
        }
        return result
    }

    // ===================== CLEAR =====================

    fun clearAllData() {
        prefs.edit().clear().apply()
    }
}