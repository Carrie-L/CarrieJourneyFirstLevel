

## Task 8

1. .associateBy { it.id } ，它的核心意思是：

将一个集合（比如 List）转换成一个 Map（字典/哈希表），以集合中元素的 id 属性作为 Map 的键（Key），元素本身作为 Map 的值（Value）。

2. 〔低,不地道〕接口名 IRepository。

I 前缀是 C#/.NET 的习惯,Kotlin/Java/Android 不用 。

Kotlin 里接口和类共享同一套命名,靠语义区分,不靠前缀。直接叫 Repository。实现类叫 FakeApartmentRepository 已经很好.

3. suspend 到底改了什么

suspend 不是一个修饰标签,它真的改变了函数的签名。

编译期,Kotlin 对每个 suspend 函数做 **CPS 变换**(continuation-passing style): 它在你看不见的地方,给函数偷偷加了一个参数 `Continuation`。

也就是说,你写的:
```kotlin
suspend fun getById(id: Int): Apartment?
```
编译后真实长这样(简化):
```kotlin
fun getById(id: Int, $completion: Continuation<Apartment?>): Any?
```

所以一个不带 suspend 的 `getById(id: Int): Apartment?` 和这个,在字节码层面是两个不同签名的函数。

`override` 的前提是**签名一致**,签名都不一样,自然 override 不了——编译器拦你,不是因为有条"suspend 要对齐"的规矩,而是因为它俩根本不是同一个函数。

第二个更重要的点,也是这题埋的坑:你这两个方法里其实没有任何真正的挂起——`apartmentsById[id]` 是个瞬时的同步查表。那 suspend 在这里图什么?
图的是**契约**。

Repository 是给真实实现(网络、数据库)用的,那些操作必须挂起。Fake 为了能顶替真实现、被同样的调用方代码 repository.getById(1) 调用,就必须长得一模一样,所以照样挂 suspend,哪怕内部不挂起。

但你要警惕一个极常见的误解:**suspend ≠ 自动切到后台线程**。 **suspend 函数运行在调用它的协程所在的那个 dispatcher 上**。

如果有人在 `Dispatchers.Main` 里调你这个 Fake,这次查表就是在主线程上跑的。Fake 因为瞬时所以无所谓;但如果哪天换成真实现、里面是 Thread.sleep 式的阻塞 IO 又没切线程,主线程照样卡死。

suspend 给的是"**我可以在不阻塞线程的前提下被挂起**"的能力,不是"我自动去别的线程"的保证。


