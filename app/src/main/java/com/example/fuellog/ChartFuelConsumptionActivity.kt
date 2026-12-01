package com.example.fuellog

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.fuellog.fragments.FuelConsumptionRateFragment
import com.example.fuellog.fragments.RefuelingHistoryFragment
import com.example.fuellog.viewModels.ChartFuelConsumptionViewModel

class ChartFuelConsumptionActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TRANSPORT_ID = "EXTRA_TRANSPORT_ID"
    }

    private lateinit var backBtn: ImageView
    private lateinit var refuelingHistoryTv: TextView
    private lateinit var consumptionRateTv: TextView
    private lateinit var viewModel: ChartFuelConsumptionViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chart_fuel_consumption)

        viewModel = ViewModelProvider(this)[ChartFuelConsumptionViewModel::class.java]

        setReferences()
        setupListeners()
        
        // Default selection: Fuel Consumption Rate (left side)
        selectConsumptionRate()

        val transportIdString = intent.getStringExtra(EXTRA_TRANSPORT_ID)
        transportIdString?.toIntOrNull()?.let { id ->
            viewModel.loadData(id)
        }
    }

    private fun setReferences() {
        backBtn = findViewById(R.id.back_btn)
        refuelingHistoryTv = findViewById(R.id.refueling_history_tv)
        consumptionRateTv = findViewById(R.id.consumption_rate_tv)
    }

    private fun setupListeners() {
        backBtn.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
            finish()
        }

        refuelingHistoryTv.setOnClickListener {
            selectRefuelingHistory()
        }

        consumptionRateTv.setOnClickListener {
            selectConsumptionRate()
        }
    }

    private fun selectRefuelingHistory() {
        // Apply "Selected" style to Refueling History
        refuelingHistoryTv.setTextAppearance(R.style.categorySelectedStyle)
        refuelingHistoryTv.setBackgroundResource(R.drawable.style_category_selected)
        
        // Apply "Not Selected" style to Consumption Rate
        consumptionRateTv.setTextAppearance(R.style.categoryNotSelectedStyle)
        consumptionRateTv.setBackgroundResource(R.drawable.style_category_not_selected)

        replaceFragment(RefuelingHistoryFragment())
    }

    private fun selectConsumptionRate() {
        // Apply "Selected" style to Consumption Rate
        consumptionRateTv.setTextAppearance(R.style.categorySelectedStyle)
        consumptionRateTv.setBackgroundResource(R.drawable.style_category_selected)
        
        // Apply "Not Selected" style to Refueling History
        refuelingHistoryTv.setTextAppearance(R.style.categoryNotSelectedStyle)
        refuelingHistoryTv.setBackgroundResource(R.drawable.style_category_not_selected)

        replaceFragment(FuelConsumptionRateFragment())
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
