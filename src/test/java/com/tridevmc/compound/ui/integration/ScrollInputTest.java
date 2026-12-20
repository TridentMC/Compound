package com.tridevmc.compound.ui.integration;

import com.tridevmc.compound.ui.scope.ICompositionScope;
import com.tridevmc.compound.test.MinecraftMockExtension;
import com.tridevmc.compound.ui.element.Column;
import com.tridevmc.compound.ui.element.Rect;
import com.tridevmc.compound.ui.element.ScrollArea;
import com.tridevmc.compound.ui.event.MouseScrollEvent;
import com.tridevmc.compound.ui.screen.IScreenContext;
import com.tridevmc.compound.ui.tree.UITree;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

@ExtendWith(MinecraftMockExtension.class)
class ScrollInputTest {
    @Test
    void horizontalWheelMovesContent() {
        var tree = new UITree();
        var area = new ScrollArea(ScrollArea.Direction.HORIZONTAL);
        ICompositionScope.root(tree).e(area, scroll -> {
            scroll.layout().fixedSize(100, 40);
            scroll.fillSlot(ScrollArea.CONTENT_SLOT, content ->
                    content.e(new Rect(0), rect -> rect.layout().fixedSize(300, 10)));
        });
        tree.prepareFrame(100, 40, mock(IScreenContext.class));

        assertTrue(tree.dispatchScroll(10, 5, new MouseScrollEvent(10, 5, -1, 0)));
        assertEquals(20, area.getScrollXState().get());
    }

    @Test
    void scrollbarPaddingControlsGapBeforeScrollbar() {
        assertEquals(4, contentToScrollbarGap(null));
        assertEquals(0, contentToScrollbarGap(0));
        assertThrows(IllegalArgumentException.class, () -> new ScrollArea().scrollbarPadding(-1));
    }

    private static int contentToScrollbarGap(Integer padding) {
        var tree = new UITree();
        var area = new ScrollArea().scrollbarStyle(ScrollArea.ScrollbarStyle.GRIPPY);
        if (padding != null) area.scrollbarPadding(padding);
        int scrollbar = 14;
        ICompositionScope.root(tree).e(area, scroll -> {
            scroll.layout().fixedSize(144 + scrollbar + (padding == null ? 4 : padding), 40);
            scroll.fillSlot(ScrollArea.CONTENT_SLOT, content ->
                    content.e(new Rect(0), rect -> rect.layout().fixedSize(144, 100)));
        });
        tree.prepareFrame(200, 100, mock(IScreenContext.class));
        var host = tree.getNodeForElement(area);
        var content = host.getChildren().getFirst().getBounds();
        var track = host.getChildren().get(1).getBounds();
        assertEquals(144, content.width());
        assertEquals(scrollbar, track.width());
        int gap = track.x() - content.right();
        tree.reset();
        return gap;
    }

    @Test
    void nestedScrollAtItsLimitBubblesToParent() {
        var tree = new UITree();
        var outer = new ScrollArea();
        var inner = new ScrollArea();
        ICompositionScope.root(tree).e(outer, scroll -> {
            scroll.layout().fixedSize(100, 100);
            scroll.fillSlot(ScrollArea.CONTENT_SLOT, content -> content.e(new Column(), column -> {
                column.layout().fillMaxWidth();
                column.e(inner, nested -> {
                    nested.layout().fillMaxWidth().fixedHeight(40);
                    nested.fillSlot(ScrollArea.CONTENT_SLOT, body ->
                            body.e(new Rect(0), rect -> rect.layout().fixedSize(30, 120)));
                });
                column.e(new Rect(0), rect -> rect.layout().fixedSize(30, 200));
            }));
        });
        var context = mock(IScreenContext.class);
        tree.prepareFrame(100, 100, context);
        inner.scrollTo(0, inner.getMaxScrollY());
        tree.prepareFrame(100, 100, context);

        assertTrue(tree.dispatchScroll(10, 5, new MouseScrollEvent(10, 5, -1)));
        assertEquals(20, outer.getScrollYState().get());
        assertEquals(inner.getMaxScrollY(), inner.getScrollYState().get());
    }
}
