# Android 项目基础库

<div align="center">
  <img src="android-basic-logo.svg" width="500" alt="android-basic-logo">
</div>

![Version](https://img.shields.io/badge/version-2.5.1-blue)
![License](https://img.shields.io/badge/license-Apache%202.0-green)
![API](https://img.shields.io/badge/API-19%2B-brightgreen)

## 一、模块简介

这是一个精简的 Android 基础模块库，不包含具体业务逻辑，主要对常用的基类、管理类、工具类等相关开发能力做了一层封装。

目的就是帮你省去项目初始化时那些重复的搭建工作，让结构一开始就比较清晰、规范。直接在这个基础上扩展业务，也能更快进入开发状态。

---

## 特性

- 统一的 Activity / Fragment 等核心组件的基类体系
- 简单好用的 Fragment 多页面切换方案
- 可控的返回键事件分发机制
- 全局 Activity 栈管理
- 常用能力接口化（Action）
- 一些常用的 Kotlin 扩展函数，日常开发更轻松
- 内置一套实用的 RecyclerView 适配器，支持多布局 / 多类型 / payload 局部刷新

--- 

## 二、SDK 适用范围

| 项目         | 要求                 |
|------------|--------------------|
| Min SDK    | 19（Android 4.4）及以上 |
| JVM Target | 1.8                |
| Kotlin     | 1.9+               |

--- 

## 三、集成方式

### 1. 配置仓库地址

根据 Gradle 版本或项目配置，在合适的位置添加仓库地址：

```groovy
maven {
    // JitPack 仓库
    url 'https://jitpack.io'
}
```

### 2. 添加模块依赖

在 `build.gradle`（Module 级）中添加依赖：

**Groovy**

```groovy
implementation 'com.github.starseaway:android-basic:2.5.1'
```

**Kotlin**

```kotlin
implementation("com.github.starseaway:android-basic:2.5.1")
```

### 3. 初始化模块

```kotlin
class AppApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // 初始化 AppContext
        AppContext.init(this)
        // 可选：初始化 Activity 栈管理
        ActivityManager.instance.init(this)
    }
}
```

---

## 四、核心能力说明

这里不再逐个展开所有类的示例教程，而是从“能力维度”做一个整体说明。

### 1. 基类能力

框架内提供了一套统一的 BaseActivity / BaseFragment 等体系，主要特性：
- 内置 ViewBinding / DataBinding 支持
- ViewBinding 通过宿主泛型中的 Binding Class 自动 inflate，不依赖 `applicationId` / namespace / Manifest Meta-data 拼路径
- 仅有 layoutId、未传 Binding Class 时，可回退 DataBinding 官方 Mapper（需工程启用 DataBinding）
- 生命周期结构统一（initViews / initListeners 等）
- 集成 HandlerThread 异步消息处理能力
- 支持消息回调与 UI 更新解耦

适用于页面结构标准化，以及轻量级异步任务处理场景；多 Flavor（`applicationId` 与 `namespace` 不一致）下同样适用。

### 2. Fragment 切换（多 Tab / 多页面）

提供 [FragmentSwitchHelper.java](library/src/main/java/com/xinyi/androidbasic/utils/FragmentSwitchHelper.java)，用于管理 Fragment 切换：
- 基于 show/hide，避免重复创建
- 支持状态恢复
- 统一管理 Fragment 实例

适用于底部 Tab、多页面容器切换场景。

### 3. Activity 栈管理

[ActivityManager.kt](library/src/main/java/com/xinyi/androidbasic/app/ActivityManager.kt) 提供全局 Activity 管控能力：
- 获取当前栈顶/前台 Activity
- 一键关闭单个/全部页面
- 前后台状态判断
- 生命周期监听与回调能力

### 4. 返回键事件分发

封装系统返回键处理逻辑
- 支持事件拦截
- 支持多级分发
- 可结合生命周期自动管理

适用于主页禁止返回至桌面，以及复杂页面返回控制（如嵌套 Fragment、弹层优先级等）

### 5. Action 行为接口

通过接口的方式为基类注入通用能力，例如：
- 键盘控制（显示 / 隐藏）
- Intent / Bundle 获取
- Activity 操作封装
- 等常用能力

本质是：把 “常用动作” 从业务代码中剥离出来

### 6. Kotlin 扩展函数

提供一批高频扩展：
- Context 快速获取资源（color / drawable 等）
- 快速启动 Activity
- 系统服务快捷访问
- 等常用扩展

目的：减少样板代码，提高可读性

## 五、快速上手（适配器示例）

适配器部分是这个模块里比较实用的一块，这里保留一个完整示例。

### 1.单布局 ViewBinding 适配器

```kotlin
/**
 * 测试 ViewBinding 适配器, 单布局
 *
 * @author 新一
 * @date 2025/4/19 16:04
 */
class TestViewBindingAdapter(context: Context?) : BaseViewBindingAdapter<String, TestItemBinding>(context) {

    override fun initLayoutId(): Int {
        return R.layout.test_item
    }

    override fun onBindViewDataBinding(binding: TestItemBinding, item: String, position: Int) {

    }
}
```

### 2. 单 ViewHolder 多布局

```kotlin

/**
 * 测试单类型 ViewHolder，但多布局的适配器，不需要 Binding 的可以用 BaseMultiLayoutAdapter 适配器
 *
 * @author 新一
 * @date 2025/6/4 15:30
 */
class TestMultiLayoutBindingAdapter(context: Context?) : BaseMultiLayoutBindingAdapter<String>(context) {

    companion object {
        const val TYPE_1 = 0
        const val TYPE_2 = 1
        const val TYPE_3 = 2
    }

    override fun getViewTypeForPosition(position: Int, item: String): Int {
        return when (item) {
            "1" -> TYPE_1
            "2" -> TYPE_2
            else -> TYPE_3
        }
    }

    override fun onRegisterViewBindingType() {
        // 推荐：reified 注册，内部自动传入 Binding Class
        registerViewType<TestItem1Binding>(TYPE_1, R.layout.test_item_1) { binding, item, position ->

        }
        // 等价写法：直接构造 LambdaViewBindingItem 时必须显式传入 bindingClass
        registerViewType(
            TYPE_2,
            LambdaViewBindingItem(
                layoutId = R.layout.test_item_2,
                bindingClass = TestItem2Binding::class.java,
                onBindViewData = { binding, item, position ->

                },
            ),
        )
        registerViewType(
            TYPE_3,
            LambdaViewBindingItem(
                layoutId = R.layout.test_item_3,
                bindingClass = TestItem3Binding::class.java,
                onBindViewData = { binding, item, position ->

                },
            ),
        )
    }
}
```

> **为何 `LambdaViewBindingItem` 要传 Binding Class？**  
> 它是库内现成的具体类，构造时的 `<VB>` 会被 JVM 擦除，运行时无法像 `BaseViewBindingAdapter<…, XxxBinding>` 子类那样从继承链解析出 Binding 类型。  
> 推荐优先使用 `registerViewType<XxxBinding>(viewType, layoutId) { … }`（inline reified），由框架代为传入 `VB::class.java`；只有直接 `LambdaViewBindingItem(...)` 时才需要手写 `bindingClass`。

### 3. 多 ViewHolder 模式（高自由度）

```kotlin

/**
 * 测试多个 ViewHolder 对象的示例
 *
 * @author 新一
 * @date 2025/6/5 10:19
 */
class TestMultiHolderAdapter(context: Context?) : BaseAdapter<String, RecyclerView.ViewHolder>(context) {

    companion object {
        const val TYPE_1 = 0
        const val TYPE_2 = 1
        const val TYPE_3 = 2
    }

    override fun getItemViewType(position: Int): Int {
        val item = getItem(position)
        return when (item) {
            "1" -> TYPE_1
            "2" -> TYPE_2
            else -> TYPE_3
        }
    }

    override fun onCreateView(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_1 -> ViewBindingViewHolder.create<TestItem1Binding>(parent)
            TYPE_2 -> ViewBindingViewHolder.create<TestItem2Binding>(parent)
            TYPE_3 -> TestViewBindingViewHolder(parent)
            else -> ViewBindingViewHolder.create<TestItem3Binding>(parent)
        }
    }

    override fun onBindViewData(holder: RecyclerView.ViewHolder, item: String, position: Int) {
        when (holder) {
            is ViewBindingViewHolder<*> -> {
                when (holder.binding) {
                    is TestItem1Binding -> {

                    }
                    is TestItem2Binding -> {

                    }
                    is TestItem3Binding -> {

                    }
                }
            }
            is TestViewBindingViewHolder -> holder.onBindViewData(item, position)
        }
    }
}
```

> 相比传统 Adapter 写法，这些就已经大幅减少模板代码

### 4. payload 局部刷新

`notifyItemChanged(position, payload)` 时，框架会走局部绑定，而不是一律整项重绑：

| 基类                       | 重写点                                                           |
|--------------------------|---------------------------------------------------------------|
| `BaseAdapter`            | `onBindViewPayload(holder, item, position, payloads)`         |
| `BaseViewBindingAdapter` | `onBindViewPayloadBinding(binding, item, position, payloads)` |

- `payloads` 为空：仍走完整绑定（点击监听 + 数据绑定）
- `payloads` 非空：优先走上述局部绑定；子类未处理时默认回退完整绑定
- 适用场景：只更新勾选态、角标等，避免重设背景打断条目水波纹

```kotlin
class SelectAdapter(context: Context?) : BaseViewBindingAdapter<SelectItem, ItemBinding>(context) {

    companion object {
        private const val PAYLOAD_SELECTION = "selection"
    }

    fun setSelected(position: Int) {
        // ... 更新数据后
        notifyItemChanged(position, PAYLOAD_SELECTION)
    }

    override fun onBindViewDataBinding(binding: ItemBinding, item: SelectItem, position: Int) {
        // 完整绑定：文案、背景、勾选等
        binding.tvTitle.text = item.title
        binding.cbSelect.isChecked = item.isSelected
    }

    override fun onBindViewPayloadBinding(binding: ItemBinding, item: SelectItem, position: Int, payloads: List<Any?>) {
        if (payloads.contains(PAYLOAD_SELECTION)) {
            // 只刷勾选，不动 ripple 背景
            binding.cbSelect.isChecked = item.isSelected
            return
        }
        super.onBindViewPayloadBinding(binding, item, position, payloads)
    }
}
```

> 也可直接重写 `onBindViewHolder(holder, position, payloads)`；有 payload 时自行处理后不要再 `super` 到完整绑定。
 
---

## 六、版本变更记录

### V2.5.1 (2026-12-15)
-♻️ cleanup: 清理冗余逻辑 / 无用代码 

### V2.5.0 (2026-11-18)
- 🦄 refactor: 基于泛型解析 ViewBinding 类型，替代 namespace 路径推导
- 🦄 refactor: 拆分 Binding 加载与类型解析职责
- ✨ feat: 支持 Adapter / ViewHolder 自动加载 ViewBinding，保留布局 ID 接口
- ✨ feat: 兼容 `<merge>` 布局的反射加载
- 🧹 remove: 移除 `HOST_APP_NAMESPACE` 集成配置
- ✅ verify: 增加多变体测试，验证 Binding 加载及布局预览

### V2.4.13 (2026-11-13)
- 🦄 refactor: 恢复至 V2.4.9 版本的代码

### V2.4.12 (2026-11-13)
- ✨ feat: 支持多路径自动解析 ViewBinding 类
- 🐞 fix: 修复多变体及 Layout Preview 下 Binding 类路径错误的问题

### V2.4.10 (2026-11-13)
- 🐞fix: 修复 Layout Preview 因 Application 未初始化导致的异常

### V2.4.9 (2026-11-12)
- ✨ feat: 支持自动获取宿主 App namespace
- 🐞 fix: 修复多变体下 ViewBinding 类路径错误的问题

### V2.4.8 (2026-11-12)
- 🦄 refactor: 恢复至上一个版本的代码

### V2.4.7 (2026-11-12)
- 🐞 fix: 修复多 Flavor 下 Binding 类路径获取错误的问题
- ✨ feat: 支持通过泛型自动解析 ViewBinding 类型

### V2.4.5 (2026-10-23)
- 🐞 fix: 修复 BaseDialog 关闭后再 show 时 ThreadHandler 未重建，导致工作线程消息无法发送的问题。

### V2.4.4 (2026-09-30)
- 🐞 fix: 修复 JitPack 发布的 .module 中源码、文档变体地址错误，导致 IDE 无法下载源码的问题
- 🦄 refactor: 新增 maven-publish 显式发布 release 组件，artifactId 与仓库名保持一致，避免 JitPack 自动改名改写元数据

### V2.4.3 (2026-09-14)
- ✨ feat: 封装返回键连击监听功能

### V2.4.1 (2026-09-12)
- ✨ feat: 新增 Fragment 预加载机制，优化首次页面切换性能。

### V2.3.1 (2026-09-10)
- 🦄 refactor: 优化 BaseAdapter 数据操作及通知方法命名，统一批量插入语义，提升 API 一致性与易用性。

### V2.3.0 (2026-09-08)
- ✨ feat: 扩展 `ViewBindingViewHolder` 的构造函数，支持直接传入 `ViewBinding` 对象，避免反射 inflate。

### V2.2.0 (2026-08-14)
- ✨ feat: `BaseAdapter` / `BaseViewBindingAdapter` 支持 payload 局部刷新（`onBindViewPayload` / `onBindViewPayloadBinding`）
- 🐞 fix: 修复 `notifyItemChanged(position, payload)` 仍走完整绑定、导致条目水波纹被打断的问题

### V2.1.0 (2026-08-06)
- 📦 deps: 升级 TaskBeehive 依赖版本至 V2.1.0

### V2.0.2 (2026-08-04)
- 🐞 fix: 纯 ViewBinding 工程不再因 DataBinding 回退路径崩溃。
- 🦄 refactor: 优化绑定类反射加载，失败信息更可追踪。

### V V2.0.1 (2026-07-27)
- 🐞 fix: 完善点击能力与空安全处理。
- 🐞 fix: 修复 Fragment 场景下按 id 查找子 View 异常。
- ✨ feat: Dialog / Activity 对齐点击能力接入。

### V V2.0.0 (2026-07-27)
- 🦄 refactor: 统一 Dialog、Fragment、Popup 等基类生命周期与初始化流程。
- 🦄 refactor: 基类能力接口接入方式标准化。
- 💥 breaking: 2.0.0 API 调整，不向下兼容。

### V V1.9.1 (2026-07-08)
- ✨ feat: 支持点击输入框外收起软键盘。
- 🦄 refactor: Activity 统一处理触控收起键盘。
- 🚀 perf: 优化 Fragment 首屏切换效率。
- 🧹 remove: 适配器不再默认设置水波纹背景。

### V1.9.0 (2026-07-07)
- 🦄 refactor: 将各个组件的 ViewBinding 层绑定基类的泛型约束改为 `VB : ViewBinding`，同时向下兼容 DataBinding。
- ✨ feat: 新增 `BindingInflaters` 统一绑定加载工具，双兼容 ViewBinding 与 DataViewBinding。
- 🔒 build: `consumer-rules.pro` 补充 ViewBinding 反射 inflate 的混淆 keep 规则。

### V1.8.9 (2026-07-04)
- 🦄 refactor: 重构 Layout 初始化流程链。
- 🐞 fix: 修复构造阶段调用子类初始化方法导致成员变量未完成初始化而引发的 NPE。
- ✨ feat: 兼容 XML 与代码创建两种场景，保证初始化仅执行一次，并保持布局属性与生命周期行为一致。

### V1.8.2 (2026-07-02)
- ✨ feat: 给 Layout 基类新增线程处理器开关，默认关闭
- 📦 deps: kotlin 支持 1.9+

### V1.8.1 (2026-07-02)
- ✨ feat: 修改 Activity View Bind 基类中的 binding 对象，改为受保护

### V1.8.0 (2026-06-16)
- 🧹 remove: 删除耗时统计等相关扩展函数，替代方案：[耗时统计库](https://github.com/starseaway/time-stats)
- 🧩 module: 扩展函数分类目录包名修改

### V1.7.1 (2026-05-16)
- 🦄 refactor: 重构 Dialog 基础架构，将 BaseDialog 从 Dialog 升级为 AppCompatDialog，兼容现代 Android UI 生态能力。

### V1.6.6 (2026-05-14)
- 🐞 fix: 修复 ActivityResult 现象上失效的 BUG，实际 requestCode 丢失。
- 🦄 refactor: 重构 BaseResultActivity 为单请求-单回传模型
- 🚀 perf: 优化 ActivityResultLauncher 生命周期管理

### V1.6.5 (2026-04-13)
- 扩展函数统一添加 object 包裹，优化结构与命名空间
- 添加 @JvmStatic，提升 Java 互操作性

### V1.6.4 (2026-04-10)
- 升级 kotlin 版本

### V1.6.2 (2026-03-31)
- build: 修改 agp 构建版本

### V1.6.0 (2026-03-25)
- 此版本正式在 GitHub 开源发布
- 新增 Fragment 切换工具类，简化页面切换逻辑
- 新增系统返回键事件监听与处理工具
- 新增 Android API 等级工具类
- 补充常用扩展函数

### V1.5.3 (2025-12-11)
- 修复多 Layout 布局的列表适配器，条目注册的条目时机有问题的 bug

### V1.5.2 (2025-10-10)
- 封装局部刷新与 `payload` 相关的一些方法

### V1.5.1 (2025-09-05)
- 修复 popup 在 kotlin 的情况下，构造传入参数后在 onViewCreated 里未获取到值的 bug

### V1.5.0 (2025-06-04)
- 重构旧版适配器，修复 binding 错乱的bug。
- 新增了多布局的适配器，支持单 ViewHolder 类型多布局，和多 ViewHolder 类型的使用

### V1.4.0 (2025-06-03)
- 新增 Service 系列基类封装
- 优化软键盘操作动作接口类

### V1.3.1 (2025-05-22)
- 更换 BaseViewBindingAdapter 里默认的 ViewHolder 的创建实现

### V1.3.0 (2025-04-21)
- 新增一个超级好用的 RecyclerView 的 Adapter。但是保留了旧版的 BaseAdapter，以便于向下兼容。

### V1.2.4 (2025-04-17)
- 添加了一个键盘意图的接口类

### V1.2.2 (2025-04-15)
- BaseActivity 基类增加对 initLayoutId 的非零判断

### V1.2.1 (2025-04-9)
- 兼容性更新，降低对 kotlin 插件版本的要求，支持 kotlin 1.6.10 及以上版本。

### V1.1.3 (2025-04-9)
- 降级 dataBinding 库的版本，增强对低版本 Android 的兼容性。
- 降级 material 库的版本，增强对低版本 Android 的兼容性。
- 降级 core-ktx 库的版本，增强对低版本 Android 的兼容性。

### V1.1.1 (2025-04-09)
- 更新了任务调度模块的版本，修复了任务调度模块的一个bug。

### V1.1.0 (2025-03-31)
- 剔除模块自带的 HandlerThread，改为使用任务调度模块提供的 HandlerThread。

### V1.0.0 (2025-03-29)
- 初始化发布，包含基础的 Activity、Fragment、Adapter 等基类，以及ViewDataBinding的封装类等。