# 100 个 Android 练习：从手生到高级开发

> 适用对象：6年经验、4年空窗期、能看懂代码但写不出来、目标高级 Android 开发 + 日本就职
> 
> 核心原则：前期练手感（30分钟/个），中期练组合（1-2小时/个），后期练深度（半天-1天/个）
>
> 使用方式：按顺序做，每完成一个打 ✅，卡住超过 20 分钟可以问 AI，但先自己想 5 分钟

---

## 第一阶段：手感恢复（#1-25）

> 目标：重建 Kotlin 语法 + 基础 UI 的肌肉记忆
> 节奏：每个 30 分钟以内，每天 1-2 个

### Kotlin 基础手感（#1-8）

**#1 — Hello Kotlin** ✅
新建一个空 Android 项目，在 MainActivity 里用 `Log.d` 打印 "Hello"，用 `listOf` 创建一个包含 5 个日语单词的列表，用 `forEach` 遍历打印每一个。
- 练什么：项目创建流程、Kotlin 基础语法
- 不许查的：`Log.d` 的 tag 参数你自己想

**#2 — 数据类与集合操作** ✅
创建一个 `data class Apartment(val name: String, val rent: Int, val minutes: Int)`，造 10 条假的日本房产数据，用 `filter` 筛出租金低于 8 万日元的，用 `sortedBy` 按步行时间排序，打印结果。
- 练什么：data class、集合操作链
- 加分：用 `map` 把结果转成 "○○マンション - 家賃○万円" 格式的字符串列表

**#3 — 空安全练习** ✅
定义一个 `var name: String? = null`，练习 `?.`、`?:`、`!!`、`let`、`also` 的使用。写一个函数接收 `String?` 参数，如果为空返回 "名前未設定"，否则返回 "こんにちは、○○さん"。
- 练什么：Kotlin 空安全体系
- 要求：写出至少 3 种不同的空判断写法

**#4 — 扩展函数 + 高阶函数** ✅
给 `Int` 写一个扩展函数 `toManYen()`，把数字转成 "○万円" 格式（比如 80000 → "8万円"）。再写一个高阶函数 `filterApartments(list: List<Apartment>, condition: (Apartment) -> Boolean): List<Apartment>`。
- 练什么：扩展函数、Lambda、高阶函数
- 这些是面试常考点

**#5 — 协程入门** ✅
在 MainActivity 里用 `lifecycleScope.launch` 启动一个协程，`delay(2000)` 后更新一个 TextView 的文字。再用 `withContext(Dispatchers.IO)` 模拟一次"网络请求"（就是 delay + 返回假数据）。
- 练什么：协程基础、线程切换
- 不许用 Thread 或 Handler

**#6 — Flow 基础** ✅
创建一个 `flow {}`，每秒 emit 一个递增的数字（模拟实时房价更新），在 Activity 里用 `lifecycleScope` 收集并显示到 TextView 上。加一个 `take(10)` 让它 10 次后停止。
- 练什么：Flow 创建和收集
- 加分：用 `map` 把数字转成 "現在の家賃: ○万円"

**#7 — sealed class + when** ✅
定义一个 `sealed class UiState`，包含 `Loading`、`Success(val data: List<Apartment>)`、`Error(val message: String)` 三个子类。写一个函数接收 `UiState` 参数，用 `when` 分别处理三种状态并打印不同信息。
- 练什么：sealed class、模式匹配
- 这是 Android 状态管理的基础模式

**#8 — 接口与泛型** ✅
定义一个泛型接口 `Repository<T>`，包含 `suspend fun getAll(): List<T>` 和 `suspend fun getById(id: Int): T?`。写一个 `FakeApartmentRepository` 实现它，返回硬编码的假数据。
- 练什么：接口、泛型、协程与接口结合
- 这是后面 Clean Architecture 的基础

---

### 基础 UI 手感（#9-17）

**#9 — ConstraintLayout 登录页** ✅
不用 AI，纯手写一个登录页面：顶部一个 Logo（用 ImageView 放一张图或占位色块），中间两个 TextInputLayout（邮箱、密码），底部一个登录按钮。全部用 ConstraintLayout 约束。
- 练什么：ConstraintLayout 的 constraint 写法
- 要求：按钮宽度 match_constraint，左右 margin 24dp

**#10 — LinearLayout + CardView 房产卡片** ✅
用 LinearLayout + CardView 做一个房产信息卡片，包含：房源图片（placeholder）、物件名、家賃、最寄り駅 + 徒歩分钟、間取り。模仿 suumo 的卡片样式。
- 练什么：LinearLayout 嵌套、CardView 圆角阴影
- 加分：用 MaterialCardView

**#11 — RecyclerView 静态列表** ✅
用 RecyclerView 展示 10 条房产假数据（用 #2 的 data class）。写完整的 Adapter + ViewHolder + item 布局。
- 练什么：RecyclerView 三件套
- 要求：先不用 ListAdapter，用最基础的 RecyclerView.Adapter

**#12 — RecyclerView + ListAdapter + DiffUtil** ✅
把 #11 改成 ListAdapter，实现 DiffUtil.ItemCallback。加一个按钮点击后过滤出租金低于 8 万的，观察列表动画。
- 练什么：ListAdapter、DiffUtil
- 面试必问点

**#13 — ViewPager2 + TabLayout** ✅
做一个 3 个 Tab 的页面：「おすすめ」「新着」「お気に入り」，每个 Tab 对应一个 Fragment，里面先放一个 TextView 占位。
- 练什么：ViewPager2、TabLayout、Fragment 基础
- 加分：自定义 Tab 样式

**#14 — BottomNavigationView**
做一个底部导航栏，4 个 Tab：ホーム、検索、お気に入り、設定。每个 Tab 切换不同的 Fragment。
- 练什么：BottomNavigationView + Fragment 切换
- 要求：用 Material3 的 NavigationBar

**#15 — BottomSheet 筛选面板**
做一个 BottomSheetDialogFragment，模仿 suumo 的筛选条件面板：家賃范围（RangeSlider）、間取り多选（Chip Group）、駅徒歩分钟（RadioButton），底部一个"検索"按钮。
- 练什么：BottomSheet、Material 组件
- 加分：点击検索后用 callback 把筛选条件传回 Activity

**#16 — 自定义 Toolbar + 搜索框**
做一个自定义 Toolbar，左边返回箭头，中间搜索输入框（SearchView 或 TextInputEditText），右边一个筛选图标按钮。
- 练什么：Toolbar 自定义、menu
- 加分：搜索框获得焦点时展开动画

**#17 — 下拉刷新 + 加载更多**
在 #11 的 RecyclerView 上加 SwipeRefreshLayout 下拉刷新，底部滑到最后时显示一个 loading footer item，模拟加载更多。
- 练什么：SwipeRefreshLayout、RecyclerView 多 viewType
- 加分：用 ConcatAdapter 组合主 Adapter 和 footer Adapter

---

### Jetpack 基础组件（#18-25）

**#18 — ViewModel + LiveData** ✅
把 #11 的房产列表数据搬到 ViewModel 里，用 LiveData 暴露给 Activity 观察。Activity 里不再直接持有数据。
- 练什么：ViewModel 创建、LiveData observe
- 要求：先用 LiveData，后面会换成 StateFlow

**#19 — ViewModel + StateFlow**
把 #18 的 LiveData 换成 `StateFlow`，在 Activity 里用 `repeatOnLifecycle` 收集。对比两种方式的写法差异。
- 练什么：StateFlow、生命周期安全收集
- 面试热点：为什么用 repeatOnLifecycle 而不是直接 collect

**#20 — Navigation Component 基础**
用 Navigation Component 做 3 个页面的跳转：房产列表 → 房产详情 → 图片画廊。用 Safe Args 传递房产 ID。
- 练什么：NavGraph、Fragment 导航、Safe Args
- 这是你之前处理 deeplink 问题的基础知识

**#21 — Navigation + DeepLink**
在 #20 的基础上，给房产详情页加一个 DeepLink：`myapp://apartment/{id}`。用 adb 命令测试 deeplink 能否正确跳转到对应房产。
- 练什么：DeepLink 配置、测试
- 结合你工作中遇到的 UserAgreementActivity 导航问题

**#22 — Room 数据库基础**
用 Room 创建一个 `ApartmentEntity` 和 `ApartmentDao`，实现增删改查。在 ViewModel 里通过 Repository 调用 Dao，列表页展示数据库中的数据。
- 练什么：Room Entity、Dao、Database
- 要求：Dao 的查询方法返回 `Flow<List<ApartmentEntity>>`

**#23 — DataStore 偏好存储**
用 Preferences DataStore 存储用户的筛选偏好（最高租金、偏好間取り等）。App 重启后自动恢复上次的筛选条件。
- 练什么：DataStore 读写
- 对比：为什么不用 SharedPreferences

**#24 — WorkManager 后台任务**
写一个 Worker，模拟"每天检查一次新房源"的后台任务。用 PeriodicWorkRequest 每 15 分钟执行一次（测试用最小间隔），执行时发一条 Notification。
- 练什么：WorkManager、Notification
- 加分：加一个 Constraint 要求有网络时才执行

**#25 — Hilt 依赖注入入门**
在项目中集成 Hilt。把 Repository 和 Database 用 `@Module` + `@Provides` 注入到 ViewModel 里。Activity 用 `@AndroidEntryPoint`，ViewModel 用 `@HiltViewModel`。
- 练什么：Hilt 基础注解、依赖图
- 这个一定要自己手动配一遍，光看教程记不住

---

## 第二阶段：组件组合 + 小项目（#26-55）

> 目标：把零件组装成完整功能，建立工程习惯
> 节奏：每个 1-2 小时，每天 1 个

### 网络 + 数据层（#26-33）

**#26 — Retrofit + Moshi 基础**
用 Retrofit 请求一个公开 API（推荐 https://jsonplaceholder.typicode.com），定义 data class、ApiService 接口、用 Moshi 解析 JSON。在 ViewModel 里调用并展示到 RecyclerView。
- 练什么：Retrofit 配置、Moshi 解析、协程网络请求

**#27 — OkHttp Interceptor**
给 #26 的 Retrofit 加一个日志拦截器（HttpLoggingInterceptor）和一个自定义 Interceptor（给每个请求加一个自定义 Header）。
- 练什么：OkHttp 拦截器链
- 面试会问：Interceptor 和 NetworkInterceptor 的区别

**#28 — Repository 模式 + 缓存策略**
实现一个 ApartmentRepository，策略：先从 Room 读缓存展示 → 同时请求网络 → 网络成功后更新 Room → UI 自动刷新。
- 练什么：Single Source of Truth 模式
- 这是 Android 架构的核心模式之一

**#29 — 错误处理封装**
定义一个 `sealed class Result<T> { Success, Error, Loading }`。让 Repository 的每个方法都返回 `Flow<Result<T>>`。在 ViewModel 里根据不同状态更新 UI。
- 练什么：统一错误处理、状态封装
- 加分：写一个 `safeApiCall` 工具函数

**#30 — Paging 3 分页加载**
用 Paging 3 库实现房产列表的分页加载。实现 PagingSource，在 ViewModel 里用 `Pager` 创建 `Flow<PagingData>`，RecyclerView 用 PagingDataAdapter。
- 练什么：Paging 3 全家桶
- 加分：加一个 LoadStateAdapter 显示底部加载状态

**#31 — 图片加载 Coil/Glide**
给房产列表的每一项加上图片。用 Coil（推荐，Kotlin first）加载网络图片，配置圆角、placeholder、error 图、内存和磁盘缓存。
- 练什么：图片加载库配置
- 加分：做一个图片详情页，支持双指缩放（用 PhotoView 库）

**#32 — 多类型 RecyclerView**
房产列表页改成多类型：顶部一个轮播 Banner（ViewPager2）、中间一个"推荐"横向列表（嵌套横向 RecyclerView）、下面是普通竖向列表。
- 练什么：RecyclerView 多 ViewType、嵌套 RecyclerView
- 加分：用 ConcatAdapter 组合不同 Adapter

**#33 — WebSocket 实时通信**
用 OkHttp 的 WebSocket 连接一个公开的 WebSocket 测试服务（如 wss://echo.websocket.org），发送一条消息并接收回显。在 UI 上实时展示收到的消息。
- 练什么：WebSocket、实时数据展示
- 面试加分项

---

### 第一个完整 App：日语助手 v1（#34-43）

> 把你真正会用的工具做出来

**#34 — 项目搭建 + 架构设计**
新建项目「Yomeru（読める）」，搭好目录结构：data / domain / presentation 三层。配置 Hilt、Navigation、Room、Retrofit。画一个简单的架构图（纸上画就行）。
- 产出：能跑的空项目 + 架构图

**#35 — 输入页面 UI**
做主页面：顶部一个 TextInputLayout 输入框（粘贴日语句子用），下面一个"解析"按钮，底部预留结果展示区域。参考之前做的 Web 版布局。
- 练什么：把 UI 设计转化成 XML 布局

**#36 — API 对接：日语分词**
对接一个日语分词 API（或直接调 Claude API），发送日语句子，返回分词结果（含假名读音）。在 Repository 层封装，ViewModel 管理请求状态。
- 练什么：完整的 网络请求 → Repository → ViewModel → UI 链路

**#37 — 分词结果展示：自定义 FlexboxLayout**
用 Google 的 FlexboxLayout（或 FlowLayout），把分词结果展示为一个个"卡片"——每个词显示汉字 + 上方小字假名 + 下方中文释义。助词用不同背景色高亮。
- 练什么：FlexboxLayout、自定义 item 样式
- 核心功能

**#38 — TTS 发音功能**
集成 Android 的 TextToSpeech API，点击单个词发音，点击按钮朗读全句。语言设为日语，语速 0.8。
- 练什么：TextToSpeech API、语言包检查

**#39 — 历史记录 Room 存储**
每次解析的句子自动保存到 Room 数据库。做一个历史记录页面，用 RecyclerView 展示，点击可以重新查看解析结果。支持左滑删除（ItemTouchHelper）。
- 练什么：Room + RecyclerView + 手势操作

**#40 — 收藏单词本**
长按某个词可以收藏到"单词本"。做一个单词本页面，展示所有收藏的词。支持按假名、按收藏时间排序。
- 练什么：Room 多表关联、排序查询

**#41 — 搜索功能**
在历史记录和单词本页面加搜索功能。用 Room 的 `LIKE` 查询，配合 `Flow` 实现输入时实时过滤。
- 练什么：Room 模糊查询、搜索 debounce（用 `debounce` 操作符）

**#42 — 深色模式适配**
给整个 App 适配深色模式。使用 Material3 的 Dynamic Color（如果设备支持）或自定义 dark theme。确保所有页面在深色模式下可读。
- 练什么：Theme、Color 系统、夜间模式

**#43 — Widget 桌面小组件**
做一个桌面小组件，显示"今日单词"——从收藏的单词本里随机取一个词，展示汉字和读音。点击跳转到 App 的单词详情。
- 练什么：AppWidgetProvider、RemoteViews
- 加分：每天自动更新（用 AlarmManager 或 WorkManager）

---

### 进阶 UI 与动画（#44-55）

**#44 — MotionLayout 转场动画**
做一个房产详情页的入场动画：图片从列表的小图"展开"到详情页的大图，文字信息从下方滑入。用 MotionLayout 实现。
- 练什么：MotionLayout、MotionScene、关键帧

**#45 — Shared Element Transition**
从房产列表点击一个 item，图片做 Shared Element Transition 到详情页。配合 Navigation Component 实现。
- 练什么：共享元素转场、Fragment 转场动画

**#46 — 自定义 View：假名标注**
写一个自定义 View `FuriganaTextView`，能在汉字上方绘制小号假名。用 `Canvas.drawText` 实现，需要测量汉字宽度来居中对齐假名。
- 练什么：自定义 View、Canvas 绑制、文字测量
- 这是你的日语 App 的核心组件

**#47 — 手势操作**
在图片画廊页面实现：双指缩放、单指拖动、双击放大/还原。可以用 ScaleGestureDetector，也可以用 PhotoView 库。
- 练什么：手势检测、Matrix 变换

**#48 — RecyclerView ItemAnimator**
给房产列表自定义一个 ItemAnimator：新 item 从右侧滑入，删除的 item 向左淡出。
- 练什么：ItemAnimator 自定义、属性动画

**#49 — CoordinatorLayout + CollapsingToolbar**
做一个房产详情页：顶部大图可折叠，向上滑动时图片缩小为 Toolbar 背景，下面的内容跟随滚动。
- 练什么：CoordinatorLayout、AppBarLayout、CollapsingToolbarLayout

**#50 — Compose 入门：基础 UI**
用 Jetpack Compose 重写 #9 的登录页面。用 `Column`、`TextField`、`Button`，体会声明式 UI 和 XML 的区别。
- 练什么：Compose 基础组件、Modifier 系统
- 从这里开始接触 Compose

**#51 — Compose 列表**
用 Compose 的 `LazyColumn` 重写房产列表。用 `remember`、`mutableStateOf` 管理状态，实现点击 item 展开/收起详情。
- 练什么：LazyColumn、Compose 状态管理

**#52 — Compose + ViewModel**
把 Compose UI 和 ViewModel 连起来。用 `collectAsState()` 收集 StateFlow，用 `hiltViewModel()` 注入 ViewModel。
- 练什么：Compose 与 MVVM 架构的整合

**#53 — Compose 动画**
给 Compose 列表加动画：item 出现时 `animateItemPlacement`，点击收藏时心形图标有一个弹跳动画（`animateScale`）。
- 练什么：Compose Animation API

**#54 — Compose Navigation**
用 Compose Navigation 做 3 个页面的跳转，传递参数。对比 Fragment Navigation 的写法差异。
- 练什么：Compose 导航系统

**#55 — XML + Compose 混合使用**
在现有的 XML 项目里嵌入一个 Compose 页面（用 `ComposeView`），同时在 Compose 页面里嵌入一个 XML View（用 `AndroidView`）。
- 练什么：混合架构（这是现实中最常见的场景，公司项目不可能全部重写）

---

## 第三阶段：架构与工程化（#56-75）

> 目标：建立高级 Android 开发的核心能力
> 节奏：每个 2-4 小时，可以分两天完成

**#56 — Clean Architecture 重构**
把你的日语 App 重构为 Clean Architecture：data 层（Repository 实现、数据源）、domain 层（UseCase、Repository 接口、Model）、presentation 层（ViewModel、UI）。domain 层不依赖 Android 框架。
- 产出：重构后的项目结构

**#57 — UseCase 模式**
把 ViewModel 里的业务逻辑抽成 UseCase。比如 `ParseSentenceUseCase`、`GetFavoriteWordsUseCase`、`SearchHistoryUseCase`。每个 UseCase 只做一件事。
- 面试高频：为什么需要 UseCase 层

**#58 — 多模块化拆分**
把项目拆成多个 module：`:app`、`:feature:reader`、`:feature:wordbook`、`:core:data`、`:core:domain`、`:core:ui`。配置模块间的依赖关系。
- 练什么：Gradle 多模块、模块化架构
- 大厂标配

**#59 — 单元测试入门**
给 3 个 UseCase 写单元测试。用 JUnit5 + MockK（或 Mockito-Kotlin）mock Repository。测试正常情况和异常情况。
- 练什么：单元测试、Mock
- 产出：至少 10 个测试用例

**#60 — ViewModel 测试**
用 Turbine 库测试 ViewModel 的 StateFlow 输出。测试加载状态、成功状态、错误状态的变化是否正确。
- 练什么：协程测试、Flow 测试

**#61 — UI 测试 Espresso**
用 Espresso 写 3 个 UI 测试：1) 输入框输入文字并点击解析按钮 2) 列表点击第一个 item 进入详情 3) 搜索功能输入关键词后列表正确过滤。
- 练什么：Espresso、测试思维

**#62 — CI/CD：GitHub Actions**
给项目配置 GitHub Actions：push 代码自动跑 lint + 单元测试。配置 `.github/workflows/android.yml`。
- 练什么：CI 配置
- 产出：绿色的 CI badge

**#63 — ProGuard / R8 混淆**
配置 R8 混淆规则，确保 Release 包能正常运行。解决 Retrofit 的 model 被混淆导致 JSON 解析失败的问题（keep 规则）。
- 练什么：混淆配置、排错
- 这就是为什么你之前 Profiler 看到全是混淆名称

**#64 — Gradle 优化**
分析项目的 build 时间（`--scan`），优化 Gradle 配置：开启 build cache、configuration cache，配置 `gradle.properties`，抽取 version catalog（`libs.versions.toml`）。
- 练什么：Gradle 构建优化

**#65 — 网络安全配置**
配置 Network Security Config：debug 包允许 Charles/抓包，release 包只允许 HTTPS + Certificate Pinning。
- 练什么：网络安全、证书锁定

**#66 — App Startup + 启动优化基础**
集成 App Startup 库，把 WorkManager、第三方 SDK 的初始化改为按需懒加载。用 `reportFullyDrawn()` 测量启动完成时间。
- 练什么：启动优化入门

**#67 — Kotlin DSL 封装**
给项目写几个 Kotlin DSL 工具：一个简化 RecyclerView Adapter 的 DSL、一个简化 SharedPreferences 读写的 DSL、一个简化 Dialog 创建的 DSL。
- 练什么：Kotlin DSL、建造者模式
- 展示 Kotlin 高级用法

**#68 — 多语言国际化**
给 App 加日语（ja）和英语（en）两套 strings.xml。处理 RTL 布局兼容。在设置页面加一个语言切换功能。
- 练什么：i18n、资源限定符
- 顺便练日语

**#69 — 无障碍适配**
给核心页面加 contentDescription、合理的 focus 顺序、TalkBack 支持。确保色彩对比度达标。
- 练什么：Accessibility
- 日本企业很重视这个

**#70 — 权限处理封装**
封装一个权限请求工具：支持单权限、多权限、被拒后引导去设置页。用 ActivityResult API（不用 onRequestPermissionsResult）。
- 练什么：新版权限 API

**#71 — 进程间通信 AIDL**
写一个简单的 AIDL 服务：主 App 通过 AIDL 调用另一个 Service 获取数据。理解 Binder 机制。
- 练什么：IPC、AIDL、Binder
- 面试高频题

**#72 — ContentProvider**
写一个 ContentProvider 把你的单词本数据暴露给其他 App。用另一个测试 App 通过 ContentResolver 查询数据。
- 练什么：ContentProvider、四大组件

**#73 — 自定义 Lint 规则**
写一个自定义 Lint 规则：检测项目中是否有人直接用了 `Thread()` 而不是协程。
- 练什么：Lint API、AST 分析
- 高级玩法，面试加分项

**#74 — Kotlin Symbol Processing (KSP)**
用 KSP 写一个简单的注解处理器：定义一个 `@AutoParcel` 注解，自动为 data class 生成 Parcelable 实现（简化版）。
- 练什么：KSP、编译期代码生成
- 深入理解 Room/Hilt 的底层原理

**#75 — 应用架构文档**
为你的日语 App 写一份完整的架构文档（用英语写）：技术选型理由、模块划分、数据流向图、关键设计决策。发布到 GitHub README。
- 产出：英文架构文档
- 这是你找工作时 GitHub 项目的门面

---

## 第四阶段：性能优化（#76-88）

> 目标：建立性能分析能力，这是高级开发的分水岭
> 节奏：每个半天到一天

**#76 — CPU Profiler Method Trace**
用 Android Studio Profiler 的 **Java/Kotlin Method Recording** 录制你 App 的冷启动过程。找到最耗时的前 5 个方法，截图记录。
- 练什么：Method Trace、flame chart 阅读
- 这次用对模式，不会再看到全是系统方法了

**#77 — System Trace 分析**
同一个启动过程，换成 System Trace 录制。找到主线程的空闲时间和阻塞点。对比 Method Trace 看到的信息有什么不同。
- 练什么：System Trace、线程调度分析

**#78 — 启动时间优化实战**
根据 #76 和 #77 发现的问题，优化 App 冷启动时间。手段可能包括：延迟初始化、异步初始化、减少 Application.onCreate 的工作、SplashScreen API。目标：冷启动时间减少 30%。
- 产出：优化前后的对比数据

**#79 — 内存泄漏检测 LeakCanary**
集成 LeakCanary，操作你的 App 各个页面，触发并分析内存泄漏。修复至少 2 个泄漏。
- 练什么：LeakCanary、内存泄漏分析
- 常见泄漏：Activity 被静态引用、匿名内部类持有外部引用

**#80 — Memory Profiler 分析**
用 Memory Profiler 录制操作过程，分析堆内存分配。找到不合理的大对象分配和频繁的 GC。
- 练什么：Memory Profiler、堆分析

**#81 — 布局性能优化**
用 Layout Inspector 检查你的 App，找到过度绘制（overdraw）和层级过深的布局。优化到每个页面最多 2 层嵌套。
- 练什么：Layout Inspector、布局扁平化

**#82 — RecyclerView 性能优化**
针对你的列表做性能优化：setHasFixedSize、setItemViewCacheSize、预加载、避免 onBindViewHolder 里做耗时操作。用 Profiler 对比优化前后帧率。
- 练什么：RecyclerView 性能调优
- 面试热点题

**#83 — 网络性能优化**
分析你 App 的网络请求：用 Network Profiler 查看请求时间线。优化手段：请求合并、Gzip 压缩、缓存策略、预请求。
- 练什么：网络性能分析和优化

**#84 — 包体积分析与优化**
用 Android Studio 的 APK Analyzer 分析你的 App 包大小。找到最大的资源和代码。优化：移除无用资源（shrinkResources）、WebP 替换 PNG、R8 优化。
- 练什么：包体积优化

**#85 — ANR 分析**
故意制造一个 ANR（在主线程 sleep 10 秒），然后用 `/data/anr/traces.txt` 分析 ANR 日志。理解 ANR 的触发条件和分析方法。
- 练什么：ANR 原理和分析
- 面试必问

**#86 — StrictMode 检测**
开启 StrictMode，检测你 App 中的磁盘读写在主线程执行的情况。把发现的问题全部移到 IO 线程。
- 练什么：StrictMode、线程规范

**#87 — Baseline Profile**
给你的 App 创建 Baseline Profile，用 Macrobenchmark 测量启动时间和滚动流畅度。对比有无 Baseline Profile 的性能差异。
- 练什么：Baseline Profile、Macrobenchmark
- Google 推荐的优化手段

**#88 — 性能优化博客**
把 #76-#87 的过程整理成一篇技术博客（中文写，发掘金/公众号）。包含：问题发现 → 分析过程 → 优化方案 → 效果对比。附 Profiler 截图。
- 产出：一篇高质量技术博客
- 这是你简历上的亮点

---

## 第五阶段：高级专题 + 产出（#89-100）

> 目标：建立差异化竞争力，为面试和日本就职准备弹药
> 节奏：每个 1-2 天

**#89 — Kotlin Multiplatform 尝鲜**
用 KMP 把你日语 App 的 domain 层（UseCase + Repository 接口）抽成共享模块，Android 和 iOS 共用逻辑层。
- 练什么：KMP 基础、跨平台架构
- 日本公司对 KMP 越来越感兴趣

**#90 — TensorFlow Lite 端侧推理**
下载一个预训练的日语分词模型（或者通用 NLP 模型），在 Android 上用 TFLite 跑推理，实现离线分词。
- 练什么：端侧 AI、TFLite 集成
- 这就是"Android + AI"的交叉能力

**#91 — CameraX + ML Kit**
用 CameraX 打开摄像头，用 ML Kit 的文字识别（OCR）功能，对着日语文字拍照 → 识别 → 自动送去解析标注读音。
- 练什么：CameraX、ML Kit
- 杀手级功能：看到不认识的日语，拍一下就能读

**#92 — Compose Multiplatform Desktop**
用 Compose Multiplatform 把你的日语 App 做一个桌面版（macOS/Windows），共享 UI 代码。
- 练什么：Compose Multiplatform
- 加分：发布到 GitHub Releases

**#93 — 自定义 Gradle Plugin**
写一个自定义 Gradle 插件，在编译时自动统计每个模块的代码行数和依赖数量，输出一份报告。
- 练什么：Gradle Plugin 开发
- 深入理解构建系统

**#94 — APK 逆向分析**
用 jadx 反编译一个日本常用 App（比如 Mercari 或 SmartNews），分析它的架构、用了哪些库、怎么做混淆的。
- 练什么：逆向分析、竞品调研
- 了解日本公司的技术栈

**#95 — Android Framework 源码阅读**
阅读 Activity 启动流程的源码：从 `startActivity` → `Instrumentation` → `ActivityTaskManagerService` → `ActivityThread.handleLaunchActivity`。画一张流程图。
- 练什么：Framework 源码、系统理解
- 面试高频题

**#96 — Handler 机制源码**
阅读 Handler/Looper/MessageQueue 源码，理解 Android 消息机制。画出完整的消息流转图。写一篇博客解释。
- 练什么：消息机制
- 面试必考

**#97 — 面试模拟（中文）**
整理 20 个 Android 高频面试题，自己录音回答，回听检查表达是否清晰。覆盖：四大组件、Handler、内存泄漏、性能优化、架构设计、Kotlin 协程。
- 产出：20 个面试回答录音

**#98 — 面试模拟（日语）**
把 #97 的 20 个问题翻译成日语，用日语录音回答。不要求完美，能把技术点说清楚就行。
- 产出：日语技术面试练习
- 这是去日本的直接准备

**#99 — GitHub 项目打磨**
给你的日语 App 做最终打磨：完善英文 README（项目介绍、架构图、技术栈、截图、如何运行）、录一个 demo GIF、加 License、整理 commit history。
- 产出：面试级 GitHub 项目

**#100 — 技术总结与求职准备**
写一篇个人技术总结（英文或日文），回顾这 100 个任务中学到的核心能力。更新简历，把项目亮点、性能优化成果、博客链接加上去。
- 产出：更新后的简历 + 技术总结
- 终点，也是新起点

---

## 进度追踪

| 阶段 | 任务范围 | 预计周期 | 完成数 |
|------|---------|---------|--------|
| 第一阶段：手感恢复 | #1-25 | 2-3 周 | 14/25 |
| 第二阶段：组合+小项目 | #26-55 | 4-5 周 | /30 |
| 第三阶段：架构工程化 | #56-75 | 3-4 周 | /20 |
| 第四阶段：性能优化 | #76-88 | 2-3 周 | /13 |
| 第五阶段：高级专题 | #89-100 | 2-3 周 | /12 |
| **合计** | | **约 4 个月** | **/100** |

---

## 使用建议

1. **不要跳着做**。前 25 个是地基，跳过去后面会卡得更痛苦。
2. **每天只做 1-2 个**。不要一天做 5 个然后 burnout 一周不碰。
3. **卡住 20 分钟先问 AI**，但每次问之前先把你的思路写出来——这就是"逆向榨取"的练习。
4. **完成比完美重要**。第一遍写得烂没关系，第三阶段会重构。
5. **每完成 10 个发一次朋友圈/推特**。外部反馈是坚持的燃料。
