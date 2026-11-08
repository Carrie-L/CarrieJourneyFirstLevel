# Task #13 过载训练：ViewPager2 + TabLayout + Fragment 的 7 种武器

目标：不只是会调用 `TabLayoutMediator`，而是建立"看到多 Tab 联动需求就能本能地写出防内存泄漏、懒加载、支持嵌套滑动与 Compose 演进的最佳方案"的 vibe。  
时间预估：2-3 小时（基础版 20 分钟 + 6 个变体各 15-20 分钟）  
核心心法：ViewPager2 是 Android 应用中最常见的骨架组件之一，用 7 种不同的深度方案把 `FragmentStateAdapter` 的生命周期、懒加载机制、滑动冲突与通信架构看透，然后问自己——如果我是大厂架构师，我会怎么设计 TabLayout 系统的复用与性能调优？

---

## 零、先完成基础版（你已经做了 100%）

```kotlin
// 基础版：Activity + TabLayout + ViewPager2 + FragmentStateAdapter
class ViewPagerDemoActivity : AppCompatActivity() {

    private val tabTitles = listOf("おすすめ", "新着", "お気に入り")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tab_demo)

        val tabLayout = findViewById<TabLayout>(R.id.tab_layout)
        val viewPager = findViewById<ViewPager2>(R.id.view_pager)

        val adapter = TabPagerAdapter(this, tabTitles)
        viewPager.adapter = adapter

        // 核心：使用 TabLayoutMediator 建立双向绑定
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()
    }
}

class TabPagerAdapter(
    activity: FragmentActivity,
    private val tabTitles: List<String>
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = tabTitles.size

    override fun createFragment(position: Int): Fragment {
        return TabContentFragment.newInstance("${tabTitles[position]} 画面")
    }
}
```

### 自检清单：
1. `FragmentStateAdapter` 构造函数为什么需要传入 `FragmentActivity` 或 `Fragment`？如果传普通 `Context` 会怎样？
2. `TabLayoutMediator.attach()` 内部做了什么？为什么滑动 ViewPager2 时，TabLayout 的选择指示器会自动平滑同步？
3. 在 `createFragment(position)` 中，为什么**绝对不能**直接返回在 Adapter 成员变量里创建并保存的 Fragment 实例（例如 `private val fragments = listOf(...)`）？（提示：屏幕旋转重建与 Fragment 复用机制）。

---

## 一、方案 A：Custom Tab View（自定义 Tab 布局与动画微交互版）

**场景**：设计师要求 Tab 不能只有简单文字，需要显示数字角标（Badge，例如“お気に入り (5)”）、图标、自定义选中文字粗细放大动画、以及 Material3 选中/未选中状态切换。

```kotlin
// 1. 自定义 Tab 布局 custom_tab_item.xml
// 包含 ImageView (iv_icon), TextView (tv_title), TextView (tv_badge)

// 2. 使用 CustomView 绑定 TabLayout
TabLayoutMediator(tabLayout, viewPager) { tab, position ->
    val customView = LayoutInflater.from(this).inflate(R.layout.custom_tab_item, null)
    val tvTitle = customView.findViewById<TextView>(R.id.tv_title)
    val tvBadge = customView.findViewById<TextView>(R.id.tv_badge)

    tvTitle.text = tabTitles[position]
    if (position == 2) { // 给 "お気に入り" 添加角标
        tvBadge.visibility = View.VISIBLE
        tvBadge.text = "5"
    } else {
        tvBadge.visibility = View.GONE
    }

    tab.customView = customView
}.attach()

// 3. 添加 Tab 选择监听器处理缩放与微交互动画
tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
    override fun onTabSelected(tab: TabLayout.Tab?) {
        tab?.customView?.let { view ->
            val tvTitle = view.findViewById<TextView>(R.id.tv_title)
            tvTitle.setTypeface(null, Typeface.BOLD)
            view.animate().scaleX(1.1f).scaleY(1.1f).setDuration(150).start()
        }
    }

    override fun onTabUnselected(tab: TabLayout.Tab?) {
        tab?.customView?.let { view ->
            val tvTitle = view.findViewById<TextView>(R.id.tv_title)
            tvTitle.setTypeface(null, Typeface.NORMAL)
            view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start()
        }
    }

    override fun onTabReselected(tab: TabLayout.Tab?) {
        // 双击 Tab 触发“回到顶部”或“下拉刷新”
    }
})
```

### 思考实验：
- 使用 Material3 官方的 `tab.orCreateBadge` API 与纯手写 `customView` 相比，各有什么优缺点？
- 如果用户双击已选中的 Tab（`onTabReselected`），在房产应用中通常可以提供什么贴心的用户体验？

---

## 二、方案 B：OffscreenPageLimit 与懒加载网络请求（Lazy Loading & Lifecycle）

**场景**：App 有 5 个 Tab，如果首屏直接初始化所有 Fragment 并发起网络请求，不仅浪费流量，还会导致主线程卡顿；但如果每次切 Tab 才创建 Fragment，左右滑动又会有白屏感。我们需要**预加载 View 但延迟加载网络数据（真正的懒加载）**。

```kotlin
// 在 Fragment 中基于 Lifecycle 实现精确的懒加载
class LazyTabFragment : Fragment() {

    private var isDataLoaded = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
    }

    override fun onResume() {
        super.onResume()
        // 核心：利用 ViewPager2 + FragmentStateAdapter 的 BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT 特性
        // 只有当前可见的 Fragment 才会触发 onResume()！
        if (!isDataLoaded) {
            loadDataFromNetwork()
            isDataLoaded = true
        }
    }

    private fun loadDataFromNetwork() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                // 仅当 Fragment 处于 RESUMED 状态（当前用户可见 Tab）时才开始收集网络 Flow / 刷新数据
                viewModel.apartmentListFlow.collect { data ->
                    updateUI(data)
                }
            }
        }
    }
}

// Activity 侧控制预加载页数
viewPager.offscreenPageLimit = 1 // 预加载左右各 1 页，保证滑动极其顺滑
```

### 灵魂拷问：
- ViewPager1 的 `setUserVisibleHint(boolean)` 与 ViewPager2 基于 `Lifecycle.State.RESUMED` 的懒加载机制有什么本质区别？
- 为什么 `offscreenPageLimit` 设得太大（例如设为 10）会导致内存和 CPU 暴增？

---

## 三、方案 C：解决嵌套滑动冲突（Nested Scroll Collision）

**场景**：在“おすすめ”Tab 的 Fragment 内部，顶部有一个**横向滚动的推荐卡片 Banner（RecyclerView）**，或者一个支持**左右拖拽的地图 View**。用户手指向左滑动 Banner 时，ViewPager2 却抢先截获事件，导致直接滑到了下一个 Tab，体验极差！

```kotlin
// 官方推荐解决方案：使用 NestedScrollableHost 包装内部横向滚动的 View
// 源码逻辑核心：在 ViewOnTouchListener 中智能判断滑动方向
class NestedScrollableHost @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private var touchSlop = 0
    private var initialX = 0f
    private var initialY = 0f

    private val parentViewPager: ViewPager2?
        get() {
            var v: View? = parent as? View
            while (v != null && v !is ViewPager2) {
                v = v.parent as? View
            }
            return v as? ViewPager2
        }

    override fun onInterceptTouchEvent(e: MotionEvent): Boolean {
        handleInterceptTouchEvent(e)
        return super.onInterceptTouchEvent(e)
    }

    private fun handleInterceptTouchEvent(e: MotionEvent) {
        val viewPager = parentViewPager ?: return
        val orientation = viewPager.orientation

        if (e.action == MotionEvent.ACTION_DOWN) {
            initialX = e.x
            initialY = e.y
            parent.requestDisallowInterceptTouchEvent(true) // 先禁止父容器拦截
        } else if (e.action == MotionEvent.ACTION_MOVE) {
            val dx = (e.x - initialX).absoluteValue
            val dy = (e.y - initialY).absoluteValue

            // 判断用户手势主要是横向还是竖向
            if (dx > touchSlop || dy > touchSlop) {
                if (orientation == ViewPager2.ORIENTATION_HORIZONTAL) {
                    if (dx > dy) {
                        // 横向滑动，且内部 View 还能继续向该方向滚动时，允许内部 View 消化，禁止 ViewPager2 拦截
                        val canScrollChild = child?.canScrollHorizontally((initialX - e.x).sign.toInt()) ?: false
                        parent.requestDisallowInterceptTouchEvent(canScrollChild)
                    } else {
                        parent.requestDisallowInterceptTouchEvent(false) // 竖向滑动，交还给 ViewPager2/ScrollView
                    }
                }
            }
        }
    }
}
```

```xml
<!-- 布局中的使用方式：把内部横向 RecyclerView 包裹起来 -->
<com.carrie.carriejourneyfirstlevel.widget.NestedScrollableHost
    android:layout_width="match_parent"
    android:layout_height="wrap_content">

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/banner_recycler_view"
        android:layout_width="match_parent"
        android:layout_height="180dp"
        android:orientation="horizontal" />

</com.carrie.carriejourneyfirstlevel.widget.NestedScrollableHost>
```

---

## 四、方案 D：动态增删 Tab 与 Fragment 重建刷新（Dynamic Tabs & ItemId）

**场景**：用户进入设置，把“お気に入り”Tab 隐藏了，或者后端接口动态返回了新的 Tab 列表（如增加“限时特惠”）。如果直接 `notifyDataSetChanged()`，你会发现界面要么不更新，要么 Fragment 内容与 Tab 错位！

```kotlin
class DynamicTabPagerAdapter(
    activity: FragmentActivity
) : FragmentStateAdapter(activity) {

    private val items = mutableListOf<TabItem>()

    fun updateTabs(newItems: List<TabItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged() // 配合 getItemId / containsItem 才会真正刷新！
    }

    override fun getItemCount(): Int = items.size

    override fun createFragment(position: Int): Fragment {
        val item = items[position]
        return TabContentFragment.newInstance(item.title)
    }

    // 关键点 1：必须基于稳固的业务唯一 ID（不能用默认的 position）！
    override fun getItemId(position: Int): Long {
        return items[position].id.hashCode().toLong()
    }

    // 关键点 2：告知 Adapter 旧 ID 是否还存在于新数据集中
    override fun containsItem(itemId: Long): Boolean {
        return items.any { it.id.hashCode().toLong() == itemId }
    }
}

data class TabItem(val id: String, val title: String)
```

---

## 五、方案 E：Compose HorizontalPager + PrimaryTabRow（Compose 时代演进版）

**场景**：在 Jetpack Compose 中，不再需要 ViewPager2、TabLayoutMediator 和 Fragment，实现完全声明式的 Tab 页面。

```kotlin
@Composable
fun TabScreen() {
    val tabTitles = remember { listOf("おすすめ", "新着", "お気に入り") }
    val pagerState = rememberPagerState(pageCount = { tabTitles.size })
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        // 1. Compose 官方 TabRow
        PrimaryTabRow(
            selectedTabIndex = pagerState.currentPage,
            indicator = { tabPositions ->
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage])
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index) // 点击 Tab 滚动 ViewPager
                        }
                    },
                    text = { Text(text = title) }
                )
            }
        }

        // 2. Compose 官方 HorizontalPager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            TabContentPage(title = "${tabTitles[page]} 画面")
        }
    }
}
```

---

## 六、方案 F：Shared ViewModel & Tab 间通信（Tab Communication）

**场景**：用户在 Tab 0（おすすめ）列表中点击了房产 A 的“收藏”按钮，需要实时通知 Tab 2（お気に入り）列表刷新，并且在 Tab 2 顶部角标数字 +1。

```kotlin
// 1. 共享 Activity 作用域的 ViewModel
class MainSharedViewModel : ViewModel() {

    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    fun toggleFavorite(apartmentId: Int) {
        _favoriteIds.update { set ->
            if (set.contains(apartmentId)) set - apartmentId else set + apartmentId
        }
    }
}

// 2. 在各个 Fragment 中获取共享 ViewModel
class TabContentFragment : Fragment() {

    // 核心：使用 activityViewModels() 获取 Activity 级别的 SharedViewModel
    private val sharedViewModel: MainSharedViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            sharedViewModel.favoriteIds.collect { favoriteSet ->
                // 所有 Tab 都能实时感知收藏集合变动并自动刷新 UI！
                adapter.updateFavorites(favoriteSet)
            }
        }
    }
}
```

---

## 七、方案 G：实战陷阱与性能杀手（不要这样做）

### 陷阱 1：在 `FragmentStateAdapter` 中硬编码/强行持有所创建的 Fragment 引用
```kotlin
// ❌ 错误做法：导致 Fragment 重建后 Adapter 持有旧销毁实例引发 Crash / 内存泄漏
class BadAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    val fragmentList = listOf(Tab1Fragment(), Tab2Fragment()) // 决不能这样持有！

    override fun createFragment(position: Int): Fragment = fragmentList[position]
}
```

### 陷阱 2：在 `onTabSelected` 里频繁调用 `setCurrentItem(pos, true)` 没有防重复
```kotlin
// ❌ 错误做法：如果使用了 TabLayoutMediator，不要再手动在 onTabSelected 里 setCurrentItem，否则容易触发二次滚动动画与死循环卡顿！
```

### 陷阱 3：当 Tab 数量很多（>4个）时，忘记设置 `tabMode="scrollable"`
```xml
<!-- ❌ 错误做法：Tab 数量多时如果不设为 scrollable，所有 Tab 会挤成一团，文字被裁切 -->
<com.google.android.material.tabs.TabLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:tabMode="scrollable" />
```

---

## 八、过载训练任务清单

完成以下任务：

### 任务 1：对比分析表（20 分钟）

| 方案 | 适用场景 | 核心 API / 技巧 | 避免的隐患 / 坑 |
|---|---|---|---|
| A (Custom Tab) | | `tab.customView` | 动画重入 / 复用错乱 |
| B (懒加载) | | `repeatOnLifecycle(RESUMED)` | 预加载导致首屏卡顿 |
| C (滑动冲突) | | `NestedScrollableHost` | 横向手势被 ViewPager2 抢占 |
| D (动态 Tab) | | `getItemId` + `containsItem` | 刷新后 Fragment 错位 |
| E (Compose) | | `HorizontalPager` | 无需 Fragment/Adapter |
| F (Tab 通信) | | `activityViewModels()` | 内存泄漏 / 强耦合 |

### 任务 2：实操改造 ViewPagerDemoActivity（30 分钟）
1. 在现有的 `ViewPagerDemoActivity` 中加入自定义 Tab 项（带 Badge 数字点）。
2. 在 `TabPagerAdapter` 中实现稳定的 `getItemId` 与 `containsItem`。
3. 观察滑动 ViewPager2 时 Tab 角标与文字颜色的平滑过渡效果。

### 任务 3：找茬游戏（20 分钟）
阅读以下片段，找出 2 处性能或内存隐患：
```kotlin
class MyTabAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    private val f1 = TabContentFragment.newInstance("Tab1")
    private val f2 = TabContentFragment.newInstance("Tab2")

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return if (position == 0) f1 else f2
    }
}
```

### 任务 4：面试模拟（20 分钟）
录音或口述回答以下面试题：
> “请阐述 ViewPager2 相比于 ViewPager1 在底层实现上有哪些改进？FragmentStateAdapter 是如何管理 Fragment 的生命周期和内存恢复的？如果遇到 Nested RecyclerView 横向滑动冲突，你会怎么解决？”

---

## 九、验收标准与打钩

- [ ] 任务 1：对比分析表完成
- [ ] 任务 2：ViewPagerDemoActivity 自定义 Tab 与 Badge 改造完成
- [ ] 任务 3：找茬游戏成功指出隐患
- [ ] 任务 4：面试模拟录音完成

---

## 十、延伸阅读

- [Android Docs: ViewPager2](https://developer.android.com/jetpack/androidx/releases/viewpager2)
- [TabLayoutMediator Source Code](https://cs.android.com/androidx/platform/frameworks/support/+/androidx-main:material/material/src/main/java/com/google/android/material/tabs/TabLayoutMediator.java)
- [Google Official: NestedScrollableHost](https://github.com/android/views-widgets-samples/blob/main/ViewPager2/app/src/main/java/com/example/android/viewpager2/NestedScrollableHost.kt)

> **导师寄语**：多页滑动与 Tab 联动是绝大多数 App 的主框架架构。掌握懒加载、状态恢复与嵌套滑动冲突处理，能让你的应用在各种复杂交互场景下游刃有余！
