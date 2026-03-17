package com.budgetbee.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.budgetbee.app.R
import com.budgetbee.app.db.ExpenseRepository
import com.budgetbee.app.db.FirestoreExpense
import com.budgetbee.app.utils.Vibration
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

class AddExpenseFragment : Fragment() {

    private var catgSelected: String = ""
    private var finalExpenseAmt: String = ""
    private lateinit var expenseAmount: TextView
    private lateinit var noteEditText: EditText
    private val repository = ExpenseRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.activity_add_expense, container, false)

        expenseAmount = view.findViewById(R.id.expense_amt)
        noteEditText = view.findViewById(R.id.note_edit_text)

        view.findViewById<ImageView>(R.id.close)?.visibility = View.GONE

        val categoryCard = view.findViewById<CardView>(R.id.catg_btn)
        val categoryText = view.findViewById<TextView>(R.id.catg_txt)

        categoryCard.setOnClickListener {
            Vibration.vibrate(requireContext(), 50)
            val bottomSheet = BottomSheetDialog(requireContext(), R.style.DarkBottomSheetDialog)
            val sheetView = layoutInflater.inflate(R.layout.catg_layout, null)
            bottomSheet.setContentView(sheetView)
            bottomSheet.show()

            val categories = mapOf(
                R.id.food to "Food",
                R.id.transport to "Transport",
                R.id.shopping to "Shopping",
                R.id.health to "Health",
                R.id.entertainment to "Entertainment",
                R.id.housing to "House",
                R.id.pet to "Pet",
                R.id.miscellaneous to "Miscellaneous"
            )
            for ((id, name) in categories) {
                sheetView.findViewById<View>(id)?.setOnClickListener {
                    Vibration.vibrate(requireContext(), 50)
                    catgSelected = name
                    categoryText.text = name
                    bottomSheet.dismiss()
                }
            }
        }

        setupKeypad(view)

        view.findViewById<ImageView>(R.id.tick)?.setOnClickListener {
            Vibration.vibrate(requireContext(), 100)
            if (finalExpenseAmt.isEmpty() || finalExpenseAmt == "0") {
                Toast.makeText(requireContext(), "Enter an amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (catgSelected.isEmpty()) {
                Toast.makeText(requireContext(), "Select a category", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val expense = FirestoreExpense(
                amount = finalExpenseAmt.toDouble(),
                category = catgSelected,
                note = noteEditText.text.toString().trim(),
                timeStamp = System.currentTimeMillis()
            )

            lifecycleScope.launch {
                try {
                    repository.addExpense(expense)
                    requireActivity().runOnUiThread {
                        Toast.makeText(requireContext(), "Expense saved! ✅", Toast.LENGTH_SHORT).show()
                        finalExpenseAmt = ""
                        catgSelected = ""
                        expenseAmount.text = "0"
                        noteEditText.text.clear()
                        categoryText.text = "Category"
                    }
                } catch (e: Exception) {
                    requireActivity().runOnUiThread {
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        return view
    }

    private fun setupKeypad(view: View) {
        val keys = mapOf(
            R.id.btn_1 to "1", R.id.btn_2 to "2", R.id.btn_3 to "3",
            R.id.btn_4 to "4", R.id.btn_5 to "5", R.id.btn_6 to "6",
            R.id.btn_7 to "7", R.id.btn_8 to "8", R.id.btn_9 to "9",
            R.id.btn_0 to "0", R.id.btn_dot to "."
        )
        for ((id, value) in keys) {
            view.findViewById<TextView>(id)?.setOnClickListener {
                Vibration.vibrate(requireContext(), 30)
                if (value == "." && finalExpenseAmt.contains(".")) return@setOnClickListener
                if (finalExpenseAmt.length >= 10) return@setOnClickListener
                finalExpenseAmt += value
                expenseAmount.text = finalExpenseAmt
            }
        }
        view.findViewById<TextView>(R.id.btn_clear)?.setOnClickListener {
            Vibration.vibrate(requireContext(), 30)
            if (finalExpenseAmt.isNotEmpty()) {
                finalExpenseAmt = finalExpenseAmt.dropLast(1)
                expenseAmount.text = if (finalExpenseAmt.isEmpty()) "0" else finalExpenseAmt
            }
        }
    }
}
