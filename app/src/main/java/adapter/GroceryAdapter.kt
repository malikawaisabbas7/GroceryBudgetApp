package com.example.grocerybudgetapp.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.grocerybudgetapp.GroceryItem
import com.example.grocerybudgetapp.ItemCategory
import com.example.grocerybudgetapp.R
import com.example.grocerybudgetapp.util.DateUtils

/**
 * DiffUtil-backed adapter for grocery items with over-budget row highlighting,
 * category-tinted icon badges, and purchased check-off state.
 */
class GroceryAdapter(
    private val onDeleteClick: (GroceryItem) -> Unit,
    private val onEditClick: (GroceryItem, Int) -> Unit,
    private val onTogglePurchased: (GroceryItem) -> Unit
) : ListAdapter<GroceryItem, GroceryAdapter.GroceryViewHolder>(DiffCallback) {

    private var overBudgetIndex: Int = -1

    class GroceryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cbPurchased: CheckBox = view.findViewById(R.id.cbPurchased)
        val itemIcon: ImageView = view.findViewById(R.id.itemIcon)
        val itemName: TextView = view.findViewById(R.id.itemName)
        val itemPrice: TextView = view.findViewById(R.id.itemPrice)
        val itemDetails: TextView = view.findViewById(R.id.itemDetails)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val editBtn: ImageButton = view.findViewById(R.id.editBtn)
        val deleteBtn: ImageButton = view.findViewById(R.id.deleteBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroceryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_item_grocery, parent, false)
        return GroceryViewHolder(view)
    }

    override fun onBindViewHolder(holder: GroceryViewHolder, position: Int) {
        val item = getItem(position)
        val ctx = holder.itemView.context

        if (overBudgetIndex != -1 && position >= overBudgetIndex) {
            holder.itemView.setBackgroundResource(R.drawable.bg_item_overbudget)
        } else {
            holder.itemView.setBackgroundResource(R.drawable.bg_item_normal)
        }

        holder.itemName.text = item.name
        holder.itemName.paintFlags = if (item.isPurchased) {
            holder.itemName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.itemName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
        holder.itemName.alpha = if (item.isPurchased) 0.55f else 1.0f

        val badgeColor = when (item.category) {
            ItemCategory.BEVERAGES -> ContextCompat.getColor(ctx, R.color.secondary)
            ItemCategory.HOUSEHOLD -> Color.parseColor("#3B82F6")
            ItemCategory.PERSONAL_CARE -> Color.parseColor("#EC4899")
            else -> ContextCompat.getColor(ctx, R.color.primary)
        }
        holder.itemIcon.imageTintList = ColorStateList.valueOf(badgeColor)
        holder.itemIcon.backgroundTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(badgeColor, 36))

        holder.cbPurchased.setOnCheckedChangeListener(null)
        holder.cbPurchased.isChecked = item.isPurchased
        holder.cbPurchased.setOnCheckedChangeListener { _, _ ->
            onTogglePurchased(item)
        }

        holder.itemPrice.text = ctx.getString(R.string.currency_format, "%,d".format(item.price.toInt()))

        holder.itemDetails.text =
            ctx.getString(R.string.quantity) + ": " + "%,.0f".format(item.quantity) +
                " · Unit: PKR " + "%,.0f".format(item.unitPrice) +
                " · " + item.paymentMode +
                " · " + item.category

        holder.tvDate.text = DateUtils.formatDate(item.addedAt)

        holder.deleteBtn.setOnClickListener { onDeleteClick(item) }
        holder.editBtn.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onEditClick(item, pos)
            }
        }
    }

    /**
     * Submits a new list snapshot and refreshes over-budget highlighting if the threshold index changed.
     */
    fun submitItems(newList: List<GroceryItem>, newOverBudgetIndex: Int) {
        val indexChanged = overBudgetIndex != newOverBudgetIndex
        overBudgetIndex = newOverBudgetIndex
        submitList(newList.toList()) {
            if (indexChanged && itemCount > 0) {
                notifyItemRangeChanged(0, itemCount)
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<GroceryItem>() {
        override fun areItemsTheSame(oldItem: GroceryItem, newItem: GroceryItem): Boolean {
            return if (oldItem.id.isNotEmpty() && newItem.id.isNotEmpty()) {
                oldItem.id == newItem.id
            } else {
                oldItem.addedAt == newItem.addedAt && oldItem.name == newItem.name
            }
        }

        override fun areContentsTheSame(oldItem: GroceryItem, newItem: GroceryItem): Boolean {
            return oldItem == newItem
        }
    }
}