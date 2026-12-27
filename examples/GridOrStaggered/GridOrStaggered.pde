// Compares a straight grid with staggered rows. Move the mouse to change the spacing.
import lt.sodybai.bedplan.*;

void setup() {
  size(900, 460);
  mouseX = width / 2;
}

void draw() {
  background(255);
  float gap = map(mouseX, 0, width, 15, 45);
  drawBed(BedPlan.GRID, 30, "Grid", gap, gap);
  // rows can stand closer together when every second one is shifted
  drawBed(BedPlan.STAGGERED, 465, "Staggered", gap, gap * 0.866f);
}

void drawBed(int pattern, float x, String title, float plantGap, float rowGap) {
  BedPlan bed = new BedPlan(150, 120);
  bed.fill("Lettuce", plantGap, rowGap, pattern);
  bed.draw(g, x, 70, 405);
  fill(40);
  textSize(18);
  text(title + ", " + nf(plantGap, 0, 1) + " cm apart: " + bed.count("Lettuce") + " plants", x, 45);
}
