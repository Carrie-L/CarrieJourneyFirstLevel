# Task #7 新手版：Sealed Class 只练这一件事

> 目标：理解"为什么需要 sealed class"，而不是"sealed class 有几种写法"。
> 
> 时间：40 分钟
> 
> 心法：**不要追求多，把一个场景吃透，其他的以后自然会。**

---

## 第一步：先回答一个问题（5 分钟）

你现在写的是这样：

```kotlin
sealed class UiState {
    data object Loading : UiState()
    data class Success(val apartments: List<Apartment>) : UiState()
    data class Error(val message: String) : UiState()
}
```

**问自己**：如果不用 sealed class，我用什么？

```kotlin
// 不用 sealed class 的写法
var isLoading = false
var apartments: List<Apartment>? = null
var errorMessage: String? = null
```

**这有什么问题？**

想象一下，这三个变量可以同时存在：
- `isLoading = true`（正在加载）
- `apartments = listOf(...)`（已经有数据）
- `errorMessage = "网络错误"`（同时报错）

**请问这时候 UI 应该显示什么？** 加载动画？数据列表？还是错误提示？

你定义出了**一种不可能存在的场景**，但代码允许它存在。这就是 bug 的温床。

**Sealed class 的作用就是：让"不可能的状态"在代码层面就写不出来。**

---

## 第二步：只加一个状态（15 分钟）

你的基础版只有 3 种状态：
- Loading
- Success
- Error

现在假设你的 App 加了一个功能：**用户可以输入条件筛选房源**（比如"只显示租金 8 万以下的"）。

筛完之后，可能一条都没有。这时候页面应该显示什么？

不是 Error（网络没问题），不是 Loading（加载完了），也不是 Success（没有数据可展示）。

你需要第四种状态：**Empty（空数据）**。

### 改造任务

把你 MainActivity 里的 `UiState` 改成这样：

```kotlin
sealed class UiState {
    data object Loading : UiState()
    data class Success(val apartments: List<Apartment>) : UiState()
    data class Empty(val reason: String) : UiState()   // 新增
    data class Error(val message: String) : UiState()
}
```

然后修改 `render()` 函数（就是处理 `UiState` 的 `when` 表达式），加上 `Empty` 的处理：

```kotlin
fun render(state: UiState) = when (state) {
    is UiState.Loading -> showLoading()
    is UiState.Success -> showList(state.apartments)
    is UiState.Empty -> showEmpty(state.reason)   // 新增
    is UiState.Error -> showError(state.message)
}
```

### 具体做什么

1. 在 MainActivity 里，把 `UiState` 改成上面 4 种状态
2. 写一个 `render()` 函数（可以用 Log 打印代替真正的 UI 操作）
3. 模拟 4 种场景，分别创建对应的状态，调用 `render()`：
   - 场景1：刚打开页面，正在加载 → `Loading`
   - 场景2：加载完成，有 10 条数据 → `Success`
   - 场景3：用户筛选"租金低于 3 万"，结果一条都没有 → `Empty("没有找到符合条件的房源")`
   - 场景4：网络断开 → `Error("网络连接失败")`

**检查点**：你的 `when` 有没有写 `else`？如果没有，说明 sealed class 的"穷尽检查"生效了——编译器知道你处理了所有可能的状态。

---

## 第三步：判断标准（10 分钟）

现在你只学了两种写法：

| 情况 | 用什么 |
|------|-------|
| 页面状态之间是**互斥的**（不可能同时发生） | **用 sealed class** |
| 页面上的多个信息是**并存的**（可以同时存在） | **用 data class** |

**举例**：

- **互斥**（sealed class）：Loading / Success / Empty / Error → 页面同一时间只能显示其中一种
- **并存**（data class）：用户名 + 用户头像 + 用户等级 → 这些信息可以同时显示在页面上

**一句话记住**：

> 如果用户看到的是一个"页面形态"（全屏 loading / 数据列表 / 空状态 / 错误提示），用 sealed class。
> 
> 如果用户看到的是"页面上的信息块"（名字、头像、文字内容），用 data class。

---

## 第四步：一个陷阱（10 分钟）

**错误的直觉**：

"我有 5 个信息块要显示，所以我要定义 5 种状态。"

**正确做法**：

先判断这 5 个信息块是不是**同时出现**的。

比如房产详情页：
- 图片
- 房源名称
- 租金
- 地址

这四个是**一起出现**的（都在同一个页面上同时显示），所以它们是**并存**的，应该放在一个 data class 里：

```kotlin
data class ApartmentDetail(
    val imageUrl: String,
    val name: String,
    val rent: Int,
    val address: String
)
```

然后这个详情页本身有加载状态（Loading / Success / Error），这才是 sealed class：

```kotlin
sealed class DetailUiState {
    data object Loading : DetailUiState()
    data class Success(val detail: ApartmentDetail) : DetailUiState()  // 里面放 data class
    data class Error(val message: String) : DetailUiState()
}
```

**嵌套关系**：

```
sealed class DetailUiState        <-- 页面级状态（互斥）
    └── Success
            └── ApartmentDetail   <-- 页面内容（并存）
                    ├── imageUrl
                    ├── name
                    ├── rent
                    └── address
```

---

## 验收标准

完成下面的检查清单：

- [ ] MainActivity 里的 `UiState` 有 4 种状态（Loading / Success / Empty / Error）
- [ ] `when` 表达式处理了所有 4 种状态，**没有 else 分支**
- [ ] 用 Log 模拟了 4 种场景的输出
- [ ] 能用自己的话解释：为什么不用 `var isLoading + var apartments + var errorMessage` 三个变量
- [ ] 能用自己的话解释：sealed class 什么时候用，data class 什么时候用

---

## 做完之后

不要急着看其他方案。

等你写到 **#18 ViewModel + LiveData** 的时候，你会在真实场景里用到这个模式。那时候你会发现：

- 为什么 Loading 和 Success 要互斥
- 为什么 Empty 要单独抽出来
- 为什么 Error 不能和 Success 并存

到那个时候，你再回来看进阶方案，会觉得"哦，原来如此"，而不是"这都是什么鬼"。

---

> **一句话总结**：Sealed class 就是用来防止"同时加载中、同时有数据、同时报错"这种荒唐事发生的。
