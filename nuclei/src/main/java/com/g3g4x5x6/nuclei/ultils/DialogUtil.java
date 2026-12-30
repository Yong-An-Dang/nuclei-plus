package com.g3g4x5x6.nuclei.ultils;

import com.g3g4x5x6.NucleiApp;

import javax.swing.*;
import java.awt.*;

public class DialogUtil {
    private DialogUtil() {

    }

    public static int yesOrNo(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg,
                L.M("dialog.title.tip", "提示"), JOptionPane.YES_NO_OPTION);
    }

    public static String input(Component parent, String msg) {
        return JOptionPane.showInputDialog(parent, msg);
    }

    public static void msg(String title, String msg) {
        JOptionPane.showMessageDialog(NucleiApp.nuclei, msg, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void info(String msg) {
        JOptionPane.showMessageDialog(NucleiApp.nuclei, msg,
                L.M("dialog.title.info", "信息"), JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(String msg) {
        JOptionPane.showMessageDialog(NucleiApp.nuclei, msg,
                L.M("dialog.title.warn", "警告"), JOptionPane.WARNING_MESSAGE);
    }

    public static void error(String msg) {
        JOptionPane.showMessageDialog(NucleiApp.nuclei, msg,
                L.M("dialog.title.error", "错误"), JOptionPane.ERROR_MESSAGE);
    }
}
