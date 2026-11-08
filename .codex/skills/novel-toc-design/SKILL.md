---
name: novel-toc-design
description: >-
  Guidelines and workflows for constructing, restructuring, and auditing technical novel
  chapter directories and section outlines (小说章节目录构造原则). Use when planning chapter outlines,
  refactoring technical book tables of contents, breaking down API topics into progressive
  story arcs, or enforcing zero-blindspot pedagogical flows.
---

# 小说章节目录构造原则 (Novel TOC Design Principles)

## 一、核心定位与设计哲学

在“硬核技术小说”（如《协程核心漫话》）中，章节目录不仅仅是内容检索的引索，更是**读者认知重力场的轨迹线**。

目录设计的最高宗旨是：**彻底摒弃“类库 API 字典清单式平铺”，遵循“费曼认知发生学”与“工程排障因果链”，构建无断层的单向递进体系。**

---

## 二、目录重构四大黄金铁律

### 铁律 1：认知单向流与问题链（Unidirectional Cognitive Flow）

每一个小节绝非孤立的知识卡片，必须服从**“闭环递进四部曲”**：
1. **上一节的妥协/局限 = 本节的开场痛点**：上一节末尾留下的临时方案（如 `Thread.sleep` 阻塞保活、`withContext` 引起崩溃、或者旋转屏幕导致冷流重复请求），成为本节第一幕的认知冲突。
2. **零超前概念引用（Zero Forward Referencing）**：
   - 若概念 B 依赖概念 A，**A 必须在前面独立章节剖析完成**。
   - *反例*：在第一章还没讲上下文保护与 Channel，就在构建器中硬塞 `callbackFlow`。
   - *正例*：先讲核心挂起与冷流接口 $\rightarrow$ 再讲 `flowOn` 上下文保护 $\rightarrow$ 随后引入监听器回调的痛点 $\rightarrow$ 引出 `callbackFlow(awaitClose)`。
3. **下潜深度确定**：每一节必须在衔接中指明要下潜到的**源码实现类、底层机制或操作系统契约**（如 `SafeCollector`、`ProducerScope`、`CAS`、`Looper`）。
4. **本节的边界 = 下一节的引子**：在解决表层问题后，必须暴露该 API 在极端并发或生产环境下的新局限，自然将接力棒交给下一节。

---

### 铁律 2：单节颗粒度与反堆砌法则（Anti-API-Dumping Law）

严禁在单个小节内进行“清单式列举”。
- **黄金容量**：**1 个核心矛盾 + 1 个主导 API/机制 + 1～2 个紧密伴生 API**。
- **单节超载红线**：单节并列出现的独立 API 超过 3 个，即判定为“堆砌”，必须拆解。
  * *错误范例*：`2.1 | 溪边的筛子 —— map · filter · filterNot · transform · take · drop · distinctUntilChanged...`（堆砌 11 个操作符，无法深入原理）。
  * *重构范例*：
    - `3.1 | 巧手琢流 —— map · filter · transform 与 distinctUntilChanged`（数据转换与防重）
    - `3.2 | 拦截与取舍 —— take · takeWhile · drop · dropWhile`（流速截断与取消异常）
    - `3.3 | 浪花的节奏 —— debounce 与 sample`（高频事件去抖与抽样）

---

### 铁律 3：双轨制标题规范（Dual-Track Title Design）

每一个小节标题必须采用统一的双轨结构：
```markdown
* **X.Y | 意象主标 —— 技术副标｜主讲 人物**
   * *衔接*：[前置痛点/遗留局限] $\rightarrow$ [本节引入概念与解决方案] $\rightarrow$ [底层源码/系统机制] $\rightarrow$ [工程红线与引出下节]。
```

1. **意象主标**：
   - 女性向、阳光温暖、贴合时令与器物（如《泉眼的苏醒》《双流合奏》《永不干涸的告示牌》《会喝茶的骑士》）。
   - 严禁男频黑化词（战神、霸主、逆袭、封神、杀伐、血战）。
2. **技术副标**：
   - **直呼技术真名**（严禁在标题中使用自造文学黑话，如把 Flow 叫“神泉”，把 StateFlow 叫“永恒石板”）。
   - 标明核心 API 与底层关键机制。
3. **主讲人角色分工**：
   - **莉娜**：底层机制、系统源码、架构红线、并发安全、状态机。
   - **苏菲**：概念前置认知、温和拆解、直觉类比、设计哲学。
   - **艾拉**：现场爆破、动手实操、排障踩坑、工具调试、单元测试。
   - **阿尔法**：第一视角、提问担当、踩坑复现、编写每节笔记。

---

### 铁律 4：宏观卷幅节奏与弧光模型（Macro Volume Arc）

整卷对应一个完整技术生态包（如 `kotlinx.coroutines.flow`），必须呈现清晰的五幕篇章弧光：

```ascii
[ 破局：概念初现 ] ──▶ [ 立规：基础与边界 ] ──▶ [ 深海：并发/背压/异常 ] ──▶ [ 跃迁：高级/状态/生命周期 ] ──▶ [ 试炼：真实业务重构 ]
  (为什么需要它？)       (核心接口与铁律)       (极端边界与系统韧性)           (从冷流到热流、架构整合)         (卷末综合实战)
```

1. **第一幕·破局**：旧方案为什么走到死胡同？新机制解决什么不可调和的矛盾？
2. **第二幕·立规**：核心接口极简模型，首要安全边界（如上下文不变性）。
3. **第三幕·精炼**：核心操作符、数据流工坊与终止形态。
4. **第四幕·深海**：背压缓冲（速度差）、异常透明性（容错）、多流聚合。
5. **第五幕·跃迁**：从单一冷流迈向状态驱动（StateFlow/SharedFlow）、与 Android 系统生命周期深度绑定。
6. **尾声·试炼**：卷末领域试炼，脱离玩具代码，完整重构一个线上故障模块。

---

## 三、目录条目撰写工作流 (Directory Construction Workflow)

当需要设计或重构一卷目录时，执行以下 4 步流程：

### 步骤 1：梳理技术生态 API 依赖图
- 列出该包下的全部公共类、接口、顶层函数。
- 标出它们之间的**前置依赖关系**（DAG 有向无环图）。
- 找出初学者最容易踩崩的**Top 3 运行时异常/反直觉 Bug**（这三处就是关键章节的引爆点）。

### 步骤 2：切分逻辑篇章（5～7 章）
- 按“破局 $\rightarrow$ 立规 $\rightarrow$ 深海 $\rightarrow$ 跃迁 $\rightarrow$ 架构”的五幕节奏分配章主题。
- 确保每章涵盖 2～4 个小节，篇幅均匀。

### 步骤 3：编写单节衔接链（*衔接*）
- 为每一个小节写出具体的 `*衔接*：` 字符串。
- 检查箭头推导关系：$A \rightarrow B \rightarrow C$ 是否具备必然的逻辑因果，严禁出现“学完 A，今天我们来看看毫不相干的 B”。

### 步骤 4：主讲人与文学意象注入
- 根据技术难度与性格匹配主讲人。
- 赋予契合季节风物（春樱、夏泉、秋枫、冬雪）的诗意主标题。

---

## 四、目录质量自检清单（Quality Gates）

完成目录草案后，必须逐条核对以下 5 项：

- [ ] **1. 概念倒置检查（Zero Forward Referencing）**：是否存在前置小节使用了后续小节才剖析的概念？
- [ ] **2. 单节堆砌检查（Anti-API-Dumping）**：是否存在单节硬塞超过 3 个核心 API 的情况？若有，是否已做正交拆分？
- [ ] **3. 痛点因果检查（Progressive Chain）**：后一节的痛点是否由前一节的代码局限或新需求自然引出？
- [ ] **4. 术语真名检查（True Technical Names）**：副标题与衔接说明中是否全部使用官方真名，无文学代称？
- [ ] **5. 人设互动均衡（Cast Balance）**：莉娜、苏菲、艾拉是否各司其职，避免通篇只有一人在讲？
