package lt.sodybai.bedplan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import processing.core.PConstants;
import processing.core.PGraphics;

/**
 * Lays plants out in a rectangular garden bed and draws the bed from above.
 * Crops follow each other along the length of the bed, each in its own strip.
 * All sizes are in centimetres.
 */
public class BedPlan {

  /** Plants stand in straight rows. */
  public static final int GRID = 0;
  /** Every second row is shifted by half a gap. */
  public static final int STAGGERED = 1;

  private static final int[] COLORS = {
    0xFF7FB069, 0xFFE07A5F, 0xFF9B7EDE, 0xFFF2CC5C, 0xFF5FA8D3, 0xFFD96C9F, 0xFFB5D99C, 0xFFF4A259
  };

  private final float length;
  private final float width;
  private float used;
  private final ArrayList<Plant> plants = new ArrayList<>();
  private final ArrayList<Strip> strips = new ArrayList<>();

  private static final class Strip {
    final String name;
    final float from, to;

    Strip(String name, float from, float to) {
      this.name = name;
      this.from = from;
      this.to = to;
    }
  }

  /**
   * @param length length of the bed in cm, drawn from left to right
   * @param width width of the bed in cm
   */
  public BedPlan(float length, float width) {
    if (!(length > 0) || !(width > 0)) {
      throw new IllegalArgumentException("The bed needs a length and a width above zero.");
    }
    this.length = length;
    this.width = width;
  }

  /** Adds rows of a crop in a straight grid. */
  public int add(String name, float plantGap, float rowGap, int rows) {
    return add(name, plantGap, rowGap, rows, GRID);
  }

  /**
   * Adds rows of a crop after the crops that are already in the bed. A row runs
   * across the bed. Plants keep half a gap from the edges of their strip.
   *
   * @param name name of the crop
   * @param plantGap distance between plants in a row, cm
   * @param rowGap distance between rows, cm
   * @param rows number of rows wanted
   * @param pattern GRID or STAGGERED
   * @return number of rows that had room in the bed
   */
  public int add(String name, float plantGap, float rowGap, int rows, int pattern) {
    if (!(plantGap > 0) || !(rowGap > 0) || rows < 1) {
      throw new IllegalArgumentException("The gaps and the number of rows must be above zero.");
    }
    int fit = Math.min(rows, (int) Math.floor((length - used) / rowGap + 0.0001));
    int perRow = (int) Math.floor(width / plantGap + 0.0001);
    if (fit < 1 || perRow < 1) {
      return 0;
    }
    int color = COLORS[colorIndex(name)];
    for (int r = 0; r < fit; r++) {
      boolean shifted = pattern == STAGGERED && r % 2 == 1;
      int n = shifted ? perRow - 1 : perRow;
      float start = (width - (n - 1) * plantGap) / 2;
      for (int i = 0; i < n; i++) {
        plants.add(new Plant(name, used + (r + 0.5f) * rowGap, start + i * plantGap,
            Math.min(plantGap, rowGap), color));
      }
    }
    strips.add(new Strip(name, used, used + fit * rowGap));
    used += fit * rowGap;
    return fit;
  }

  /** Fills the rest of the bed with one crop and returns the number of rows. */
  public int fill(String name, float plantGap, float rowGap, int pattern) {
    return add(name, plantGap, rowGap, Integer.MAX_VALUE, pattern);
  }

  /** Leaves a gap along the bed, for example a stepping board. */
  public BedPlan skip(float cm) {
    used = Math.min(length, used + Math.max(0, cm));
    return this;
  }

  private final ArrayList<String> names = new ArrayList<>();

  private int colorIndex(String name) {
    if (!names.contains(name)) {
      names.add(name);
    }
    return names.indexOf(name) % COLORS.length;
  }

  /** Length of the bed that is still free, cm. */
  public float free() {
    return length - used;
  }

  /** All plants in planting order. */
  public List<Plant> plants() {
    return Collections.unmodifiableList(plants);
  }

  /** Number of plants of one crop. */
  public int count(String name) {
    return counts().getOrDefault(name, 0);
  }

  /** Number of plants of every crop, in the order they were added. */
  public Map<String, Integer> counts() {
    LinkedHashMap<String, Integer> out = new LinkedHashMap<>();
    for (Plant p : plants) {
      out.merge(p.name, 1, Integer::sum);
    }
    return out;
  }

  /** Height a drawing will have when it is drawn with this width. */
  public float drawnHeight(float drawnWidth) {
    return drawnWidth * width / length;
  }

  /**
   * Draws the bed. In a sketch pass {@code g} as the first argument, or any
   * PGraphics you made yourself.
   *
   * @param g where to draw
   * @param x left edge of the drawing
   * @param y top edge of the drawing
   * @param drawnWidth width of the drawing, the height follows from the bed
   */
  public void draw(PGraphics g, float x, float y, float drawnWidth) {
    float k = drawnWidth / length;
    g.pushStyle();
    g.rectMode(PConstants.CORNER);
    g.ellipseMode(PConstants.CENTER);
    g.stroke(0xFF8A6B4F);
    g.strokeWeight(3);
    g.fill(0xFFEADBC8);
    g.rect(x, y, drawnWidth, width * k);
    g.strokeWeight(1);
    g.stroke(0xFFCDB79E);
    for (Strip s : strips) {
      if (s.to < length - 0.01f) {
        g.line(x + s.to * k, y + 2, x + s.to * k, y + width * k - 2);
      }
    }
    g.noStroke();
    for (Plant p : plants) {
      float d = p.spread * k;
      g.fill(p.color, 90);
      g.ellipse(x + p.x * k, y + p.y * k, d * 0.92f, d * 0.92f);
      g.fill(p.color);
      g.ellipse(x + p.x * k, y + p.y * k, d * 0.4f, d * 0.4f);
    }
    g.popStyle();
  }

  /** Draws the name of every crop above its strip. Uses the current text size and fill. */
  public void drawNames(PGraphics g, float x, float y, float drawnWidth) {
    float k = drawnWidth / length;
    g.pushStyle();
    g.textAlign(PConstants.CENTER, PConstants.BOTTOM);
    for (Strip s : strips) {
      g.text(s.name, x + (s.from + s.to) / 2 * k, y);
    }
    g.popStyle();
  }

  /** One plant and its place in the bed. */
  public static final class Plant {
    /** Name of the crop. */
    public final String name;
    /** Place in the bed in cm, x along the length and y across. */
    public final float x, y;
    /** Room the plant has, cm. */
    public final float spread;
    /** Fill colour used in the drawing. */
    public final int color;

    Plant(String name, float x, float y, float spread, int color) {
      this.name = name;
      this.x = x;
      this.y = y;
      this.spread = spread;
      this.color = color;
    }
  }
}
