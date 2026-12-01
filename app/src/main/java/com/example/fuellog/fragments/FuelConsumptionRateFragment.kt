package com.example.fuellog.fragments

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.fuellog.R
import com.example.fuellog.models.FuelConsumption
import com.example.fuellog.models.PublicMethods
import com.example.fuellog.viewModels.ChartFuelConsumptionViewModel
import com.example.fuellog.views.FuelConsumptionChartView
import kotlinx.coroutines.launch

class FuelConsumptionRateFragment : Fragment(R.layout.fragment_chart_base) {

    private lateinit var viewModel: ChartFuelConsumptionViewModel
    private lateinit var fuelChartView: FuelConsumptionChartView
    private lateinit var descriptionTv: TextView
    private lateinit var subMenuLayout: LinearLayout
    private lateinit var subTypeSpinner: Spinner

    private var currentData: List<FuelConsumption> = emptyList()
    private var isLitersPer100 = true

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[ChartFuelConsumptionViewModel::class.java]

        fuelChartView = view.findViewById(R.id.fuel_chart_view)
        descriptionTv = view.findViewById(R.id.chart_description_tv)
        subMenuLayout = view.findViewById(R.id.sub_menu_layout)
        subTypeSpinner = view.findViewById(R.id.sub_type_spinner)

        subMenuLayout.visibility = View.VISIBLE
        setupSpinner()
        observeViewModel()
    }

    private fun setupSpinner() {
        val options = listOf(getString(R.string.unit_l_100km), getString(R.string.unit_km_1l))
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        subTypeSpinner.adapter = adapter

        subTypeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                isLitersPer100 = position == 0
                updateChart()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.fuelData.collect { data ->
                    currentData = data
                    updateChart()
                }
            }
        }
    }

    private fun updateChart() {
        if (currentData.size < 2) {
            descriptionTv.text = getString(R.string.not_enough_data_for_chart)
            fuelChartView.setData(emptyList())
            return
        }

        val calculatedData = mutableListOf<Pair<Long, Float>>()
        for (i in 1 until currentData.size) {
            val current = currentData[i]
            val distance = current.kilometers

            if (distance > 0) {
                val rate = if (isLitersPer100) {
                    PublicMethods.litersTo100Kilometers(current.liters, distance)
                } else {
                    PublicMethods.kilometersTo1Liters(current.liters, distance)
                }
                calculatedData.add(current.date to rate)
            }
        }

        val unit = if (isLitersPer100) getString(R.string.unit_l_100km) else getString(R.string.unit_km_1l)
        val title = getString(R.string.chart_type_consumption)
        descriptionTv.text = String.format("%s (%s)", title, unit)

        fuelChartView.setData(calculatedData, unit)
    }
}
