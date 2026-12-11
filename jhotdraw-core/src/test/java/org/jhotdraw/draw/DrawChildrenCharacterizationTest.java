package org.jhotdraw.draw;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import org.jhotdraw.draw.figure.Figure;
import org.jhotdraw.draw.figure.GroupFigure;
import org.jhotdraw.draw.figure.RectangleFigure;
import org.junit.jupiter.api.Test;

/**
 * Characterization tests for the loop that decides which children are painted, in
 * DefaultDrawing.draw(Graphics2D, Collection) and AbstractAttributedCompositeFigure.draw(Graphics2D).
 * Written before the refactoring; they must pass before and after it.
 */
class DrawChildrenCharacterizationTest {

  /** Records its name every time it is drawn. */
  static class SpyFigure extends RectangleFigure {
    private static final long serialVersionUID = 1L;
    private final String name;
    private final List<String> log;

    SpyFigure(String name, List<String> log, double x, double y) {
      super(x, y, 20, 20);
      this.name = name;
      this.log = log;
    }

    @Override
    public void draw(Graphics2D g) {
      log.add(name);
    }
  }

  private static Graphics2D graphics(Rectangle clip) {
    Graphics2D g = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB).createGraphics();
    if (clip != null) {
      g.setClip(clip);
    }
    return g;
  }

  @Test
  void drawingPaintsVisibleFiguresInsideTheClip() {
    List<String> log = new ArrayList<>();
    List<Figure> figures = new ArrayList<>();
    figures.add(new SpyFigure("inside", log, 10, 10));
    figures.add(new SpyFigure("outside", log, 150, 150));
    new DefaultDrawing().draw(graphics(new Rectangle(0, 0, 50, 50)), figures);
    assertEquals(List.of("inside"), log);
  }

  @Test
  void drawingSkipsHiddenFigures() {
    List<String> log = new ArrayList<>();
    SpyFigure hidden = new SpyFigure("hidden", log, 10, 10);
    hidden.setVisible(false);
    List<Figure> figures = new ArrayList<>();
    figures.add(hidden);
    figures.add(new SpyFigure("shown", log, 40, 40));
    new DefaultDrawing().draw(graphics(new Rectangle(0, 0, 200, 200)), figures);
    assertEquals(List.of("shown"), log);
  }

  @Test
  void groupPaintsVisibleChildrenInsideTheClip() {
    List<String> log = new ArrayList<>();
    GroupFigure group = new GroupFigure();
    group.basicAdd(new SpyFigure("inside", log, 10, 10));
    group.basicAdd(new SpyFigure("outside", log, 150, 150));
    SpyFigure hidden = new SpyFigure("hidden", log, 20, 20);
    hidden.setVisible(false);
    group.basicAdd(hidden);
    group.draw(graphics(new Rectangle(0, 0, 50, 50)));
    assertEquals(List.of("inside"), log);
  }

  @Test
  void groupWithoutClipPaintsEveryVisibleChild() {
    List<String> log = new ArrayList<>();
    GroupFigure group = new GroupFigure();
    group.basicAdd(new SpyFigure("a", log, 10, 10));
    group.basicAdd(new SpyFigure("b", log, 150, 150));
    SpyFigure hidden = new SpyFigure("hidden", log, 20, 20);
    hidden.setVisible(false);
    group.basicAdd(hidden);
    group.draw(graphics(null));
    assertEquals(List.of("a", "b"), log);
  }

  @Test
  void nestedGroupsAreDrawnRecursively() {
    List<String> log = new ArrayList<>();
    GroupFigure outer = new GroupFigure();
    GroupFigure inner = new GroupFigure();
    inner.basicAdd(new SpyFigure("deep", log, 10, 10));
    outer.basicAdd(inner);
    outer.basicAdd(new SpyFigure("shallow", log, 40, 40));
    outer.draw(graphics(new Rectangle(0, 0, 200, 200)));
    assertEquals(List.of("deep", "shallow"), log);
  }
}
