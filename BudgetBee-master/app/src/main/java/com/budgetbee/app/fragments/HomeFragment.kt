package com.budgetbee.app.fragments

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.budgetbee.app.R
import com.budgetbee.app.utils.ExpenseAdapter
import com.budgetbee.app.models.HomeViewModel
import com.budgetbee.app.utils.CurrencyPrefs

class HomeFragment : Fragment() {
    private lateinit var todayAmt: TextView
    private lateinit var thisWeekAmt: TextView
    private lateinit var thisMonthAmt: TextView
    private lateinit var viewModel: HomeViewModel
    private lateinit var adapter: ExpenseAdapter
    private lateinit var budgetCard: androidx.cardview.widget.CardView
    private lateinit var budgetAmtTxt: TextView
    private lateinit var budgetStatusTxt: TextView
    private lateinit var budgetProgress: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        todayAmt = view.findViewById(R.id.today_amt)
        thisWeekAmt = view.findViewById(R.id.this_week_amt)
        thisMonthAmt = view.findViewById(R.id.this_month_amt)
        budgetCard = view.findViewById(R.id.budget_card)
        budgetAmtTxt = view.findViewById(R.id.budget_amt_txt)
        budgetStatusTxt = view.findViewById(R.id.budget_status_txt)
        budgetProgress = view.findViewById(R.id.budget_progress)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recent_rv)
        adapter = ExpenseAdapter()
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter.onItemLongClick = { expense ->
            AlertDialog.Builder(requireContext())
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete this expense?")
                .setPositiveButton("Delete") { _, _ -> viewModel.deleteExpense(expense) }
                .setNegativeButton("Cancel", null)
                .show()
        }

        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        viewModel.latestExpenses.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.todayAmount.observe(viewLifecycleOwner) {
            todayAmt.text = "${CurrencyPrefs.getSymbol(requireContext())}%.2f".format(it)
        }
        viewModel.weekAmount.observe(viewLifecycleOwner) {
            thisWeekAmt.text = "${CurrencyPrefs.getSymbol(requireContext())}%.2f".format(it)
        }
        viewModel.monthAmount.observe(viewLifecycleOwner) { monthSpent ->
            val sym = CurrencyPrefs.getSymbol(requireContext())
            thisMonthAmt.text = "$sym%.2f".format(monthSpent)
            updateBudgetCard(monthSpent)
        }

        // Tap budget card to set budget
        budgetCard.setOnClickListener { showSetBudgetDialog() }

        return view
    }

    private fun updateBudgetCard(monthSpent: Double) {
        val prefs = requireContext().getSharedPreferences("budget_prefs", Context.MODE_PRIVATE)
        val budget = prefs.getFloat("monthly_budget", 0f).toDouble()
        val sym = CurrencyPrefs.getSymbol(requireContext())

        if (budget <= 0) {
            budgetAmtTxt.text = "No budget set — tap to set"
            budgetProgress.visibility = View.GONE
            budgetStatusTxt.text = ""
            return
        }

        val percent = ((monthSpent / budget) * 100).toInt().coerceAtMost(100)
        budgetProgress.visibility = View.VISIBLE
        budgetProgress.progress = percent
        budgetAmtTxt.text = "$sym%.0f spent of $sym%.0f budget".format(monthSpent, budget)

        when {
            percent >= 100 -> {
                budgetStatusTxt.text = "⚠️ Over budget!"
                budgetStatusTxt.setTextColor(Color.RED)
                budgetProgress.progressTintList =
                    android.content.res.ColorStateList.valueOf(Color.RED)
            }
            percent >= 80 -> {
                budgetStatusTxt.text = "⚡ $percent% used"
                budgetStatusTxt.setTextColor(Color.parseColor("#FF9800"))
                budgetProgress.progressTintList =
                    android.content.res.ColorStateList.valueOf(Color.parseColor("#FF9800"))
            }
            else -> {
                budgetStatusTxt.text = "✅ $percent% used"
                budgetStatusTxt.setTextColor(Color.parseColor("#4CAF50"))
                budgetProgress.progressTintList =
                    android.content.res.ColorStateList.valueOf(Color.parseColor("#F5A623"))
            }
        }
    }

    private fun showSetBudgetDialog() {
        val prefs = requireContext().getSharedPreferences("budget_prefs", Context.MODE_PRIVATE)
        val current = prefs.getFloat("monthly_budget", 0f)
        val input = android.widget.EditText(requireContext()).apply {
            hint = "Enter monthly budget"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            if (current > 0) setText(current.toInt().toString())
            setPadding(50, 30, 50, 30)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Set Monthly Budget")
            .setMessage("Set a spending limit for this month")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val amount = input.text.toString().toFloatOrNull() ?: 0f
                prefs.edit().putFloat("monthly_budget", amount).apply()
                viewModel.monthAmount.value?.let { updateBudgetCard(it) }
            }
            .setNegativeButton("Remove Budget") { _, _ ->
                prefs.edit().putFloat("monthly_budget", 0f).apply()
                updateBudgetCard(viewModel.monthAmount.value ?: 0.0)
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        val sym = CurrencyPrefs.getSymbol(requireContext())
        viewModel.todayAmount.value?.let { todayAmt.text = "$sym%.2f".format(it) }
        viewModel.weekAmount.value?.let { thisWeekAmt.text = "$sym%.2f".format(it) }
        viewModel.monthAmount.value?.let {
            thisMonthAmt.text = "$sym%.2f".format(it)
            updateBudgetCard(it)
        }
        adapter.notifyDataSetChanged()
    }
}
