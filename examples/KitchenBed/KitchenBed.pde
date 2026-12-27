// A 3 m kitchen bed with four crops and a plant list.
import lt.sodybai.bedplan.*;

void setup() {
  size(960, 560);
  background(255);

  BedPlan bed = new BedPlan(300, 120);
  bed.add("Carrots", 6, 20, 4);
  bed.add("Onions", 10, 25, 2);
  bed.add("Beetroot", 12, 30, 2);
  bed.fill("Lettuce", 28, 26, BedPlan.STAGGERED);

  fill(40);
  textSize(17);
  bed.drawNames(g, 30, 52, width - 60);
  bed.draw(g, 30, 60, width - 60);

  float y = 60 + bed.drawnHeight(width - 60) + 40;
  String list = "";
  for (String crop : bed.counts().keySet()) {
    list += crop + " " + bed.count(crop) + "     ";
  }
  text("Plants needed:  " + list, 30, y);
}
