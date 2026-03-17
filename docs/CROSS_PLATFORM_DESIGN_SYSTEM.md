# Cross-Platform Design System

本文件定义当前项目的统一设计系统基线，面向以下端同步落地：

- Android Compose
- Web React
- HarmonyOS ArkUI
- Apple SwiftUI

目标不是四端完全像素级一致，而是保证：

- 视觉气质一致
- 信息层级一致
- 组件语义一致
- 交互反馈一致
- 各端保留适量原生手感

## 1. Brand Direction

产品气质关键词：

- 临床
- 沉稳
- 温润
- 有秩序
- 不冰冷
- 不炫技

禁止方向：

- 高饱和荧光绿
- 默认系统紫色
- 纯科技蓝主导
- 扁平白板式后台感
- 过强玻璃拟态

当前统一视觉策略：

- 背景使用暖白与浅米色渐变
- 主色使用墨绿
- 辅色使用赭金
- 卡片以柔和圆角和轻阴影建立层次
- 标题使用更有文气的 serif 风格
- 表单与录入控件优先强调稳定、清晰、可连续操作

## 2. Design Tokens

结构化令牌文件见：

- [design-tokens.json](/Users/huangm5/Desktop/mook/chinesemed/docs/design-tokens.json)

推荐分层：

1. Foundation tokens
- color
- spacing
- radius
- shadow
- typography

2. Semantic tokens
- surface/workbench
- surface/card
- surface/elevated
- action/primary
- action/secondary
- status/success
- status/warning
- status/error

3. Component tokens
- hero
- section
- input
- modal
- chip
- floating chat

## 3. Platform Mapping

### Android Compose

令牌来源：

- [Theme.kt](/Users/huangm5/Desktop/mook/chinesemed/android_app/app/src/main/java/com/tcm/clinical/ui/theme/Theme.kt)

建议继续收敛为：

- `TcmColors`
- `TcmTypography`
- `TcmShapes`
- `WorkbenchHero`
- `SectionHeader`
- `ModeSwitchBar`
- `StatusBanner`
- `TcmCard`

### Web React

令牌来源：

- [App.css](/Users/huangm5/Desktop/mook/chinesemed/web/frontend/src/App.css)
- [index.css](/Users/huangm5/Desktop/mook/chinesemed/web/frontend/src/index.css)

建议继续收敛为：

- `:root` design tokens
- layout shell classes
- semantic utility classes
- component skin classes

### HarmonyOS ArkUI

建议映射：

- `Color` resources 对应 color tokens
- `@Styles` / `@Extend` 封装卡片、按钮、标题
- `@Component` 封装 Hero、Section、StatusBanner、RecordCard

需要特别注意：

- ArkUI 布局密度与 Compose/React 不完全一致
- 输入框默认边框和按钮交互态需要单独覆盖
- 尽量复用语义层，不直接照抄 Web 间距

### Apple SwiftUI

建议映射：

- `Color` extension
- `Font` semantic styles
- `ShapeStyle` for surfaces
- `ViewModifier` for cards, chips, banners
- `SectionHeaderView`
- `WorkbenchHeroView`

需要特别注意：

- iOS 顶部安全区与导航栏体系更强，Hero 区要适配 safe area
- SwiftUI 的阴影和背景材质应克制，避免过重磨砂
- 表单控件应优先接近 Apple 的原生交互，再覆盖色彩与层级

## 4. Shared Layout Rules

### 4.1 Page Shell

所有端的主要工作台页面遵循：

- 顶部 Hero 区
- 左右或上下分区的内容结构
- 一组主录入区块
- 一组辅助分析区块
- 底部状态或次级信息区

### 4.2 Hero Area

Hero 区必须包含：

- 页面身份标签
- 页面主标题
- 1 行说明文案
- 当前模式状态
- 核心操作入口

用于页面：

- 主工作台
- 个人面板
- 管理后台
- 未来鸿蒙端首页
- 未来 iOS 首页

### 4.3 Section Card

所有信息区块统一为 Section Card：

- 标题
- 副说明
- 内容区域
- 可选右侧动作

典型场景：

- 患者信息
- 诊疗记录
- AI 分析
- 脉象九宫格
- 处方识别
- 管理后台表格

## 5. Shared Component Semantics

以下组件是跨端必须保持语义一致的核心：

### 5.1 Workbench Hero

用途：

- 页面主入口
- 模式感知
- 页面级主要操作

必须包含：

- kicker
- title
- description
- primary status chip
- secondary action area

### 5.2 Mode Switch Bar

用途：

- 切换个人病案记录模式 / 跟诊模式
- 切换手动录入 / 拍照识别

要求：

- 胶囊式
- 当前选中项必须有明显高亮
- 未选中项保持弱对比但可点击

### 5.3 Status Banner

用途：

- 跟诊模式下提醒必须先选患者主档
- 数据同步状态
- OCR 或识别状态

要求：

- success / warning / error 三态
- 颜色差异明显，但不刺眼
- 文案优先简短

### 5.4 Form Card

用途：

- 患者基础信息
- 主诉/备注
- 药物录入

要求：

- 输入框圆角统一
- 边框弱化
- focus 态统一为墨绿外发光
- 录入密度保持连续操作友好

### 5.5 Record Card

用途：

- 历史记录
- 相似病历
- 患者列表

要求：

- 重点信息 2 层
- 次要信息 1 层
- 支持 hover / pressed / selected

### 5.6 Floating Assistant

用途：

- AI 健康助手
- 未来 Apple/HarmonyOS 的智能问答入口

要求：

- 悬浮入口不抢主业务
- 聊天窗口保留柔和卡片感
- 用户消息与 AI 消息对比清楚

## 6. Typography Rules

### 标题层级

- Hero Title: serif, bold, large
- Section Title: serif, semibold
- Body Title / Label: sans, semibold
- Body: sans, regular
- Caption: sans, medium

### 文案语气

- 面向医生和临床使用者
- 不用互联网营销文案
- 不用夸张提示语
- 不用过度技术化措辞

推荐：

- “患者主档库”
- “跟诊记录流程”
- “按临床结构完成本节信息录入”

不推荐：

- “一键秒级智能诊断”
- “超级 AI 能力”
- “未来感工作台”

## 7. Motion Rules

统一原则：

- 动画短
- 只用于层级建立和状态确认
- 不干扰录入

建议：

- modal: 180-240ms
- hover: 120-160ms
- tab switch: 150-200ms
- loading shimmer: 1.2-1.6s

避免：

- 大幅度缩放
- 长时间弹跳
- 高频呼吸动画

## 8. Accessibility Rules

四端共用要求：

- 主要文本对比度充足
- 状态变化不只靠颜色
- 点击区至少可触达
- 表单 focus 态明显
- 重要操作有确认或回执

特别注意：

- Apple 端优先 VoiceOver 语义
- Android/HarmonyOS 优先 TalkBack 语义
- Web 端保留键盘可达性

## 9. Implementation Strategy

建议后续分三步推进：

### Step 1

抽离共享令牌

- Android `Theme.kt` 对齐令牌
- Web CSS 变量对齐令牌

### Step 2

抽离共享语义组件

- Hero
- SectionHeader
- StatusBanner
- RecordCard
- Modal

### Step 3

新平台映射

- HarmonyOS ArkUI 组件实现
- Apple SwiftUI 组件实现

## 10. Current Priority Mapping

当前已经基本统一的页面：

- Android 登录页
- Android 主工作台
- Android 患者列表
- Android 处方识别页
- Web 工作台
- Web 登录/注册
- Web 管理后台
- Web 个人面板

下一步实现新端时，建议优先复用：

1. Workbench Hero
2. Section Card
3. Mode Switch Bar
4. Status Banner
5. Record Card
6. Floating Assistant

## 11. File Ownership

当前设计系统相关核心文件：

- [Theme.kt](/Users/huangm5/Desktop/mook/chinesemed/android_app/app/src/main/java/com/tcm/clinical/ui/theme/Theme.kt)
- [HomeScreen.kt](/Users/huangm5/Desktop/mook/chinesemed/android_app/app/src/main/java/com/tcm/clinical/ui/screen/home/HomeScreen.kt)
- [PrescriptionRecognitionScreen.kt](/Users/huangm5/Desktop/mook/chinesemed/android_app/app/src/main/java/com/tcm/clinical/ui/screen/prescription/PrescriptionRecognitionScreen.kt)
- [App.css](/Users/huangm5/Desktop/mook/chinesemed/web/frontend/src/App.css)
- [App.jsx](/Users/huangm5/Desktop/mook/chinesemed/web/frontend/src/App.jsx)

后续如果要正式进入多端开发，建议新增：

- `android_app/.../ui/design/`
- `web/frontend/src/design/`
- `harmony_app/.../design/`
- `ios_app/.../DesignSystem/`

## 12. Rule Of Change

以后任何视觉调整，优先顺序必须是：

1. 先改令牌
2. 再改语义组件
3. 最后改单页面特例

不要再回到：

- 每个页面自己定颜色
- 每个按钮自己写圆角
- 每个弹窗自己写阴影

这样才能保证 Android、Web、HarmonyOS、Apple 四端长期可维护。
