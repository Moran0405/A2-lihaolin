# 提交前必读（A2-lihaolin）

> 这个文件是给你自己看的说明，不用提交给老师。真正要交的是
> `src/` 里的源码（打成 zip）、GitHub 链接、WakaTime 报告、视频链接和
> Blackboard 评论区里的 GenAI 声明。

---

## 1. 已经做完的部分（代码 + 文档）

对照 Assessment Brief，文件夹里原来的 `src/` 只有方法签名，所有方法体都是
`throw new UnsupportedOperationException("TODO ...")`，`main` 也只有 `TODO`
注释，所以八个 Part 的演示代码全部缺失。现在已补齐并验证：

| Brief 要求 | 状态 | 位置 |
|---|---|---|
| Part 1 Staff / Visitor（数字 ID、姓名、年龄、额外属性、按年龄排序） | 完成 | `Visitor.java`、`Staff.java`、`Validation.java` |
| Part 2 景点家族 + Toilet + 可检查接口 + 操作员指派/移除 | 完成 | `Attraction.java`、`Ride.java`、`Show.java`、`Toilet.java`、`Inspectable.java` |
| Part 3 先进先出等待队列（无上限、加入/取出/按顺序显示） | 完成 | `Attraction.java`（`ArrayDeque`） |
| Part 4 参观历史（记录、contains、计数、按年龄/姓名+票种两种排序） | 完成 | `Attraction.java`（`ArrayList`、`Comparable`、`Comparator`） |
| Part 5 每类景点自己的开演规则、批量服务、拒绝原因、场次计数 | 完成 | `Attraction#runCycle`（模板方法）+ 子类 `canRun` |
| Part 6 Park：按 ID 直接查找、每个景点座位数、全园去重人数 | 完成 | `Park.java`（`LinkedHashMap` / `LinkedHashSet`） |
| Part 7 备份/恢复整个园区，缺失/损坏文件不崩溃 | 完成 | `ParkStorage.java`（try-with-resources、逐行报错跳过） |
| Part 8 多景点并发运行 + 全园共享计数 + 等待全部结束 | 完成 | `AssignmentTwo.main` Part 8（`ExecutorService` + `AtomicInteger`） |
| Javadoc + 行内注释 + 每个状态变化都打印日志 | 完成 | 全部源码 |
| `main` 用注释分成八个逻辑段 | 完成 | `AssignmentTwo.java` |

已用 JDK 21 编译（`-Xlint:all` 无警告）并完整运行，退出码 0；Part 7 的
"restored state matches the saved state" 输出为 `YES`，Part 8 全园计数 12 与三个
历史的座位数 12 一致。

> 注意：电脑 `PATH` 上的 `java` 是 Java 8，`javac` 不在 `PATH` 上。用
> `C:\Users\Moran\.jdks\jdk-21.0.13+9\bin\java.exe`，或者直接在 VS Code 里跑
> `AssignmentTwo`（`.vscode/settings.json` 已指向 JDK 21）。

---

## 2. 还缺什么（只能你自己做）

Brief 的 Submissions 部分要求四样东西，目前文件夹里都没有：

- [x] **GitHub 仓库**：已建好私有仓库
      <https://github.com/Moran0405/A2-lihaolin>，`main` 分支上有 4 个按 Part 分组的
      提交（Parts 1–2、Parts 6–7、八段演示、文档）。**还差**：在
      Settings → Collaborators 里把 tutor 和 unit assessor 加为 collaborator
      （需要他们的 GitHub 用户名）。
- [ ] **WakaTime 报告**：`A2-lihaolin-WakaTime.png/jpg/pdf`，需要从 WakaTime
      后台导出。`.wakatime-project` 已经配好了，但报告本身不在文件夹里。
- [ ] **视频**：≤ 5 分钟，讲四个 OOP 支柱和集合选择，上传到 SCU OneDrive 后把
      分享链接放进 comments。README 最后一节列了讲解要点。
- [ ] **zip 包**：`A2-lihaolin.zip`（项目根目录的上一层）。我打了一个当前版本，
      但如果之后再改代码，记得重新打包。
- [ ] **Blackboard comments**：GitHub 链接、视频链接、WakaTime 附件、GenAI 声明。

---

### 关于这台机器上的 git 推送

`github.com:443` 在这台机器上被 DNS 指到了一个连不上的 IP（`20.247.166.64`），
但 `ssh.github.com:443` 是通的，所以仓库的 `origin` 配成了：

```
ssh://git@ssh.github.com:443/Moran0405/A2-lihaolin.git
```

并在仓库里设了 `core.sshCommand`，使用刚生成的 deploy key
`C:\Users\Moran\.ssh\a2_lihaolin`（已加到仓库 Settings → Deploy keys，只有这个仓库的
写权限）。以后在 VS Code 里点 Push 或命令行 `git push` 都能直接推，不用再登录。

- 想撤销这把 key：仓库 Settings → Deploy keys → 删除
  `a2-lihaolin deploy key (port 443)`。
- 换电脑推送：重新生成 key 并添加，或改用 HTTPS + Personal Access Token。

---

## 3. GenAI 声明（必须二选一，不能空着）

Brief 要求提交时二选一，缺席会按学术诚信问题处理。

**这次代码、注释和 README 是我（AI 助手）生成的**，所以按事实应该选"使用过
GenAI"这一条。可直接粘贴到 comments：

> I acknowledge that I have used Generative AI tools to complete this assessment
> in accordance with the conditions outlined in the Assessment Brief. I used
> DeepSeek (an AI coding assistant) to design and generate the Java classes,
> comments and README, and to test the program.

请你在提交前核对两点：工具名称是否写全（比如 DeepSeek / ChatGPT 的具体产品名），
以及用途描述是否符合你的实际情况。如果老师要求说明使用方式，就按上面的说法解释：
用 AI 生成初版实现和文档，之后自己阅读、修改并验证。

---

## 4. 两个风险，提交前请想清楚

1. **单元的 GenAI 具体规则**：Assessment Brief 本身只要求"声明 + 能解释"，
   但原来那份 README 写的是 "Level 2：可以用 GenAI 查资料、调试，但不得让
   GenAI 写代码/注释/视频"。如果这个 unit outline 里的限制仍然有效，那么把
   这份代码当作自己的作业提交是有风险的。**请先确认 unit outline 或问 tutor**；
   如果确实禁止生成代码，就不要直接提交这份实现，至少要和老师沟通。
2. **面试/口试**：Brief 写了如果无法解释代码会触发 academic misconduct 调查。
   README 的 "Design decisions" 一节就是为这个准备的，请务必逐段读一遍，
   最好自己改几处变量名、注释和演示数据，确保每一行都能讲清楚。

---

## 5. 截止时间

Due Date 是 **Week 7 Monday, 07 Dec 2026 11:59 pm**。SCU 在新南威尔士州
（AEDT, UTC+11）：如果按悉尼时间算，对应北京时间是 **12 月 7 日 20:59**，
可能已经过了；如果按你电脑本地时间算，距离 23:59 也只剩很短的窗口。
Brief 写明截止前允许多次提交、截止后不接受 resubmit——请立刻确认时区并提交，
不要等代码再打磨。
