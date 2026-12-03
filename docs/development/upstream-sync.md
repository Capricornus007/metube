# 上游同步台账（metube fork ↔ upstream）

> **用途**：累積記錄「我們與上游的關係」—— 每個上游提交/版本同步了什麼、有意未同步什麼、
> 以及確認過不存在什麼。採 Zcode-CE `docs/development/upstream-sync.md` 的逐 spec 移植手法：
> **不整樹 merge**，只按「使用者可感知的功能缺陷與安全修正 → 其餘」的順序一批批吃。
>
> 上游 rebrand 重建過歷史（根提交不同），因此雙方沒有 merge-base；
> 比對一律用 `git patch-id` 判「同一改動是否已落地」，**不要**用 merge-base/ancestor 判斷落後。

## 基線（會漂移的值，標快照時刻）

| 項                           | 值                                                                                                                                                                        | 快照時刻        |
| ---------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------- |
| 本倉 main                    | `f086ef0b`（chore(ci): JDK 17/21 → 27）                                                                                                                                    | 2026-12-03      |
| 上游（upstream）main         | `12e831b0`（MeeTube 3.7.0 Fuego）                                                                                                                                          | 2026-12-03      |
| 上游遙控名稱                 | `upstream` = `yashoncode/metube`（alexta 為另一條分叉遥控；origin 必須是 `Capricornus007/metube`）                                                                           | 2026-12-03      |
| 我們構建的 module            | `:smarttubetv:assembleStmobileRelease`（`mobile/` 未列入 settings.gradle，是先前保留下來的手機版工作副本；搬 mobile/-only 的 spec 前先確認目標 module）                       | 2026-12-03      |
| 上游非 merge 提交總數        | 743                                                                                                                                                                       | 2026-12-03      |
| 已落地（patch-id 比對）      | 236（含 fork 點之前的共同歷史）                                                                                                                                            | 2026-12-03      |
| 未落地                        | 507（= 743 − 236）                                                                                                                                                         | 2026-12-03      |
| 我方 zh-rTW 翻譯條數         | mobile/strings_mobile.xml = 661（**一條都不准少**），另有 settings 297 + settings_search 32；common 764；smarttubetv 版本 441 + 297 + 32                                       | 2026-12-03      |
| 我方測試                     | JUnit + Robolectric（`common/src/test` 48 支）；本地驗證 `./gradlew :common:test :smarttubetv:assembleStmobileRelease --no-daemon`，JAVA_HOME=/usr/lib/jvm/java-25-temurin | 2026-12-03      |

## 分類總表（507 筆未落地，按上游提交路徑性質分類）

分類規則：只看該提交 `--name-only` 的路徑桶。同一提交可同時命中多桶時，以「主要淨效果」歸類，
純 `values-*`（非英文母檔）只做翻譯者歸翻譯母檔類。

| 分類                     | 檔案路徑特徵                                                     | 筆數（約） | 可移植性評估                                                                                                                                                     |
| ------------------------ | ---------------------------------------------------------------- | ---------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **功能改版**             | `*/java/**` 或 `res/layout|drawable|anim`                        | 約 430     | **逐 spec 評估**。又分兩種：只碰 `common/`（雙方同 blob，零合成本，優先吃）；碰 `mobile/`（我方未啟用該 module，需先移植或確認我方對等檔案後再吃，最難） |
| **純依賴**               | `build.gradle`/`gradle.properties`/`gradle/*`                   | 約 2       | 低價值：上游依賴面（Glide okhttp3-integration、media3-ffmpeg-decoder、media3-session、jellyfin ffmpeg）多為 MeeTune/Dolby 用，我方不吃；AGP 9.6.0-alpha02 我方已領先 |
| **純構建 / CI**          | `.github/workflows/*`                                            | 約 67      | 我方工作流已大幅改寫（JDK 27、stmobile flavor、簽名 v1+v2+v3 收口），上游改動多為其自身 release/beta 流程，不適用；keepalive.yml 為我方自有                       |
| **翻譯母檔（非英文）**   | `values-{ru,es,vi,pl,ro,pt-rBR,ar,tr,zh-rCN,zh}*`                | 約 355     | 我方已有 20+ 語言母檔，上游這些語言的更新**可直接取其字串差異**補進我方對應 values-*（zh-rTW 由我方自譯，不吃上游）。可自動化合批                       |
| **重構 / 無行為改變**    | 同樣是 java/res，但屬改名、搬檔、註解、changelog、README         | 約 100     | 原則不移植（看不出差異）；只在此批會牽動鄰近修復的 hunk 時順帶                                                                                                    |

> 註：分類筆數為路徑桶統計的近似值，合計會超過 507，因為一筆常同時動 java 與 res。
> 「功能改版」中真正**可低成本吃下**的子集見下方「已吃」與「候選」表。

## 已吃（逐批紀錄）

每批格式：吃了哪些上游 spec、為什麼這批先吃、驗證、remote SHA。

### 批次 1（2026-12-03）：common 模組三項使用者可感知缺陷修正

| 上游 commit | spec                                                                                                                | 為何這批先吃                                                                                                                                                 |
| ----------- | ------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `48ff9489`  | 直播看到尾端時，關掉「串流緩衝」設定會卡住：seek 落到尾端又觸發 onBuffering，形成無限 seek 迴圈凍結 app（#292）         | 我方 `VideoStateController` 與上游該檔**除 MeeTune 三個 hook（sOwnHistory/sOwnVolume，我方無此功能）外逐字相同**，hunk 套上去零衝突；自帶上游迴歸測試（原本剛好也在我們 test 目錄） |
| `6e036dcf`  | 「從觀看紀錄移除」終於認 YouTube 的回覆：舊碼沒有 token 也報「已移除」，影片下次重新整理又回來；現在失敗會明說（#327）  | 純 `common/` 單檔；`sendFeedbackObserve` / `feedback_failed` / `TrackingService.clearCache()` 我方全部已有，只差把舊的 `markAsNotInterestedObserve` 換成上游寫法 |
| `490e5b3d`  | 頻道頁不再黑屏：從搜尋進的頻道頁（沒有 mChannelId）在被系統重建後只剩標題                                        | 純 `common/` 單檔；`reload(false)` 我方早已有且語義一致                                                                                                        |

**同批的翻譯**：三筆都不新增/刪除任何 `<string>`（只用現成 `feedback_failed` / `removed_from_history`），
故 zh-rTW 條數**零變動**（mobile 661 / common 764 前後一致）。

**remote SHA**：`7e3dd382`（origin/main）

**驗證（本地 + CI 兩途徑皆綠，2026-12-03）**：

- 隔離副本 `cp -a` → `./gradlew :common:test :smarttubetv:assembleStmobileRelease --no-daemon`
  → **BUILD SUCCESSFUL**；`:common:test` 340 例全綠（含新增 2 例 #292 迴歸，
  **實測拔掉修正即紅**在 `seeks.isEmpty()`，證明測試可抓回退）；四個 ABI 的 APK 皆產出。
- GitHub Actions `Build Debug APK`（push `main` 觸發，run `47080203909`）→ **success**；
  lint / Gradle build / APK 簽名 v1+v2+v3 驗證 / 四個 ABI 產物上傳逐步全綠。
  註：該 run 建立後在 `queued` 卡了約 24 分鐘才被 runner 取走（同期另一次手動
  dispatch 亦同），屬 GitHub 端 runner 供給延遲，非提交問題；期間以本地同條
  Gradle 指令預先確認可建置。

### 批次 2（2026-12-03）：不感興趣排進相關影片選單（#316）

| 上游 commit | spec                                                              | 為何這批先吃                                                                                     |
| ----------- | ----------------------------------------------------------------- | ------------------------------------------------------------------------------------------------ |
| `764909a9`  | 「不感興趣」排進觀看頁相關影片的選單，不再只有首頁與 Shorts（#316）  | 與批次 1 同檔（`VideoMenuPresenter`），單檔一把；`belongsToSuggestions()` 我方早已存在於 `Video` |

順帶把 gate 抽成 pure 的 `notInterestedApplies(Video)`（本倉既有慣例：像 `OwnPlaylistMatch`
那樣測抽出的純函式，不測 presenter 接線），並自建 3 例迴歸：
相關影片/首頁/Shorts 有、播放清單/頻道上傳/搜尋/紀錄/訂閱/播放佇列都沒有。
**實測把 `|| video.belongsToSuggestions()` 拔掉即紅**（`relatedVideosOnTheWatchPageGetIt` 失敗）。
本批不動任何 values，zh-rTW 條數零變動。

**驗證（本地 + CI 兩途徑皆綠，2026-12-03）**：

- 隔離副本 `cp -a` → `./gradlew :common:test :smarttubetv:assembleStmobileRelease --no-daemon`
  → **BUILD SUCCESSFUL**；`:common:test` **343 例全綠**（340 舊 + 3 新），
  **實測拔掉 `belongsToSuggestions()` 即紅**；四個 ABI 的 APK 皆產出。
- GitHub Actions `Build Debug APK`（push `main` 觸發，run `47090681402`）→ **success**；
  lint / Gradle build / APK 簽名 v1+v2+v3 / 四個 ABI 產物上傳逐步全綠。

**remote SHA**：`c2fbabb2`（origin/main）

**已落地但本輪才確認（原以為待吃）**：`2b6d31de`（章節彈窗只跳一次，#151）——
我方 fork 先前在 `c730077e`（issue #151 章節通知）就已獨立落地，比對
`common/.../SuggestionsController.java` 與上游 `2b6d31de` 修後樹**逐位元組相同**。
patch-id 掃描漏掉它是因為我方那筆把多個改動打成一串。**不再重複移植。**

**已判定為空操作（跳過，有意）**：

| 上游 commit | 結論                | 原因                                                                                                                                                                                        |
| ----------- | ------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `5e042060`  | 不適用（無淨新增）  | 比對我方 `values-vi` 與我方英文母檔：761 條只差 3 個 URL/license 鍵（上游越文檔同樣沒有這 3 個）。上游該檔比我多的 14 條全是 SmartTube 舊更新介面鍵（`update_changelog`、`install_update`、`sidebar_notification`…），**我方英文母檔也早已刪除這些鍵**，翻了只會變孤串 |
| `f094fabc`  | 未跟進（跳過）      | **我方已大幅 refactor 過該檔**：`AboutSettingsPresenter` 用自家 `AppUpdateChecker`/`mUpdateChecker` 更新流程，且**實際使用** `R.array.donations` / `R.array.feedback` 與 `web_site`/`donation`/`feedback`/`sources`/`releases` 鍵，zh-rTW 亦在譯它們。上游是「刪檔 + 刪鍵」，硬搬會直接弄壞我方 About 畫面與建置 |

### 批次 3（2026-12-03）：mobile/ 模組三項使用者可感知缺陷修正

Main 在裝置 9e91021c 實測（LAUNCHER=`com.newtube.mobile.icon.*`、使用紀錄跑
`MobileBrowse → MobilePlay`）確認使用者日常用的就是手機版介面；對照安裝中的 3.0.5 APK，
其 204 個 `com/newtube/mobile/**` 類別全落在我方 `smartubetv`（`mobile/` 獨有的 11 個類別
在安裝版一個也沒有）。故 **mobile/ 專屬改動正式納入移植範圍，上游路徑 `mobile/*` 對映到
`smartubetv/*`**。

| 上游 commit | spec                                                                     | 為何這批先吃                                                                                     |
| ----------- | ------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------ |
| `13707e7e`  | 訂閱頁下拉刷新時「已選定頻道」會崩潰（#384）                              | crash 修正，優先度最高；單檔一把                                                                 |
| `813125b4`  | 「KSI and 2 more」多頻道影片終於顯示第一個頻道頭像，不再空白圓圈            | 單檔；`VideoCardAdapter` 雙方同構                                                               |
| `daed6319`  | 關 app 時播放通知不再殘留（#398）                                          | 單檔；**只取適用部分**：我方言沒有上游後來的 `mDemoteHandler`/`mDemote` 重構，不硬搬            |

順帶在 `AppIcon` 補 `mark(Context)` 取用器（對應既有 `launcherIcon(Context)`），通知小圖示
才拿得到 `MARKS[]`。

**remote SHA**：`a4073376`（origin/main）

**驗證（本地 + CI 兩途徑皆綠，2026-12-03）**：

- 隔離副本 `cp -a` → `./gradlew :smartubetv:assembleStmobileRelease :common:test --no-daemon`
  → **BUILD SUCCESSFUL**；`:common:test` 343 例全綠；**手機模組（使用者實際使用的介面）
  完整編譯通過**，符合「每批都要能編出 mobile 模組」的標準。
- GitHub Actions `Build Debug APK`（push `main` 觸發，run `47149224830`）→ **success**。

本批不動任何 values，zh-rTW 條數零變動（mobile 661 / common 764）。

**remote SHA**：`37e3bdb3`（origin/main）

**待吃清單說明**：上游 `mobile/*` 路徑一律對映到我方 `smarttubetv/*`；
以「上游檔案是否在我方模組存在」過濾後，約 **232 筆可移植**、其餘被擋
（多為我方刻意不引入的 MeeTune/Discord/Android Auto 依賴）。

### 批次 4（2026-12-03）：mobile/ 模組四項使用者可感知缺陷修正

| 上游 commit | spec | 為何這批先吃 |
| ----------- | ---- | ------------ |
| `313cd09b` | 橫屏全螢幕時環境光暈黑底蓋住旁邊留言、留言從此打不開（crash 級） | 使用者被擋在功能外，優先度最高 |
| `0a3bce4e` | 從「你的」頁移除影片立即消失，不再等切 tab、下次進來也不會復活（#355） | 單檔；`MobileBrowseActivity` 雙方同構 |
| `15692a8d3` | 轉場逐字稿打開時不再抖動（#311） | 單檔；已在 smooth scroll 就讓它走完，行不在畫面直接跳過去 |
| `3f6c707cc` | 靜音一支 Shorts 後接下來的也跟著靜音 | 單檔；`mShortsVolumeBeforeMute` 我方已有 |

**remote SHA**：`37e3bdb3`（origin/main）
**驗證（本地 + CI 兩途徑皆綠）**：隔離副本 `./gradlew :smarttubetv:assembleStmobileRelease :common:test --no-daemon` → BUILD SUCCESSFUL、343 例全綠、四個 ABI APK 皆產出；Actions run `47153343620` success。zh-rTW 條數零變動（mobile 661 / common 764）。

### 批次 5（2026-12-04）：mobile/ 模組四項使用者可感知缺陷修正

| 上游 commit | spec | 為何這批先吃 |
| ----------- | ---- | ------------ |
| `77041aa59` | 從「你的」頁「紀錄」橫列點 Shorts 一定開在 Shorts 播放器 | 先前靠弱參照判斷，GC 一收 Short 偶爾當一般影片播 |
| `7d51a2726` | 在 Home 把播放器往下滑不再落到卡片下方又跳上來 | 迷你卡偏移漏算導覽列 bottomMargin（含手勢列） |
| `185161776` | 從「你的」開紀錄後，底部列 Home 回到 Home 而非重整紀錄（#179） | 重建的底部列把第一個 tab 點亮蓋在別的頁上 |
| `0a6fc54fb` | 播放器「更多 > 縮放」顯示目前模式，延展不再難找 | 縮放字串母檔與 zh-rTW 早已齊備，無新字串 |

**remote SHA**：`7e1e4bbb`（origin/main）
**驗證（本地 + CI 兩途徑皆綠）**：隔離副本同指令 → 第一次因我自訂內部 helper 回傳型別搞錯而編譯失敗，修正後 BUILD SUCCESSFUL、343 例全綠、四個 ABI APK 皆產出；Actions run `47160040394` success。zh-rTW 條數零變動（mobile 661 / common 764）。

### 批次 6（2026-12-04）：mobile/ 模組三項使用者可感知缺陷修正

| 上游 commit | spec | 為何這批先吃 |
| ----------- | ---- | ------------ |
| `a2c8b2bae` | 「最高 4K」終於真的播 4K（media3 1.10 預設把 Auto 限制在實體螢幕解析度） | 使用者買 4K 手機卻從來過不了 1080p，直接的能力缺陷 |
| `8e4e7b34f` | Shorts 預設顯示完整畫面，不再被裁掉兩側；縮放設定也恢復作用 | 預設行為錯誤 + 設定失效 |
| `b8c965cc7` | 切換帳號後 Home 個人 chip 與「你的」頁紀錄列立刻更新（#336） | 舊帳號內容殘留直到離開 tab |

`b8c965cc7` 我方沒有上游後來的 `MediaServiceManager.AccountChangeListener`，
改接 `AccountsSheet` 原本就有的 `onAccountsChanged` callback（我方
`AccountsSheet.show(activity, Runnable)` 一直就有這個入口）。

**同批跳過（有意）**：`16c3f8641`（Force quality 預設開啟）——該機制靠
`Media3TrackAdapter.sForceQuality` 與 `force_quality` 偏好鍵，我方 fork 的
TrackAdapter 沒有這套，硬搬只會是死程式碼。

**remote SHA**：`56f7f4aa`（origin/main）
**驗證（本地 + CI 兩途徑皆綠，2026-12-04）**：隔離副本
`./gradlew :smartubetv:assembleStmobileRelease :common:test --no-daemon`
→ BUILD SUCCESSFUL、343 例全綠、四個 ABI APK 皆產出；Actions run
`47165309562` success。zh-rTW 條數零變動（mobile 661 / common 764）。

## 候選（下一批起，按可移植性排序）

| 優先 | 上游 commit | spec                                                     | 前置條件                                                       |
| ---- | ----------- | -------------------------------------------------------- | -------------------------------------------------------------- |
| 中   | `490e5b3d`  | 已於批次 1 吃（頻道頁黑屏）                              | —                                                              |
| 中   | Russian/越文等純 values-* 更新（`56c9546` 系） | 純翻譯更新                             | 與 `5e042060` 同樣先比對「我方英文母檔是否有該鍵」再決定       |
| 低   | MeeTune 一大批 | 見分類表「mobile/ 專屬」                                 | 我方 `mobile/` module 未啟用；若要吃需先決定 module 定位        |

## 未跟進（有意）/ 已判定不適用

| 項目                                                        | 結論                 | 原因                                                                                              |
| ----------------------------------------------------------- | -------------------- | ------------------------------------------------------------------------------------------------- |
| MeeTune 相關全部（歌曲播放器、Android Auto、歌單、歌詞遊戲） | 未跟進               | 我方未啟用 `mobile/` module；上游 `mobile/src/stmobile/res/values/strings_meetune.xml` 我方不存在   |
| Discord presence add-on（`discord-addon/`）                 | 未跟進               | 上游把非 APK 的附件 module 拆出去了，我方無對應                                              |
| Spotify canvas / Dolby FFmpeg decoder / media3-ffmpeg       | 未跟進               | 依賴面屬上游 MeeTune/Dolby 特性；與「拆依賴先問」原則衝突                                     |
| 上游 workflow 全盤改寫（Release-only、beta 腳本）           | 不適用               | 我方 workflow 已針對 stmobile flavor + v1/v2/v3 簽名收口自行改寫                              |
| 上游 GPLv3 重新授權 / THIRD_PARTY_NOTICES 改寫               | 未跟進（不動 License） | 非本任務範圍（明確禁改原廠 License 檔）                                                        |
| `smarttubetv` 的 upstream `mobile/` 改名提交                | 不適用               | 我方模組仍叫 smarttubetv，強改會讓 CI configure 失敗（先前踩過，e8b06535）                    |

## 複算指令

```sh
cd ~/Downloads/metube
git fetch upstream --tags
# 我方落後（上游非 merge 提交中，patch-id 不在我方歷史的）
git rev-list upstream/main --no-merges > /tmp/up.txt
git rev-list HEAD --no-merges > /tmp/ours.txt
while read c; do git diff-tree -p --no-commit-id $c | git patch-id --stable | cut -d' ' -f1; done < /tmp/up.txt > /tmp/upids.txt
while read c; do git diff-tree -p --no-commit-id $c | git patch-id --stable | cut -d' ' -f1; done < /tmp/ours.txt > /tmp/ourids.txt
paste -d' ' /tmp/upids.txt /tmp/up.txt > /tmp/upm.txt
sort -u /tmp/ourids.txt > /tmp/ourset.txt
awk 'NR==FNR{a[$1]=1;next}{split($0,p," "); if(!(p[1] in a)) print p[2]}' /tmp/ourset.txt /tmp/upm.txt > /tmp/remaining.txt
wc -l < /tmp/remaining.txt   # 未落地筆數
# zh-rTW 條數（任何動 xml 的前後都比對）
find . -path '*values-zh*' -name '*.xml' -not -path '*/build/*' | sort | xargs -I{} sh -c 'printf "%s %s\n" "$(grep -c "<string " "{}")" "{}"'
```