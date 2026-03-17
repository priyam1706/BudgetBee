package com.budgetbee.app

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.budgetbee.app.utils.Vibration
import com.budgetbee.app.utils.CurrencyPrefs
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.core.net.toUri

class SettingsActivity : AppCompatActivity() {
    private lateinit var currency: CardView
    private lateinit var github: CardView
    private var currencySelected = "₹"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        currency = findViewById(R.id.currency)
        currencySelected = CurrencyPrefs.getSymbol(this)
        findViewById<TextView>(R.id.curr).text = currencySelected
        currency.setOnClickListener {
            Vibration.vibrate(this, 50)
            val bottomSheet = BottomSheetDialog(this, R.style.DarkBottomSheetDialog)
            val view = layoutInflater.inflate(R.layout.currency_layout, null)
            bottomSheet.setContentView(view)
            bottomSheet.show()

            val categoriesMap = mapOf(
                R.id.inr to "₹",
                R.id.usd to "$",
                R.id.cny to "¥",
                R.id.jpy to "¥",
                R.id.rub to "₽",
                R.id.eur to "€"
            )

            for ((viewId, categoryName) in categoriesMap) {
                view.findViewById<TextView>(viewId).setOnClickListener {
                    Vibration.vibrate(this, 50)
                    currencySelected = categoryName
                    CurrencyPrefs.setSymbol(this, currencySelected)
                    bottomSheet.dismiss()
                    findViewById<TextView>(R.id.curr).text = currencySelected
                }
            }
        }

        github = findViewById(R.id.github)
        github.setOnClickListener {
            Vibration.vibrate(this, 50)
            val url = "https://github.com/priyam1706"
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            startActivity(intent)
        }
    }
}
