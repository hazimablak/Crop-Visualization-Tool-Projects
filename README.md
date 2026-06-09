# Kırpma Görselleştirme Aracı (Clipping Visualization Tool)

**Hazırlayan:** Hazım Ablak | **No:** 230304032  
**Ders:** BMH304 Bilgisayar Grafikleri  

## Proje Özeti
Bu dönem projesi, bilgisayar grafiklerinin temel yapı taşlarından biri olan 'kırpma' (clipping) algoritmalarının, interaktif bir görselleştirme ortamında simüle edilmesini ve matematiksel analizini hedeflemektedir. Çalışma üç temel aşamadan oluşmaktadır; ilk aşamada, dünya penceresi ile görüş alanı (viewport) arasındaki koordinat dönüşümleri, Y-Flip (dikey simetri) parametreleri de dahil edilerek el hesapları ve kod çıktıları üzerinden doğrulanmıştır. İkinci aşamada, Cohen-Sutherland algoritması kullanılarak çizgilerin kırpılma süreci; dejenere noktalar, tam köşe temasları ve tam dış bölge çizgileri gibi altı farklı uç durum (edge case) üzerinden bölge kodu ve kesişim analizi ile detaylandırılmıştır. Üçüncü aşamada ise Sutherland-Hodgman algoritması ile çokgen kırpma işlemleri gerçekleştirilmiş; konveks poligonların yanı sıra, algoritmanın topolojik kısıtlarını gösteren konkav (U-şekli) poligonlar üzerinde çalışılmıştır. Bu analizler, 'Shoelace' (Bağcık) formülü ile alan hesabı ve performans testleri ile desteklenmiş; algoritmaların sadece çalışması değil, aynı zamanda matematiksel ve teorik geçerliliği raporlanmıştır.

## Klasör Yapısı ve Dosyalar
Proje klasöründe, kodların ve analizlerin yerleşimi şu şekildedir:

```text
/230304032_Hazim_Ablak_KırpmaProjesi
│
├── src/
│   └── CropVisualizationToolProjects.java   <-- Projenin ana kaynak kodları
│
├── Kirpma_Gorsellestirme_Raporu.pdf        <-- Görev 1, 2, 3 Analiz ve El Hesaplamaları
│
├── README.md                               <-- Proje hakkında bu kılavuz
└── pom.xml                                 <-- Proje yapılandırma dosyası