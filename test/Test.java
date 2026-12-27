import lt.sodybai.bedplan.BedPlan;

public class Test {
  static int n;

  static void check(boolean ok, String what) {
    n++;
    if (!ok) throw new AssertionError(what);
  }

  public static void main(String[] args) {
    BedPlan b = new BedPlan(300, 120);
    check(b.add("Carrot", 5, 20, 4) == 4, "four rows fit");
    check(b.count("Carrot") == 96, "24 carrots a row, got " + b.count("Carrot"));
    check(Math.abs(b.free() - 220) < .01, "free length");
    check(b.fill("Lettuce", 30, 30, BedPlan.STAGGERED) == 7, "seven rows fill 220 cm");
    check(b.count("Lettuce") == 4 * 4 + 3 * 3, "staggered rows lose one plant");
    check(b.add("Leek", 10, 30, 1) == 0 && b.count("Leek") == 0, "no room left");
    check(b.counts().size() == 2, "two crops");
    check(new BedPlan(100, 20).add("Pumpkin", 100, 50, 1) == 0, "wider than the bed");
    java.util.Random r = new java.util.Random(3);
    for (int t = 0; t < 300; t++) {
      float len = 50 + r.nextInt(600), wid = 40 + r.nextInt(120);
      b = new BedPlan(len, wid);
      for (int i = 0; i < 5; i++) {
        b.add("c" + i, 5 + r.nextInt(40), 10 + r.nextInt(50), 1 + r.nextInt(6), r.nextInt(2));
        if (r.nextInt(3) == 0) b.skip(r.nextInt(30));
      }
      check(b.free() >= -.01, "never longer than the bed");
      for (BedPlan.Plant p : b.plants()) {
        check(p.x > 0 && p.x < len && p.y > 0 && p.y < wid, "plant inside the bed");
      }
      for (int i = 0; i < b.plants().size(); i++) {
        for (int j = i + 1; j < b.plants().size(); j++) {
          BedPlan.Plant p = b.plants().get(i), q = b.plants().get(j);
          if (p.name.equals(q.name)) {
            check(Math.hypot(p.x - q.x, p.y - q.y) >= p.spread - .02, "gap kept");
          }
        }
      }
    }
    boolean thrown = false;
    try { new BedPlan(10, -1); } catch (IllegalArgumentException e) { thrown = true; }
    check(thrown, "bad bed refused");
    System.out.println("BedPlan: " + n + " checks passed");
  }
}
