package net.vadosedart.launcher;

import com.formdev.flatlaf.FlatDarkLaf;
import net.vadosedart.ui.LauncherWindow;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(new FlatDarkLaf()); } catch (Exception e) { e.printStackTrace(); }
        UIManager.put("Component.focusColor", new Color(0, 210, 150));
        UIManager.put("Component.focusedBorderColor", new Color(0, 210, 150));
        UIManager.put("Button.default.background", new Color(0, 180, 120));
        UIManager.put("Button.default.hoverBackground", new Color(0, 210, 150));
        UIManager.put("ProgressBar.foreground", new Color(0, 210, 150));
        UIManager.put("TabbedPane.selectedBackground", new Color(30, 35, 45));
        SwingUtilities.invokeLater(() -> new LauncherWindow().setVisible(true));
    }
}
