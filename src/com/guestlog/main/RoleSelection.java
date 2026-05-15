package com.guestlog.main;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class RoleSelection extends JPanel {

    public RoleSelection(JFrame parent) {

        setLayout(new BorderLayout());
        setBackground(new Color(15, 23, 42));

        // Sidebar
        JPanel sidebar = new JPanel(new GridBagLayout());
        sidebar.setBackground(new Color(7, 18, 45));
        sidebar.setPreferredSize(new Dimension(280, 0));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(30, 20, 10, 20);

        JLabel brand = new JLabel("GuestLog");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Arial", Font.BOLD, 28));

        sidebar.add(brand, gbc);

        gbc.gridy++;

        JLabel tag = new JLabel("Visitor Management");
        tag.setForeground(Color.LIGHT_GRAY);

        sidebar.add(tag, gbc);

        // Main content
        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(
                new EmptyBorder(40, 40, 40, 40));

        JLabel title = new JLabel("Welcome");
        title.setFont(
                new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        content.add(title, BorderLayout.NORTH);

        // Buttons
        JPanel cards = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT,
                        20,
                        20));

        cards.setOpaque(false);

        JButton btnSuper =
                createButton("Super Admin");

        JButton btnAdmin =
                createButton("College Admin");

        JButton btnVisitor =
                createButton("Visitor Kiosk");

        btnSuper.addActionListener(e ->
                System.out.println(
                        "Super Admin"));

        btnAdmin.addActionListener(e ->
                showAdminChooser(parent));

        btnVisitor.addActionListener(e ->
                System.out.println(
                        "Visitor"));

        cards.add(btnSuper);
        cards.add(btnAdmin);
        cards.add(btnVisitor);

        content.add(cards, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    private JButton createButton(String text) {

        JButton button =
                new JButton(text);

        button.setPreferredSize(
                new Dimension(200, 100));

        button.setBackground(
                new Color(59, 130, 246));

        button.setForeground(
                Color.WHITE);

        button.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        16));

        button.setFocusPainted(false);

        return button;
    }

    private void showAdminChooser(
            JFrame parent) {

        JDialog dialog =
             new JDialog(
             parent,
                        "Admin",
                        true);

        dialog.setLayout(
                new BorderLayout());

        JPanel panel =
                new JPanel(
                        new GridLayout(
                                2,
                                1,
                                10,
                                10));

        panel.setBorder(
                BorderFactory
                        .createEmptyBorder(
                                20,
                                20,
                                20,
                                20));

        JButton login =
                new JButton("Sign In");

        JButton register =
                new JButton(
                        "Register");

        panel.add(login);
        panel.add(register);

        dialog.add(panel);

        dialog.pack();

        dialog.setLocationRelativeTo(
                parent);

        dialog.setVisible(true);
    }

    public static void main(
            String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame =
                    new JFrame(
                            "GuestLog");

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE);

            frame.setContentPane(
                    new RoleSelection(
                            frame));

            frame.setSize(
                    1200,
                    700);

            frame.setLocationRelativeTo(
                    null);

            frame.setVisible(true);
        });
    }
}