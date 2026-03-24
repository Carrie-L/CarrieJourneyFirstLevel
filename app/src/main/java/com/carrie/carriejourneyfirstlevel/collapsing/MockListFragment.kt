package com.carrie.carriejourneyfirstlevel.collapsing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.carrie.carriejourneyfirstlevel.R

class MockListFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mock_list, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        
        recyclerView.layoutManager = LinearLayoutManager(context)
        
        // Generate mock data
        val tabTitle = arguments?.getString("title") ?: "Tab"
        val mockDataList = List(20) { index ->
            MockData(index, "$tabTitle - Item ${index + 1}", "This is a mock description for $tabTitle item number ${index + 1}.")
        }
        
        recyclerView.adapter = MockAdapter(mockDataList)
        
        return view
    }

    companion object {
        fun newInstance(title: String): MockListFragment {
            val fragment = MockListFragment()
            val args = Bundle()
            args.putString("title", title)
            fragment.arguments = args
            return fragment
        }
    }
}
