package com.carrie.carriejourneyfirstlevel

import android.R.attr.text
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "MainActivity"

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val list = listOf<String>("a", "b", "c", "d", "f")
        list.forEach { Log.d(TAG, it) }

        val apartments = listOf(
            Apartment("中目黑27㎡", 100000, 5),
            Apartment("板桥47㎡", 80000, 3),
            Apartment("江源37㎡", 70000, 6),
            Apartment("白金台27㎡", 90000, 2),
            Apartment("埼玉37㎡", 50000, 30),
            Apartment("森林公园27㎡", 40000, 20),
            Apartment("森林公园67㎡", 70000, 8),
            Apartment("大山47㎡", 90000, 1),
            Apartment("大山67㎡", 100000, 9),
            Apartment("清莱87㎡", 60000, 40)
        )

        val results = apartments.filter { it.rent < 80000 }.sortedBy { it.minutes }.map { "${it.name} - 家賃 ${it.rent / 10000}万円 " }
        results.forEach { Log.d(TAG, it) }

//        **#3 — 空安全练习**
//        定义一个 `var name: String? = null`，练习 `?.`、`?:`、`!!`、`let`、`also` 的使用。写一个函数接收 `String?` 参数，如果为空返回 "名前未設定"，否则返回 "こんにちは、○○さん"。
//        - 练什么：Kotlin 空安全体系
//        - 要求：写出至少 3 种不同的空判断写法

        var name: String? = null
        greet1(name)

        80000.toManYen()

//        **#5 — 协程入门**
//        在 MainActivity 里用 `lifecycleScope.launch` 启动一个协程，`delay(2000)` 后更新一个 TextView 的文字。再用 `withContext(Dispatchers.IO)` 模拟一次"网络请求"（就是 delay + 返回假数据）。
//        - 练什么：协程基础、线程切换
//        - 不许用 Thread 或 Handler
        val textView = findViewById<TextView>(R.id.tv_hello)

        lifecycleScope.launch {
            Log.d(TAG, "start...")
            delay(2000)


            textView.text = "Hi, Coroutines！"

            withContext(Dispatchers.IO) {
                Log.d(TAG, "in a Dispatchers.IO...")
                delay(3000)
                Log.d(TAG, "end Dispatchers.IO...")
                return@withContext
            }

            textView.text = "Hello, Dispatchers!"

            Log.d(TAG, "finish.")
        }

        lifecycleScope.launch {
            withContext(Dispatchers.Main){
                emitPrice().take(10).collect { value ->
                    textView.text = "$value"
                }
            }
        }

        startActivity(android.content.Intent(this, com.carrie.carriejourneyfirstlevel.collapsing.CollapsingProfileActivity::class.java))

    }

    private fun emitPrice(): Flow<Int> = flow {
        var count = 0
        flow {
            delay(1000)
            emit(count++)
        }
    }

    private fun greet1(name: String?): String {
        return name?.let { "こんにちは、${name}さん" } ?: "名前未設定"
    }

    private fun greet2(name: String?): String {
        return name?.also { println("こんにちは、${name}さん") } ?: "名前未設定"
    }

    private fun Int.toManYen(): String {
        return "${this}万円"
    }

    private fun filterApartments(list: List<Apartment>, condition: (Apartment) -> Boolean): List<Apartment> {
        return list.filter { condition.invoke(it) }
    }

}

data class Apartment(val name: String, val rent: Int, val minutes: Int)