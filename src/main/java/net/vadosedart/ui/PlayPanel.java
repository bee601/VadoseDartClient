package net.vadosedart.ui;

import net.vadosedart.launcher.LauncherConfig;
import net.vadosedart.minecraft.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class PlayPanel extends JPanel {
    private JComboBox<VersionManager.MCVersion> versionCombo;
    private JLabel versionStatusLabel;
    private JButton installBtn, launchBtn;
    private JProgressBar progressBar;
    private JLabel progressLabel;
    private JTextArea logArea;
    private LauncherWindow parent;
    private List<VersionManager.MCVersion> allVersions;
    private JCheckBox showSnapshotsBox;

    public PlayPanel(LauncherWindow parent) {
        this.parent = parent;
        setBackground(LauncherWindow.bgDark());
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 24, 20, 24));
        add(buildTopSection(), BorderLayout.NORTH);
        add(buildLogArea(), BorderLayout.CENTER);
        add(buildLaunchBar(), BorderLayout.SOUTH);
        loadVersions();
    }

    private JPanel buildTopSection() {
        JPanel top = new JPanel(new BorderLayout(12, 12));
        top.setBackground(LauncherWindow.bgDark());

        // Version selector card
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(LauncherWindow.bgCard());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(40, 50, 65), 1),
                new EmptyBorder(16, 20, 16, 20)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.anchor = GridBagConstraints.WEST;

        JLabel verLabel = new JLabel("Minecraft Version");
        verLabel.setForeground(LauncherWindow.textSecondary());
        verLabel.setFont(new Font("Dialog", Font.PLAIN, 12));
        gc.gridx = 0; gc.gridy = 0;
        card.add(verLabel, gc);

        versionCombo = new JComboBox<>();
        versionCombo.setBackground(new Color(30, 36, 50));
        versionCombo.setForeground(LauncherWindow.textPrimary());
        versionCombo.setPreferredSize(new Dimension(220, 32));
        versionCombo.addActionListener(e -> checkInstallStatus());
        gc.gridx = 1;
        card.add(versionCombo, gc);

        showSnapshotsBox = new JCheckBox("Snapshots");
        showSnapshotsBox.setBackground(LauncherWindow.bgCard());
        showSnapshotsBox.setForeground(LauncherWindow.textSecondary());
        showSnapshotsBox.addActionListener(e -> populateVersions());
        gc.gridx = 2;
        card.add(showSnapshotsBox, gc);

        installBtn = new JButton("Install");
        installBtn.setBackground(new Color(40, 120, 80));
        installBtn.setForeground(Color.WHITE);
        installBtn.setBorderPainted(false);
        installBtn.setFocusPainted(false);
        installBtn.addActionListener(e -> installSelected());
        gc.gridx = 3;
        card.add(installBtn, gc);

        versionStatusLabel = new JLabel("");
        versionStatusLabel.setForeground(LauncherWindow.accent());
        versionStatusLabel.setFont(new Font("Dialog", Font.PLAIN, 11));
        gc.gridx = 4;
        card.add(versionStatusLabel, gc);

        top.add(card, BorderLayout.CENTER);

        // Progress bar row
        JPanel progressPanel = new JPanel(new BorderLayout(8, 0));
        progressPanel.setBackground(LauncherWindow.bgDark());
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(false);
        progressBar.setBackground(new Color(30, 36, 50));
        progressBar.setPreferredSize(new Dimension(0, 6));
        progressBar.setVisible(false);
        progressLabel = new JLabel("");
        progressLabel.setForeground(LauncherWindow.textSecondary());
        progressLabel.setFont(new Font("Dialog", Font.PLAIN, 11));
        progressPanel.add(progressBar, BorderLayout.CENTER);
        progressPanel.add(progressLabel, BorderLayout.EAST);
        top.add(progressPanel, BorderLayout.SOUTH);

        return top;
    }

    private JScrollPane buildLogArea() {
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(new Color(10, 13, 18));
        logArea.setForeground(new Color(100, 200, 140));
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        logArea.setText("[ Vadose & Dart Client ]\nSelect a Minecraft version and press Launch.\n");
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(30, 40, 55)));
        return scroll;
    }

    private JPanel buildLaunchBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        bar.setBackground(LauncherWindow.bgDark());
        launchBtn = new JButton("▶  LAUNCH");
        launchBtn.setFont(new Font("Dialog", Font.BOLD, 14));
        launchBtn.setBackground(LauncherWindow.accent());
        launchBtn.setForeground(new Color(5, 15, 10));
        launchBtn.setBorderPainted(false);
        launchBtn.setFocusPainted(false);
        launchBtn.setPreferredSize(new Dimension(160, 40));
        launchBtn.addActionListener(e -> launchGame());
        bar.add(launchBtn);
        return bar;
    }

    private void loadVersions() {
        log("Fetching version list...");
        new SwingWorker<List<VersionManager.MCVersion>, Void>() {
            @Override protected List<VersionManager.MCVersion> doInBackground() throws Exception {
                return VersionManager.fetchVersions();
            }
            @Override protected void done() {
                try {
                    allVersions = get();
                    populateVersions();
                    log("Loaded " + allVersions.size() + " versions.");
                } catch (Exception e) {
                    log("Failed to load versions: " + e.getMessage());
                }
            }
        }.execute();
    }

    private void populateVersions() {
        if (allVersions == null) return;
        String last = LauncherConfig.get().getLastVersion();
        versionCombo.removeAllItems();
        for (VersionManager.MCVersion v : allVersions) {
            if (!showSnapshotsBox.isSelected() && !v.type.equals("release")) continue;
            versionCombo.addItem(v);
        }
        // Restore last
        for (int i = 0; i < versionCombo.getItemCount(); i++) {
            if (versionCombo.getItemAt(i).id.equals(last)) { versionCombo.setSelectedIndex(i); break; }
        }
        checkInstallStatus();
    }

    private void checkInstallStatus() {
        VersionManager.MCVersion v = (VersionManager.MCVersion) versionCombo.getSelectedItem();
        if (v == null) return;
        if (VersionManager.isInstalled(v.id)) {
            versionStatusLabel.setText("✓ Installed");
            versionStatusLabel.setForeground(LauncherWindow.accent());
            installBtn.setText("Reinstall");
            launchBtn.setEnabled(true);
        } else {
            versionStatusLabel.setText("Not installed");
            versionStatusLabel.setForeground(new Color(200, 100, 60));
            installBtn.setText("Install");
            launchBtn.setEnabled(false);
        }
    }

    private void installSelected() {
        VersionManager.MCVersion v = (VersionManager.MCVersion) versionCombo.getSelectedItem();
        if (v == null) return;
        installBtn.setEnabled(false);
        progressBar.setVisible(true);
        progressBar.setValue(0);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                VersionManager.installVersion(v.id, v.url, (msg, pct) -> SwingUtilities.invokeLater(() -> {
                    if (msg != null) { progressLabel.setText(msg); log(msg); }
                    progressBar.setValue(pct);
                }));
                return null;
            }
            @Override protected void done() {
                installBtn.setEnabled(true);
                progressBar.setVisible(false);
                progressLabel.setText("");
                try { get(); log("Version " + v.id + " installed!"); checkInstallStatus(); }
                catch (Exception e) { log("Install failed: " + e.getMessage()); }
            }
        }.execute();
    }

    private void launchGame() {
        VersionManager.MCVersion v = (VersionManager.MCVersion) versionCombo.getSelectedItem();
        if (v == null) return;
        String user = LauncherConfig.get().getUsername();
        LauncherConfig.get().setLastVersion(v.id);
        LauncherConfig.get().save();
        launchBtn.setEnabled(false);
        log("Launching " + v.id + " as " + user + "...");
        new SwingWorker<Process, String>() {
            @Override protected Process doInBackground() throws Exception {
                return GameLauncher.launch(v.id, user);
            }
            @Override protected void done() {
                launchBtn.setEnabled(true);
                try {
                    Process p = get();
                    log("Game started! PID monitoring active.");
                    new Thread(() -> {
                        try {
                            java.io.BufferedReader br = new java.io.BufferedReader(
                                    new java.io.InputStreamReader(p.getInputStream()));
                            String line;
                            while ((line = br.readLine()) != null) {
                                final String l = line;
                                SwingUtilities.invokeLater(() -> log(l));
                            }
                        } catch (Exception ignored) {}
                    }).start();
                } catch (Exception e) {
                    log("Launch failed: " + e.getMessage());
                }
            }
        }.execute();
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
}
