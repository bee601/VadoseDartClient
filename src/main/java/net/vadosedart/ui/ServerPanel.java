package net.vadosedart.ui;

import net.vadosedart.server.ServerManager;
import net.vadosedart.launcher.LauncherConfig;
import net.vadosedart.minecraft.VersionManager;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.*;
import java.util.List;

public class ServerPanel extends JPanel {
    private DefaultListModel<ServerManager.ServerInstance> serverListModel;
    private JList<ServerManager.ServerInstance> serverList;
    private JTextArea consoleArea;
    private JTextField cmdField;
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private JButton startBtn, stopBtn, createBtn;
    private PrintStream consolePrinter;

    public ServerPanel() {
        setBackground(LauncherWindow.bgDark());
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildServerList(), buildConsole());
        split.setDividerLocation(280);
        split.setBorder(null);
        split.setOpaque(false);
        split.setBackground(LauncherWindow.bgDark());
        add(split, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        // Route console output to textarea
        consolePrinter = new PrintStream(new OutputStream() {
            StringBuilder sb = new StringBuilder();
            @Override public void write(int b) {
                if (b == '\n') {
                    final String line = sb.toString(); sb = new StringBuilder();
                    SwingUtilities.invokeLater(() -> {
                        consoleArea.append(line + "\n");
                        consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
                    });
                } else sb.append((char) b);
            }
        });
        refreshServers();
    }

    private JPanel buildServerList() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(LauncherWindow.bgDark());
        panel.setPreferredSize(new Dimension(270, 0));

        JLabel title = new JLabel("Self-Hosted Servers");
        title.setForeground(LauncherWindow.textPrimary());
        title.setFont(new Font("Dialog", Font.BOLD, 13));
        title.setBorder(new EmptyBorder(0, 0, 8, 0));

        serverListModel = new DefaultListModel<>();
        serverList = new JList<>(serverListModel);
        serverList.setBackground(new Color(18, 22, 32));
        serverList.setForeground(LauncherWindow.textPrimary());
        serverList.setSelectionBackground(new Color(0, 70, 50));
        serverList.setCellRenderer(new ServerCellRenderer());
        serverList.addListSelectionListener(e -> updateButtons());
        JScrollPane scroll = new JScrollPane(serverList);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(35, 45, 60)));

        // Buttons
        createBtn = new JButton("+ New Server");
        createBtn.setBackground(LauncherWindow.accent());
        createBtn.setForeground(new Color(5, 15, 10));
        createBtn.setBorderPainted(false);
        createBtn.setFocusPainted(false);
        createBtn.addActionListener(e -> showCreateDialog());

        startBtn = new JButton("▶ Start");
        startBtn.setBackground(new Color(40, 120, 80));
        startBtn.setForeground(Color.WHITE);
        startBtn.setBorderPainted(false);
        startBtn.setEnabled(false);
        startBtn.addActionListener(e -> startSelected());

        stopBtn = new JButton("■ Stop");
        stopBtn.setBackground(new Color(160, 50, 50));
        stopBtn.setForeground(Color.WHITE);
        stopBtn.setBorderPainted(false);
        stopBtn.setEnabled(false);
        stopBtn.addActionListener(e -> stopSelected());

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 4, 0));
        btnRow.setBackground(LauncherWindow.bgDark());
        btnRow.add(startBtn); btnRow.add(stopBtn);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(0, 4));
        bottom.setBackground(LauncherWindow.bgDark());
        bottom.add(btnRow, BorderLayout.NORTH);
        bottom.add(createBtn, BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildConsole() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(LauncherWindow.bgDark());
        panel.setBorder(new EmptyBorder(0, 8, 0, 0));

        JLabel title = new JLabel("Server Console");
        title.setForeground(LauncherWindow.textPrimary());
        title.setFont(new Font("Dialog", Font.BOLD, 13));
        title.setBorder(new EmptyBorder(0, 0, 8, 0));

        consoleArea = new JTextArea();
        consoleArea.setEditable(false);
        consoleArea.setBackground(new Color(8, 10, 15));
        consoleArea.setForeground(new Color(140, 220, 160));
        consoleArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        consoleArea.setBorder(new EmptyBorder(6, 8, 6, 8));
        consoleArea.setText("[ Server Console ]\nSelect a server and click Start.\n");
        JScrollPane scroll = new JScrollPane(consoleArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(30, 40, 55)));

        // Command input
        cmdField = new JTextField();
        cmdField.setBackground(new Color(25, 30, 42));
        cmdField.setForeground(LauncherWindow.textPrimary());
        cmdField.setCaretColor(LauncherWindow.accent());
        cmdField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 65, 85)),
                new EmptyBorder(5, 10, 5, 10)));
        cmdField.setToolTipText("Type server command...");
        cmdField.addActionListener(e -> sendCommand());

        JButton sendBtn = new JButton("Send");
        sendBtn.setBackground(LauncherWindow.accent());
        sendBtn.setForeground(new Color(5, 15, 10));
        sendBtn.setBorderPainted(false);
        sendBtn.setFocusPainted(false);
        sendBtn.addActionListener(e -> sendCommand());

        JPanel inputRow = new JPanel(new BorderLayout(4, 0));
        inputRow.setBackground(LauncherWindow.bgDark());
        inputRow.add(cmdField, BorderLayout.CENTER);
        inputRow.add(sendBtn, BorderLayout.EAST);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(inputRow, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setBackground(LauncherWindow.bgDark());
        p.setBorder(new EmptyBorder(4, 0, 0, 0));
        progressBar = new JProgressBar(0, 100);
        progressBar.setBackground(new Color(30, 36, 50));
        progressBar.setPreferredSize(new Dimension(0, 6));
        progressBar.setVisible(false);
        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(LauncherWindow.textSecondary());
        statusLabel.setFont(new Font("Dialog", Font.PLAIN, 11));
        p.add(progressBar, BorderLayout.CENTER);
        p.add(statusLabel, BorderLayout.EAST);
        return p;
    }

    private void showCreateDialog() {
        JTextField nameField = new JTextField("MyServer", 16);
        JTextField versionField = new JTextField("1.21.1", 10);
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Server Name:")); panel.add(nameField);
        panel.add(new JLabel("MC Version:")); panel.add(versionField);
        int result = JOptionPane.showConfirmDialog(this, panel, "Create New Server",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        String name = nameField.getText().trim();
        String ver = versionField.getText().trim();
        if (name.isEmpty() || ver.isEmpty()) return;
        createBtn.setEnabled(false);
        progressBar.setVisible(true);
        statusLabel.setText("Creating server...");
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                ServerManager.createServer(name, ver, (msg, pct) -> SwingUtilities.invokeLater(() -> {
                    if (msg != null) { statusLabel.setText(msg); appendConsole(msg); }
                    progressBar.setValue(pct);
                }));
                return null;
            }
            @Override protected void done() {
                createBtn.setEnabled(true);
                progressBar.setVisible(false);
                try { get(); statusLabel.setText("Server created!"); refreshServers(); }
                catch (Exception e) { statusLabel.setText("Error: " + e.getMessage()); appendConsole("Error: " + e.getMessage()); }
            }
        }.execute();
    }

    private void startSelected() {
        ServerManager.ServerInstance inst = serverList.getSelectedValue();
        if (inst == null) return;
        startBtn.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                ServerManager.startServer(inst, LauncherConfig.get().getRam(), consolePrinter);
                return null;
            }
            @Override protected void done() {
                updateButtons();
                try { get(); statusLabel.setText(inst.name + " started"); }
                catch (Exception e) { statusLabel.setText("Error: " + e.getMessage()); startBtn.setEnabled(true); }
            }
        }.execute();
    }

    private void stopSelected() {
        ServerManager.ServerInstance inst = serverList.getSelectedValue();
        if (inst == null) return;
        ServerManager.stopServer(inst);
        statusLabel.setText(inst.name + " stopping...");
        new Timer(2000, e -> { updateButtons(); ((Timer)e.getSource()).stop(); }).start();
    }

    private void sendCommand() {
        ServerManager.ServerInstance inst = serverList.getSelectedValue();
        String cmd = cmdField.getText().trim();
        if (inst == null || cmd.isEmpty()) return;
        ServerManager.sendCommand(inst, cmd);
        appendConsole("> " + cmd);
        cmdField.setText("");
    }

    private void refreshServers() {
        serverListModel.clear();
        List<ServerManager.ServerInstance> list = ServerManager.listServers();
        for (ServerManager.ServerInstance s : list) serverListModel.addElement(s);
    }

    private void updateButtons() {
        ServerManager.ServerInstance inst = serverList.getSelectedValue();
        if (inst == null) { startBtn.setEnabled(false); stopBtn.setEnabled(false); return; }
        startBtn.setEnabled(!inst.isRunning());
        stopBtn.setEnabled(inst.isRunning());
        serverList.repaint();
    }

    private void appendConsole(String line) {
        SwingUtilities.invokeLater(() -> {
            consoleArea.append(line + "\n");
            consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
        });
    }

    private static class ServerCellRenderer extends DefaultListCellRenderer {
        @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean selected, boolean focused) {
            JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focused);
            if (value instanceof ServerManager.ServerInstance) {
                ServerManager.ServerInstance s = (ServerManager.ServerInstance) value;
                String status = s.isRunning() ? "🟢" : "⚫";
                l.setText(status + "  " + s.name);
            }
            l.setBackground(selected ? new Color(0, 70, 50) : (index % 2 == 0 ? new Color(18, 22, 32) : new Color(22, 27, 38)));
            l.setBorder(new EmptyBorder(6, 10, 6, 10));
            return l;
        }
    }
}
