## 基於 Java 的影像特徵擷取與鳳梨計數演算法實作分析

Implementation and Analysis of Pineapple Counting Algorithm based on Java

## 題目目標
本作業目標是實作一個 Java 程式，輸入一張鳳梨場景影像，輸出可見鳳梨數量的預測值。

挑戰重點包含：
1. 在背景雜訊、遮擋、大小不一的情況下，盡可能準確估計鳳梨數量。
2. 保持演算法可解釋、可重現，並可視覺化偵測結果。

## 程式檔案
1. PineappleCounter.java：主程式，包含影像前處理、平滑、峰值偵測與計數。
2. 0001.jpg：範例輸入影像。
3. result.jpg：程式輸出之標記結果影像（紅色圓圈與中心點）。
4. 執行結果.png：作業執行結果截圖。
5. lecture3.txt：課堂作業說明文字稿。

## 已實作流程
本專案在單一檔案中完成以下流程：
1. 讀取輸入影像（JPG/PNG）。
2. 顏色特徵建立（強化鳳梨偏黃特性，使用 R-B 與 G-B 差異）。
3. 灰階化與 Sobel 邊緣特徵計算。
4. 顏色與邊緣特徵加權融合成特徵圖。
5. 二維均值平滑（先水平再垂直）。
6. 以平均值門檻 + 區域極大值法尋找候選中心。
7. 輸出計數結果並將偵測位置繪製至影像。

## 設計重點
1. 使用顏色差異（r-b、g-b）降低背景干擾，聚焦鳳梨主體色彩。
2. 加入 Sobel 邊緣資訊，補足單純顏色特徵在光照變化下的不足。
3. 使用可調參數：
   - expectedRadius = imageWidth / 50
   - thresholdMultiplier = 1.20
4. 在輸出圖上繪製紅色圓圈，便於人工檢查誤檢與漏檢。

## 時間複雜度分析
令影像寬度為 W、高度為 H，平滑半徑為 r，峰值搜尋半徑為 s。

1. preprocess(img)
   - 逐像素顏色/灰階計算：O(W * H)
   - 邊緣與融合：O(W * H)
   - 總計：O(W * H)

2. smooth2D(map, radius)
   - 水平平滑：每個像素掃描 (2r+1) 視窗，O(W * H * r)
   - 垂直平滑：O(W * H * r)
   - 總計：O(W * H * r)

3. find2DPeaks(map, searchRadius, thresholdMultiplier)
   - 平均值計算：O(W * H)
   - 每點局部極大值判斷：O(W * H * s^2)
   - 總計：O(W * H * s^2)

4. 整體主導項
   - O(W * H * (r + s^2))

## 執行方式
在作業資料夾執行：

```bash
javac PineappleCounter.java
java PineappleCounter 0001.jpg
```

若不帶參數，預設讀取 `0001.jpg`：

```bash
java PineappleCounter
```

## 執行結果
以下為實際執行輸出（使用 0001.jpg）：

```text
Predicted Pineapple Count: 118
Result image saved to: C:\Users\user\OneDrive\Desktop\JAVA ALL Assignment\java_Assignment 0324\result.jpg
```

## 輸出視覺化
- 程式會輸出 `result.jpg`，以紅色圓圈標示每個偵測中心。
- 可搭配 `執行結果.png` 進行報告展示。

若在 GitHub 檢視，可直接嵌入圖片：

```markdown
![Detection Result](result.jpg)
![Run Screenshot](執行結果.png)
```

## 可調參數與建議
1. thresholdMultiplier（目前 1.20）
   - 調高：減少誤檢，但可能增加漏檢。
   - 調低：減少漏檢，但可能增加誤檢。

2. expectedRadius（目前為影像寬度 / 50）
   - 影像解析度或拍攝距離改變時，建議同步調整。

3. smooth2D 半徑（目前為 expectedRadius / 2）
   - 增大可抑制雜訊，但可能模糊鄰近目標。

## 結論
本作業以「顏色特徵 + 邊緣特徵 + 二維峰值偵測」建立一個可解釋且可視覺化的 Java 基線方法。程式可快速完成單張影像計數，並提供結果圖方便人工驗證。後續可再加入群聚合併、尺度自適應與多階段門檻策略，進一步提升遮擋場景下的計數穩定度。