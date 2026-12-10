package com.pycodder.reanimated.anim;

import com.pycodder.reanimated.config.ReAnimatedConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Плавная подсветка слота — это ванильная подсветка, сдвинутая туда, где сейчас едет
 * рамка. Свою поверх мы не рисуем: иначе под курсором лежали бы сразу две подсветки —
 * ванильная, которая перескакивает, и наша, которая её догоняет, — и слот выходил
 * почти белым. Так подсветка выглядит ровно как в ванили или в ресурспаке, только
 * переезжает плавно.
 *
 * Подсветку рисует сам виджет слота, задняя часть до предмета, передняя после; сдвигаются
 * обе. Положение рамки общее для всех слотов экрана, поэтому живёт здесь: экран
 * открывает кадр в {@link #begin}, а слот, который рисует подсветку, сдвигает её в
 * {@link #push}.
 */
public final class SlotHighlight {
    private static Object owner;
    private static boolean frameOpen;
    private static float x = Float.NaN;
    private static float y = Float.NaN;
    private static long time;
    private static boolean pushed;

    private SlotHighlight() {}

    /** Начало отрисовки слотов экрана {@code screen}; {@code anyHighlighted} — есть ли слот под курсором или фокусом. */
    public static void begin(Object screen, boolean anyHighlighted) {
        frameOpen = true;
        if (screen != owner || !anyHighlighted) {
            owner = screen;
            x = Float.NaN;
            y = Float.NaN;
        }
    }

    public static void end() {
        frameOpen = false;
    }

    /** Сдвигает подсветку слота с левым верхним углом {@code slotX, slotY} к точке, где едет рамка. */
    public static void push(GuiGraphicsExtractor extractor, int slotX, int slotY) {
        pushed = false;
        if (!frameOpen) return;
        ReAnimatedConfig c = ReAnimatedConfig.get();
        if (!c.slotHighlightEnabled || c.pvpMode || Anim.screenTurnedOff()) {
            x = Float.NaN;
            return;
        }

        long now = Anim.now();
        float dt = time == 0L ? 0f : (now - time) / 1000f;
        if (dt > 0.2f) dt = 0.2f;
        time = now;

        if (Float.isNaN(x) || Float.isNaN(y)) {
            x = slotX;
            y = slotY;
        } else {
            x = Easing.approach(x, slotX, dt, c.slotHighlightSpeed);
            y = Easing.approach(y, slotY, dt, c.slotHighlightSpeed);
        }

        int dx = Math.round(x) - slotX;
        int dy = Math.round(y) - slotY;
        if (dx == 0 && dy == 0) return;
        UiTransform.pushAppear(extractor.pose(), 0f, 0f, 1f, dx, dy);
        pushed = true;
    }

    public static void pop(GuiGraphicsExtractor extractor) {
        if (!pushed) return;
        pushed = false;
        UiTransform.popAppear(extractor.pose());
    }
}
