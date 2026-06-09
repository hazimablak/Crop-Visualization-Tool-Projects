import processing.core.PApplet;
import processing.core.PVector;
import processing.core.PFont;
import java.util.ArrayList;

public class CropVisualizationToolProjects extends PApplet {
    int screenState = 0; // 0: Ana Menü, 1: Görev 1, 2: Görev 2, 3: Görev 3
    PVector[] orbs;
    PVector[] orbSpeeds;
    int[] orbColors;
    PFont mainFont;
    boolean showModal = false;
    boolean showModalTask2 = false; // Görev 2 hesaplama modali
    int task2AnimationStep = 0; // Görev 2 animasyon adımı
    ArrayList<float[]> customLinesT2 = new ArrayList<float[]>(); // Görev 2 dinamik çizgiler
    boolean isDraggingT2 = false;
    float dragStartWx = 0f, dragStartWy = 0f;
    ArrayList<PVector> customPoints = new ArrayList<PVector>(); // Dinamik kullanıcı noktaları

    // Görev 3 Değişkenleri
    boolean showModalTask3 = false;
    int task3AnimationStep = 0; // 0: Orijinal, 1: Sol, 2: Sağ, 3: Alt, 4: Üst
    ArrayList<PVector> customPolygonT3 = new ArrayList<PVector>();
    boolean isPolygonClosedT3 = false;
    boolean isUConcaveLoadedT3 = false;

    // Dinamik Kırpma Penceresi Sınırları (Köşelerden sürükleyerek boyutlandırılabilir)
    float clipXMin = 2.0f;
    float clipYMin = 2.0f;
    float clipXMax = 8.0f;
    float clipYMax = 6.0f;
    boolean isDraggingCorner = false;
    int draggedCornerIndex = -1; // 0: sol-alt, 1: sol-üst, 2: sağ-üst, 3: sağ-alt

    // 1000 Çizgi Hız Testi Sonucu (Milisaniye)
    float lastTestTimeMs = -1.0f;
    
    // Dinamik Akademik Log Listesi
    ArrayList<String> logEntries = new ArrayList<String>();

    // Çizgi etiketlerinin arkasına koyu okunabilir kutu çizen metot
    void drawLabelWithBox(String label, float x, float y, int textColor, int boxColor) {
        pushStyle();
        textSize(13);
        rectMode(CENTER);
        float tw = textWidth(label);
        float th = 16;
        
        noStroke();
        fill(boxColor);
        rect(x + tw/2f + 4, y, tw + 10, th + 4, 4);
        
        fill(textColor);
        textAlign(LEFT, CENTER);
        text(label, x + 4, y - 1);
        popStyle();
    }

    // Bölge kodu şablonu çizen görsel grid metodu (Dinamik analizli versiyon)
    void drawRegionCodeTemplate(float tx, float ty, float tw, float th, int code1, int code2) {
        pushStyle();
        rectMode(CENTER);
        fill(15, 22, 48, 200);
        stroke(255, 45);
        rect(tx, ty, tw, th, 8);
        
        float cellW = tw / 3f;
        float cellH = th / 3f;
        
        String[][] codes = {
            {"1001", "1000", "1010"},
            {"0001", "0000", "0010"},
            {"0101", "0100", "0110"}
        };
        
        stroke(255, 20);
        strokeWeight(1f);
        line(tx - tw/6f, ty - th/2f, tx - tw/6f, ty + th/2f);
        line(tx + tw/6f, ty - th/2f, tx + tw/6f, ty + th/2f);
        line(tx - tw/2f, ty - th/6f, tx + tw/2f, ty - th/6f);
        line(tx - tw/2f, ty + th/6f, tx + tw/2f, ty + th/6f);
        
        textAlign(CENTER, CENTER);
        textSize(th * 0.12f);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                float cx = tx + (c - 1) * cellW;
                float cy = ty + (r - 1) * cellH;
                
                // Etiket Netleştirme: Sayıların arkasına yarı saydam koyu kutu ekleme
                pushStyle();
                rectMode(CENTER);
                fill(0, 80);
                noStroke();
                rect(cx, cy, cellW - 6, cellH - 6, 4);
                popStyle();
                
                // Hücreye karşılık gelen bölge kodunun sayısal değerini hesaplama
                int cellCode = 0;
                if (r == 0) cellCode |= 8;      // TOP (1000)
                else if (r == 2) cellCode |= 4; // BOTTOM (0100)
                if (c == 0) cellCode |= 1;      // LEFT (0001)
                else if (c == 2) cellCode |= 2; // RIGHT (0010)
                
                // Dinamik Vurgu: Animasyon sırasında çizginin uç noktaları bu bölgedeyse parlak sarı çerçeve çiz
                if (task2AnimationStep > 0 && (cellCode == code1 || cellCode == code2)) {
                    pushStyle();
                    noFill();
                    stroke(255, 255, 0); // Parlak Sarı
                    strokeWeight(2.0f);
                    rectMode(CENTER);
                    rect(cx, cy, cellW - 4, cellH - 4, 4);
                    popStyle();
                }
                
                if (r == 1 && c == 1) {
                    fill(0, 255, 255); // İçerde: Neon Cyan
                } else {
                    fill(200, 220, 255, 180);
                }
                text(codes[r][c], cx, cy - 2);
            }
        }
        
        fill(255, 180);
        textSize(th * 0.10f);
        text("BÖLGE ŞABLONU", tx, ty - th/2f - 12);
        popStyle();
    }

    // Ders Notu Grid (10x10 Izgara) Arka Plan Çizici
    void drawBoxGrid(float boxX, float boxY, float boxW, float boxH) {
        pushStyle();
        stroke(200, 50); // Hafif gri ve yarı saydam çizgiler
        strokeWeight(1.0f);
        for (int i = 0; i <= 10; i++) {
            // Dikey koordinat çizgileri (x = i)
            float x = mapT2X(i, boxX, boxW);
            line(x, mapT2Y(0, boxY, boxH), x, mapT2Y(10, boxY, boxH));
            
            // Yatay koordinat çizgileri (y = i)
            float y = mapT2Y(i, boxY, boxH);
            line(mapT2X(0, boxX, boxW), y, mapT2X(10, boxX, boxW), y);
        }
        popStyle();
    }

    // Belirgin Beyaz Çerçeve Çizici
    void drawBoxBorder(float boxX, float boxY, float boxW, float boxH) {
        pushStyle();
        stroke(255); // Prominent belirgin beyaz kenarlık
        strokeWeight(2.0f);
        noFill();
        float x0 = mapT2X(0, boxX, boxW);
        float x10 = mapT2X(10, boxX, boxW);
        float y0 = mapT2Y(0, boxY, boxH);
        float y10 = mapT2Y(10, boxY, boxH);
        rectMode(CORNERS);
        rect(x0, y10, x10, y0);
        popStyle();
    }

    // Bölge kodunu ikili (binary) metne dönüştüren yardımcı metot (Örn: 9 -> 1001)
    String getOutcodeString(int code) {
        return "" + ((code & 8) != 0 ? '1' : '0') + 
                    ((code & 4) != 0 ? '1' : '0') + 
                    ((code & 2) != 0 ? '1' : '0') + 
                    ((code & 1) != 0 ? '1' : '0');
    }

    public void settings() {
        size(1000, 700);
    }

    public void setup() {
        surface.setResizable(true);
        surface.setTitle("Kırpma Görselleştirme Aracı");
        
        mainFont = createFont("Arial", 32, true);
        textFont(mainFont);
        
        orbs = new PVector[3];
        orbSpeeds = new PVector[3];
        orbColors = new int[]{color(0, 50, 150, 100), color(100, 0, 150, 100), color(0, 100, 100, 100)};
        
        for (int i = 0; i < 3; i++) {
            orbs[i] = new PVector(random(width), random(height));
            orbSpeeds[i] = new PVector(random(-1, 1), random(-1, 1));
        }
    }

    public void draw() {
        drawModernBackground();
        
        if (screenState == 0) {
            drawMainMenu();
        } else if (screenState == 1) { 
            drawTask1();
        } else if (screenState == 2) {
            drawTask2();
        } else if (screenState == 3) {
            drawTask3();
        } else {
            fill(255);
            textAlign(CENTER, CENTER);
            text("GÖREV " + screenState + " (Yapım Aşamasında)\n(Geri dönmek için tıklayın)", width / 2, height / 2);
        }
    }

    void drawModernBackground() {
        background(10, 15, 35);
        noStroke();
        
        for (int i = 0; i < orbs.length; i++) {
            orbs[i].add(orbSpeeds[i]);
            if (orbs[i].x < 0 || orbs[i].x > width) orbSpeeds[i].x *= -1;
            if (orbs[i].y < 0 || orbs[i].y > height) orbSpeeds[i].y *= -1;
            
            for (int r = 400; r > 0; r -= 20) {
                fill(orbColors[i], map(r, 0, 400, 15, 0));
                ellipse(orbs[i].x, orbs[i].y, r, r);
            }
        }
    }

    void drawMainMenu() {
        textAlign(CENTER, CENTER);
        fill(255);
        textSize(width * 0.036f);
        text("KIRPMA GÖRSELLEŞTİRME ARACI", width / 2, height * 0.2f);
        
        drawGlassButton("GÖREV 1", width / 2, height * 0.45f, width * 0.3f, height * 0.08f, 1);
        drawGlassButton("GÖREV 2", width / 2, height * 0.58f, width * 0.3f, height * 0.08f, 2);
        drawGlassButton("GÖREV 3", width / 2, height * 0.71f, width * 0.3f, height * 0.08f, 3);
    }

    void drawGlassButton(String label, float x, float y, float w, float h, int targetState) {
        boolean hover = mouseX > x - w/2 && mouseX < x + w/2 && mouseY > y - h/2 && mouseY < y + h/2;
        
        rectMode(CENTER);
        if (hover) {
            noStroke();
            fill(0, 150, 255, 35);
            rect(x, y, w + 4, h + 4, 16);
            
            fill(255, 255, 255, 75);
            stroke(0, 255, 230, 220);
            strokeWeight(1.6f);
        } else {
            fill(20, 28, 55, 130);
            stroke(255, 255, 255, 75);
            strokeWeight(1.1f);
        }
        rect(x, y, w, h, 14);
        
        if (hover) fill(0, 255, 230); else fill(255, 230);
        textSize(h * 0.38f);
        textAlign(CENTER, CENTER);
        text(label, x, y - 2);
    }

    // =========================================================================
    // GÖREV 1 (KUSURSUZ VE İNTERAKTİF VERSİYON)
    // =========================================================================
    void drawTask1() {
        drawBackButton();

        // Üst Ana Başlık
        pushStyle();
        textAlign(CENTER, CENTER);
        textSize(width * 0.019f);
        fill(0, 150, 255, 80);
        text("GÖREV 1: KOORDİNAT DÖNÜŞÜM ANALİZİ (Y-FLIP)", width / 2 + 1, height * 0.08f + 1);
        fill(255);
        text("GÖREV 1: KOORDİNAT DÖNÜŞÜM ANALİZİ (Y-FLIP)", width / 2, height * 0.08f);
        popStyle();

        // 'Hesaplama Adımlarını Göster' Butonu
        float stepBtnX = width / 2;
        float stepBtnY = height * 0.16f;
        float stepBtnW = width * 0.26f;
        float stepBtnH = height * 0.05f;
        boolean stepBtnHover = mouseX > stepBtnX - stepBtnW/2 && mouseX < stepBtnX + stepBtnW/2 && mouseY > stepBtnY - stepBtnH/2 && mouseY < stepBtnY + stepBtnH/2;
                               
        pushStyle();
        rectMode(CENTER);
        if (stepBtnHover) {
            noStroke();
            fill(0, 255, 150, 30);
            rect(stepBtnX, stepBtnY, stepBtnW + 4, stepBtnH + 4, 12);
            fill(25, 45, 40, 190);
            stroke(0, 255, 150, 230);
            strokeWeight(1.5f);
        } else {
            fill(15, 25, 50, 140);
            stroke(255, 255, 255, 80);
            strokeWeight(1f);
        }
        rect(stepBtnX, stepBtnY, stepBtnW, stepBtnH, 10);
        if (stepBtnHover) fill(0, 255, 150); else fill(255, 220);
        textAlign(CENTER, CENTER);
        textSize(stepBtnH * 0.35f);
        text("Hesaplama Adımlarını Göster", stepBtnX, stepBtnY - 1);
        popStyle();

        // Responsive Çerçeveler
        float boxW = width * 0.42f;
        float boxH = height * 0.44f;
        float spacing = width * 0.04f;
        float centerY = height * 0.28f + boxH / 2;
        float leftX = width / 2 - boxW / 2 - spacing / 2;
        float rightX = width / 2 + boxW / 2 + spacing / 2;

        drawGlassBox(leftX, centerY, boxW, boxH, "");
        drawGlassBox(rightX, centerY, boxW, boxH, "");

        pushStyle();
        textAlign(CENTER, BOTTOM);
        textSize(width * 0.015f);
        fill(10, 15, 30, 220);
        text("WINDOW SPACE (xw[-150, 150], yw[-100, 100])", leftX + 1, height * 0.25f + 1);
        fill(255);
        text("WINDOW SPACE (xw[-150, 150], yw[-100, 100])", leftX, height * 0.25f);
        fill(10, 15, 30, 220);
        text("VIEWPORT SPACE (xv[50, 430], yv[30, 290])", rightX + 1, height * 0.25f + 1);
        fill(255);
        text("VIEWPORT SPACE (xv[50, 430], yv[30, 290])", rightX, height * 0.25f);
        popStyle();

        // ÇİZİMLER
        pushStyle();
        String[] pNames = { "P1", "P2", "P3", "P4", "P5" };
        float[] pX = { 0, 150, -150, 75, -30 };
        float[] pY = { 0, 100, -100, -50, 80 };

        float innerMarg = boxW * 0.095f;
        float innerMargY = boxH * 0.11f;
        float ptD = boxH * 0.022f;

        // Sol Kutu İç Çerçeve ve Eksen
        stroke(255, 50);
        strokeWeight(1);
        noFill();
        rectMode(CENTER);
        rect(leftX, centerY, boxW - innerMarg * 2, boxH - innerMargY * 2, 10);
        float originX = (leftX - boxW/2 + innerMarg) + (0 - (-150f)) * (boxW - innerMarg * 2) / 300f;
        float originY = (centerY - boxH/2 + innerMargY) + (100f - 0) * (boxH - innerMargY * 2) / 200f;
        line(leftX - boxW/2 + innerMarg, originY, leftX + boxW/2 - innerMarg, originY);
        line(originX, centerY - boxH/2 + innerMargY, originX, centerY + boxH/2 - innerMargY);

        // Sağ Kutu İç Çerçeve ve Eksen
        stroke(255, 50);
        strokeWeight(1);
        rect(rightX, centerY, boxW - innerMarg * 2, boxH - innerMargY * 2, 10);
        float originRightX = (rightX - boxW/2 + innerMarg) + (240f - 50f) * (boxW - innerMarg * 2) / (430f - 50f);
        float originRightY = (centerY - boxH/2 + innerMargY) + (160f - 30f) * (boxH - innerMargY * 2) / (290f - 30f);
        line(rightX - boxW/2 + innerMarg, originRightY, rightX + boxW/2 - innerMarg, originRightY);
        line(originRightX, centerY - boxH/2 + innerMargY, originRightX, centerY + boxH/2 - innerMargY);

        // Orijinal Nokta Koordinatları
        float[] leftDrawXs = new float[5];
        float[] leftDrawYs = new float[5];
        float[] rightDrawXs = new float[5];
        float[] rightDrawYs = new float[5];
        float[] xvs = new float[5];
        float[] yvs = new float[5];

        for (int i = 0; i < 5; i++) {
            float wx = pX[i];
            float wy = pY[i];
            leftDrawXs[i] = (leftX - boxW/2 + innerMarg) + (wx - (-150f)) * (boxW - innerMarg * 2) / 300f;
            leftDrawYs[i] = (centerY - boxH/2 + innerMargY) + (100f - wy) * (boxH - innerMargY * 2) / 200f;

            xvs[i] = mapX(wx);
            yvs[i] = mapY(wy);
            rightDrawXs[i] = (rightX - boxW/2 + innerMarg) + (xvs[i] - 50f) * (boxW - innerMarg * 2) / (430f - 50f);
            rightDrawYs[i] = (centerY - boxH/2 + innerMargY) + (yvs[i] - 30f) * (boxH - innerMargY * 2) / (290f - 30f);
        }

        // Dinamik Kullanıcı Noktaları Koordinatları
        int customCount = customPoints.size();
        float[] custLeftDrawXs = new float[customCount];
        float[] custLeftDrawYs = new float[customCount];
        float[] custRightDrawXs = new float[customCount];
        float[] custRightDrawYs = new float[customCount];
        float[] custXvs = new float[customCount];
        float[] custYvs = new float[customCount];

        for (int i = 0; i < customCount; i++) {
            PVector p = customPoints.get(i);
            custLeftDrawXs[i] = (leftX - boxW/2 + innerMarg) + (p.x - (-150f)) * (boxW - innerMarg * 2) / 300f;
            custLeftDrawYs[i] = (centerY - boxH/2 + innerMargY) + (100f - p.y) * (boxH - innerMargY * 2) / 200f;

            custXvs[i] = mapX(p.x);
            custYvs[i] = mapY(p.y);
            custRightDrawXs[i] = (rightX - boxW/2 + innerMarg) + (custXvs[i] - 50f) * (boxW - innerMarg * 2) / (430f - 50f);
            custRightDrawYs[i] = (centerY - boxH/2 + innerMargY) + (custYvs[i] - 30f) * (boxH - innerMargY * 2) / (290f - 30f);
        }

        // Katman 1: Eşleştirme Çizgileri
        stroke(255, 255, 255, 45);
        strokeWeight(1.0f);
        for (int i = 0; i < 5; i++) {
            line(leftDrawXs[i], leftDrawYs[i], rightDrawXs[i], rightDrawYs[i]);
        }
        stroke(255, 255, 255, 30);
        strokeWeight(0.8f);
        for (int i = 0; i < customCount; i++) {
            line(custLeftDrawXs[i], custLeftDrawYs[i], custRightDrawXs[i], custRightDrawYs[i]);
        }

        // Font boyutu ayarı (Tost makinesi yazısını düzeltme)
        float fontSize = boxH * 0.03f; 

        // Katman 2: Sol Kutu
        for (int i = 0; i < 5; i++) {
            drawGlowingPoint(leftDrawXs[i], leftDrawYs[i], ptD, color(240, 255, 0));
            drawTextWithShadow(pNames[i] + " (" + (int)pX[i] + ", " + (int)pY[i] + ")", leftDrawXs[i] + boxH * 0.016f, leftDrawYs[i] - boxH * 0.011f, fontSize, color(255, 253, 220));
        }
        for (int i = 0; i < customCount; i++) {
            PVector p = customPoints.get(i);
            drawGlowingPoint(custLeftDrawXs[i], custLeftDrawYs[i], ptD, color(240, 255, 0));
            drawTextWithShadow("U" + (i+1) + " (" + (int)p.x + ", " + (int)p.y + ")", custLeftDrawXs[i] + boxH * 0.016f, custLeftDrawYs[i] - boxH * 0.011f, fontSize, color(255, 253, 220));
        }

        // Katman 3: Sağ Kutu
        for (int i = 0; i < 5; i++) {
            drawGlowingPoint(rightDrawXs[i], rightDrawYs[i], ptD, color(0, 255, 220));
            drawTextWithShadow(pNames[i] + " (" + nf(xvs[i], 0, 1) + ", " + nf(yvs[i], 0, 1) + ")", rightDrawXs[i] + boxH * 0.016f, rightDrawYs[i] - boxH * 0.011f, fontSize, color(215, 255, 250));
        }
        for (int i = 0; i < customCount; i++) {
            drawGlowingPoint(custRightDrawXs[i], custRightDrawYs[i], ptD, color(0, 255, 220));
            drawTextWithShadow("U" + (i+1) + " (" + nf(custXvs[i], 0, 1) + ", " + nf(custYvs[i], 0, 1) + ")", custRightDrawXs[i] + boxH * 0.016f, custRightDrawYs[i] - boxH * 0.011f, fontSize, color(215, 255, 250));
        }
        popStyle();

        // Alt Panel: TEORİK BİLGİ PANELİ
        float infoW = width * 0.88f;
        float infoH = height * 0.14f;
        float infoX = width / 2;
        float infoY = height * 0.84f;
        drawGlassBox(infoX, infoY, infoW, infoH, "TEORİK BİLGİ PANELİ");

        pushStyle();
        fill(255, 220);
        textAlign(CENTER, CENTER);
        textSize(infoH * 0.12f);
        text("Formüller:   xv = 50 + (xw + 150) * (380 / 300)   |   yv = 290 - (yw - (-100)) * (260 / 200) (Y-FLIP)", infoX, infoY - infoH * 0.20f);
        fill(0, 255, 180, 220);
        textSize(infoH * 0.11f);
        text("Sonuçlar:  P1(0,0)->(240,160)  |  P2(150,100)->(430,30)  |  P3(-150,-100)->(50,290)  |  P4(75,-50)->(335,225)  |  P5(-30,80)->(202,56)", infoX, infoY + infoH * 0.05f);
        
        // Kısayol Bilgisi
        fill(100, 255, 255, 180);
        textSize(infoH * 0.09f);
        text("Kullanım Kısayolları: Sol Tık = Dinamik Nokta Ekle  |  [C] Tuşu = Dinamik Noktaları Temizle", infoX, infoY + infoH * 0.28f);
        popStyle();

        if (showModal) drawCalculationModal();
    }

    // =========================================================================
    // GÖREV 2: COHEN-SUTHERLAND ÇİZGİ KIRPMA (YENİ ALTYAPI)
    // =========================================================================
    void drawTask2() {
        drawBackButton();

        // Aktif çizginin koordinatlarını ve bölge kodlarını belirleme (Dinamik Şablon Vurgusu İçin)
        float ax = 0f, ay = 0f, bx = 0f, by = 0f;
        String lineName = "";
        if (task2AnimationStep == 1) { ax = 2f; ay = 2f; bx = 8f; by = 6f; lineName = "(a)"; }
        else if (task2AnimationStep == 2) { ax = 2f; ay = 4f; bx = 8f; by = 4f; lineName = "(b)"; }
        else if (task2AnimationStep == 3) { ax = 5f; ay = 2f; bx = 5f; by = 10f; lineName = "(c)"; }
        else if (task2AnimationStep == 4) { ax = 1f; ay = 1f; bx = 1f; by = 5f; lineName = "(d)"; }
        else if (task2AnimationStep == 5) { ax = 0f; ay = 0f; bx = 10f; by = 8f; lineName = "(e)"; }
        else if (task2AnimationStep == 6) { ax = 5f; ay = 5f; bx = 5f; by = 5f; lineName = "(f)"; }

        int code1 = -1;
        int code2 = -1;
        if (task2AnimationStep > 0) {
            code1 = computeOutCode(ax, ay);
            code2 = computeOutCode(bx, by);
        }

        // Üst Başlık
        pushStyle();
        textAlign(CENTER, CENTER);
        textSize(width * 0.019f);
        fill(0, 150, 255, 80);
        text("GÖREV 2: COHEN-SUTHERLAND ÇİZGİ KIRPMA (EDGE CASES)", width / 2 + 1, height * 0.08f + 1);
        fill(255);
        text("GÖREV 2: COHEN-SUTHERLAND ÇİZGİ KIRPMA (EDGE CASES)", width / 2, height * 0.08f);
        popStyle();

        // Responsive Çerçeveler (Dikey yerleşim ve yükseklik optimize edildi)
        float boxW = width * 0.42f;
        float boxH = height * 0.36f; // Yükseklik ferah bir alan için küçültüldü
        float spacing = width * 0.04f;
        float centerY = height * 0.28f + boxH / 2; // Kutular yukarı çekildi

        float leftX = width / 2 - boxW / 2 - spacing / 2;
        float rightX = width / 2 + boxW / 2 + spacing / 2;

        float innerMarg = boxW * 0.1f;
        float innerMargY = boxH * 0.1f;

        drawGlassBox(leftX, centerY, boxW, boxH, "");
        drawGlassBox(rightX, centerY, boxW, boxH, "");

        // Ders Notu Arka Planı (Grid) ve Sınır Çerçeveleri Çizimi
        drawBoxGrid(leftX, centerY, boxW, boxH);
        drawBoxGrid(rightX, centerY, boxW, boxH);
        
        drawBoxBorder(leftX, centerY, boxW, boxH);
        drawBoxBorder(rightX, centerY, boxW, boxH);

        // Hizalama: Şablonu sol kutunun (Orijinal Çizgiler) üst-sol boşluğuna konumlandırma (sınırlarla çakışmaz)
        float tempW = width * 0.085f;
        float tempH = height * 0.15f;
        float tempX = leftX - boxW / 2 + tempW / 2;
        float tempY = centerY - boxH / 2 - tempH / 2 - 25;
        drawRegionCodeTemplate(tempX, tempY, tempW, tempH, code1, code2);

        // 'HESAPLAMALARI GÖSTER' ve '1000 Çizgi Hız Testi' Butonları (Sırasıyla sağ ve sol ekranların tam tepesinde)
        float stepBtnX = rightX;
        float testBtnX = leftX;
        float stepBtnY = height * 0.155f;
        float stepBtnW = width * 0.22f;
        float stepBtnH = height * 0.045f;
        float testBtnW = stepBtnW;
        float testBtnH = stepBtnH;
        
        boolean stepBtnHover = mouseX > stepBtnX - stepBtnW/2 && mouseX < stepBtnX + stepBtnW/2 && mouseY > stepBtnY - stepBtnH/2 && mouseY < stepBtnY + stepBtnH/2;
        boolean testBtnHover = mouseX > testBtnX - testBtnW/2 && mouseX < testBtnX + testBtnW/2 && mouseY > stepBtnY - stepBtnH/2 && mouseY < stepBtnY + stepBtnH/2;
                               
        // 1. HESAPLAMALARI GÖSTER Butonu (Sağ kutunun tepesi)
        pushStyle();
        rectMode(CENTER);
        if (stepBtnHover) { 
            fill(0, 150, 255, 180); // Parlak Mavi
            stroke(0, 255, 230); // Neon Camgöbeği
            strokeWeight(1.8f);
        } else { 
            fill(15, 22, 48, 160);
            stroke(0, 150, 255, 180);
            strokeWeight(1.2f);
        }
        rect(stepBtnX, stepBtnY, stepBtnW, stepBtnH, 10);
        if (stepBtnHover) fill(255); else fill(200, 240, 255);
        textAlign(CENTER, CENTER);
        textSize(stepBtnH * 0.38f); 
        text("HESAPLAMALARI GÖSTER", stepBtnX, stepBtnY - 1);
        popStyle();

        // 2. 1000 Çizgi Hız Testi Butonu (Sol kutunun tepesi)
        pushStyle();
        rectMode(CENTER);
        if (testBtnHover) { 
            fill(255, 180, 0, 180); // Parlak Sarı/Turuncu
            stroke(255, 220, 0);
            strokeWeight(1.8f);
        } else { 
            fill(15, 22, 48, 160);
            stroke(255, 180, 0, 120);
            strokeWeight(1.2f);
        }
        rect(testBtnX, stepBtnY, testBtnW, stepBtnH, 10);
        if (testBtnHover) fill(255); else fill(255, 235, 200);
        textAlign(CENTER, CENTER);
        textSize(stepBtnH * 0.38f); 
        text("1000 Çizgi Hız Testi", testBtnX, stepBtnY - 1);
        popStyle();

        // Test sonucu gösterimi (Tam ortada, iki butonun arasında)
        if (lastTestTimeMs >= 0f) {
            pushStyle();
            textAlign(CENTER, CENTER);
            textSize(height * 0.021f);
            fill(0, 255, 120); // Parlak yeşil
            text("Hız Testi: " + nf(lastTestTimeMs, 0, 4) + " ms", width / 2, height * 0.205f);
            popStyle();
        }

        // Kutu Başlıkları (Kutuların Hemen Tepesinde, Orantılı)
        pushStyle();
        textAlign(CENTER, BOTTOM);
        textSize(width * 0.015f);
        fill(10, 15, 30, 220);
        text("ORİJİNAL ÇİZGİLER (Pencere: 2,2 -> 8,6)", leftX + 1, centerY - boxH / 2 - 14);
        fill(255);
        text("ORİJİNAL ÇİZGİLER (Pencere: 2,2 -> 8,6)", leftX, centerY - boxH / 2 - 15);

        fill(10, 15, 30, 220);
        text("KIRPILMIŞ ÇİZGİLER (Cohen-Sutherland)", rightX + 1, centerY - boxH / 2 - 14);
        fill(255);
        text("KIRPILMIŞ ÇİZGİLER (Cohen-Sutherland)", rightX, centerY - boxH / 2 - 15);
        popStyle();

        // Giyotin (Kırpma) Pencerelerinin Çizimi
        drawClippingWindow(leftX, centerY, boxW, boxH);
        drawClippingWindow(rightX, centerY, boxW, boxH);

        // --- 6 ADET TEST ÇİZGİSİNİN ÇİZİLMESİ (SOL KUTU) ---
        pushStyle();
        strokeWeight(2.0f);
        textSize(boxH * 0.05f); // Okunabilir dinamik etiket fontu
        float ptD = boxH * 0.03f; // Responsive Nokta Çapı

        // (a) A(2,2) -> B(8,6) [Köşeden köşeye] - Parlak Neon Sarı
        float ax1 = mapT2X(2f, leftX, boxW);
        float ay1 = mapT2Y(2f, centerY, boxH);
        float ax2 = mapT2X(8f, leftX, boxW);
        float ay2 = mapT2Y(6f, centerY, boxH);
        stroke(255, 240, 0); // Neon Sarı
        line(ax1, ay1, ax2, ay2);
        drawLabelWithBox("(a)", ax2 + 8, ay2, color(255, 240, 0), color(10, 15, 30, 220));

        // (b) A(2,4) -> B(8,4) [Sol kenardan sağa] - Parlak Neon Pembe
        float bx1 = mapT2X(2f, leftX, boxW);
        float by1 = mapT2Y(4f, centerY, boxH);
        float bx2 = mapT2X(8f, leftX, boxW); 
        float by2 = mapT2Y(4f, centerY, boxH);
        stroke(255, 50, 150); // Neon Pembe
        line(bx1, by1, bx2, by2);
        drawLabelWithBox("(b)", bx2 + 8, by2, color(255, 50, 150), color(10, 15, 30, 220));

        // (c) A(5,2) -> B(5,10) [Dikey, üstü geçiyor] - Parlak Neon Turuncu
        float cx1 = mapT2X(5f, leftX, boxW);
        float cy1 = mapT2Y(2f, centerY, boxH);
        float cx2 = mapT2X(5f, leftX, boxW);
        float cy2 = mapT2Y(10f, centerY, boxH);
        stroke(255, 120, 0); // Parlak Turuncu
        line(cx1, cy1, cx2, cy2);
        drawLabelWithBox("(c)", cx2 + 8, cy2, color(255, 120, 0), color(10, 15, 30, 220));

        // (d) A(1,1) -> B(1,5) [Tamamen dışarıda] - Parlak Neon Mor
        float dx1 = mapT2X(1f, leftX, boxW);
        float dy1 = mapT2Y(1f, centerY, boxH);
        float dx2 = mapT2X(1f, leftX, boxW);
        float dy2 = mapT2Y(5f, centerY, boxH);
        stroke(180, 50, 255); // Neon Mor
        line(dx1, dy1, dx2, dy2);
        drawLabelWithBox("(d)", dx2 + 8, dy2, color(180, 50, 255), color(10, 15, 30, 220));

        // (e) A(0,0) -> B(10,8) [Tüm kenarları kesen] - Parlak Neon Yeşil
        float ex1 = mapT2X(0f, leftX, boxW);
        float ey1 = mapT2Y(0f, centerY, boxH);
        float ex2 = mapT2X(10f, leftX, boxW);
        float ey2 = mapT2Y(8f, centerY, boxH);
        stroke(0, 255, 120); // Parlak Yeşil
        line(ex1, ey1, ex2, ey2);
        drawLabelWithBox("(e)", ex2 + 8, ey2, color(0, 255, 120), color(10, 15, 30, 220));

        // (f) A(5,5) -> B(5,5) [Dejenere nokta] - Parlak Kırmızı (Ufak Ellipse)
        float fx = mapT2X(5f, leftX, boxW);
        float fy = mapT2Y(5f, centerY, boxH);
        noStroke();
        fill(255, 50, 50); // Parlak Kırmızı
        ellipse(fx, fy, ptD * 0.8f, ptD * 0.8f);
        drawLabelWithBox("(f)", fx + 8, fy, color(255, 50, 50), color(10, 15, 30, 220));
        popStyle();

        // --- DINAMIK KULLANICI CIZGILERI (SOL KUTU - ORİJİNAL) ---
        pushStyle();
        stroke(255); // Parlak Beyaz
        strokeWeight(1.5f);
        for (float[] l : customLinesT2) {
            float lx1 = mapT2X(l[0], leftX, boxW);
            float ly1 = mapT2Y(l[1], centerY, boxH);
            float lx2 = mapT2X(l[2], leftX, boxW);
            float ly2 = mapT2Y(l[3], centerY, boxH);
            line(lx1, ly1, lx2, ly2);
        }
        // Sürükleme esnasındaki önizleme çizgisi
        if (isDraggingT2) {
            float minX = leftX - boxW/2 + innerMarg;
            float maxX = leftX + boxW/2 - innerMarg;
            float minY = centerY - boxH/2 + innerMargY;
            float maxY = centerY + boxH/2 - innerMargY;
            float curCx = constrain(mouseX, minX, maxX);
            float curCy = constrain(mouseY, minY, maxY);
            stroke(255, 150); // Yarı saydam beyaz
            line(mapT2X(dragStartWx, leftX, boxW), mapT2Y(dragStartWy, centerY, boxH), curCx, curCy);
        }
        popStyle();

        // --- COHEN-SUTHERLAND ÇİZGİ KIRPMA ÇİZİMLERİ (SAĞ KUTU - ADIM ADIM ANİMASYONLU) ---
        pushStyle();
        strokeWeight(2.0f);
        textSize(boxH * 0.05f); // Okunabilir etiket fontu

        // (a) A(2,2) -> B(8,6)
        if (task2AnimationStep >= 1) {
            float[] clipA = clipLine(2f, 2f, 8f, 6f);
            if (clipA[4] == 1.0f) {
                float cax1 = mapT2X(clipA[0], rightX, boxW);
                float cay1 = mapT2Y(clipA[1], centerY, boxH);
                float cax2 = mapT2X(clipA[2], rightX, boxW);
                float cay2 = mapT2Y(clipA[3], centerY, boxH);
                stroke(255, 240, 0); // Neon Sarı
                line(cax1, cay1, cax2, cay2);
                drawLabelWithBox("(a)", cax2 + 8, cay2, color(255, 240, 0), color(10, 15, 30, 220));
            }
        }

        // (b) A(2,4) -> B(8,4)
        if (task2AnimationStep >= 2) { 
            float[] clipB = clipLine(2f, 4f, 8f, 4f);
            if (clipB[4] == 1.0f) {
                float cbx1 = mapT2X(clipB[0], rightX, boxW);
                float cby1 = mapT2Y(clipB[1], centerY, boxH);
                float cbx2 = mapT2X(clipB[2], rightX, boxW);
                float cby2 = mapT2Y(clipB[3], centerY, boxH);
                stroke(255, 50, 150); // Neon Pembe
                line(cbx1, cby1, cbx2, cby2);
                drawLabelWithBox("(b)", cbx2 + 8, cby2, color(255, 50, 150), color(10, 15, 30, 220));
            }
        }

        // (c) A(5,2) -> B(5,10)
        if (task2AnimationStep >= 3) {
            float[] clipC = clipLine(5f, 2f, 5f, 10f);
            if (clipC[4] == 1.0f) {
                float ccx1 = mapT2X(clipC[0], rightX, boxW);
                float ccy1 = mapT2Y(clipC[1], centerY, boxH);
                float ccx2 = mapT2X(clipC[2], rightX, boxW);
                float ccy2 = mapT2Y(clipC[3], centerY, boxH);
                stroke(255, 120, 0); // Neon Turuncu
                line(ccx1, ccy1, ccx2, ccy2);
                drawLabelWithBox("(c)", ccx2 + 8, ccy2, color(255, 120, 0), color(10, 15, 30, 220));
            }
        }

        // (d) A(1,1) -> B(1,5) - Step >= 4 (AND != 0000 -> Reddedildi, çizilmez)
        if (task2AnimationStep >= 4) {
            float[] clipD = clipLine(1f, 1f, 1f, 5f);
            if (clipD[4] == 1.0f) {
                float cdx1 = mapT2X(clipD[0], rightX, boxW);
                float cdy1 = mapT2Y(clipD[1], centerY, boxH);
                float cdx2 = mapT2X(clipD[2], rightX, boxW);
                float cdy2 = mapT2Y(clipD[3], centerY, boxH);
                stroke(180, 50, 255); // Neon Mor
                line(cdx1, cdy1, cdx2, cdy2);
                drawLabelWithBox("(d)", cdx2 + 8, cdy2, color(180, 50, 255), color(10, 15, 30, 220));
            }
        }

        // (e) A(0,0) -> B(10,8)
        if (task2AnimationStep >= 5) { 
            float[] clipE = clipLine(0f, 0f, 10f, 8f);
            if (clipE[4] == 1.0f) {
                float cex1 = mapT2X(clipE[0], rightX, boxW);
                float cey1 = mapT2Y(clipE[1], centerY, boxH);
                float cex2 = mapT2X(clipE[2], rightX, boxW);
                float cey2 = mapT2Y(clipE[3], centerY, boxH);
                stroke(0, 255, 120); // Neon Yeşil
                line(cex1, cey1, cex2, cey2);
                drawLabelWithBox("(e)", cex2 + 8, cey2, color(0, 255, 120), color(10, 15, 30, 220));
            }
        }

        // (f) A(5,5) -> B(5,5) (Nokta)
        if (task2AnimationStep >= 6) {
            float[] clipF = clipLine(5f, 5f, 5f, 5f);
            if (clipF[4] == 1.0f) {                float cfx = mapT2X(clipF[0], rightX, boxW);
                float cfy = mapT2Y(clipF[1], centerY, boxH);
                noStroke();
                fill(255, 50, 50); // Neon Kırmızı
                ellipse(cfx, cfy, ptD * 0.8f, ptD * 0.8f);
                drawLabelWithBox("(f)", cfx + 8, cfy, color(255, 50, 50), color(10, 15, 30, 220));
            }
        }
        popStyle();

        // --- DINAMIK KULLANICI CIZGILERININ KIRPILMIS HALI (SAG KUTU) ---
        pushStyle();
        stroke(255); // Parlak Beyaz
        strokeWeight(1.5f);
        for (float[] l : customLinesT2) { 
            float[] clip = clipLine(l[0], l[1], l[2], l[3]);
            if (clip[4] == 1.0f) {
                float dcx1 = mapT2X(clip[0], rightX, boxW);
                float dcy1 = mapT2Y(clip[1], centerY, boxH);
                float dcx2 = mapT2X(clip[2], rightX, boxW);
                float dcy2 = mapT2Y(clip[3], centerY, boxH);
                line(dcx1, dcy1, dcx2, dcy2);
            }
        }
        popStyle();

        // --- ANİMASYON BÖLGE KODLARI VE ADIM BİLGİ PANELİ ---
        String statusText = "";
        String activeCodeText = "";
        int activeColor = color(255);

        if (task2AnimationStep == 0) {
            statusText = "Yön Tuşları ile Adım Adım İlerleyin [Adım 0/6]";
            activeCodeText = "Animasyonu başlatmak için KLAVYEDE SAĞ OK tuşuna basın.";
            activeColor = color(0, 255, 255);
        } else if (task2AnimationStep == 1) {
            statusText = "Çizgi (a) İşleniyor [Adım 1/6]";
            activeCodeText = "A(2,2) -> Kod: 0000  |  B(8,6) -> Kod: 0000  =>  Trivial Accept (Kabul Edildi)";
            activeColor = color(255, 240, 0);
        } else if (task2AnimationStep == 2) {
            statusText = "Çizgi (b) İşleniyor [Adım 2/6]";
            activeCodeText = "A(2,4) -> Kod: 0000  |  B(8,4) -> Kod: 0000  =>  Trivial Accept (Kabul Edildi)";
            activeColor = color(255, 50, 150);
        } else if (task2AnimationStep == 3) {
            statusText = "Çizgi (c) İşleniyor [Adım 3/6]";
            activeCodeText = "A(5,2) -> Kod: 0000  |  B(5,10) -> Kod: 1000  =>  Üstten Kırpıldı (y=6 Kesişimi)";
            activeColor = color(255, 120, 0);
        } else if (task2AnimationStep == 4) {
            statusText = "Çizgi (d) İşleniyor [Adım 4/6]";
            activeCodeText = "A(1,1) -> Kod: 0101  |  B(1,5) -> Kod: 0001  =>  Trivial Reject (Dışarıda - Çizilmez)";
            activeColor = color(180, 50, 255);
        } else if (task2AnimationStep == 5) {
            statusText = "Çizgi (e) İşleniyor [Adım 5/6]";
            activeCodeText = "A(0,0) -> Kod: 0101  |  B(10,8) -> Kod: 1010  =>  Çoklu Kırpma (Makaslandı)";
            activeColor = color(0, 255, 120);
        } else if (task2AnimationStep == 6) {
            statusText = "Çizgi (f) İşleniyor [Adım 6/6]";
            activeCodeText = "A(5,5) -> Kod: 0000  |  B(5,5) -> Kod: 0000  =>  Nokta Kabul Edildi";
            activeColor = color(255, 50, 50);
        }

        pushStyle();
        textAlign(CENTER, TOP);
        textSize(boxH * 0.045f);
        
        // Shadow
        fill(10, 15, 30, 220);
        text(statusText, rightX + 1.2f, centerY - boxH / 2 + 15 + 1.2f);
        text(activeCodeText, rightX + 1.2f, centerY - boxH / 2 + 35 + 1.2f);
        
        // Foreground
        fill(255); // Parlak Beyaz
        text(statusText, rightX, centerY - boxH / 2 + 15);
        fill(activeColor);
        textSize(boxH * 0.038f);
        text(activeCodeText, rightX, centerY - boxH / 2 + 35);
        popStyle();

        // --- DİNAMİK BÖLGE KODU VE KURAL ANALİZİ GÖSTERİMİ (SAĞ KUTUNUN HEMEN ÜZERİNDE) ---
        if (task2AnimationStep > 0) {
            String code1Str = getOutcodeString(code1);
            String code2Str = getOutcodeString(code2);

            pushStyle();
            textAlign(CENTER, TOP);
            textSize(boxH * 0.042f);
            
            String outcodeText = "İşlenen Çizgi " + lineName + " | A Kod: " + code1Str + " , B Kod: " + code2Str;
            String ruleText = "";
            if ((code1 | code2) == 0) {
                ruleText = "Kural: OR == 0000  =>  Trivial Accept (Kabul Edildi)";
            } else if ((code1 & code2) != 0) {
                ruleText = "Kural: AND != 0000  =>  Trivial Reject (Dışarıda - Reddedildi)";
            } else {
                ruleText = "Kural: AND == 0000 & OR != 0000  =>  Kırpma Gerekiyor (Kesişim Hesaplanıyor)";
            }
            
            // Shadow
            fill(10, 15, 30, 220);
            text(outcodeText, rightX + 1.2f, centerY - boxH / 2 + 55 + 1.2f);
            text(ruleText, rightX + 1.2f, centerY - boxH / 2 + 73 + 1.2f);
            
            // Foreground
            fill(0, 255, 230); // Neon Camgöbeği
            text(outcodeText, rightX, centerY - boxH / 2 + 55);
            fill(255, 240, 0); // Parlak Sarı
            textSize(boxH * 0.036f);
            text(ruleText, rightX, centerY - boxH / 2 + 73);
            popStyle();
        }

        // Analiz Loglarının üretimi
        ArrayList<String> logs = new ArrayList<String>();
        logs.add("LOG: Sistem Başlatıldı. Sınırlar: X[" + nf(clipXMin,0,1) + "," + nf(clipXMax,0,1) + "], Y[" + nf(clipYMin,0,1) + "," + nf(clipYMax,0,1) + "]");
        
        if (task2AnimationStep >= 1) {
            logs.add("LOG: Çizgi (a) işleniyor... A(2,2) ve B(8,6) kodları 0000. OR == 0000 -> Trivial Accept (Kabul Edildi).");
        }
        if (task2AnimationStep >= 2) {
            logs.add("LOG: Çizgi (b) işleniyor... A(2,4) ve B(8,4) kodları 0000. OR == 0000 -> Trivial Accept (Kabul Edildi).");
        }
        if (task2AnimationStep >= 3) {
            logs.add("LOG: Çizgi (c) işleniyor... A(5,2) [0000] - B(5,10) [1000]. Üst sınır kesildi. y=6 kesişimiyle (5,6) kırpıldı.");
        }
        if (task2AnimationStep >= 4) {
            logs.add("LOG: Çizgi (d) işleniyor... A(1,1) [0101] - B(1,5) [0001]. AND = 0001 != 0000 -> Trivial Reject (Reddedildi).");
        }
        if (task2AnimationStep >= 5) {
            logs.add("LOG: Çizgi (e) işleniyor... A(0,0) [0101] - B(10,8) [1010]. Çoklu kırpma uygulandı. Kenarlar makaslandı.");
        }
        if (task2AnimationStep >= 6) {
            logs.add("LOG: Çizgi (f) işleniyor... Dejenere nokta (5,5). Kod: 0000 -> Kabul Edildi.");
        }

        // --- SİMETRİK İKİLİ ALT PANEL DÜZENİ ---
        // 1. Sol Panel: BÖLGE KODLARI VE KESİŞİM ANALİZİ
        float infoW = boxW;
        float infoH = height * 0.14f;
        float infoX = leftX;
        float infoY = height * 0.88f;
        drawGlassBox(infoX, infoY, infoW, infoH, "BÖLGE KODLARI VE KESİŞİM ANALİZİ");

        pushStyle();
        fill(0, 255, 120); // Parlak yeşil font
        textAlign(CENTER, CENTER);
        textSize(infoH * 0.12f);
        text("Kural: TBRL (Top-Bottom-Right-Left)", infoX, infoY - infoH * 0.20f);
        
        fill(255, 220);
        textSize(infoH * 0.10f);
        text("Kırpma: x_min = " + nf(clipXMin,0,1) + ", y_min = " + nf(clipYMin,0,1) + " | x_max = " + nf(clipXMax,0,1) + ", y_max = " + nf(clipYMax,0,1), infoX, infoY + infoH * 0.05f);
        
        fill(100, 255, 255, 180);
        textSize(infoH * 0.09f);
        text("Kısayollar: Sürükle = Çiz/Boyutlandır | [C] = Temizle | Ok Tuşları = Animasyon", infoX, infoY + infoH * 0.30f);
        popStyle();

        // 2. Sağ Panel: ANALİZ LOG PANELİ
        float logW = boxW;
        float logH = height * 0.14f;
        float logX = rightX;
        float logY = height * 0.88f;
        drawGlassBox(logX, logY, logW, logH, "ANALİZ LOG PANELİ");

        pushStyle();
        textAlign(LEFT, TOP);
        textSize(logH * 0.10f);
        
        // Sadece son 4 log satırını gösterelim ki sığsın
        int startIdx = max(0, logs.size() - 4);
        float ly = logY - logH * 0.35f;
        for (int i = startIdx; i < logs.size(); i++) {
            if (i == logs.size() - 1) {
                fill(255, 235, 0); // Son eklenen log sarı renkli parlasın
            } else {
                fill(200, 220, 255, 180); // Eski loglar soluk camgöbeği/mavi
            }
            text("> " + logs.get(i), logX - logW * 0.46f, ly);
            ly += logH * 0.20f;
        }
        popStyle();

        if (showModalTask2) drawCalculationModalTask2();
    }

    // Görev 2 İçin Haritalama Fonksiyonları
    float mapT2X(float val, float boxX, float boxW) {
        float innerMarg = boxW * 0.1f;
        return (boxX - boxW/2 + innerMarg) + (val - 0) * (boxW - innerMarg * 2) / 10f;
    }
    float mapT2Y(float val, float boxY, float boxH) {
        float innerMargY = boxH * 0.1f;
        // Y-Flip: 0 aşağıda, 10 yukarıda
        return (boxY + boxH/2 - innerMargY) - (val - 0) * (boxH - innerMargY * 2) / 10f;
    }

    // Görev 2 Kırpma Penceresi Çizici
    void drawClippingWindow(float boxX, float boxY, float boxW, float boxH) {
        float xMinPix = mapT2X(clipXMin, boxX, boxW);
        float xMaxPix = mapT2X(clipXMax, boxX, boxW);
        float yMinPix = mapT2Y(clipYMin, boxY, boxH); // Alt kenar (piksel olarak büyük)
        float yMaxPix = mapT2Y(clipYMax, boxY, boxH); // Üst kenar (piksel olarak küçük)

        pushStyle();
        stroke(0, 255, 255); // Neon Camgöbeği
        strokeWeight(2);
        fill(0, 255, 255, 15); // Hafif parlayan iç dolgu
        rectMode(CORNERS);
        rect(xMinPix, yMaxPix, xMaxPix, yMinPix); // corners -> (x1, y1, x2, y2)

        // Köşe sürükleme alanlarını belli eden küçük halkalar çiz
        fill(0, 255, 255);
        noStroke();
        ellipse(xMinPix, yMinPix, 8, 8);
        ellipse(xMinPix, yMaxPix, 8, 8);
        ellipse(xMaxPix, yMaxPix, 8, 8);
        ellipse(xMaxPix, yMinPix, 8, 8);

        fill(255);
        textSize(boxH * 0.035f);
        textAlign(LEFT, BOTTOM);
        text("(" + nf(clipXMin, 0, 1) + "," + nf(clipYMax, 0, 1) + ")", xMinPix - boxW * 0.05f, yMaxPix - 5);
        text("(" + nf(clipXMax, 0, 1) + "," + nf(clipYMax, 0, 1) + ")", xMaxPix + 5, yMaxPix - 5);
        textAlign(LEFT, TOP);
        text("(" + nf(clipXMin, 0, 1) + "," + nf(clipYMin, 0, 1) + ")", xMinPix - boxW * 0.05f, yMinPix + 5);
        text("(" + nf(clipXMax, 0, 1) + "," + nf(clipYMin, 0, 1) + ")", xMaxPix + 5, yMinPix + 5);
        popStyle();
    }

    // Köşe sürükleme algılama fonksiyonu
    int getCornerIndexAt(float mx, float my, float leftX, float centerY, float boxW, float boxH) {
        float x1 = mapT2X(clipXMin, leftX, boxW);
        float x2 = mapT2X(clipXMax, leftX, boxW);
        float y1 = mapT2Y(clipYMin, centerY, boxH);
        float y2 = mapT2Y(clipYMax, centerY, boxH);
        float thresh = 15f;
        if (dist(mx, my, x1, y1) < thresh) return 0; // sol-alt
        if (dist(mx, my, x1, y2) < thresh) return 1; // sol-üst
        if (dist(mx, my, x2, y2) < thresh) return 2; // sağ-üst
        if (dist(mx, my, x2, y1) < thresh) return 3; // sağ-alt
        return -1;
    }


    // =========================================================================
    // YARDIMCI VE ORTAK FONKSİYONLAR
    // =========================================================================
    void drawBackButton() {
        pushStyle();
        float backX = width * 0.045f;
        float backY = height * 0.06f;
        float backSize = height * 0.05f;
        boolean hover = dist(mouseX, mouseY, backX, backY) < backSize;
        textAlign(LEFT, CENTER);
        textSize(backSize * 1.0f);
        if (hover) {
            noStroke();
            fill(255, 50, 50, 35);
            ellipse(backX + backSize * 0.3f, backY, backSize * 1.1f, backSize * 1.1f);
            fill(255, 70, 70);
        } else {
            fill(255, 200);
        }
        text("←", backX, backY);
        if (hover) {
            textSize(backSize * 0.4f);
            fill(255, 90, 90);
            text("Geri", backX + backSize * 1.0f, backY + 2);
        }
        popStyle();
    }

    void drawGlowingPoint(float x, float y, float ptD, int c) {
        fill(red(c), green(c), blue(c), 40);
        ellipse(x, y, ptD * 2, ptD * 2);
        fill(red(c), green(c), blue(c), 80);
        ellipse(x, y, ptD * 1.4f, ptD * 1.4f);
        fill(c);
        ellipse(x, y, ptD * 0.8f, ptD * 0.8f);
    }

    void drawTextWithShadow(String t, float x, float y, float size, int c) {
        fill(10, 15, 30, 220);
        textSize(size);
        textAlign(LEFT, BOTTOM);
        text(t, x + size * 0.1f, y + size * 0.1f);
        fill(c);
        text(t, x, y);
    }

    void drawGlassBox(float x, float y, float w, float h, String title) {
        rectMode(CENTER);
        noStroke();
        fill(0, 150, 255, 8);
        rect(x + 3, y + 3, w, h, 16);
        
        fill(15, 22, 48, 145); 
        stroke(255, 255, 255, 75);
        strokeWeight(1.2f);
        rect(x, y, w, h, 16);

        if (!title.isEmpty()) {
            fill(10, 15, 30, 220);
            textAlign(CENTER, BOTTOM);
            textSize(width * 0.015f);
            text(title, x + 1, y - h / 2 - 14);
            fill(255);
            text(title, x, y - h / 2 - 15);
        }
    }

    float mapX(float wx) { return 50f + (wx - (-150f)) * (430f - 50f) / (150f - (-150f)); }
    float mapY(float wy) { return 30f + (100f - wy) * (290f - 30f) / (100f - (-100f)); }

    void drawCalculationModal() {
        pushStyle();
        fill(10, 15, 30, 210);
        noStroke();
        rectMode(CORNER);
        rect(0, 0, width, height);

        float mW = width * 0.78f;
        float mH = height * 0.78f;
        float mX = width / 2;
        float mY = height / 2;

        rectMode(CENTER);
        fill(20, 25, 45, 245);
        stroke(255, 40);
        strokeWeight(1.5f);
        rect(mX, mY, mW, mH, 15);

        float closeX = mX + mW/2 - mW * 0.045f; 
        float closeY = mY - mH/2 + mH * 0.06f;
        boolean closeHover = dist(mouseX, mouseY, closeX, closeY) < mH * 0.05f;
        
        pushStyle();
        textAlign(CENTER, CENTER);
        textSize(mH * 0.045f);
        if (closeHover) fill(255, 50, 50); else fill(255);
        text("X", closeX, closeY);
        popStyle();

        fill(255); 
        textAlign(CENTER, TOP);
        textSize(mH * 0.035f);
        text("DÖNÜŞÜM HESAPLAMA ADIMLARI", mX, mY - mH/2 + mH * 0.045f); 

        textAlign(LEFT, TOP);
        float textY = mY - mH/2 + mH * 0.13f;
        
        fill(0, 255, 200);
        textSize(mH * 0.026f);
        text("1. Matematiksel Dönüşüm Formülleri:", mX - mW/2 + mW * 0.05f, textY);
        fill(255);
        textY += mH * 0.045f;
        textSize(mH * 0.023f);
        text("• X Dönüşümü (xw[-150, 150] -> xv[50, 430]):\n" +
             "  Xv = xv_min + (xw - xw_min) * (xv_max - xw_min) / (xw_max - xw_min)\n" +
             "  Xv = 50 + (xw + 150) * 380 / 300 = 50 + (xw + 150) * 1.2667", mX - mW/2 + mW * 0.07f, textY);
        textY += mH * 0.10f;
        text("• Y Dönüşümü (yw[-100, 100] -> yv[30, 290] - Y-FLIP Aktif):\n" +
             "  yv = 290 - (yw - (-100)) * (260 / 200) (Y-FLIP)\n" +
             "  yv = 290 - (yw + 100) * 1.3000", mX - mW/2 + mW * 0.07f, textY);

        textY += mH * 0.12f;
        fill(0, 255, 200);
        textSize(mH * 0.026f);
        text("2. Noktaların El Hesabı ve Doğrulaması:", mX - mW/2 + mW * 0.05f, textY);
        fill(255);
        textY += mH * 0.045f;
        textSize(mH * 0.023f);
        
        String[] steps = {
            "• P1(0, 0)   ->  Xv = 50 + (0 + 150) * 1.2667 = 240.0   |   Yv = 290 - (0 - (-100)) * 1.3 = 160.0",
            "• P2(150, 100) ->  Xv = 50 + (150 + 150) * 1.2667 = 430.0   |   Yv = 290 - (100 - (-100)) * 1.3 = 30.0",
            "• P3(-150, -100) ->  Xv = 50 + (-150 + 150) * 1.2667 = 50.0   |   Yv = 290 - (-100 - (-100)) * 1.3 = 290.0",
            "• P4(75, -50)  ->  Xv = 50 + (75 + 150) * 1.2667 = 335.0   |   Yv = 290 - (-50 - (-100)) * 1.3 = 225.0",
            "• P5(-30, 80)  ->  Xv = 50 + (-30 + 150) * 1.2667 = 202.0   |   Yv = 290 - (80 - (-100)) * 1.3 = 56.0"
        };

        for (String step : steps) {
            text(step, mX - mW/2 + mW * 0.07f, textY);
            textY += mH * 0.068f;
        }
        popStyle();
    }

    void drawCalculationModalTask2() {
        pushStyle();
        fill(10, 15, 30, 210);
        noStroke();
        rectMode(CORNER);
        rect(0, 0, width, height);

        float mW = width * 0.78f;
        float mH = height * 0.78f;
        float mX = width / 2;
        float mY = height / 2;

        rectMode(CENTER);
        fill(20, 25, 45, 245);
        stroke(255, 40); 
        strokeWeight(1.5f);
        rect(mX, mY, mW, mH, 15);

        float closeX = mX + mW/2 - mW * 0.045f;
        float closeY = mY - mH/2 + mH * 0.06f;
        boolean closeHover = dist(mouseX, mouseY, closeX, closeY) < mH * 0.05f;
        
        pushStyle();
        textAlign(CENTER, CENTER);
        textSize(mH * 0.045f);
        if (closeHover) fill(255, 50, 50); else fill(255);
        text("X", closeX, closeY);
        popStyle();

        fill(255); 
        textAlign(CENTER, TOP);
        textSize(mH * 0.035f);
        text("COHEN-SUTHERLAND ANALİZİ VE BÖLGE KODLARI", mX, mY - mH/2 + mH * 0.045f); 

        textAlign(LEFT, TOP);
        float textY = mY - mH/2 + mH * 0.12f;
        
        fill(0, 255, 200);
        textSize(mH * 0.025f);
        text("1. Algoritma Kuralları ve Kesişim Matematikleri:", mX - mW/2 + mW * 0.05f, textY);
        fill(255);
        textY += mH * 0.035f;
        textSize(mH * 0.021f);
        text("• Eğim: m = (y2 - y1) / (x2 - x1)  |  Kırpma Sınırları: X[2.0, 8.0], Y[2.0, 6.0]\n" +
             "• Üst/Alt Kesişimi (y = y_sınır): x = x1 + (y_sınır - y1) / m\n" +
             "• Sağ/Sol Kesişimi (x = x_sınır): y = y1 + m * (x_sınır - x1)\n" +
             "• Kod Yapısı: Top (1000), Bottom (0100), Right (0010), Left (0001)", mX - mW/2 + mW * 0.07f, textY);

        textY += mH * 0.12f;
        fill(0, 255, 200);
        textSize(mH * 0.025f);
        text("2. 6 Çizginin Detaylı Bölge Kodları ve Kırpma Analizi:", mX - mW/2 + mW * 0.05f, textY);
        fill(255);
        textY += mH * 0.035f;
        textSize(mH * 0.021f);
        
        String[] steps = {
            "• (a) A(2,2) - B(8,6)  ->  Kod A: 0000 | Kod B: 0000  ->  Trivial Accept (Kabul Edildi)",
            "• (b) A(2,4) - B(8,4)  ->  Kod A: 0000 | Kod B: 0000  ->  Trivial Accept (Kabul Edildi)",
            "• (c) A(5,2) - B(5,10) ->  Kod A: 0000 | Kod B: 1000 -> Üstten Kırpıldı (y=6). Kesişim X = 5 + (6 - 10) / sonsuz = 5. Yeni nokta: (5,6)",
            "• (d) A(1,1) - B(1,5)  ->  Kod A: 0101 | Kod B: 0001  ->  Trivial Reject (Dışarıda - AND != 0000 -> Reddedildi)",
            "• (e) A(0,0) - B(10,8) ->  A(0101) - B(1010) -> Önce sol (x=2) için kesişim y = 0 + 0.8*(2-0) = 1.6 -> A'(2, 1.6).\n  Sonra sağ (x=8) için y = 1.6 + 0.8*(8-2) = 6.4 -> B'(8, 6.4). Ardından alt/üst kırpma... Sonuç: A''(2.5, 2) - B''(7.5, 6)",
            "• (f) A(5,5) - B(5,5)  ->  Kod A: 0000 | Kod B: 0000  ->  Trivial Accept (Nokta Kabul Edildi)"
        };

        for (String step : steps) {
            text(step, mX - mW/2 + mW * 0.07f, textY);
            if (step.contains("\n")) {
                textY += mH * 0.080f;
            } else {
                textY += mH * 0.052f;
            }
        }
        popStyle();
    }

    int computeOutCode(float x, float y) {
        int code = 0;
        if (x < clipXMin)      code |= 1; // LEFT
        else if (x > clipXMax) code |= 2; // RIGHT
        if (y < clipYMin)      code |= 4; // BOTTOM
        else if (y > clipYMax) code |= 8; // TOP
        return code;
    }

    float[] clipLine(float x1, float y1, float x2, float y2) {
        int INSIDE = 0; // 0000
        int LEFT = 1;   // 0001
        int RIGHT = 2;  // 0010
        int BOTTOM = 4; // 0100
        int TOP = 8;    // 1000

        float x_min = clipXMin, y_min = clipYMin, x_max = clipXMax, y_max = clipYMax;
        int code1 = computeOutCode(x1, y1);
        int code2 = computeOutCode(x2, y2);
        boolean accept = false;

        while (true) {
            if ((code1 | code2) == 0) {
                accept = true;
                break;
            } else if ((code1 & code2) != 0) {
                break;
            } else {
                float x = 0, y = 0;
                int outcodeOut = (code1 != 0) ? code1 : code2;

                if ((outcodeOut & TOP) != 0) {
                    x = x1 + (x2 - x1) * (y_max - y1) / (y2 - y1);
                    y = y_max;
                } else if ((outcodeOut & BOTTOM) != 0) {
                    x = x1 + (x2 - x1) * (y_min - y1) / (y2 - y1);
                    y = y_min;
                } else if ((outcodeOut & RIGHT) != 0) {
                    y = y1 + (y2 - y1) * (x_max - x1) / (x2 - x1);
                    x = x_max;
                } else if ((outcodeOut & LEFT) != 0) {
                    y = y1 + (y2 - y1) * (x_min - x1) / (x2 - x1);
                    x = x_min;
                }

                if (outcodeOut == code1) {
                    x1 = x;
                    y1 = y;
                    code1 = computeOutCode(x1, y1);
                } else {
                    x2 = x;
                    y2 = y;
                    code2 = computeOutCode(x2, y2);
                }
            }
        }
        return new float[]{x1, y1, x2, y2, accept ? 1.0f : 0.0f};
    }

    public void mousePressed() {
        if (screenState == 0) {
            float w = width * 0.3f; 
            float h = height * 0.08f;
            if (mouseX > width / 2 - w / 2 && mouseX < width / 2 + w / 2) {
                if (mouseY > height * 0.45f - h / 2 && mouseY < height * 0.45f + h / 2) screenState = 1;
                else if (mouseY > height * 0.58f - h / 2 && mouseY < height * 0.58f + h / 2) screenState = 2;
                else if (mouseY > height * 0.71f - h / 2 && mouseY < height * 0.71f + h / 2) screenState = 3;
            }
        } else if (screenState == 1 || screenState == 2 || screenState == 3) {
            // Geri Dön Butonu
            float backX = width * 0.045f;
            float backY = height * 0.06f;
            float backSize = height * 0.05f;
            if (dist(mouseX, mouseY, backX, backY) < backSize) {
                screenState = 0; 
                showModal = false;
                showModalTask2 = false;
                showModalTask3 = false;
                return;
            }
            
            if (screenState == 1) {
                if (showModal) { showModal = false; return; }
                float stepBtnX = width / 2; float stepBtnY = height * 0.16f;
                float stepBtnW = width * 0.26f; float stepBtnH = height * 0.05f;
                if (mouseX > stepBtnX - stepBtnW/2 && mouseX < stepBtnX + stepBtnW/2 && mouseY > stepBtnY - stepBtnH/2 && mouseY < stepBtnY + stepBtnH/2) {
                    showModal = true; return;
                }
                if (mouseButton == LEFT) {
                    float boxW = width * 0.42f; float boxH = height * 0.44f; float spacing = width * 0.04f;
                    float leftX = width / 2 - boxW / 2 - spacing / 2; float centerY = height * 0.28f + boxH / 2;
                    float innerMarg = boxW * 0.095f; float innerMargY = boxH * 0.11f;
                    float minX = leftX - boxW/2 + innerMarg; float maxX = leftX + boxW/2 - innerMarg;
                    float minY = centerY - boxH/2 + innerMargY; float maxY = centerY + boxH/2 - innerMargY;
                    if (mouseX >= minX && mouseX <= maxX && mouseY >= minY && mouseY <= maxY) {
                        float wx = -150f + (mouseX - minX) * 300f / (maxX - minX);
                        float wy = 100f - (mouseY - minY) * 200f / (maxY - minY);
                        customPoints.add(new PVector(wx, wy));
                    }
                }
            } else if (screenState == 2) {
                if (showModalTask2) { showModalTask2 = false; return; }
                float boxW = width * 0.42f; float boxH = height * 0.36f; float spacing = width * 0.04f;
                float centerY = height * 0.28f + boxH / 2;
                float leftX = width / 2 - boxW / 2 - spacing / 2; float rightX = width / 2 + boxW / 2 + spacing / 2;
                float stepBtnX = rightX; float testBtnX = leftX; float stepBtnY = height * 0.155f;
                float stepBtnW = width * 0.22f; float stepBtnH = height * 0.045f;
                
                if (mouseX > stepBtnX - stepBtnW/2 && mouseX < stepBtnX + stepBtnW/2 && mouseY > stepBtnY - stepBtnH/2 && mouseY < stepBtnY + stepBtnH/2) {
                    showModalTask2 = true; return;
                }
                if (mouseX > testBtnX - stepBtnW/2 && mouseX < testBtnX + stepBtnW/2 && mouseY > stepBtnY - stepBtnH/2 && mouseY < stepBtnY + stepBtnH/2) {
                    long startTime = System.nanoTime();
                    for (int i = 0; i < 1000; i++) {
                        clipLine(random(10f), random(10f), random(10f), random(10f));
                    }
                    long endTime = System.nanoTime();
                    lastTestTimeMs = (endTime - startTime) / 1000000.0f;
                    return;
                }
                if (mouseButton == LEFT) {
                    float innerMarg = boxW * 0.1f; float innerMargY = boxH * 0.1f;
                    int cornerIdx = getCornerIndexAt(mouseX, mouseY, leftX, centerY, boxW, boxH);
                    if (cornerIdx != -1) {
                        isDraggingCorner = true; draggedCornerIndex = cornerIdx;
                    } else {
                        float minX = leftX - boxW/2 + innerMarg; float maxX = leftX + boxW/2 - innerMarg;
                        float minY = centerY - boxH/2 + innerMargY; float maxY = centerY + boxH/2 - innerMargY;
                        if (mouseX >= minX && mouseX <= maxX && mouseY >= minY && mouseY <= maxY) {
                            dragStartWx = (mouseX - minX) * 10f / (maxX - minX);
                            dragStartWy = ((centerY + boxH/2 - innerMargY) - mouseY) * 10f / (boxH - innerMargY * 2);
                            isDraggingT2 = true;
                        }
                    }
                }
            } else if (screenState == 3) {
                if (showModalTask3) { showModalTask3 = false; return; }
                
                float btnW = width * 0.18f; float btnH = height * 0.045f; float btnY = height * 0.155f;
                
                // 1. Konveks Testi Tıklama
                if (mouseX > (width * 0.20f) - btnW/2 && mouseX < (width * 0.20f) + btnW/2 && mouseY > btnY - btnH/2 && mouseY < btnY + btnH/2) {
                    customPolygonT3.clear();
                    customPolygonT3.add(new PVector(-1f, 3f)); customPolygonT3.add(new PVector(5f, -1f));
                    customPolygonT3.add(new PVector(11f, 3f)); customPolygonT3.add(new PVector(5f, 7f));
                    isPolygonClosedT3 = true; isUConcaveLoadedT3 = false; task3AnimationStep = 0;
                    return;
                }
                // 2. Konkav Testi Tıklama
                if (mouseX > (width * 0.40f) - btnW/2 && mouseX < (width * 0.40f) + btnW/2 && mouseY > btnY - btnH/2 && mouseY < btnY + btnH/2) {
                    customPolygonT3.clear();
                    customPolygonT3.add(new PVector(1f, 1f)); customPolygonT3.add(new PVector(9f, 1f));
                    customPolygonT3.add(new PVector(9f, 4f)); customPolygonT3.add(new PVector(6f, 4f));
                    customPolygonT3.add(new PVector(6f, 2f)); customPolygonT3.add(new PVector(4f, 2f));
                    customPolygonT3.add(new PVector(4f, 4f)); customPolygonT3.add(new PVector(1f, 4f));
                    isPolygonClosedT3 = true; isUConcaveLoadedT3 = true; task3AnimationStep = 0;
                    return;
                }
                // 3. Hız Testi Tıklama
                if (mouseX > (width * 0.60f) - btnW/2 && mouseX < (width * 0.60f) + btnW/2 && mouseY > btnY - btnH/2 && mouseY < btnY + btnH/2) {
                    long startTime = System.nanoTime();
                    for (int i = 0; i < 1000; i++) {
                        ArrayList<PVector> testPoly = new ArrayList<PVector>();
                        testPoly.add(new PVector(random(10f), random(10f)));
                        testPoly.add(new PVector(random(10f), random(10f)));
                        testPoly.add(new PVector(random(10f), random(10f)));
                        clipPolygon(testPoly, clipXMin, clipYMin, clipXMax, clipYMax, 4);
                    }
                    long endTime = System.nanoTime();
                    lastTestTimeMs = (endTime - startTime) / 1000000.0f;
                    return;
                }
                // 4. Hesaplamalar Modal Tıklama
                if (mouseX > (width * 0.80f) - btnW/2 && mouseX < (width * 0.80f) + btnW/2 && mouseY > btnY - btnH/2 && mouseY < btnY + btnH/2) {
                    showModalTask3 = true; return;
                }

                // Poligon Noktası Ekleme veya Sınır Sürükleme
                if (mouseButton == LEFT) {
                    float boxW = width * 0.42f; float boxH = height * 0.36f; float spacing = width * 0.04f;
                    float centerY = height * 0.28f + boxH / 2; float leftX = width / 2 - boxW / 2 - spacing / 2;
                    int cornerIdx = getCornerIndexAt(mouseX, mouseY, leftX, centerY, boxW, boxH);
                    if (cornerIdx != -1) {
                        isDraggingCorner = true; draggedCornerIndex = cornerIdx;
                    } else if (!isPolygonClosedT3) {
                        float innerMarg = boxW * 0.1f; float innerMargY = boxH * 0.1f;
                        float minX = leftX - boxW/2 + innerMarg; float maxX = leftX + boxW/2 - innerMarg;
                        float minY = centerY - boxH/2 + innerMargY; float maxY = centerY + boxH/2 - innerMargY;
                        
                        if (mouseX >= minX && mouseX <= maxX && mouseY >= minY && mouseY <= maxY) {
                            float wx = (mouseX - minX) * 10f / (maxX - minX);
                            float wy = ((centerY + boxH/2 - innerMargY) - mouseY) * 10f / (boxH - innerMargY * 2);
                            customPolygonT3.add(new PVector(wx, wy));
                            isUConcaveLoadedT3 = false;
                        }
                    }
                }
            }
        }
    }

    public void keyPressed() { 
        if (screenState == 1) {
            if (key == 'c' || key == 'C') {
                customPoints.clear();
            }
        } else if (screenState == 2) {
            if (key == 'c' || key == 'C') {
                customLinesT2.clear();
            }
            if (key == CODED) {
                if (keyCode == RIGHT) { 
                    if (task2AnimationStep < 6) {
                        task2AnimationStep++;
                    }
                } else if (keyCode == LEFT) {
                    if (task2AnimationStep > 0) {
                        task2AnimationStep--;
                    }
                }
            }
        } else if (screenState == 3) {
            if (key == 'c' || key == 'C') {
                customPolygonT3.clear();
                isPolygonClosedT3 = false;
                isUConcaveLoadedT3 = false;
                task3AnimationStep = 0;
            }
            if (key == ENTER || key == RETURN) {
                if (customPolygonT3.size() >= 3) {
                    isPolygonClosedT3 = true;
                }
            }
            if (key == CODED) {
                if (keyCode == RIGHT) {
                    if (task3AnimationStep < 4) {
                        task3AnimationStep++;
                    }
                } else if (keyCode == LEFT) {
                    if (task3AnimationStep > 0) {
                        task3AnimationStep--;
                    }
                }
            }
        }
    }

    public void mouseReleased() {
        if (screenState == 2) {
            if (isDraggingCorner) {
                isDraggingCorner = false;
                draggedCornerIndex = -1;
            } else if (isDraggingT2) {
                float boxW = width * 0.42f;
                float boxH = height * 0.36f;
                float spacing = width * 0.04f;
                float leftX = width / 2 - boxW / 2 - spacing / 2;
                float centerY = height * 0.28f + boxH / 2;
                float innerMarg = boxW * 0.1f;
                float innerMargY = boxH * 0.1f;
                
                float minX = leftX - boxW/2 + innerMarg;
                float maxX = leftX + boxW/2 - innerMarg;
                float minY = centerY - boxH/2 + innerMargY;
                float maxY = centerY + boxH/2 - innerMargY;
                
                float curCx = constrain(mouseX, minX, maxX);
                float curCy = constrain(mouseY, minY, maxY);
                
                float endWx = (curCx - minX) * 10f / (maxX - minX);
                float endWy = ((centerY + boxH/2 - innerMargY) - curCy) * 10f / (boxH - innerMargY * 2);
                
                customLinesT2.add(new float[]{dragStartWx, dragStartWy, endWx, endWy});
                isDraggingT2 = false;
            }
        } else if (screenState == 3) {
            if (isDraggingCorner) {
                isDraggingCorner = false;
                draggedCornerIndex = -1;
            }
        }
    }

    // =========================================================================
    // GÖREV 3: SUTHERLAND-HODGMAN POLİGON KIRPMA VE ETKİLEŞİMLİ PANEL
    // =========================================================================
    void drawTask3() {
        drawBackButton();

        // Üst Başlık
        pushStyle();
        textAlign(CENTER, CENTER);
        textSize(width * 0.019f);
        fill(0, 150, 255, 80);
        text("GÖREV 3: SUTHERLAND-HODGMAN POLİGON KIRPMA", width / 2 + 1, height * 0.08f + 1);
        fill(255);
        text("GÖREV 3: SUTHERLAND-HODGMAN POLİGON KIRPMA", width / 2, height * 0.08f);
        popStyle();

        // Responsive Çerçeveler
        float boxW = width * 0.42f;
        float boxH = height * 0.36f;
        float spacing = width * 0.04f;
        float centerY = height * 0.28f + boxH / 2;

        float leftX = width / 2 - boxW / 2 - spacing / 2;
        float rightX = width / 2 + boxW / 2 + spacing / 2;

        float innerMarg = boxW * 0.1f;
        float innerMargY = boxH * 0.1f;

        drawGlassBox(leftX, centerY, boxW, boxH, "");
        drawGlassBox(rightX, centerY, boxW, boxH, "");

        // Izgara ve Sınırlar
        drawBoxGrid(leftX, centerY, boxW, boxH);
        drawBoxGrid(rightX, centerY, boxW, boxH);
        
        drawBoxBorder(leftX, centerY, boxW, boxH);
        drawBoxBorder(rightX, centerY, boxW, boxH);

        // Kırpma Pencereleri
        drawClippingWindow(leftX, centerY, boxW, boxH);
        drawClippingWindow(rightX, centerY, boxW, boxH);

        // --- YENİ 4'LÜ BUTON SİSTEMİ ---
        float btnW = width * 0.18f;
        float btnH = height * 0.045f;
        float btnY = height * 0.155f;
        
        float btn1X = width * 0.20f; // Konveks
        float btn2X = width * 0.40f; // Konkav
        float btn3X = width * 0.60f; // Hız Testi
        float btn4X = width * 0.80f; // Hesaplamalar

        boolean b1Hover = mouseX > btn1X - btnW/2 && mouseX < btn1X + btnW/2 && mouseY > btnY - btnH/2 && mouseY < btnY + btnH/2;
        boolean b2Hover = mouseX > btn2X - btnW/2 && mouseX < btn2X + btnW/2 && mouseY > btnY - btnH/2 && mouseY < btnY + btnH/2;
        boolean b3Hover = mouseX > btn3X - btnW/2 && mouseX < btn3X + btnW/2 && mouseY > btnY - btnH/2 && mouseY < btnY + btnH/2;
        boolean b4Hover = mouseX > btn4X - btnW/2 && mouseX < btn4X + btnW/2 && mouseY > btnY - btnH/2 && mouseY < btnY + btnH/2;

        pushStyle();
        rectMode(CENTER);
        textAlign(CENTER, CENTER);
        textSize(btnH * 0.38f);

        // 1. Konveks Butonu
        if (b1Hover) { fill(0, 255, 150, 180); stroke(0, 255, 150); strokeWeight(1.8f); } else { fill(15, 22, 48, 160); stroke(0, 255, 150, 120); strokeWeight(1.2f); }
        rect(btn1X, btnY, btnW, btnH, 10); fill(255); text("Konveks Testi", btn1X, btnY - 1);

        // 2. Konkav Butonu
        if (b2Hover) { fill(255, 180, 0, 180); stroke(255, 220, 0); strokeWeight(1.8f); } else { fill(15, 22, 48, 160); stroke(255, 180, 0, 120); strokeWeight(1.2f); }
        rect(btn2X, btnY, btnW, btnH, 10); fill(255); text("Konkav (U-Şekli) Testi", btn2X, btnY - 1);

        // 3. Hız Testi Butonu
        if (b3Hover) { fill(255, 50, 100, 180); stroke(255, 100, 150); strokeWeight(1.8f); } else { fill(15, 22, 48, 160); stroke(255, 50, 100, 120); strokeWeight(1.2f); }
        rect(btn3X, btnY, btnW, btnH, 10); fill(255); text("1000 Çokgen Hızı: " + nf(lastTestTimeMs, 0, 1) + " ms", btn3X, btnY - 1);

        // 4. Hesaplamalar Butonu
        if (b4Hover) { fill(0, 150, 255, 180); stroke(0, 255, 230); strokeWeight(1.8f); } else { fill(15, 22, 48, 160); stroke(0, 150, 255, 180); strokeWeight(1.2f); }
        rect(btn4X, btnY, btnW, btnH, 10); fill(255); text("HESAPLAMALARI GÖSTER", btn4X, btnY - 1);
        popStyle();

        // --- SHOELACE ALAN GÖSTERİMİ ---
        pushStyle();
        textAlign(CENTER, BOTTOM);
        textSize(boxH * 0.05f);
        if (isPolygonClosedT3 && customPolygonT3.size() >= 3) {
            float origArea = calculateShoelaceArea(customPolygonT3);
            fill(0, 255, 255);
            text("Orijinal Alan: " + nf(origArea, 0, 2) + " br²", leftX, centerY - boxH / 2 - 35);
            
            ArrayList<PVector> clippedPoly = clipPolygon(customPolygonT3, clipXMin, clipYMin, clipXMax, clipYMax, task3AnimationStep);
            if (!clippedPoly.isEmpty()) {
                float clipArea = calculateShoelaceArea(clippedPoly);
                fill(0, 255, 120);
                text("Kırpılmış Alan: " + nf(clipArea, 0, 2) + " br²", rightX, centerY - boxH / 2 - 35);
            }
        }
        popStyle();

        // Kutu Başlıkları
        pushStyle();
        textAlign(CENTER, BOTTOM);
        textSize(width * 0.015f);
        fill(10, 15, 30, 220);
        text("ORİJİNAL ÇOKGEN (Pencere: Sürükle-Bırak)", leftX + 1, centerY - boxH / 2 - 14);
        fill(255);
        text("ORİJİNAL ÇOKGEN (Pencere: Sürükle-Bırak)", leftX, centerY - boxH / 2 - 15);

        fill(10, 15, 30, 220);
        text("KIRPILMIŞ ÇOKGEN (Sutherland-Hodgman)", rightX + 1, centerY - boxH / 2 - 14);
        fill(255);
        text("KIRPILMIŞ ÇOKGEN (Sutherland-Hodgman)", rightX, centerY - boxH / 2 - 15);
        popStyle();

        // POLİGON ÇİZİMİ (SOL KUTU)
        int ptCount = customPolygonT3.size();
        if (ptCount > 0) {
            pushStyle();
            stroke(0, 255, 255);
            strokeWeight(2.0f);
            if (isPolygonClosedT3) {
                fill(0, 255, 255, 40);
                beginShape();
                for (PVector p : customPolygonT3) {
                    vertex(mapT2X(p.x, leftX, boxW), mapT2Y(p.y, centerY, boxH));
                }
                endShape(CLOSE);
            } else {
                noFill();
                beginShape();
                for (PVector p : customPolygonT3) {
                    vertex(mapT2X(p.x, leftX, boxW), mapT2Y(p.y, centerY, boxH));
                }
                endShape();
                
                float minX = leftX - boxW/2 + innerMarg;
                float maxX = leftX + boxW/2 - innerMarg;
                float minY = centerY - boxH/2 + innerMargY;
                float maxY = centerY + boxH/2 - innerMargY;
                if (mouseX >= minX && mouseX <= maxX && mouseY >= minY && mouseY <= maxY) {
                    stroke(0, 255, 255, 120);
                    PVector lastPt = customPolygonT3.get(ptCount - 1);
                    line(mapT2X(lastPt.x, leftX, boxW), mapT2Y(lastPt.y, centerY, boxH), mouseX, mouseY);
                }
            }

            float ptSize = boxH * 0.025f;
            for (int i = 0; i < ptCount; i++) {
                PVector p = customPolygonT3.get(i);
                float px = mapT2X(p.x, leftX, boxW);
                float py = mapT2Y(p.y, centerY, boxH);
                drawGlowingPoint(px, py, ptSize, color(0, 255, 255));
                fill(255, 240);
                textSize(12);
                textAlign(CENTER, BOTTOM);
                text("P" + (i + 1), px, py - 6);
            }
            popStyle();
        } else {
            pushStyle();
            fill(255, 140);
            textAlign(CENTER, CENTER);
            textSize(14);
            text("Sol Tık ile köşe ekleyerek bir çokgen çizin.\nÇizimi kapatmak için 'Enter' tuşuna basın.\nTemizlemek için 'C' tuşuna basın.", leftX, centerY);
            popStyle();
        }

        // POLİGON KIRPMA ÇİZİMİ (SAĞ KUTU)
        if (isPolygonClosedT3 && ptCount >= 3) {
            ArrayList<PVector> clippedPoly = clipPolygon(customPolygonT3, clipXMin, clipYMin, clipXMax, clipYMax, task3AnimationStep);
            if (!clippedPoly.isEmpty()) {
                pushStyle();
                stroke(0, 255, 120);
                strokeWeight(2.5f);
                fill(0, 255, 120, 60);
                beginShape();
                for (PVector p : clippedPoly) {
                    vertex(mapT2X(p.x, rightX, boxW), mapT2Y(p.y, centerY, boxH));
                }
                endShape(CLOSE);

                float ptSize = boxH * 0.025f;
                for (int i = 0; i < clippedPoly.size(); i++) {
                    PVector p = clippedPoly.get(i);
                    float px = mapT2X(p.x, rightX, boxW);
                    float py = mapT2Y(p.y, centerY, boxH);
                    drawGlowingPoint(px, py, ptSize, color(0, 255, 120));
                }
                popStyle();
            }
        }

        // --- ADIM BİLGİLENDİRME METİNLERİ ---
        String statusText = "";
        String activeCodeText = "";
        int activeColor = color(255);

        if (task3AnimationStep == 0) {
            statusText = "Adım 0: Orijinal Poligon [Adım 0/4]";
            activeCodeText = "Kırpma aşamalarını görmek için klavyeden SAĞ OK tuşuna basın.";
            activeColor = color(0, 255, 255);
        } else if (task3AnimationStep == 1) {
            statusText = "Adım 1: Sol Sınır Kırpma (LEFT) [Adım 1/4]";
            activeCodeText = "Sol kenarın (x = " + nf(clipXMin, 0, 1) + ") dışında kalan tüm köşeler ve kenarlar kesildi.";
            activeColor = color(255, 240, 0);
        } else if (task3AnimationStep == 2) {
            statusText = "Adım 2: Sağ Sınır Kırpma (RIGHT) [Adım 2/4]";
            activeCodeText = "Sağ kenarın (x = " + nf(clipXMax, 0, 1) + ") dışında kalan tüm köşeler ve kenarlar kesildi.";
            activeColor = color(255, 50, 150);
        } else if (task3AnimationStep == 3) {
            statusText = "Adım 3: Alt Sınır Kırpma (BOTTOM) [Adım 3/4]";
            activeCodeText = "Alt kenarın (y = " + nf(clipYMin, 0, 1) + ") altında kalan tüm köşeler ve kenarlar kesildi.";
            activeColor = color(255, 120, 0);
        } else if (task3AnimationStep == 4) {
            statusText = "Adım 4: Üst Sınır Kırpma (TOP - Tam Kırpılmış) [Adım 4/4]";
            activeCodeText = "Üst kenarın (y = " + nf(clipYMax, 0, 1) + ") üstünde kalan tüm köşeler kesilerek tam kırpma tamamlandı.";
            activeColor = color(0, 255, 120);
        }

        pushStyle();
        textAlign(CENTER, TOP);
        textSize(boxH * 0.045f);
        fill(10, 15, 30, 220);
        text(statusText, rightX + 1.2f, centerY - boxH / 2 + 15 + 1.2f);
        text(activeCodeText, rightX + 1.2f, centerY - boxH / 2 + 35 + 1.2f);
        
        fill(255);
        text(statusText, rightX, centerY - boxH / 2 + 15);
        fill(activeColor);
        textSize(boxH * 0.038f);
        text(activeCodeText, rightX, centerY - boxH / 2 + 35);
        popStyle();

        // --- AKADEMİK LOG VE ANALİZ PANELİ (ALT) ---
        ArrayList<String> logs = new ArrayList<String>();
        logs.add("LOG: Poligon Kırpma Aracı Hazır. Koordinat Sınırı: (0,0) - (10,10)");
        if (ptCount > 0) {
            logs.add("LOG: " + ptCount + " köşeli poligon tanımlandı. " + (isPolygonClosedT3 ? "Durum: Kapalı" : "Durum: Açık (Kapatmak için Enter)"));
        }
        
        if (isUConcaveLoadedT3) {
            logs.add("LOG: [KONKAV ANALİZİ] U-Şekli Çokgen Kırpılıyor.");
            logs.add("LOG: Hata Sebebi: Sutherland-Hodgman her adımda TEK bir bağlı liste çıktı üretir.");
            logs.add("LOG: İçbükey çokgenler kırpıldığında, ayrık parçalar sınırda çakışan sahte kenarlarla birleşir.");
            logs.add("LOG: Bu görsel hatayı çözmek için Weiler-Atherton algoritması tercih edilmelidir.");
        } else if (isPolygonClosedT3 && ptCount >= 3) {
            logs.add("LOG: Sutherland-Hodgman kırpma adımı: " + task3AnimationStep);
            ArrayList<String> edgeNames = new ArrayList<String>();
            edgeNames.add("Sol"); edgeNames.add("Sağ"); edgeNames.add("Alt"); edgeNames.add("Üst");
            if (task3AnimationStep > 0) {
                logs.add("LOG: Çokgen " + edgeNames.get(task3AnimationStep - 1) + " sınıra göre kesildi.");
            }
        }

        // Simetrik Alt Düzen
        float infoW = boxW;
        float infoH = height * 0.14f;
        float infoX = leftX;
        float infoY = height * 0.88f;
        drawGlassBox(infoX, infoY, infoW, infoH, "KONTROL VE KISAYOLLAR PANELİ");

        pushStyle();
        fill(0, 255, 120);
        textAlign(CENTER, CENTER);
        textSize(infoH * 0.12f);
        text("Kısayol: Yön Tuşları (Sağ/Sol) = Animasyon Adımları", infoX, infoY - infoH * 0.20f);
        
        fill(255, 220);
        textSize(infoH * 0.10f);
        text("Kırpma Penceresi: x_min = " + nf(clipXMin,0,1) + ", y_min = " + nf(clipYMin,0,1) + " | x_max = " + nf(clipXMax,0,1) + ", y_max = " + nf(clipYMax,0,1), infoX, infoY + infoH * 0.05f);
        
        fill(100, 255, 255, 180); 
        textSize(infoH * 0.09f);
        text("Kısayollar: Sol Tık = Köşe Ekle | Enter = Çokgeni Kapat | [C] = Temizle", infoX, infoY + infoH * 0.30f);
        popStyle();

        // Sağ Alt: Akademik Log Paneli
        float logW = boxW;
        float logH = height * 0.14f;
        float logX = rightX;
        float logY = height * 0.88f;
        drawGlassBox(logX, logY, logW, logH, "AKADEMİK ANALİZ & LOG PANELİ");

        pushStyle();
        textAlign(LEFT, TOP);
        textSize(logH * 0.10f);
        
        int startIdx = max(0, logs.size() - 4);
        float ly = logY - logH * 0.35f;
        for (int i = startIdx; i < logs.size(); i++) {
            if (i == logs.size() - 1) {
                fill(255, 235, 0);
            } else if (logs.get(i).contains("Hata Sebebi") || logs.get(i).contains("[KONKAV ANALİZİ]")) {
                fill(255, 100, 100);
            } else {
                fill(200, 220, 255, 180);
            }
            text("> " + logs.get(i), logX - logW * 0.46f, ly);
            ly += logH * 0.20f;
        }
        popStyle();

        if (showModalTask3) drawCalculationModalTask3();
    }

    // Sutherland-Hodgman Çokgen Kırpma Algoritması
    ArrayList<PVector> clipPolygon(ArrayList<PVector> poly, float xMin, float yMin, float xMax, float yMax, int step) {
        ArrayList<PVector> outputList = new ArrayList<PVector>(poly);
        if (outputList.isEmpty()) return outputList;

        // 1. LEFT CLIP (step >= 1)
        if (step >= 1) {
            outputList = clipEdge(outputList, xMin, true, true);
        }
        // 2. RIGHT CLIP (step >= 2)
        if (step >= 2) {
            outputList = clipEdge(outputList, xMax, true, false);
        }
        // 3. BOTTOM CLIP (step >= 3)
        if (step >= 3) {
            outputList = clipEdge(outputList, yMin, false, true);
        }
        // 4. TOP CLIP (step >= 4)
        if (step >= 4) {
            outputList = clipEdge(outputList, yMax, false, false);
        }
        return outputList;
    }

    ArrayList<PVector> clipEdge(ArrayList<PVector> poly, float edgeVal, boolean isX, boolean isMin) {
        ArrayList<PVector> result = new ArrayList<PVector>();
        if (poly.isEmpty()) return result;

        PVector s = poly.get(poly.size() - 1);
        for (PVector p : poly) {
            if (inside(p, edgeVal, isX, isMin)) {
                if (inside(s, edgeVal, isX, isMin)) {
                    result.add(p);
                } else {
                    PVector intersection = intersect(s, p, edgeVal, isX);
                    result.add(intersection);
                    result.add(p);
                }
            } else {
                if (inside(s, edgeVal, isX, isMin)) {
                    PVector intersection = intersect(s, p, edgeVal, isX);
                    result.add(intersection);
                }
            }
            s = p;
        }
        return result;
    }

    boolean inside(PVector p, float edgeVal, boolean isX, boolean isMin) {
        if (isX) {
            if (isMin) return p.x >= edgeVal;
            else return p.x <= edgeVal;
        } else {
            if (isMin) return p.y >= edgeVal;
            else return p.y <= edgeVal;
        }
    }

    PVector intersect(PVector s, PVector p, float edgeVal, boolean isX) {
        float x, y;
        if (isX) {
            x = edgeVal;
            if (Math.abs(p.x - s.x) < 0.00001f) {
                y = s.y;
            } else {
                float m = (p.y - s.y) / (p.x - s.x);
                y = s.y + m * (edgeVal - s.x);
            }
        } else {
            y = edgeVal;
            if (Math.abs(p.y - s.y) < 0.00001f) {
                x = s.x;
            } else {
                float m_inv = (p.x - s.x) / (p.y - s.y);
                x = s.x + m_inv * (edgeVal - s.y);
            }
        }
        return new PVector(x, y);
    }

    void drawCalculationModalTask3() {
        pushStyle();
        fill(10, 15, 30, 210);
        noStroke();
        rectMode(CORNER);
        rect(0, 0, width, height);

        float mW = width * 0.78f;
        float mH = height * 0.78f;
        float mX = width / 2;
        float mY = height / 2;

        rectMode(CENTER);
        fill(20, 25, 45, 245);
        stroke(255, 40); 
        strokeWeight(1.5f);
        rect(mX, mY, mW, mH, 15);

        float closeX = mX + mW/2 - mW * 0.045f;
        float closeY = mY - mH/2 + mH * 0.06f;
        boolean closeHover = dist(mouseX, mouseY, closeX, closeY) < mH * 0.05f;
        
        pushStyle();
        textAlign(CENTER, CENTER);
        textSize(mH * 0.045f);
        if (closeHover) fill(255, 50, 50); else fill(255);
        text("X", closeX, closeY);
        popStyle();

        fill(255); 
        textAlign(CENTER, TOP);
        textSize(mH * 0.035f);
        text("SUTHERLAND-HODGMAN POLİGON KIRPMA DETAYLARI", mX, mY - mH/2 + mH * 0.045f); 

        textAlign(LEFT, TOP);
        textLeading(mH * 0.035f); // SATIR ARASI BOŞLUK EKLENDİ
        float textY = mY - mH/2 + mH * 0.15f;
        
        fill(0, 255, 200);
        textSize(mH * 0.025f);
        text("1. Algoritma Aşamaları ve Matematiksel Mantık:", mX - mW/2 + mW * 0.05f, textY);
        fill(255);
        textY += mH * 0.045f;
        textSize(mH * 0.021f);
        text("• Her aşamada çokgen sırasıyla Sol, Sağ, Alt ve Üst kenarlar boyunca kırpılır.\n" +
             "• İki nokta arasındaki kenar incelenirken 4 farklı durum mevcuttur:\n" +
             "  1. İçeriden -> İçeriye: Sadece ikinci nokta (p) çıktı listesine eklenir.\n" +
             "  2. İçeriden -> Dışarıya: Kesişim noktası hesaplanır ve çıktı listesine eklenir.\n" +
             "  3. Dışarıdan -> İçeriye: Kesişim noktası ve ikinci nokta (p) çıktı listesine eklenir.\n" +
             "  4. Dışarıdan -> Dışarıya: Hiçbir nokta eklenmez.", mX - mW/2 + mW * 0.05f, textY);

        textY += mH * 0.32f; // BLOKLAR ARASI BOŞLUK ARTIRILDI (Üst üste binmeyi çözer)
        fill(0, 255, 200); 
        textSize(mH * 0.025f);
        text("2. İçbükey (Concave - U-Şekli) Çokgenlerin Sınırlamaları:", mX - mW/2 + mW * 0.05f, textY);
        fill(255);
        textY += mH * 0.045f;
        textSize(mH * 0.021f);
        text("• Sutherland-Hodgman algoritması çıktı olarak her zaman TEK bir çokgen üretir.\n" +
             "• U-şekli çokgen kırpıldığında iki ayrık parça çıkması gerekirken, algoritma sınır boyundaki\n" +
             "  çakışık çizgiler (bridge lines) aracılığıyla bu parçaları tek bir çokgen gibi bağlı tutar.\n" +
             "• Çözüm: Bu durumlarda çokgeni bağımsız parça listeleri olarak kırpabilen\n" +
             "  Weiler-Atherton veya Vatti poligon kırpma algoritmaları kullanılmalıdır.", mX - mW/2 + mW * 0.05f, textY);
        popStyle();
    }

    public void mouseDragged() {
        if ((screenState == 2 || screenState == 3) && isDraggingCorner) {
            float boxW = width * 0.42f;
            float boxH = height * 0.36f;
            float spacing = width * 0.04f;
            float leftX = width / 2 - boxW / 2 - spacing / 2;
            float centerY = height * 0.28f + boxH / 2;
            float innerMarg = boxW * 0.1f;
            float innerMargY = boxH * 0.1f;
            
            float minX = leftX - boxW/2 + innerMarg;
            float maxX = leftX + boxW/2 - innerMarg;
            float minY = centerY - boxH/2 + innerMargY;
            float maxY = centerY + boxH/2 - innerMargY;
            
            float curCx = constrain(mouseX, minX, maxX);
            float curCy = constrain(mouseY, minY, maxY);
            
            float wx = (curCx - minX) * 10f / (maxX - minX);
            float wy = ((centerY + boxH/2 - innerMargY) - curCy) * 10f / (boxH - innerMargY * 2);
            
            wx = constrain(wx, 0f, 10f);
            wy = constrain(wy, 0f, 10f);
            
            if (draggedCornerIndex == 0) { // sol-alt
                clipXMin = min(wx, clipXMax - 0.2f);
                clipYMin = min(wy, clipYMax - 0.2f);
            } else if (draggedCornerIndex == 1) { // sol-üst
                clipXMin = min(wx, clipXMax - 0.2f);
                clipYMax = max(wy, clipYMin + 0.2f);
            } else if (draggedCornerIndex == 2) { // sağ-üst
                clipXMax = max(wx, clipXMin + 0.2f);
                clipYMax = max(wy, clipYMin + 0.2f);
            } else if (draggedCornerIndex == 3) { // sağ-alt
                clipXMax = max(wx, clipXMin + 0.2f);
                clipYMin = min(wy, clipYMax - 0.2f);
            }
        } else if (screenState == 2 && isDraggingCorner) {
            float boxW = width * 0.42f;
            float boxH = height * 0.36f;
            float spacing = width * 0.04f;
            float leftX = width / 2 - boxW / 2 - spacing / 2;
            float centerY = height * 0.28f + boxH / 2;
            float innerMarg = boxW * 0.1f;
            float innerMargY = boxH * 0.1f;
            
            float minX = leftX - boxW/2 + innerMarg;
            float maxX = leftX + boxW/2 - innerMarg;
            float minY = centerY - boxH/2 + innerMargY;
            float maxY = centerY + boxH/2 - innerMargY;
            
            float curCx = constrain(mouseX, minX, maxX);
            float curCy = constrain(mouseY, minY, maxY);
            
            float wx = (curCx - minX) * 10f / (maxX - minX);
            float wy = ((centerY + boxH/2 - innerMargY) - curCy) * 10f / (boxH - innerMargY * 2);
            
            wx = constrain(wx, 0f, 10f);
            wy = constrain(wy, 0f, 10f);
            
            if (draggedCornerIndex == 0) { // sol-alt
                clipXMin = min(wx, clipXMax - 0.2f);
                clipYMin = min(wy, clipYMax - 0.2f);
            } else if (draggedCornerIndex == 1) { // sol-üst
                clipXMin = min(wx, clipXMax - 0.2f);
                clipYMax = max(wy, clipYMin + 0.2f);
            } else if (draggedCornerIndex == 2) { // sağ-üst
                clipXMax = max(wx, clipXMin + 0.2f);
                clipYMax = max(wy, clipYMin + 0.2f);
            } else if (draggedCornerIndex == 3) { // sağ-alt
                clipXMax = max(wx, clipXMin + 0.2f);
                clipYMin = min(wy, clipYMax - 0.2f);
            }
        }
    }
    // --- GÖREV 3: SHOELACE (BAĞCIK) ALAN HESAPLAMA ---
    float calculateShoelaceArea(ArrayList<PVector> poly) {
        int n = poly.size();
        if (n < 3) return 0f;
        float area = 0f;
        for (int i = 0; i < n; i++) {
            PVector p1 = poly.get(i);
            PVector p2 = poly.get((i + 1) % n);
            area += (p1.x * p2.y) - (p2.x * p1.y);
        }
        return Math.abs(area / 2.0f);
    }
    public static void main(String[] args) {
        PApplet.main(CropVisualizationToolProjects.class);
    }
}
