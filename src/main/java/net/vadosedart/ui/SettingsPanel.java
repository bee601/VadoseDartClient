package net.vadosedart.ui;

import net.vadosedart.launcher.LauncherConfig;
import net.vadosedart.minecraft.JavaManager;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import java.util.List;

public class SettingsPanel extends JPanel {
    private JTextField usernameField;
    private JSpinner ramSpinner;
    private JComboBox<JavaManager.JavaInstall> javaCombo;
    private JTextField customJavaField;
    private JLabel gamePathLabel;
    private LauncherWindow parent;

    public SettingsPanel(LauncherWindow parent) {
        this.parent = parent;
        setBackground(LauncherWindow.bgDark());
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 32, 24, 32));

        JPanel content = new JPanel();
        content.setBackground(LauncherWindow.bgDark());
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(buildSection("Account", buildAccountSection()));
        content.add(Box.createVerticalStrut(16));
        content.add(buildSection("Performance", buildPerformanceSection()));
        content.add(Box.createVerticalStrut(16));
        content.add(buildSection("Java", buildJavaSection()));
        content.add(Box.createVerticalStrut(16));
        content.add(buildSection("Paths", buildPathsSection()));
        content.add(Box.createVerticalStrut(24));
        content.add(buildSaveButton());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setBackground(LauncherWindow.bgDark());
        scroll.getViewport().setBackground(LauncherWindow.bgDark());
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        add(scroll, BorderLayout.CENTER);

        loadValues();
    }

    private JPanel buildSection(String title, JComponent body) {
        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setBackground(LauncherWindow.bgDark());
        section.setAlignmentX(LEFT_ALIGNMENT);
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel lbl = new JLabel(title.toUpperCase());
        lbl.setForeground(LauncherWindow.accent());
        lbl.setFont(new Font("Dialog", Font.BOLD, 10));
        lbl.setBorder(new EmptyBorder(0, 0, 4, 0));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(LauncherWindow.bgCard());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(40, 52, 68), 1),
                new EmptyBorder(14, 18, 14, 18)));
        card.add(body, BorderLayout.CENTER);

        section.add(lbl, BorderLayout.NORTH);
        section.add(card, BorderLayout.CENTER);
        return section;
    }

    private JComponent buildAccountSection() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        p.setBackground(LauncherWindow.bgCard());
        JLabel lbl = new JLabel("Username:");
        lbl.setForeground(LauncherWindow.textSecondary());
        lbl.setFont(new Font("Dialog", Font.PLAIN, 12));
        usernameField = new JTextField(20);
        styleField(usernameField);
        JLabel note = new JLabel("(Offline mode — no account needed)");
        note.setForeground(new Color(90, 110, 140));
        note.setFont(new Font("Dialog", Font.ITALIC, 11));
        p.add(lbl); p.add(usernameField); p.add(note);
        return p;
    }

    private JComponent buildPerformanceSection() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        p.setBackground(LauncherWindow.bgCard());
        JLabel lbl = new JLabel("RAM (MB):");
        lbl.setForeground(LauncherWindow.textSecondary());
        lbl.setFont(new Font("Dialog", Font.PLAIN, 12));
        SpinnerNumberModel model = new SpinnerNumberModel(2048, 512, 16384, 256);
        ramSpinner = new JSpinner(model);
        ramSpinner.setPreferredSize(new Dimension(100, 28));
        ramSpinner.setBackground(new Color(30, 36, 50));
        ((JSpinner.DefaultEditor) ramSpinner.getEditor()).getTextField().setBackground(new Color(30, 36, 50));
        ((JSpinner.DefaultEditor) ramSpinner.getEditor()).getTextField().setForeground(LauncherWindow.textPrimary());
        JLabel totalRam = new JLabel("System: " + (Runtime.getRuntime().maxMemory() / 1024 / 1024) + " MB JVM");
        totalRam.setForeground(new Color(90, 110, 140));
        totalRam.setFont(new Font("Dialog", Font.PLAIN, 11));
        p.add(lbl); p.add(ramSpinner); p.add(totalRam);
        return p;
    }

    private JComponent buildJavaSection() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(LauncherWindow.bgCard());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.anchor = GridBagConstraints.WEST;

        JLabel lbl = new JLabel("Detected Java:");
        lbl.setForeground(LauncherWindow.textSecondary());
        lbl.setFont(new Font("Dialog", Font.PLAIN, 12));
        gc.gridx = 0; gc.gridy = 0;
        p.add(lbl, gc);

        javaCombo = new JComboBox<>();
        javaCombo.setBackground(new Color(30, 36, 50));
        javaCombo.setForeground(LauncherWindow.textPrimary());
        javaCombo.setPreferredSize(new Dimension(420, 28));
        gc.gridx = 1;
        p.add(javaCombo, gc);

        JButton refreshJava = new JButton("Scan");
        refreshJava.setBackground(LauncherWindow.bgCard());
        refreshJava.setForeground(LauncherWindow.textSecondary());
        refreshJava.setBorderPainted(false);
        refreshJava.addActionListener(e -> loadJavaInstalls());
        gc.gridx = 2;
        p.add(refreshJava, gc);

        JLabel customLbl = new JLabel("Custom Path:");
        customLbl.setForeground(LauncherWindow.textSecondary());
        customLbl.setFont(new Font("Dialog", Font.PLAIN, 12));
        gc.gridx = 0; gc.gridy = 1;
        p.add(customLbl, gc);

        customJavaField = new JTextField(30);
        styleField(customJavaField);
        customJavaField.setToolTipText("Full path to java or java.exe");
        gc.gridx = 1;
        p.add(customJavaField, gc);

        JButton browse = new JButton("Browse");
        browse.setBackground(LauncherWindow.bgCard());
        browse.setForeground(LauncherWindow.textSecondary());
        browse.setBorderPainted(false);
        browse.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Java executable", "exe", ""));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                customJavaField.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });
        gc.gridx = 2; p.add(browse, gc);

        loadJavaInstalls();
        return p;
    }

    private JComponent buildPathsSection() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        p.setBackground(LauncherWindow.bgCard());
        JLabel lbl = new JLabel("Game Directory:");
        lbl.setForeground(LauncherWindow.textSecondary());
        lbl.setFont(new Font("Dialog", Font.PLAIN, 12));
        gamePathLabel = new JLabel(LauncherConfig.getGameDir().toAbsolutePath().toString());
        gamePathLabel.setForeground(new Color(100, 160, 200));
        gamePathLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JButton openBtn = new JButton("Open Folder");
        openBtn.setBackground(LauncherWindow.bgCard());
        openBtn.setForeground(LauncherWindow.textSecondary());
        openBtn.setBorderPainted(false);
        openBtn.addActionListener(e -> {
            try { Desktop.getDesktop().open(LauncherConfig.getGameDir().toFile()); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        p.add(lbl); p.add(gamePathLabel); p.add(openBtn);
        return p;
    }

    private JPanel buildSaveButton() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.setBackground(LauncherWindow.bgDark());
        p.setAlignmentX(LEFT_ALIGNMENT);
        JButton save = new JButton("Save Settings");
        save.setBackground(LauncherWindow.accent());
        save.setForeground(new Color(5, 15, 10));
        save.setFont(new Font("Dialog", Font.BOLD, 13));
        save.setBorderPainted(false);
        save.setFocusPainted(false);
        save.setPreferredSize(new Dimension(150, 36));
        save.addActionListener(e -> saveValues());
        p.add(save);
        return p;
    }

    private void loadValues() {
        LauncherConfig cfg = LauncherConfig.get();
        usernameField.setText(cfg.getUsername());
        ramSpinner.setValue(cfg.getRam());
        customJavaField.setText(cfg.getJavaPath() != null ? cfg.getJavaPath() : "");
    }

    private void loadJavaInstalls() {
        javaCombo.removeAllItems();
        new SwingWorker<List<JavaManager.JavaInstall>, Void>() {
            @Override protected List<JavaManager.JavaInstall> doInBackground() { return JavaManager.detectJavaInstalls(); }
            @Override protected void done() {
                try {
                    List<JavaManager.JavaInstall> installs = get();
                    for (JavaManager.JavaInstall ji : installs) javaCombo.addItem(ji);
                    if (javaCombo.getItemCount() == 0) javaCombo.addItem(new JavaManager.JavaInstall("java", "system", 8));
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private void saveValues() {
        LauncherConfig cfg = LauncherConfig.get();
        cfg.setUsername(usernameField.getText().trim().isEmpty() ? "Player" : usernameField.getText().trim());
        cfg.setRam((Integer) ramSpinner.getValue());
        cfg.setJavaPath(customJavaField.getText().trim());
        cfg.save();
        JOptionPane.showMessageDialog(this, "Settings saved!", "Saved", JOptionPane.INFORMATION_MESSAGE);
        if (parent != null) parent.refreshUsername();
    }

    private void styleField(JTextField f) {
        f.setBackground(new Color(30, 36, 50));
        f.setForeground(LauncherWindow.textPrimary());
        f.setCaretColor(LauncherWindow.accent());
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 65, 85)),
                new EmptyBorder(4, 8, 4, 8)));
    }
}
