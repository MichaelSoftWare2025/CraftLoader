package io.github.michaelsoftware2025.craftloader;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class CrashWindow {

    private static boolean windowShown = false;
    private static boolean exitPrevented = false;

    public static void showReport(String reportText) {
        System.setProperty("java.awt.headless", "false");

        try {
            java.lang.reflect.Field field = GraphicsEnvironment.class.getDeclaredField("localEnv");
            field.setAccessible(true);
            field.set(null, null);
        } catch (Exception ignored) {}

        if (windowShown) return;

        // Игнорируем тестовый краш-репорт из preload()
        if (reportText.contains("Don't panic!")) {
            CraftLogger.debug("Ignoring preload crash report");
            return;
        }

        windowShown = true;
        CraftLogger.info("Real crash detected! Showing blocking window...");

        // Предотвращаем System.exit при краше
        preventSystemExit();

        // Создаём блокирующий диалог (не JFrame, а JDialog)
        JDialog dialog = new JDialog();
        dialog.setTitle("Minecraft Crash Report");
        dialog.setModal(true); // Блокирующий диалог
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(850, 650);
        dialog.setLocationRelativeTo(null);

        // Красная шапка
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(200, 60, 50));
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel headerLabel = new JLabel("MINECRAFT HAS CRASHED");
        headerLabel.setFont(new Font("Dialog", Font.BOLD, 18));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel, BorderLayout.WEST);

        // Текстовая область
        JTextArea textArea = new JTextArea();
        textArea.setText(reportText);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setCaretPosition(0);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Crash Report Details"));

        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton copyButton = new JButton("Copy to Clipboard");
        copyButton.addActionListener(e -> {
            java.awt.datatransfer.StringSelection selection =
                    new java.awt.datatransfer.StringSelection(reportText);
            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
            JOptionPane.showMessageDialog(dialog, "Copied!");
        });

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> {
            dialog.dispose();
            CraftLogger.info("Crash window closed. Exiting...");
            System.exit(1);
        });

        buttonPanel.add(copyButton);
        buttonPanel.add(closeButton);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(mainPanel);
        dialog.setVisible(true); // БЛОКИРУЕТ поток, пока диалог не закроется
    }

    private static void preventSystemExit() {
        if (exitPrevented) return;
        exitPrevented = true;

        try {
            // Получаем SecurityManager и устанавливаем свой
            SecurityManager sm = new SecurityManager() {
                @Override
                public void checkExit(int status) {
                    CraftLogger.info("Blocked System.exit(" + status + ") - waiting for crash window");
                    throw new SecurityException("System.exit blocked by CraftLoader");
                }
            };
            System.setSecurityManager(sm);
            CraftLogger.info("SecurityManager installed - System.exit will be blocked");
        } catch (Exception e) {
            CraftLogger.error("Failed to install SecurityManager: " + e.getMessage());
        }
    }
}