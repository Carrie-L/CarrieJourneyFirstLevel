package com.carrie.carriejourneyfirstlevel.ui

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.carrie.carriejourneyfirstlevel.Apartment
import com.carrie.carriejourneyfirstlevel.R
import com.carrie.carriejourneyfirstlevel.Task8.FakeApartmentRepository
import com.carrie.carriejourneyfirstlevel.Utils.dp
import com.carrie.carriejourneyfirstlevel.adapter.ApartmentAdapter
import com.carrie.carriejourneyfirstlevel.adapter.SpacingItemDecoration
import com.carrie.carriejourneyfirstlevel.viewmodel.ApartmentViewModel
import kotlinx.coroutines.launch
import kotlin.getValue

class ApartmentCardActivity : AppCompatActivity() {
    private val viewModel: ApartmentViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val repo = FakeApartmentRepository()
                return ApartmentViewModel(repo) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_card_demo)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recyclerView = findViewById<RecyclerView>(R.id.apartment_recycler_view)
        val adapter = ApartmentAdapter() { entity ->
            Toast.makeText(this, "点击了：${entity.name} ", Toast.LENGTH_SHORT).show()
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        recyclerView.addItemDecoration(SpacingItemDecoration(16.dp))
2
        viewModel.list.observe(this) { list ->
            adapter.submitList(list)

        }

        val tag = "LIFECYCLE_TEST"
        Log.d(tag, "========== onCreate 触发 ==========")
        Log.d(tag, "ViewModel 攥着的 Activity: ${System.identityHashCode(viewModel.leakedActivity)}")
        Log.d(tag, "Activity 实例:       ${System.identityHashCode(this)}")
        Log.d(tag, "RecyclerView:        ${System.identityHashCode(recyclerView)}")
        Log.d(tag, "LayoutManager:       ${System.identityHashCode(recyclerView.layoutManager)}")
        Log.d(tag, "Adapter:             ${System.identityHashCode(adapter)}")
        Log.d(tag, "ViewModel 实例:      ${System.identityHashCode(viewModel)}")
        Log.d(tag, "ViewModel 里的数据:  ${System.identityHashCode(viewModel.list.value)}")
        viewModel.leakedActivity = this
    }
}