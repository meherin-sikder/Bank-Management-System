
package com.bank.bankmanagementsystem.dialog;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayDeque;
import java.util.Deque;

import javax.swing.JFrame;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;

public final class AppWindow {

    private record ViewState(
        String title,
        Component content,
        int width,
        int height
    ) {
    }

    private static JFrame mainFrame;

    private static JScrollPane activeScrollPane;

    private static ViewState currentView;

    private static boolean globalWheelInstalled = false;

    private static final Deque<ViewState> BACK_STACK =
        new ArrayDeque<>();

    private AppWindow() {
    }

    // Show Normal View

    public static void showView(
            Component currentSource,
            String title,
            Component content,
            int width,
            int height) {

        showView(
            currentSource,
            title,
            content,
            width,
            height,
            true
        );
    }

    // Show Root View

    public static void showRootView(
            Component currentSource,
            String title,
            Component content,
            int width,
            int height) {

        BACK_STACK.clear();

        showView(
            currentSource,
            title,
            content,
            width,
            height,
            false
        );
    }

    // Check Back Navigation

    public static boolean canGoBack() {
        return !BACK_STACK.isEmpty();
    }

    // Go Back to Previous View

    public static void goBack(Component currentSource) {

        Runnable task = () -> {

            if (BACK_STACK.isEmpty()) {

                if (mainFrame != null) {
                    mainFrame.setVisible(true);
                    mainFrame.toFront();
                }

                return;
            }

            ViewState previous = BACK_STACK.pop();

            renderView(
                currentSource,
                previous.title(),
                previous.content(),
                previous.width(),
                previous.height()
            );
        };

        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }

    // Internal View Navigation

    private static void showView(
            Component currentSource,
            String title,
            Component content,
            int width,
            int height,
            boolean pushCurrentToStack) {

        if (pushCurrentToStack && currentView != null) {
            BACK_STACK.push(currentView);
        }

        renderView(
            currentSource,
            title,
            content,
            width,
            height
        );
    }

    // Create Main Application Window

    private static void createMainFrame(String title) {

        mainFrame = new JFrame(title);

        mainFrame.setDefaultCloseOperation(
            JFrame.EXIT_ON_CLOSE
        );

        mainFrame.setResizable(true);

        // Get Available Desktop Dimensions

        Rectangle screenBounds =
            GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        int screenWidth = screenBounds.width;
        int screenHeight = screenBounds.height;

        // Initial Window Dimensions

        int windowWidth = Math.min(
            1200,
            (int) (screenWidth * 0.90)
        );

        int windowHeight = Math.min(
            800,
            (int) (screenHeight * 0.90)
        );

        // Minimum Window Dimensions

        int minWidth = Math.min(800, screenWidth);
        int minHeight = Math.min(600, screenHeight);

        mainFrame.setMinimumSize(
            new Dimension(minWidth, minHeight)
        );

        mainFrame.setSize(
            windowWidth,
            windowHeight
        );

        mainFrame.setLocationRelativeTo(null);

        installGlobalWheelListener();
    }

    // Render Main Application Window

    private static void renderView(
            Component currentSource,
            String title,
            Component content,
            int width,
            int height) {

        if (mainFrame == null) {
            createMainFrame(title);
        }

        mainFrame.setTitle(title);

        // Do not change the main window size during navigation.

        JScrollPane scrollPane;

        if (content instanceof JScrollPane sp) {

            scrollPane = sp;

            scrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED
            );

            scrollPane.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
            );

        } else {

            scrollPane = new JScrollPane(
                content,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED
            );

            scrollPane.setBorder(null);
        }

        scrollPane.setWheelScrollingEnabled(true);

        scrollPane.getVerticalScrollBar()
                  .setUnitIncrement(24);

        scrollPane.getHorizontalScrollBar()
                  .setUnitIncrement(24);

        activeScrollPane = scrollPane;

        mainFrame.setContentPane(scrollPane);

        currentView = new ViewState(
            title,
            content,
            width,
            height
        );

        mainFrame.revalidate();
        mainFrame.repaint();

        if (!mainFrame.isVisible()) {
            mainFrame.setVisible(true);
        } else {
            mainFrame.toFront();
        }

        // Dispose Previous Standalone JFrame

        if (currentSource != null) {

            Window owner =
                SwingUtilities.getWindowAncestor(currentSource);

            if (owner instanceof JFrame frame
                    && frame != mainFrame
                    && frame.isDisplayable()) {

                frame.dispose();
            }
        }
    }

    // Install Global Mouse Wheel Listener

    private static void installGlobalWheelListener() {

        if (globalWheelInstalled) {
            return;
        }

        globalWheelInstalled = true;

        AWTEventListener wheelListener = (AWTEvent event) -> {

            if (!(event instanceof MouseWheelEvent mwe)
                    || mwe.isConsumed()) {
                return;
            }

            if (mainFrame == null
                    || !mainFrame.isShowing()
                    || activeScrollPane == null) {
                return;
            }

            Component src = mwe.getComponent();

            Window eventWindow = src != null
                ? SwingUtilities.getWindowAncestor(src)
                : null;

            if (eventWindow != mainFrame && src != mainFrame) {
                return;
            }

            int notches = mwe.getWheelRotation();

            if (notches == 0) {
                return;
            }

            JScrollBar vBar =
                activeScrollPane.getVerticalScrollBar();

            JScrollBar hBar =
                activeScrollPane.getHorizontalScrollBar();

            if (mwe.isShiftDown()) {

                scrollBarByNotches(
                    hBar,
                    notches,
                    mwe.getScrollAmount()
                );

                return;
            }

            if (vBar != null
                    && vBar.isVisible()
                    && vBar.getMaximum()
                       - vBar.getVisibleAmount()
                       > vBar.getMinimum()) {

                int before = vBar.getValue();

                scrollBarByNotches(
                    vBar,
                    notches,
                    mwe.getScrollAmount()
                );

                if (vBar.getValue() != before
                        || (notches < 0
                            && before == vBar.getMinimum())
                        || (notches > 0
                            && before >= vBar.getMaximum()
                               - vBar.getVisibleAmount())) {

                    return;
                }
            }

            if (hBar != null
                    && hBar.isVisible()
                    && hBar.getMaximum()
                       - hBar.getVisibleAmount()
                       > hBar.getMinimum()) {

                scrollBarByNotches(
                    hBar,
                    notches,
                    mwe.getScrollAmount()
                );
            }
        };

        Toolkit.getDefaultToolkit().addAWTEventListener(
            wheelListener,
            AWTEvent.MOUSE_WHEEL_EVENT_MASK
        );
    }

    // Scroll Bar Movement

    private static void scrollBarByNotches(
            JScrollBar bar,
            int notches,
            int scrollAmount) {

        if (bar == null) {
            return;
        }

        int unit = Math.max(
            16,
            bar.getUnitIncrement(notches)
        );

        int delta = notches
            * unit
            * Math.max(1, scrollAmount);

        int maxVal = Math.max(
            bar.getMinimum(),
            bar.getMaximum() - bar.getVisibleAmount()
        );

        int nextVal = Math.max(
            bar.getMinimum(),
            Math.min(
                maxVal,
                bar.getValue() + delta
            )
        );

        bar.setValue(nextVal);
    }
}
