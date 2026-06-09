import processing.core.PApplet;
import processing.core.PVector;
import processing.core.PFont; // Yazı tipi için kütüphane eklendi

public class CropVisualizationToolProjects extends PApplet {
    int screenState = 0; // 0: Ana Menü, 1: Görev 1, 2: Görev 2, 3: Görev 3
    PVector[] orbs;
    PVector[] orbSpeeds;
    int[] orbColors;
    PFont mainFont; // Türkçe karakterleri destekleyecek font değişkeni

    public void settings() {
        size(1000, 700);
    }

    public void setup() {
        surface.setResizable(true);
        surface.setTitle("Kırpma Görselleştirme Aracı");
        
        // --- TÜRKÇE KARAKTER DÜZELTMESİ ---
        // Arial fontu ile Türkçe desteği (Ş, İ, Ğ, Ç, Ö, Ü) aktif edildi
        mainFont = createFont("Arial", 32, true);
        textFont(mainFont);
        // ----------------------------------
        
        // Arka plan küreleri ayarları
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
        } else {
            drawReturnScreen();
        }
    }

    void drawModernBackground() {
        background(10, 15, 35);
        noStroke();
        
        // Hareketli gradyan küreler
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
        
        // Başlık
        fill(255);
        textSize(width * 0.04f);
        text("KIRPMA GÖRSELLEŞTİRME ARACI", width / 2, height * 0.2f);
        
        // Responsive Butonlar
        drawGlassButton("GÖREV 1", width / 2, height * 0.45f, width * 0.3f, height * 0.08f, 1);
        drawGlassButton("GÖREV 2", width / 2, height * 0.58f, width * 0.3f, height * 0.08f, 2);
        drawGlassButton("GÖREV 3", width / 2, height * 0.71f, width * 0.3f, height * 0.08f, 3);
    }

    void drawGlassButton(String label, float x, float y, float w, float h, int targetState) {
        boolean hover = mouseX > x - w/2 && mouseX < x + w/2 && mouseY > y - h/2 && mouseY < y + h/2;
        
        rectMode(CENTER);
        // Buzlu cam efekti
        if (hover) fill(255, 255, 255, 60); else fill(255, 255, 255, 30);
        stroke(255, 255, 255, 150);
        strokeWeight(1.5f);
        rect(x, y, w, h, 15);
        
        // Yazı
        fill(255);
        textSize(h * 0.4f);
        text(label, x, y - 2); // Yazı hizalaması için -2 ofseti korundu
    }

    void drawTask1() {
        // Geri Dön Butonu (Sol Üst)
        float btnW = 150;
        float btnH = 40;
        float btnX = 85;
        float btnY = 45;
        drawGlassButton("<- Geri Dön", btnX, btnY, btnW, btnH, 0);

        // Responsive Çerçeve Hesaplamaları
        float boxW = width * 0.42f;
        float boxH = height * 0.65f;
        float spacing = width * 0.04f;
        float centerY = height * 0.55f;

        // Sol Kutu: WINDOW SPACE
        float leftX = width / 2 - boxW / 2 - spacing / 2;
        drawGlassBox(leftX, centerY, boxW, boxH, "WINDOW SPACE");

        // Sağ Kutu: VIEWPORT SPACE
        float rightX = width / 2 + boxW / 2 + spacing / 2;
        drawGlassBox(rightX, centerY, boxW, boxH, "VIEWPORT SPACE");
    }

    void drawGlassBox(float x, float y, float w, float h, String title) {
        rectMode(CENTER);
        // Buzlu cam kutu
        fill(255, 255, 255, 20);
        stroke(255, 255, 255, 100);
        strokeWeight(1.5f);
        rect(x, y, w, h, 15);

        // Başlık
        fill(255);
        textAlign(CENTER, BOTTOM);
        textSize(18);
        text(title, x, y - h / 2 - 15);
    }

    void drawReturnScreen() {
        fill(255, 255, 255, 200);
        textAlign(CENTER, CENTER);
        textSize(30);
        text("GÖREV " + screenState + " EKRANI\n\n(Geri dönmek için tıklayın)", width / 2, height / 2);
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
        } else if (screenState == 1) {
            // Geri Dön Butonu Kontrolü (btnX=85, btnY=45, btnW=150, btnH=40)
            if (mouseX > 85 - 75 && mouseX < 85 + 75 && mouseY > 45 - 20 && mouseY < 45 + 20) {
                screenState = 0;
            }
        } else {
            screenState = 0;
        }
    }

    public static void main(String[] args) {
        PApplet.main(CropVisualizationToolProjects.class);
    }
}
