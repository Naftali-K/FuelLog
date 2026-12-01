package com.example.fuellog.fragments

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.fuellog.R
import com.example.fuellog.viewModels.ChartFuelConsumptionViewModel
import com.example.fuellog.views.FuelConsumptionChartView
import kotlinx.coroutines.launch

class RefuelingHistoryFragment : Fragment(R.layout.fragment_chart_base) {

    private lateinit var viewModel: ChartFuelConsumptionViewModel
    private lateinit var fuelChartView: FuelConsumptionChartView
    private lateinit var descriptionTv: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        viewModel = ViewModelProvider(requireActivity())[ChartFuelConsumptionViewModel::class.java]
        
        fuelChartView = view.findViewById(R.id.fuel_chart_view)
        descriptionTv = view.findViewById(R.id.chart_description_tv)
        
        descriptionTv.text = getString(R.string.fuel_consumption_liters_axis_label)

        observeViewModel()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.fuelData.collect { data ->
                    if (data.isNotEmpty()) {
                        val chartData = data.map { it.date to it.liters }
                        fuelChartView.setData(chartData, getString(R.string.liter_unit))
                    }
                }
            }
        }
    }
}
