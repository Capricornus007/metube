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

## 候選（下一批起，按可移植性排序）

| 優先 | 上游 commit | spec                                                                     | 前置條件                                                     |
| ---- | ----------- | ------------------------------------------------------------------------ | ------------------------------------------------------------ |
| 高   | `764909a9`  | 「不感興趣」排進相關影片選單（#316）                                     | 同 `VideoMenuPresenter`，與批次 1 同檔，順著吃最省           |
| 高   | `2b6d31de`  | 章節彈窗每個章節只跳一次；等待時間除以速度而非乘（#151）                   | `SuggestionsController` 雙方同 blob（見下方說明）             |
| 中   | `f094fabc`  | 拔除舊 SmartTube  donate/feedback 連結與只服務它們的字串                   | 我方 common 同樣有 donations.xml/feedback.xml；會動 values，需逐條比對母檔 |
| 中   | `5e042060`  | 越南語更新                                                               | 純 values-vi，可取差異補我方 values-vi                        |
| 低   | MeeTune 一大批 | 見分類表「mobile/ 專屬」                                                 | 我方 `mobile/` module 未啟用；若要吃需先決定 module 定位      |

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