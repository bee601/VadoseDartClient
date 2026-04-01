package net.vadosedart.ui;

import net.vadosedart.launcher.LauncherConfig;
import net.vadosedart.minecraft.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LauncherWindow extends JFrame {
    private static final Color BG_DARK = new Color(15, 18, 25);
    private static final Color BG_CARD = new Color(22, 27, 38);
    private static final Color BG_TAB = new Color(28, 34, 46);
    private static final Color ACCENT = new Color(0, 210, 150);
    private static final Color TEXT_PRIMARY = new Color(230, 235, 245);
    private static final Color TEXT_SECONDARY = new Color(130, 140, 160);

    private JTabbedPane tabs;
    private PlayPanel playPanel;
    private ModsPanel modsPanel;
    private ServerPanel serverPanel;
    private SettingsPanel settingsPanel;

    public LauncherWindow() {
        setTitle("Vadose & Dart Client");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 680);
        setMinimumSize(new Dimension(800, 550));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_DARK);
        header.setBorder(new EmptyBorder(16, 20, 8, 20));

        // Logo area
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logo.setBackground(BG_DARK);

        JLabel dart = new JLabel("⟩");
        dart.setFont(new Font("Monospaced", Font.BOLD, 28));
        dart.setForeground(ACCENT);

        JLabel title = new JLabel(" Vadose");
        title.setFont(new Font("Dialog", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);

        JLabel amp = new JLabel("&");
        amp.setFont(new Font("Dialog", Font.BOLD, 22));
        amp.setForeground(ACCENT);

        JLabel dart2 = new JLabel("Dart");
        dart2.setFont(new Font("Dialog", Font.BOLD, 22));
        dart2.setForeground(TEXT_PRIMARY);

        JLabel version = new JLabel("  v1.0");
        version.setFont(new Font("Dialog", Font.PLAIN, 12));
        version.setForeground(TEXT_SECONDARY);

        logo.add(dart); logo.add(title); logo.add(new JLabel(" "));
        logo.add(amp); logo.add(new JLabel(" ")); logo.add(dart2); logo.add(version);
        header.add(logo, BorderLayout.WEST);

        // User display
        JLabel userLabel = new JLabel("👤 " + LauncherConfig.get().getUsername());
        userLabel.setForeground(TEXT_SECONDARY);
        userLabel.setFont(new Font("Dialog", Font.PLAIN, 12));
        header.add(userLabel, BorderLayout.EAST);

        // Separator
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(BG_DARK);
        wrap.add(header, BorderLayout.CENTER);
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(40, 50, 65));
        wrap.add(sep, BorderLayout.SOUTH);
        return wrap;
    }

    private JComponent buildContent() {
        tabs = new JTabbedPane();
        tabs.setBackground(BG_DARK);
        tabs.setForeground(TEXT_PRIMARY);
        tabs.setFont(new Font("Dialog", Font.PLAIN, 13));

        playPanel = new PlayPanel(this);
        modsPanel = new ModsPanel();
        serverPanel = new ServerPanel();
        settingsPanel = new SettingsPanel(this);

        tabs.addTab("▶  Play", playPanel);
        tabs.addTab("🧩  Mods", modsPanel);
        tabs.addTab("🖥  Servers", serverPanel);
        tabs.addTab("⚙  Settings", settingsPanel);

        return tabs;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        footer.setBackground(new Color(12, 15, 20));
        footer.setBorder(new EmptyBorder(2, 12, 2, 12));
        JLabel status = new JLabel("Ready");
        status.setForeground(ACCENT);
        status.setFont(new Font("Dialog", Font.PLAIN, 11));
        footer.add(status);
        return footer;
    }

    public void refreshUsername() {
        // Called after settings save
        revalidate(); repaint();
    }

    // Shared colors for child panels
    public static Color bgDark() { return BG_DARK; }
    public static Color bgCard() { return BG_CARD; }
    public static Color accent() { return ACCENT; }
    public static Color textPrimary() { return TEXT_PRIMARY; }
    public static Color textSecondary() { return TEXT_SECONDARY; }
    public static Color bgTab() { return BG_TAB; }
}
