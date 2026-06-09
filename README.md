# ✂️ Clipping Visualization Tool / Kırpma Görselleştirme Aracı

An interactive computer graphics visualization tool. / İnteraktif bilgisayar grafikleri görselleştirme ve analiz aracı.

<details>
<summary>🇹🇷 <b>Türkçe (Turkish)</b></summary>

<br>

## Proje Hakkında
Bu proje, bilgisayar grafiklerindeki temel kırpma (clipping) algoritmalarını interaktif bir ortamda görselleştirmek ve matematiksel olarak analiz etmek amacıyla **Processing (Java)** kullanılarak geliştirilmiştir. 

### 🚀 Özellikler
* **Koordinat Dönüşümleri:** Dünya (Window) ve Ekran (Viewport) arası lineer haritalama ve Y-Flip (dikey simetri) uyarlaması.
* **Cohen-Sutherland Çizgi Kırpma:** Bölge kodları (Outcodes), AND/OR mantık testleri ve 6 farklı uç durum (edge case) çizgisinin adım adım simülasyonu.
* **Sutherland-Hodgman Çokgen Kırpma:** Dışbükey (Convex) ve içbükey (Concave/U-Şekli) çokgen kırpma işlemleri.
* **Akademik Analiz:** Shoelace (Bağcık) formülü ile anlık alan hesaplaması, topolojik hata analizi ve 1000 nesnelik milisaniyelik performans (hız) testi.

### 💻 Kurulum ve Çalıştırma
1. [Processing IDE](https://processing.org/download/)'yi bilgisayarınıza indirin.
2. `src/CropVisualizationToolProjects.java` dosyasını Processing IDE ile açın.
3. Menüden **Run** butonuna basarak projeyi başlatın.

</details>

<details>
<summary>🇬🇧 <b>English</b></summary>

<br>

## About the Project
This project is developed using **Processing (Java)** to interactively visualize and mathematically analyze fundamental clipping algorithms in computer graphics.

### 🚀 Features
* **Coordinate Transformations:** Linear mapping between Window and Viewport with Y-Flip (vertical symmetry) integration.
* **Cohen-Sutherland Line Clipping:** Step-by-step simulation of outcodes, AND/OR logic tests, and 6 different edge case scenarios.
* **Sutherland-Hodgman Polygon Clipping:** Clipping operations for both Convex and Concave (U-Shape) polygons.
* **Academic Analysis:** Real-time area calculation using the Shoelace formula, topological error analysis for concave shapes, and a 1000-object millisecond performance test.

### 💻 How to Run
1. Download the [Processing IDE](https://processing.org/download/).
2. Open the `src/CropVisualizationToolProjects.java` file using the Processing IDE.
3. Click the **Run** button to launch the application.

</details>

---
*Developed by Hazım Ablak | Siirt University, Computer Engineering*