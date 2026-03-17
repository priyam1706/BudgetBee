package com.budgetbee.app.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.budgetbee.app.LoginActivity
import com.budgetbee.app.R
import com.budgetbee.app.utils.CurrencyPrefs
import com.budgetbee.app.utils.Vibration
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.auth.FirebaseAuth

class AboutFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_about, container, false)

        val prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE)

        // Show logged in user email
        val userEmailTxt = view.findViewById<TextView>(R.id.user_email_txt)
        val currentUser = FirebaseAuth.getInstance().currentUser
        val displayName = currentUser?.displayName
        val email = currentUser?.email
        if (!displayName.isNullOrEmpty()) {
            userEmailTxt.text = "Logged in as $displayName ($email)"
        } else {
            userEmailTxt.text = "Logged in as $email"
        }

        // Budget card
        val budgetCard = view.findViewById<CardView>(R.id.budget_card)
        val budgetValueTxt = view.findViewById<TextView>(R.id.budget_value_txt)
        val budgetPrefs = requireContext().getSharedPreferences("budget_prefs", Context.MODE_PRIVATE)
        val currentBudget = budgetPrefs.getFloat("monthly_budget", 0f)
        val sym = CurrencyPrefs.getSymbol(requireContext())
        budgetValueTxt.text = if (currentBudget > 0) "$sym${currentBudget.toInt()}" else "Not set"

        budgetCard.setOnClickListener {
            Vibration.vibrate(requireContext(), 50)
            val input = android.widget.EditText(requireContext()).apply {
                hint = "Enter monthly budget"
                inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                if (currentBudget > 0) setText(currentBudget.toInt().toString())
                setPadding(50, 30, 50, 30)
            }
            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Set Monthly Budget")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val amount = input.text.toString().toFloatOrNull() ?: 0f
                    budgetPrefs.edit().putFloat("monthly_budget", amount).apply()
                    budgetValueTxt.text = if (amount > 0) "$sym${amount.toInt()}" else "Not set"
                }
                .setNegativeButton("Remove") { _, _ ->
                    budgetPrefs.edit().putFloat("monthly_budget", 0f).apply()
                    budgetValueTxt.text = "Not set"
                }
                .show()
        }

        // Theme toggle card
        val themeCard = view.findViewById<CardView>(R.id.theme_card)
        val themeLabel = view.findViewById<TextView>(R.id.theme_label)
        val isDark = prefs.getBoolean("dark_mode", true)
        themeLabel.text = if (isDark) "Switch to Light Mode" else "Switch to Dark Mode"

        themeCard.setOnClickListener {
            Vibration.vibrate(requireContext(), 50)
            val currentDark = prefs.getBoolean("dark_mode", true)
            val newDark = !currentDark
            prefs.edit().putBoolean("dark_mode", newDark).apply()
            themeLabel.text = if (newDark) "Switch to Light Mode" else "Switch to Dark Mode"
            AppCompatDelegate.setDefaultNightMode(
                if (newDark) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Currency card
        val currencyCard = view.findViewById<CardView>(R.id.currency)
        val currText = view.findViewById<TextView>(R.id.curr)
        currText.text = CurrencyPrefs.getSymbol(requireContext())

        currencyCard.setOnClickListener {
            Vibration.vibrate(requireContext(), 50)
            val bottomSheet = BottomSheetDialog(requireContext(), R.style.DarkBottomSheetDialog)
            val sheetView = layoutInflater.inflate(R.layout.currency_layout, null)
            bottomSheet.setContentView(sheetView)
            bottomSheet.show()

            val categoriesMap = mapOf(
                R.id.inr to "₹",
                R.id.usd to "$",
                R.id.cny to "¥",
                R.id.jpy to "¥",
                R.id.rub to "₽",
                R.id.eur to "€"
            )

            for ((viewId, symbol) in categoriesMap) {
                sheetView.findViewById<TextView>(viewId).setOnClickListener {
                    Vibration.vibrate(requireContext(), 50)
                    CurrencyPrefs.setSymbol(requireContext(), symbol)
                    currText.text = symbol
                    bottomSheet.dismiss()
                }
            }
        }

        // Logout card
        val logoutCard = view.findViewById<CardView>(R.id.logout_card)
        logoutCard.setOnClickListener {
            Vibration.vibrate(requireContext(), 50)
            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout") { _, _ ->
                    FirebaseAuth.getInstance().signOut()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                    requireActivity().finishAffinity()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        return view
    }
}
