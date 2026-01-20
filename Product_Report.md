# Emoji Art Gallery - 产品报告

## 1. 产品功能介绍 (Product Functions)

**Emoji Art Gallery** 是一款集表情浏览与创意艺术生成于一体的 Android 应用程序。它不仅是一个庞大的表情符号库，更是一个能将普通照片转化为独一无二 Emoji 马赛克艺术作品的创作工具。

主要功能包括：

### 1.1 表情图库 (Emoji Gallery)
- **海量资源**：内置 1678+ 个精选 Emoji 表情，覆盖面广。
- **实时搜索**：支持通过关键词（如 "smile", "happy"）实时检索表情，即输即显。
- **分类浏览**：采用网格布局清晰展示所有表情。

### 1.2 Emoji 艺术创作 (Emoji Art Creation)
- **图片转马赛克**：用户可以从手机相册选择任意图片，App 会自动将其转化为由无数个 Emoji 组成的马赛克艺术画。
- **智能匹配**：算法会自动分析原图的颜色分布，并从表情库中寻找颜色最接近的 Emoji 进行填充，还原度高且充满趣味。

### 1.3 作品管理 (My Works)
- **作品保存**：生成的 Emoji 艺术作品可以保存到 App 本地数据库中。
- **画廊切换**：在图库主页，用户可以一键切换“表情库”与“我的作品”视图，随时欣赏自己的创作。

---

## 2. 程序概要设计 (Program Summary Design)

### 2.1 技术栈 (Tech Stack)
- **编程语言**: Kotlin
- **架构模式**: MVVM (Model-View-ViewModel)
- **UI 框架**: Android View System (XML Layouts, RecyclerView, Fragment)
- **数据存储**: Room Database (SQLite ORM)
- **异步处理**: Kotlin Coroutines & Flow
- **构建工具**: Gradle (Kotlin DSL), KSP (Kotlin Symbol Processing)

### 2.2 核心模块 (Core Modules)
1.  **UI 层 (View)**:
    -   `MainActivity`: 单 Activity 架构，承载 Fragment 容器。
    -   `GalleryFragment`: 展示表情列表和用户作品，包含搜索栏和切换逻辑。
    -   `ArtFragment`: 提供图片选择、生成预览和保存操作的界面。
2.  **逻辑层 (ViewModel)**:
    -   `GalleryViewModel`: 管理图库状态，处理搜索查询 (`StateFlow` + `flatMapLatest`)，协调数据加载。
    -   `ArtViewModel`: 处理耗时的图片生成任务，通过后台线程运行算法，避免阻塞 UI。
3.  **数据层 (Repository & Data)**:
    -   `EmojiRepository`: 数据仓库，统一管理数据来源（数据库或初始化文件）。
    -   `AppDatabase`: 定义数据库结构，包含 `EmojiEntity` 和 `EmojiArtEntity`。

---

## 3. 软件架构图 (Software Architecture)

本应用采用经典的 **MVVM (Model-View-ViewModel)** 架构，实现了 UI 与 业务逻辑、数据存储的解耦。

```mermaid
graph TD
    subgraph UI_Layer [UI Layer (View)]
        A[MainActivity] --> B[GalleryFragment]
        A --> C[ArtFragment]
    end

    subgraph ViewModel_Layer [ViewModel Layer]
        B -.->|Observes| D[GalleryViewModel]
        C -.->|Observes| E[ArtViewModel]
        D -->|User Intent| B
        E -->|User Intent| C
    end

    subgraph Repository_Layer [Repository Layer]
        D --> F[EmojiRepository]
        E --> F
    end

    subgraph Data_Layer [Data Layer]
        F --> G[EmojiDao / Room]
        F --> H[EmojiArtDao / Room]
        F --> I[Assets: emoji_init.json]
    end
```

**架构说明**:
- **View**: 负责展示数据和接收用户交互，不包含业务逻辑。
- **ViewModel**: 持有 UI 状态（StateFlow），处理业务逻辑，生命周期感知。
- **Repository**: 唯一数据源真理（Source of Truth），屏蔽数据获取细节。
- **Room**: 本地持久化存储，提供强类型的 SQL 查询能力。

---

## 4. 技术亮点及其实现原理 (Technical Highlights)

### 4.1 颜色感知 Emoji 匹配算法 (Color-Aware Matching Algorithm)
为了将普通图片转换为 Emoji 马赛克，我们实现了一套基于欧几里得距离的颜色匹配算法。

*   **实现原理**:
    1.  **网格划分**: 将原图划分为 `N x N` (如 40x40像素) 的网格块。
    2.  **平均色计算**: 遍历每个网格块，采样像素点计算 RGB 平均值 `(r1, g1, b1)`。为了性能优化，采用了步长采样 (`step=2`)。
    3.  **预计算缓存**: 应用启动时，已预先计算好每个 Emoji 对应的平均颜色 `(r2, g2, b2)` 并存入数据库。
    4.  **距离最小化**: 对每个网格，遍历所有 Emoji，计算颜色空间中的欧几里得距离：
        $$ Distance = \sqrt{(r_1 - r_2)^2 + (g_1 - g_2)^2 + (b_1 - b_2)^2} $$
    5.  **渲染**: 选取距离最小（颜色最接近）的 Emoji 绘制在对应坐标。

*   **代码位置**: `com.example.emojiartgallery.util.EmojiMosaicGenerator.kt`

### 4.2 响应式搜索 (Reactive Search)
利用 Kotlin Flow 的强大操作符实现了丝滑的搜索体验。

*   **实现原理**:
    使用了 `flatMapLatest` 操作符连接搜索框输入流和数据库查询流。当用户输入变化时，旧的查询请求会被自动取消，立即发射新的查询请求，确保 UI 总是展示最新的结果，且避免了并发冲突。
    ```kotlin
    val allEmojis = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) repository.observeAllEmojis()
        else repository.searchEmojis(query)
    }
    ```

### 4.3 高效的数据库预填充 (Efficient Database Pre-population)
*   **实现原理**:
    应用首次启动时，利用协程异步读取本地 `emoji_init.json` 文件。为了避免每次启动都重复解析，系统会检查数据库是否为空。只有在数据库为空时才进行批量插入操作，保证了冷启动速度。
