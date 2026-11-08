# Task #7 过载训练：Sealed Class + When 的 7 种武器

> 目标：不只是"写出来"，而是建立"看到状态封装就本能地想到最佳方案"的 vibe。
> 
> 时间预估：2-3 小时（基础版 20 分钟 + 6 个变体各 15-20 分钟）
> 
> 核心心法：**同一个问题，用 7 种不同的思维方式解决，然后问自己——如果我是面试官，我会选哪种？**

---

## 零、先完成基础版（你已经做了 80%）

```kotlin
// 基础版：最朴素的 sealed class
sealed class UiState {
    data object Loading : UiState()
    data class Success(val apartments: List<Apartment>) : UiState()
    data class Error(val message: String) : UiState()
}

fun render(state: UiState) = when (state) {
    is UiState.Loading -> showLoading()
    is UiState.Success -> showList(state.apartments)
    is UiState.Error -> showError(state.message)
}
```

**自检清单**：
- [ ] `data object` 和 `object` 的区别是什么？（提示：equals/hashCode）
- [ ] 为什么 `when` 不需要 `else` 分支？（提示：sealed 的穷尽性检查）
- [ ] 如果给 `Success` 加一个 `val timestamp: Long = System.currentTimeMillis()`，会有什么坑？

---

## 一、方案 A：带分页状态的「无限滚动版」

**场景**：房产列表页，下拉刷新 + 上拉加载更多。加载更多时，列表不能变成全屏 Loading，而是底部出现一个小的 loading footer。

```kotlin
sealed class UiState {
    data object InitialLoading : UiState()           // 首次加载，全屏 loading
    data class Content(                               // 有数据了
        val apartments: List<Apartment>,
        val isLoadingMore: Boolean = false,           // 是否正在加载更多
        val hasMore: Boolean = true                   // 是否还有更多
    ) : UiState()
    data class Empty(val message: String) : UiState() // 过滤条件太严，一条都没有
    data class Error(val message: String) : UiState()
}

// 使用时的复杂度体现出来了
fun render(state: UiState) = when (state) {
    is UiState.InitialLoading -> showFullScreenLoading()
    is UiState.Content -> {
        showList(state.apartments)
        showLoadMoreFooter(state.isLoadingMore)
        showLoadMoreEnd(!state.hasMore)
    }
    is UiState.Empty -> showEmptyView(state.message)
    is UiState.Error -> showError(state.message)
}
```

**思考实验**：
1. 如果用户在下拉刷新时失败了，应该变成 `Error` 还是保留 `Content` 但加一个 `val isRefreshError: Boolean`？
2. 这个方案里，`Content` 承载了太多职责。是问题吗？什么时候它会成为问题？

---

## 二、方案 B：MVI 风格的「单数据类版」

**场景**：Google 官方推荐的 MVI（Model-View-Intent）风格。只有一个数据类，所有状态都在里面。

```kotlin
data class UiState(
    val apartments: List<Apartment> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val hasMore: Boolean = true
) {
    // 用计算属性推导 UI 应该显示什么
    val isInitialLoading: Boolean
        get() = isLoading && apartments.isEmpty()
    
    val isEmpty: Boolean
        get() = !isLoading && apartments.isEmpty() && errorMessage == null
    
    val shouldShowError: Boolean
        get() = errorMessage != null && apartments.isEmpty()
}
```

**和方案 A 的核心区别**：

| 维度 | 方案 A (Sealed Class) | 方案 B (Single Data Class) |
|------|----------------------|---------------------------|
| 状态互斥性 | 强。不可能同时是 Loading 和 Success | 弱。需要自己保证逻辑一致性 |
| 新增状态成本 | 改 sealed class 定义 + 所有 when 分支 | 加一个字段就行 |
| UI 判断逻辑 | 集中在 when 表达式里 | 分散在计算属性里 |
| Compose 友好度 | 需要 when + 分支渲染 | 直接读字段条件渲染 |
| 适合场景 | 状态之间是"互斥的阶段" | 状态之间是"并存的属性" |

**灵魂拷问**：你的房产列表页，本质上是"互斥阶段"还是"并存属性"？

---

## 三、方案 C：泛型抽象版「Result<T> 包装器」

**场景**：不要每个页面都重新定义 Loading/Success/Error，做一个通用的 Result 封装。

```kotlin
// 通用层：可以放在 core:domain 模块里
sealed class Result<out T> {
    data object Loading : Result<Nothing>()
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Throwable) : Result<Nothing>()
}

// 专用层：页面级别的状态，组合通用 Result + 页面特有状态
data class ApartmentListState(
    val apartmentsResult: Result<List<Apartment>>,
    val filterState: FilterState,
    val selectedApartmentId: Int? = null
)

// 优雅的扩展函数
inline fun <T> Result<T>.onSuccess(action: (T) -> Unit): Result<T> {
    if (this is Result.Success) action(data)
    return this
}

inline fun <T> Result<T>.onError(action: (Throwable) -> Unit): Result<T> {
    if (this is Result.Error) action(exception)
    return this
}
```

**使用时的流畅感**：

```kotlin
viewModel.uiState.observe(this) { state ->
    state.apartmentsResult
        .onSuccess { list -> adapter.submitList(list) }
        .onError { e -> showSnackbar(e.message ?: "未知错误") }
    
    // 判断 loading 还是 content，看 Result 的类型就行
    when (val result = state.apartmentsResult) {
        is Result.Loading -> binding.progressBar.isVisible = true
        is Result.Success -> binding.progressBar.isVisible = false
        is Result.Error -> binding.progressBar.isVisible = false
    }
}
```

**面试考点**：
- 为什么用 `out T`（协变）？如果不加会怎样？
- `Result<Nothing>` 是什么意思？为什么 `Loading` 和 `Error` 可以用 `Nothing`？
- `inline` + `crossinline` + `noinline` 在这个场景里该怎么选？

---

## 四、方案 D：嵌套 Sealed Class「子页面状态版」

**场景**：房产详情页。页面本身有加载状态，但内部还有多个独立区域：
- 基本信息区（图片、名称、租金）
- 地图区（需要单独加载坐标）
- 相似推荐区（需要单独请求）
- 预约看房按钮区（有自己的可用性检查）

```kotlin
sealed class ApartmentDetailState {
    data object Loading : ApartmentDetailState()
    
    data class Content(
        val basicInfo: BasicInfoState,
        val mapState: MapState,
        val recommendations: RecommendationsState,
        val bookingState: BookingState
    ) : ApartmentDetailState()
    
    data class Error(val message: String) : ApartmentDetailState()
}

// 每个子区域有自己的 sealed class
sealed class MapState {
    data object Loading : MapState()
    data class Ready(val lat: Double, val lng: Double, val stationName: String) : MapState()
    data object Unavailable : MapState()  // 这个房源没有坐标数据
}

sealed class RecommendationsState {
    data object Loading : RecommendationsState()
    data class Ready(val items: List<Apartment>) : RecommendationsState()
    data object Empty : RecommendationsState()
    data class Error(val message: String) : RecommendationsState()  // 推荐加载失败，但不影响主内容展示
}

sealed class BookingState {
    data object Checking : BookingState()
    data class Available(val slots: List<TimeSlot>) : BookingState()
    data object FullyBooked : BookingState()
}
```

**这个方案的精髓**：

```kotlin
// 页面级渲染：只关心顶层
fun renderDetail(state: ApartmentDetailState) = when (state) {
    is ApartmentDetailState.Loading -> showSkeleton()
    is ApartmentDetailState.Content -> {
        renderBasicInfo(state.basicInfo)
        renderMap(state.mapState)           // 地图区域自己处理自己的状态
        renderRecommendations(state.recommendations)  // 推荐区域自己处理
        renderBookingButton(state.bookingState)
    }
    is ApartmentDetailState.Error -> showError(state.message)
}

// 地图区域只关心 MapState
fun renderMap(state: MapState) = when (state) {
    is MapState.Loading -> showMapLoading()
    is MapState.Ready -> showMap(state.lat, state.lng, state.stationName)
    is MapState.Unavailable -> hideMapSection()
}
```

**思考题**：
- 如果地图加载失败了，应该变成 `MapState.Error` 还是 `MapState.Unavailable`？
- 如果推荐区域加载失败，页面整体应该变成 Error 吗？为什么？
- 这种嵌套结构在 Compose 里怎么写？（提示：`derivedStateOf`）

---

## 五、方案 E：Sealed Interface + 组合模式「最灵活的版本」

**场景**：Kotlin 1.5+ 引入 `sealed interface`，允许一个类实现多个 sealed interface。这是 sealed class 的终极形态。

```kotlin
// 横向的能力定义
sealed interface Refreshable {
    val isRefreshing: Boolean
}

sealed interface Paginated {
    val hasMore: Boolean
    val isLoadingMore: Boolean
}

sealed interface HasError {
    val errorMessage: String?
}

// 纵向的状态定义，可以组合多个能力
sealed interface UiState

data class InitialLoading(override val isRefreshing: Boolean = false) : UiState, Refreshable

data class Content(
    val apartments: List<Apartment>,
    override val isRefreshing: Boolean = false,
    override val hasMore: Boolean = true,
    override val isLoadingMore: Boolean = false,
    override val errorMessage: String? = null
) : UiState, Refreshable, Paginated, HasError

data class Empty(override val errorMessage: String? = null) : UiState, HasError

data class Error(val message: String) : UiState
```

**为什么这是终极形态**：

```kotlin
// 我可以写通用的处理函数，不关心具体状态
fun handleRefreshable(state: Refreshable) {
    swipeRefreshLayout.isRefreshing = state.isRefreshing
}

fun handlePagination(state: Paginated) {
    loadMoreFooter.isVisible = state.isLoadingMore
    noMoreDataLabel.isVisible = !state.hasMore && !state.isLoadingMore
}

fun handleError(state: HasError) {
    state.errorMessage?.let { showToast(it) }
}

// 主渲染函数
fun render(state: UiState) {
    // 用类型判断来组合能力
    if (state is Refreshable) handleRefreshable(state)
    if (state is Paginated) handlePagination(state)
    if (state is HasError) handleError(state)
    
    when (state) {
        is InitialLoading -> showSkeleton()
        is Content -> showList(state.apartments)
        is Empty -> showEmpty()
        is Error -> showError(state.message)
    }
}
```

**面试加分题**：
- `sealed class` 和 `sealed interface` 在字节码层面有什么区别？
- 为什么 `sealed interface` 更适合做"能力标记"，而 `sealed class` 更适合做"状态穷举"？

---

## 六、方案 F：Compose 专属版「State<T> + remember」

**场景**：如果你在用 Jetpack Compose（你后面 #50 开始会学），sealed class 的玩法又不一样了。

```kotlin
@Composable
fun ApartmentListScreen(viewModel: ApartmentViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Compose 的条件渲染：不需要 when，直接用 is 判断
    Box(modifier = Modifier.fillMaxSize()) {
        // 内容层：只要有数据就显示，不管是不是在刷新
        if (uiState is UiState.Success) {
            val apartments = (uiState as UiState.Success).apartments
            LazyColumn {
                items(apartments, key = { it.id }) { apartment ->
                    ApartmentCard(apartment)
                }
                
                // 底部加载更多
                if (uiState is UiState.LoadingMore) {
                    item { LoadMoreFooter() }
                }
            }
        }
        
        // 全屏 loading：只在 InitialLoading 时显示
        AnimatedVisibility(
            visible = uiState is UiState.InitialLoading,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            FullScreenLoading()
        }
        
        // 空状态
        AnimatedVisibility(
            visible = uiState is UiState.Empty,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            EmptyView()
        }
        
        // 错误：用 Snackbar 展示，不遮挡内容
        if (uiState is UiState.Error) {
            val message = (uiState as UiState.Error).message
            LaunchedEffect(message) {
                snackbarHostState.showSnackbar(message)
            }
        }
    }
}

// Compose 友好的状态设计：把互斥状态拆成可组合的属性
sealed class UiState {
    abstract val data: List<Apartment>
    abstract val isRefreshing: Boolean
    
    data class InitialLoading(
        override val data: List<Apartment> = emptyList(),
        override val isRefreshing: Boolean = false
    ) : UiState()
    
    data class Success(
        override val data: List<Apartment>,
        override val isRefreshing: Boolean = false,
        val isLoadingMore: Boolean = false,
        val hasMore: Boolean = true
    ) : UiState()
    
    data class Empty(
        override val data: List<Apartment> = emptyList(),
        override val isRefreshing: Boolean = false,
        val message: String = "没有找到符合条件的房源"
    ) : UiState()
    
    data class Error(
        override val data: List<Apartment> = emptyList(),
        override val isRefreshing: Boolean = false,
        val message: String
    ) : UiState()
}
```

**关键洞察**：

在 Compose 里，**sealed class 的设计目标从"控制分支"变成了"提供类型安全的数据访问"**。因为 Compose 的 UI 是声明式的，你不是在"控制显示哪个页面"，而是在"描述每个条件下显示什么"。

---

## 七、方案 G：实战陷阱版「不要这样做」

**场景**：反面教材。看看实际项目中常见的错误做法，训练你的"嗅觉"。

### 陷阱 1：用 Boolean 组合代替 Sealed Class

```kotlin
// ❌ 不要这样
data class UiState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val isEmpty: Boolean = false,
    val apartments: List<Apartment> = emptyList()
)

// 爆炸性复杂度：2^4 = 16 种组合，很多是非法的！
// isLoading=true, isError=true, isEmpty=true, apartments=有数据  <- 这是什么状态？
```

### 陷阱 2：Sealed Class 里放 View 相关的状态

```kotlin
// ❌ 不要这样
sealed class UiState {
    data class Success(
        val apartments: List<Apartment>,
        val isSwipeRefreshing: Boolean,   // 这是 View 层的状态，不应该在 ViewModel 里
        val recyclerViewScrollPosition: Int  // 更不应该！
    ) : UiState()
}
```

### 陷阱 3：Event 和 State 混在一起

```kotlin
// ❌ 不要这样
sealed class UiState {
    data class Success(val apartments: List<Apartment>) : UiState()
    data class NavigateToDetail(val apartmentId: Int) : UiState()  // 这是事件，不是状态！
    data class ShowToast(val message: String) : UiState()          // 这也是事件！
}
```

**正确做法**：State 和 Event 分离

```kotlin
// ViewModel 输出两路数据
val uiState: StateFlow<UiState>        // 持久状态：屏幕旋转后还在
val uiEvent: SharedFlow<UiEvent>       // 一次性事件：Toast、导航、震动

sealed class UiEvent {
    data class NavigateToDetail(val apartmentId: Int) : UiEvent()
    data class ShowToast(val message: String) : UiEvent()
}
```

---

## 八、过载训练任务清单

完成以下任务，每个任务都要**自己写代码**，不要复制粘贴。可以问 AI 思路，但不能让 AI 直接生成完整代码。

### 任务 1：对比分析（30 分钟）

把方案 A 到 F 的代码都手写一遍（不抄，看懂后自己默写）。然后填下面这张表：

| 方案 | 最适合的场景 | 最大的缺点 | 如果我要加到 "加载失败但显示缓存"，改动成本 |
|------|-----------|-----------|----------------------------------------|
| A    |           |           |                                        |
| B    |           |           |                                        |
| C    |           |           |                                        |
| D    |           |           |                                        |
| E    |           |           |                                        |
| F    |           |           |                                        |

### 任务 2：改造你的 MainActivity（30 分钟）

把你现在 MainActivity 里的 `UiState` 改成**方案 D（嵌套 Sealed Class）**的版本：

- `MainContent`：包含房产列表（用你已有的 `FakeApartmentRepository` 数据）
- `HeaderState`：顶部筛选条件的状态
- `BottomActionState`：底部操作栏的状态（比如"申请看房"按钮的可用状态）

写一个 `render()` 函数，用嵌套 when 渲染。

### 任务 3：设计题（20 分钟）

假设你的日语 App（Yomeru）有一个"句子解析结果页"，页面结构：
- 顶部：原始日语句子
- 中部：分词结果（每个词有汉字、假名、释义）
- 底部：整句翻译
- 右侧浮动按钮：收藏句子

**要求**：用方案 D 或 E 设计这个页面的状态结构。画出来（手画拍照就行），然后写 Kotlin 代码。

### 任务 4：找茬游戏（20 分钟）

让 AI 给你生成 3 个使用 sealed class 的代码片段，每个里面埋 1-2 个陷阱（类似方案 G）。你找出问题并修复。

Prompt 给你：

```
我在学习 Android 的 sealed class 状态管理。
请给我 3 个 Kotlin 代码片段，每个展示一个 ViewModel + UI State 的设计。
要求：
- 代码看起来是"能工作的"
- 但每个片段里藏 1-2 个设计层面的陷阱（不要是语法错误）
- 陷阱类型参考：用 boolean 组合代替 sealed class、把 View 状态混进 ViewModel、把 Event 当 State、违反单一职责、状态之间不是互斥的...

我先看，找出问题后告诉你。你不要提前告诉我答案。
```

### 任务 5：面试模拟（20 分钟）

自己录音回答这个问题（假装面试官在对面）：

> "你在项目里怎么处理页面状态的？举个例子，一个列表页有首次加载、下拉刷新、加载更多、空数据、网络错误这几种情况。你为什么选这种方案而不是别的方式？"

要求：
- 回答不超过 3 分钟
- 必须提到至少 2 种方案的 trade-off
- 必须解释"为什么不用 Boolean 组合"

---

## 九、验收标准

你真正"过关"的标志不是代码写完了，而是：

1. **看到一个页面，能本能地判断**：这是"互斥阶段型"（用 sealed class）还是"并存属性型"（用 data class）？
2. **看到别人的代码，能闻到味道**：这人的 `UiState` 设计是不是会在某个边界条件下爆炸？
3. **面试官问"你为什么不用 xxx"时，你能说出具体的取舍**，而不是"因为教程这么写的"。

完成以上 5 个任务后，在这个文件末尾打勾：

- [ ] 任务 1：对比分析表完成
- [ ] 任务 2：MainActivity 改造完成
- [ ] 任务 3：Yomeru 解析页状态设计完成
- [ ] 任务 4：找茬游戏完成
- [ ] 任务 5：面试录音完成

---

## 十、延伸阅读（做完任务后再看）

- [Android 官方文档：Sealed Class](https://developer.android.com/kotlin/sealed-classes)
- [Kotlin 官方：Sealed Interface](https://kotlinlang.org/docs/sealed-classes.html#sealed-interfaces)
- [MVI 架构示例：iosched 项目](https://github.com/google/iosched)
- [Jetpack Compose 状态管理最佳实践](https://developer.android.com/jetpack/compose/state)

---

> 最后送一句话：**Sealed class 不是目的，"让非法状态无法表示"才是目的。**
> 
> 每次设计状态时问自己：我有没有定义出一种"不应该存在"的组合？如果有，说明你的密封还不够严。
