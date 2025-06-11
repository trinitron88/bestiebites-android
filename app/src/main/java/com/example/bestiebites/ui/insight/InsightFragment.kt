package com.example.bestiebites.ui.insight

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.bestiebites.R
import com.example.bestiebites.databinding.FragmentInsightBinding
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet

class InsightFragment : Fragment() {

    private var _binding: FragmentInsightBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val notificationsViewModel =
            ViewModelProvider(this).get(InsightViewModel::class.java)

        _binding = FragmentInsightBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val textView: TextView = binding.textNotifications
        notificationsViewModel.text.observe(viewLifecycleOwner) {
            textView.text = it
        }

        val chart = binding.macroChart
        notificationsViewModel.macroData.observe(viewLifecycleOwner) { data ->
            val proteinEntries = ArrayList<Entry>()
            val carbEntries = ArrayList<Entry>()
            val fatEntries = ArrayList<Entry>()
            val labels = ArrayList<String>()

            data.forEachIndexed { index, entry ->
                proteinEntries.add(Entry(index.toFloat(), entry.protein))
                carbEntries.add(Entry(index.toFloat(), entry.carbs))
                fatEntries.add(Entry(index.toFloat(), entry.fat))
            }

            val proteinSet = LineDataSet(proteinEntries, "Protein (g)")
            val carbSet = LineDataSet(carbEntries, "Carbs (g)")
            val fatSet = LineDataSet(fatEntries, "Fat (g)")

            // Hide point value labels to avoid overlap
            proteinSet.setDrawValues(false)
            carbSet.setDrawValues(false)
            fatSet.setDrawValues(false)

            // Assign distinct colors to each line
            proteinSet.color = ContextCompat.getColor(requireContext(), R.color.cyan)
            carbSet.color = ContextCompat.getColor(requireContext(), R.color.orange)
            fatSet.color = ContextCompat.getColor(requireContext(), R.color.light_green)

            // Use a curved line style for smoother graph lines
            proteinSet.mode = LineDataSet.Mode.CUBIC_BEZIER
            carbSet.mode = LineDataSet.Mode.CUBIC_BEZIER
            fatSet.mode = LineDataSet.Mode.CUBIC_BEZIER

            val dataSets = ArrayList<ILineDataSet>()
            dataSets.add(proteinSet)
            dataSets.add(carbSet)
            dataSets.add(fatSet)

            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)

            val legend = chart.legend
            legend.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
            legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
            legend.orientation = Legend.LegendOrientation.HORIZONTAL
            legend.setDrawInside(false)
            legend.isWordWrapEnabled = true

//            val xAxis = chart.xAxis
//            xAxis.granularity = 1f
//            xAxis.labelRotationAngle = -45f // or -90f if needed
//            xAxis.position = XAxis.XAxisPosition.BOTTOM
//            xAxis.setAvoidFirstLastClipping(true)

            chart.data = LineData(dataSets)
            chart.invalidate()
        }
        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}