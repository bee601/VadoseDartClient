package net.vadosedart.ui;

import net.vadosedart.launcher.LauncherConfig;
import net.vadosedart.modrinth.*;
import net.vadosedart.minecraft.VersionManager;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.List;

public class ModsPanel extends JPanel {
    private JTextField searchField;
    private JTextField gameVersionField;
    private JComboBox<String> loaderCombo;
    private JList<ModrinthAPI.ModResult> resultList;
    private DefaultListModel<ModrinthAPI.ModResult> listModel;
    private JTextArea descArea;
    private JButton searchBtn, downloadBtn;
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private JList<String> installedList;
    private DefaultListModel<String> installedModel;

    public ModsPanel() {
        setBackground(LauncherWindow.bgDark());
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildSearch(), buildInstalled());
        split.setBackground(LauncherWindow.bgDark());
        split.setDividerLocation(550);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
        add(buildProgressBar(), BorderLayout.SOUTH);
    }

    private JPanel buildSearch() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(LauncherWindow.bgDark());
        panel.setBorder(new EmptyBorder(0, 0, 0, 6));

        // Search controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        controls.setBackground(LauncherWindow.bgDark());

        searchField = new JTextField(16);
        styleTextField(searchField, "Search mods...");
        gameVersionField = new JTextField(8);
        styleTextField(gameVersionField, "1.21.1");

        loaderCombo = new JComboBox<>(new String[]{"fabric", "forge", "neoforge", "quilt"});
        loaderCombo.setBackground(new Color(30, 36, 50));
        loaderCombo.setForeground(LauncherWindow.textPrimary());

        searchBtn = new JButton("Search");
        searchBtn.setBackground(LauncherWindow.accent());
        searchBtn.setForeground(new Color(5, 15, 10));
        searchBtn.setBorderPainted(false);
        searchBtn.setFocusPainted(false);
        searchBtn.addActionListener(e -> doSearch());

        controls.add(new colorLabel("Search:", LauncherWindow.textSecondary()));
        controls.add(searchField);
        controls.add(new colorLabel("Version:", LauncherWindow.textSecondary()));
        controls.add(gameVersionField);
        controls.add(new colorLabel("Loader:", LauncherWindow.textSecondary()));
        controls.add(loaderCombo);
        controls.add(searchBtn);

        // Results list
        listModel = new DefaultListModel<>();
        resultList = new JList<>(listModel);
        resultList.setBackground(new Color(18, 22, 32));
        resultList.setForeground(LauncherWindow.textPrimary());
        resultList.setSelectionBackground(new Color(0, 80, 55));
        resultList.setCellRenderer(new ModListRenderer());
        resultList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDescription();
        });
        JScrollPane listScroll = new JScrollPane(resultList);
        listScroll.setBorder(BorderFactory.createLineBorder(new Color(35, 45, 60)));
        listScroll.setBackground(new Color(18, 22, 32));

        // Description
        descArea = new JTextArea(4, 0);
        descArea.setEditable(false);
        descArea.setBackground(new Color(12, 16, 24));
        descArea.setForeground(LauncherWindow.textSecondary());
        descArea.setFont(new Font("Dialog", Font.PLAIN, 11));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createLineBorder(new Color(35, 45, 60)));
        descScroll.setPreferredSize(new Dimension(0, 80));

        downloadBtn = new JButton("⬇ Download Mod");
        downloadBtn.setBackground(new Color(40, 120, 80));
        downloadBtn.setForeground(Color.WHITE);
        downloadBtn.setBorderPainted(false);
        downloadBtn.setFocusPainted(false);
        downloadBtn.setEnabled(false);
        downloadBtn.addActionListener(e -> downloadSelected());

        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        bottom.setBackground(LauncherWindow.bgDark());
        bottom.add(descScroll, BorderLayout.CENTER);
        bottom.add(downloadBtn, BorderLayout.SOUTH);

        panel.add(controls, BorderLayout.NORTH);
        panel.add(listScroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildInstalled() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(LauncherWindow.bgDark());
        panel.setBorder(new EmptyBorder(0, 6, 0, 0));

        JLabel title = new JLabel("Installed Mods");
        title.setForeground(LauncherWindow.textPrimary());
        title.setFont(new Font("Dialog", Font.BOLD, 13));
        title.setBorder(new EmptyBorder(0, 0, 8, 0));

        installedModel = new DefaultListModel<>();
        installedList = new JList<>(installedModel);
        installedList.setBackground(new Color(18, 22, 32));
        installedList.setForeground(new Color(180, 220, 200));
        installedList.setFont(new Font("Monospaced", Font.PLAIN, 11));
        installedList.setSelectionBackground(new Color(60, 30, 30));

        JScrollPane scroll = new JScrollPane(installedList);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(35, 45, 60)));

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setBackground(LauncherWindow.bgCard());
        refreshBtn.setForeground(LauncherWindow.textSecondary());
        refreshBtn.setBorderPainted(false);
        refreshBtn.addActionListener(e -> refreshInstalled());

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(120, 40, 40));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setBorderPainted(false);
        deleteBtn.addActionListener(e -> deleteSelected());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        btns.setBackground(LauncherWindow.bgDark());
        btns.add(refreshBtn); btns.add(deleteBtn);

        // Version for mods
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(LauncherWindow.bgDark());
        topRow.add(title, BorderLayout.WEST);

        panel.add(topRow, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btns, BorderLayout.SOUTH);

        refreshInstalled();
        return panel;
    }

    private JPanel buildProgressBar() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setBackground(LauncherWindow.bgDark());
        progressBar = new JProgressBar(0, 100);
        progressBar.setBackground(new Color(30, 36, 50));
        progressBar.setPreferredSize(new Dimension(0, 6));
        progressBar.setVisible(false);
        statusLabel = new JLabel("");
        statusLabel.setForeground(LauncherWindow.textSecondary());
        statusLabel.setFont(new Font("Dialog", Font.PLAIN, 11));
        p.add(progressBar, BorderLayout.CENTER);
        p.add(statusLabel, BorderLayout.EAST);
        return p;
    }

    private void doSearch() {
        String query = searchField.getText().trim();
        String gameVer = gameVersionField.getText().trim();
        String loader = (String) loaderCombo.getSelectedItem();
        searchBtn.setEnabled(false);
        listModel.clear();
        statusLabel.setText("Searching...");
        new SwingWorker<List<ModrinthAPI.ModResult>, Void>() {
            @Override protected List<ModrinthAPI.ModResult> doInBackground() throws Exception {
                return ModrinthAPI.search(query, gameVer.isEmpty() ? null : gameVer, loader);
            }
            @Override protected void done() {
                searchBtn.setEnabled(true);
                try {
                    List<ModrinthAPI.ModResult> results = get();
                    for (ModrinthAPI.ModResult r : results) listModel.addElement(r);
                    statusLabel.setText(results.size() + " results");
                } catch (Exception e) { statusLabel.setText("Error: " + e.getMessage()); }
            }
        }.execute();
    }

    private void showDescription() {
        ModrinthAPI.ModResult mod = resultList.getSelectedValue();
        if (mod == null) { downloadBtn.setEnabled(false); return; }
        descArea.setText(mod.title + "\n" + mod.description + "\nDownloads: " + mod.downloads);
        downloadBtn.setEnabled(true);
    }

    private void downloadSelected() {
        ModrinthAPI.ModResult mod = resultList.getSelectedValue();
        if (mod == null) return;
        String gameVer = gameVersionField.getText().trim();
        String loader = (String) loaderCombo.getSelectedItem();
        String version = LauncherConfig.get().getLastVersion();
        if (version == null || version.isEmpty()) version = gameVer.isEmpty() ? "1.21.1" : gameVer;
        final String mcVer = version;
        downloadBtn.setEnabled(false);
        progressBar.setVisible(true);
        progressBar.setValue(0);
        statusLabel.setText("Fetching versions...");
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                List<ModrinthAPI.ModVersion> versions = ModrinthAPI.getVersions(mod.id,
                        gameVer.isEmpty() ? null : gameVer, loader);
                if (versions.isEmpty()) throw new Exception("No compatible version found");
                ModrinthAPI.ModVersion first = versions.get(0);
                ModrinthAPI.ModFile file = first.files.stream().filter(f -> f.primary).findFirst()
                        .orElse(first.files.get(0));
                Path modsDir = LauncherConfig.getModsDir(mcVer);
                ModrinthAPI.downloadMod(file, modsDir, (msg, pct) -> SwingUtilities.invokeLater(() -> {
                    progressBar.setValue(pct);
                    statusLabel.setText(msg != null ? msg : pct + "%");
                }));
                return null;
            }
            @Override protected void done() {
                downloadBtn.setEnabled(true);
                progressBar.setVisible(false);
                try { get(); statusLabel.setText("Downloaded: " + mod.title); refreshInstalled(); }
                catch (Exception e) { statusLabel.setText("Error: " + e.getMessage()); }
            }
        }.execute();
    }

    private void refreshInstalled() {
        installedModel.clear();
        String version = LauncherConfig.get().getLastVersion();
        if (version == null || version.isEmpty()) { installedModel.addElement("(no version selected)"); return; }
        Path modsDir = LauncherConfig.getModsDir(version);
        if (!Files.exists(modsDir)) { installedModel.addElement("(no mods installed)"); return; }
        File[] files = modsDir.toFile().listFiles((d, n) -> n.endsWith(".jar") || n.endsWith(".zip"));
        if (files == null || files.length == 0) { installedModel.addElement("(no mods installed)"); return; }
        for (File f : files) installedModel.addElement(f.getName());
    }

    private void deleteSelected() {
        String selected = installedList.getSelectedValue();
        if (selected == null || selected.startsWith("(")) return;
        String version = LauncherConfig.get().getLastVersion();
        if (version == null) return;
        Path f = LauncherConfig.getModsDir(version).resolve(selected);
        try {
            Files.deleteIfExists(f);
            refreshInstalled();
            statusLabel.setText("Deleted: " + selected);
        } catch (IOException e) { statusLabel.setText("Error: " + e.getMessage()); }
    }

    private void styleTextField(JTextField field, String placeholder) {
        field.setBackground(new Color(30, 36, 50));
        field.setForeground(LauncherWindow.textPrimary());
        field.setCaretColor(LauncherWindow.accent());
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 65, 85)),
                new EmptyBorder(4, 8, 4, 8)));
        field.setToolTipText(placeholder);
    }

    private static class colorLabel extends JLabel {
        colorLabel(String text, Color c) { super(text); setForeground(c); setFont(new Font("Dialog", Font.PLAIN, 11)); }
    }

    private static class ModListRenderer extends DefaultListCellRenderer {
        @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean selected, boolean focused) {
            JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focused);
            if (value instanceof ModrinthAPI.ModResult) {
                ModrinthAPI.ModResult m = (ModrinthAPI.ModResult) value;
                l.setText("<html><b>" + m.title + "</b> &nbsp;<font color='#6080a0'>" +
                        String.format("%,d", m.downloads) + " downloads</font></html>");
            }
            l.setBackground(selected ? new Color(0, 80, 55) : (index % 2 == 0 ? new Color(18, 22, 32) : new Color(22, 27, 38)));
            l.setBorder(new EmptyBorder(5, 8, 5, 8));
            return l;
        }
    }
}
