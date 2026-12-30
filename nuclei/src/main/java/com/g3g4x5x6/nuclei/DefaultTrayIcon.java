package com.g3g4x5x6.nuclei;

import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

@Slf4j
public class DefaultTrayIcon extends TrayIcon {
    private final JDialog dialog = new JDialog();

    /**
     * 构造方法，创建带指定图像、工具提示和弹出菜单的 DefaultTrayIcon
     *
     * @param image     显示在系统托盘的图标
     * @param tips      鼠标移动到系统托盘图标上的提示信息
     * @param popupMenu 弹出菜单
     */
    public DefaultTrayIcon(Image image, String tips, JPopupMenu popupMenu) {
        super(image, tips);

        dialog.setUndecorated(true);
        dialog.setPreferredSize(new Dimension(1, 1));
        dialog.setSize(new Dimension(1, 1));
        dialog.setAlwaysOnTop(true);

        // 设置系统图标大小为自动调整
        this.setImageAutoSize(true);

        // 为TrayIcon设置鼠标监听器
        this.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseReleased(MouseEvent e) {

                // 鼠标右键在组件上释放时调用，显示弹出菜单
                if (e.getButton() == MouseEvent.BUTTON3 && popupMenu != null) {
                    Dimension size = popupMenu.getPreferredSize();
                    Point pointer = pointerOnScreen(e);
                    Point location = menuLocation(pointer, size, usableScreenBounds(pointer));

                    log.debug("tray menu pointer={}, size={}, location={}", pointer, size, location);
                    dialog.setLocation(location);
                    dialog.setVisible(true);
                    popupMenu.show(dialog, 0, 0);
                }
            }
        });

        //为弹出菜单添加监听器
        popupMenu.addPopupMenuListener(new PopupMenuListener() {

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                dialog.setVisible(false);
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                dialog.setVisible(false);
            }
        });

    }

    /**
     * TrayIcon mouse events are not delivered by a Swing component, so
     * {@link MouseEvent#getX()} / {@link MouseEvent#getY()} can be relative to
     * the icon and land near the screen origin. Prefer the pointer's screen
     * location, then the event's screen location.
     */
    static Point pointerOnScreen(MouseEvent e) {
        try {
            PointerInfo info = MouseInfo.getPointerInfo();
            if (info != null && info.getLocation() != null) {
                return info.getLocation();
            }
        } catch (Exception ignored) {
        }
        try {
            return e.getLocationOnScreen();
        } catch (Exception ignored) {
        }
        return new Point(e.getX(), e.getY());
    }

    static Rectangle usableScreenBounds(Point pointer) {
        GraphicsConfiguration gc = null;
        for (GraphicsDevice device : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
            GraphicsConfiguration candidate = device.getDefaultConfiguration();
            if (candidate.getBounds().contains(pointer)) {
                gc = candidate;
                break;
            }
        }
        if (gc == null) {
            gc = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
        }
        Rectangle bounds = gc.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(gc);
        return new Rectangle(
                bounds.x + insets.left,
                bounds.y + insets.top,
                bounds.width - insets.left - insets.right,
                bounds.height - insets.top - insets.bottom
        );
    }

    /**
     * Place the menu next to the pointer and keep it inside the usable screen.
     * Open upward when the pointer is in the lower half, which is the usual tray position.
     */
    static Point menuLocation(Point pointer, Dimension menuSize, Rectangle usable) {
        int width = Math.max(menuSize.width, 1);
        int height = Math.max(menuSize.height, 1);

        int x = pointer.x;
        if (x + width > usable.x + usable.width) {
            x = pointer.x - width;
        }
        if (x < usable.x) {
            x = usable.x;
        }
        if (x + width > usable.x + usable.width) {
            x = usable.x + usable.width - width;
        }

        boolean openUp = pointer.y >= usable.y + usable.height / 2;
        int y = openUp ? pointer.y - height : pointer.y;
        if (y < usable.y) {
            y = pointer.y;
        }
        if (y + height > usable.y + usable.height) {
            y = pointer.y - height;
        }
        if (y < usable.y) {
            y = usable.y;
        }
        if (y + height > usable.y + usable.height) {
            y = Math.max(usable.y, usable.y + usable.height - height);
        }
        return new Point(x, y);
    }
}
