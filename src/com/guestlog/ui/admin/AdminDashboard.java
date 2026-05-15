package com.guestlog.ui.admin;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.Timer;

/**
 * GuestLog – Admin Dashboard
 * A complete professional Java Swing admin panel for the
 * GuestLog College Visitor Management System.
 *
 * Compile :  javac com/guestlog/ui/admin/AdminDashboard.java
 * Run     :  java  com.guestlog.ui.admin.AdminDashboard
 */
public class AdminDashboard extends JFrame {

    // =========================================================================
    //  CROSS-PLATFORM FONT RESOLVER
    // =========================================================================
    private static final String FF = resolveFontFamily();

    private static String resolveFontFamily() {
        String[] preferred = {
            "SF Pro Display", "Helvetica Neue", "Segoe UI",
            "Ubuntu", "DejaVu Sans", "Tahoma"
        };
        Set<String> installed = new HashSet<>(Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment()
                               .getAvailableFontFamilyNames()));
        for (String f : preferred)
            if (installed.contains(f)) return f;
        return Font.SANS_SERIF;
    }

    // =========================================================================
    //  COLOUR PALETTE
    // =========================================================================
    // Sidebar
    private static final Color SB_DARK      = new Color(0x0C1A36);
    private static final Color SB_MID       = new Color(0x132348);
    private static final Color SB_SEL       = new Color(0x2563EB);
    private static final Color SB_HOVER     = new Color(0x1D3461);
    private static final Color SB_TEXT      = new Color(0xBFD4FF);
    // Header / surface
    private static final Color HDR_BG       = new Color(0xFFFFFF);
    private static final Color PAGE_BG      = new Color(0xF1F5F9);
    private static final Color CARD_BG      = new Color(0xFFFFFF);
    private static final Color BORDER_CLR   = new Color(0xE2E8F0);
    private static final Color INPUT_BG     = new Color(0xF8FAFC);
    // Text
    private static final Color TXT_DARK     = new Color(0x1E293B);
    private static final Color TXT_BODY     = new Color(0x374151);
    private static final Color TXT_MUTED    = new Color(0x94A3B8);
    // Accent
    private static final Color ACCENT       = new Color(0x2563EB);
    private static final Color ACCENT_LT    = new Color(0xEFF6FF);
    private static final Color ACCENT_SKY   = new Color(0x38BDF8);
    // Stat-card accents
    private static final Color STAT_A       = new Color(0x6366F1);   // violet
    private static final Color STAT_B       = new Color(0x0EA5E9);   // sky
    private static final Color STAT_C       = new Color(0x10B981);   // emerald
    private static final Color STAT_D       = new Color(0xF59E0B);   // amber
    // Button colours
    private static final Color BTN_BLUE     = new Color(0x2563EB);
    private static final Color BTN_GREEN    = new Color(0x059669);
    private static final Color BTN_RED      = new Color(0xDC2626);
    private static final Color BTN_VIOLET   = new Color(0x7C3AED);
    private static final Color BTN_SLATE    = new Color(0x475569);
    private static final Color BTN_TEAL     = new Color(0x0F766E);
 // =========================================================================
    //  NAV-BUTTON INTERFACE  (avoids reflection hack)
    // =========================================================================
    private interface NavButton {
        void setActive(boolean active);
        JButton asButton();
    }

    // =========================================================================
    //  STATE
    // =========================================================================
    private JPanel        contentArea;
    private CardLayout    cardLayout;
    private JLabel        lblClock;
    private NavButton     currentNav;
    private final List<NavButton> navButtons = new ArrayList<>();

    // Live counters (shared across panels)
    private int cntVisitors = 84;
    private int cntDepts    = 12;
    private int cntSeats    = 480;
    private int cntRemain   = 203;

    // Stat labels on Dashboard (updated when dept is added)
    private JLabel statVisitorLbl, statDeptLbl, statSeatLbl, statRemainLbl;

    // Forms
    private JTextField fDeptName, fDeptSeats, fBranch, fCourse;
    private JTextField fSrchName, fSrchMob;
    private JTextField fFacName, fFacDept, fFacDesig, fFacCabin;

    // Tables
    private DefaultTableModel mdlVisitor, mdlFaculty, mdlSearch;

    // =========================================================================
    //  CONSTRUCTOR
    // =========================================================================
    public AdminDashboard() {
        super("GuestLog – Admin Panel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1320, 840);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setBackground(PAGE_BG);
        assembleFrame();
        startClock();
        setVisible(true);
    }

    // =========================================================================
    //  FRAME ASSEMBLY
    // =========================================================================
    private void assembleFrame() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(PAGE_BG);
        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);
        setContentPane(root);
    }

    // =========================================================================
    //  HEADER BAR
    // =========================================================================
    private JPanel buildHeader() {

        JPanel hdr = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(HDR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDER_CLR);
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.dispose();
            }
        };
        hdr.setOpaque(false);
        hdr.setPreferredSize(new Dimension(0, 64));

        // ── Brand block (same width as sidebar) ────────────────────────────
        JPanel brand = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                GradientPaint gp = new GradientPaint(0, 0, SB_DARK, getWidth(), 0, SB_MID);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        brand.setOpaque(false);
        brand.setPreferredSize(new Dimension(220, 64));

        // Badge
        JPanel badge = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(font(Font.BOLD, 14));
                drawCentred(g2, "GL", getWidth(), getHeight());
                g2.dispose();
            }
        };
        badge.setOpaque(false);
        badge.setBounds(18, 14, 36, 36);
        brand.add(badge);

        JLabel bTitle = label("GuestLog", Font.BOLD, 16, Color.WHITE);
        bTitle.setBounds(62, 12, 140, 22);
        JLabel bSub   = label("Admin Panel", Font.PLAIN, 10, SB_TEXT);
        bSub.setBounds(62, 34, 140, 16);
        brand.add(bTitle);
        brand.add(bSub);

        // ── Right side ─────────────────────────────────────────────────────
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        right.setBorder(new EmptyBorder(0, 0, 0, 20));

        lblClock = label("", Font.PLAIN, 12, TXT_MUTED);

        JLabel bell = label("  Notifications  ", Font.PLAIN, 12, ACCENT);
        bell.setOpaque(true);
        bell.setBackground(ACCENT_LT);
        bell.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBFDBFE), 1),
            new EmptyBorder(4, 8, 4, 8)));

        JPanel profile = buildProfileChip();

        right.add(lblClock);
        right.add(bell);
        right.add(profile);

        hdr.add(brand, BorderLayout.WEST);
        hdr.add(right, BorderLayout.EAST);
        return hdr;
    }
    private JPanel buildProfileChip() {
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(ACCENT_LT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
            }
        };
        chip.setOpaque(false);
        chip.setPreferredSize(new Dimension(148, 40));

        // Avatar circle
        JPanel av = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(font(Font.BOLD, 13));
                drawCentred(g2, "A", getWidth(), getHeight());
                g2.dispose();
            }
        };
        av.setOpaque(false);
        av.setPreferredSize(new Dimension(28, 28));
        av.setMaximumSize(new Dimension(28, 28));

        JPanel txt = new JPanel();
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.setOpaque(false);
        txt.add(label("Admin User", Font.BOLD, 11, ACCENT));
        txt.add(label("Super Admin", Font.PLAIN, 9, TXT_MUTED));

        chip.add(av);
        chip.add(txt);
        return chip;
    }

    // =========================================================================
    //  SIDEBAR
    // =========================================================================
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                GradientPaint gp = new GradientPaint(0, 0, SB_DARK, 0, getHeight(), SB_MID);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // subtle grid dots
                g2.setColor(new Color(255, 255, 255, 9));
                for (int x = 14; x < getWidth();  x += 22)
                    for (int y = 14; y < getHeight(); y += 22)
                        g2.fillOval(x, y, 3, 3);
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setOpaque(false);

        JPanel menuBox = new JPanel();
        menuBox.setLayout(new BoxLayout(menuBox, BoxLayout.Y_AXIS));
        menuBox.setOpaque(false);
        menuBox.setBorder(new EmptyBorder(14, 0, 14, 0));

        // ── Section label ──────────────────────────────────────────────────
        JLabel secLbl = label("MAIN NAVIGATION", Font.BOLD, 9, new Color(0x4B6CB7));
        secLbl.setBorder(new EmptyBorder(4, 22, 10, 0));
        secLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuBox.add(secLbl);

        // ── Nav items ──────────────────────────────────────────────────────
        Object[][] navDefs = {
            {"Dashboard",          "DASH",  STAT_A},
            {"Add Department",     "DEPT",  STAT_B},
            {"Manage Courses",     "CRSE",  STAT_C},
            {"Seat Management",    "SEAT",  STAT_D},
            {"Visitor Records",    "VISR",  BTN_TEAL},
            {"Search Visitor",     "SRCH",  BTN_VIOLET},
            {"Faculty Management", "FCLTY", BTN_GREEN},
            {"Reports",            "REPT",  BTN_BLUE},
        };

        for (Object[] def : navDefs) {
            NavButton nb = buildNavBtn((String) def[0], (String) def[1], (Color) def[2]);
            navButtons.add(nb);
            menuBox.add(nb.asButton());
            menuBox.add(Box.createVerticalStrut(2));
        }

        menuBox.add(Box.createVerticalGlue());

        // Separator
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setForeground(new Color(255, 255, 255, 25));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        menuBox.add(sep);
        menuBox.add(Box.createVerticalStrut(8));

        // Logout (special – no card)
        NavButton logoutNb = buildNavBtn("Logout", "LGOUT", BTN_RED);
        menuBox.add(logoutNb.asButton());

        // Wrap in scroll pane
        JScrollPane sp = new JScrollPane(menuBox);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUI(new FlatScrollBarUI(new Color(255, 255, 255, 50)));
        sidebar.add(sp, BorderLayout.CENTER);

        // Activate Dashboard by default
        if (!navButtons.isEmpty()) activate(navButtons.get(0));
        return sidebar;
    }

    private NavButton buildNavBtn(String label, String cardKey, Color dot) {

        final boolean[] activeState = {false};
        final boolean[] hoverState  = {false};

        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                int w = getWidth(), h = getHeight();
                if (activeState[0]) {
                    g2.setColor(SB_SEL);
                    g2.fillRoundRect(8, 2, w - 14, h - 4, 10, 10);
                    // right active indicator
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(w - 6, 10, 4, h - 20, 4, 4);
                } else if (hoverState[0]) {
                    g2.setColor(SB_HOVER);
                    g2.fillRoundRect(8, 2, w - 14, h - 4, 10, 10);
                }
                // Dot accent
                g2.setColor(activeState[0] ? Color.WHITE : dot);
                g2.fillOval(16, (h - 8) / 2, 8, 8);
                // Label text
                g2.setColor(activeState[0] ? Color.WHITE : SB_TEXT);
                g2.setFont(font(activeState[0] ? Font.BOLD : Font.PLAIN, 13));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), 34, (h + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(220, 44));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hoverState[0] = true;  btn.repaint(); }
            @Override public void mouseExited (MouseEvent e) { hoverState[0] = false; btn.repaint(); }
        });

        NavButton nb = new NavButton() {
            @Override public void setActive(boolean a) { activeState[0] = a; btn.repaint(); }
            @Override public JButton asButton() { return btn; }
        };

        btn.addActionListener(e -> {
            if (cardKey.equals("LGOUT")) { handleLogout(); return; }
            activate(nb);
            cardLayout.show(contentArea, cardKey);
        });
        return nb;
    }

    private void activate(NavButton target) {
        if (currentNav != null) currentNav.setActive(false);
        target.setActive(true);
        currentNav = target;
    }

    // =========================================================================
    //  CONTENT PANEL (CardLayout)
    // =========================================================================
    private JPanel buildContent() {
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(PAGE_BG);

        contentArea.add(pageDashboard(),     "DASH");
        contentArea.add(pageDepartment(),    "DEPT");
        contentArea.add(pageCourses(),       "CRSE");
        contentArea.add(pageSeatMgmt(),      "SEAT");
        contentArea.add(pageVisitorRecords(),"VISR");
        contentArea.add(pageSearchVisitor(), "SRCH");
        contentArea.add(pageFaculty(),       "FCLTY");
        contentArea.add(pageReports(),       "REPT");

        cardLayout.show(contentArea, "DASH");
        return contentArea;
    }

    // =========================================================================
    //  PAGE – DASHBOARD
    // =========================================================================
    private JScrollPane pageDashboard() {
        JPanel page = pageShell();

        // Title row
        page.add(pageTitleRow("Dashboard Overview",
            "Welcome back, Admin!  Here is your real-time system summary."),
            gbcFull(0, 0, new Insets(0, 0, 22, 0)));

        // ── Stat cards ────────────────────────────────────────────────────
        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);

        statVisitorLbl = numLbl(String.valueOf(cntVisitors), STAT_A);
        statDeptLbl    = numLbl(String.valueOf(cntDepts),    STAT_B);
        statSeatLbl    = numLbl(String.valueOf(cntSeats),    STAT_C);
        statRemainLbl  = numLbl(String.valueOf(cntRemain),   STAT_D);

        stats.add(statCard("Total Visitors Today", statVisitorLbl, STAT_A, "V", "Checked in today"));
        stats.add(statCard("Total Departments",    statDeptLbl,    STAT_B, "D", "Active departments"));
        stats.add(statCard("Total Seats",          statSeatLbl,    STAT_C, "S", "Registered capacity"));
        stats.add(statCard("Remaining Seats",      statRemainLbl,  STAT_D, "R", "Currently available"));
        page.add(stats, gbcFull(0, 1, new Insets(0, 0, 20, 0)));

        // ── Mid row ────────────────────────────────────────────────────────
        JPanel mid = new JPanel(new GridLayout(1, 2, 18, 0));
        mid.setOpaque(false);
        mid.add(buildRecentTable());
        mid.add(buildQuickActions());
        page.add(mid, gbcFull(0, 2, new Insets(0, 0, 0, 0)));

        return scrollWrap(page);
    }

    private JPanel buildRecentTable() {
        JPanel card = sectionCard("Recent Visitor Activity", ACCENT);

        String[] cols = {"ID", "Name", "Department", "Purpose", "Status"};
        Object[][] rows = {
            {"V-1021", "Aarav Shah",    "CSE",  "Admission Enquiry", "Active"},
            {"V-1022", "Priya Mehta",   "ECE",  "Fee Submission",    "Active"},
            {"V-1023", "Rohan Verma",   "ME",   "Meet Faculty",      "Done"},
            {"V-1024", "Sneha Patel",   "IT",   "Library Access",    "Active"},
            {"V-1025", "Karan Joshi",   "CE",   "Campus Tour",       "Done"},
            {"V-1026", "Riya Sharma",   "MBA",  "Interview",         "Active"},
        };
        DefaultTableModel m = roModel(cols, rows);
        JTable tbl = styledTable(m);
        statusColumnRenderer(tbl, 4);
        card.add(scrollTable(tbl, 210), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildQuickActions() {
        JPanel card = sectionCard("Quick Actions", STAT_A);
        JPanel inner = new JPanel(new GridLayout(4, 2, 10, 10));
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(14, 14, 14, 14));

        Object[][] acts = {
            {"Visitor Records",    "VISR",  BTN_TEAL},
            {"Add Department",     "DEPT",  BTN_BLUE},
            {"Search Visitor",     "SRCH",  BTN_VIOLET},
            {"Faculty Mgmt",       "FCLTY", BTN_GREEN},
            {"Seat Management",    "SEAT",  STAT_D},
            {"Manage Courses",     "CRSE",  STAT_C},
            {"Reports",            "REPT",  BTN_BLUE},
            {"Logout",             "LGOUT", BTN_RED},
        };

        for (Object[] a : acts) {
            JButton b = styledBtn((String) a[0], (Color) a[2], 0, 36);
            String key = (String) a[1];
            b.addActionListener(e -> {
                if (key.equals("LGOUT")) { handleLogout(); return; }
                cardLayout.show(contentArea, key);
                // sync sidebar highlight
                String[] navKeys = {"DASH","DEPT","CRSE","SEAT","VISR","SRCH","FCLTY","REPT"};
                for (int i = 0; i < navKeys.length; i++)
                    if (navKeys[i].equals(key) && i < navButtons.size())
                        activate(navButtons.get(i));
            });
            inner.add(b);
        }
        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    // =========================================================================
    //  PAGE – ADD DEPARTMENT
    // =========================================================================
    private JScrollPane pageDepartment() {
        JPanel page = pageShell();
        page.add(pageTitleRow("Add Department",
            "Create and manage college departments, branches, and courses."),
            gbcFull(0, 0, new Insets(0, 0, 22, 0)));

        // ── Form card ──────────────────────────────────────────────────────
        JPanel formCard = sectionCard("Department Details", STAT_B);
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 18, 18, 18));

        fDeptName  = inputField("e.g. Computer Science");
        fDeptSeats = inputField("e.g. 120");
        fBranch    = inputField("e.g. CSE / IT");
        fCourse    = inputField("e.g. B.Tech / M.Tech");

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        formRow4(form, gc, 0, "Department Name *", fDeptName, "Total Seats *", fDeptSeats);
        formRow4(form, gc, 1, "Branch Name *",     fBranch,   "Course Name *",  fCourse);

        JPanel btns = hBtnPanel();
        JButton bAdd = styledBtn("Add Department", BTN_BLUE,  162, 38);
        JButton bUpd = styledBtn("Update",         BTN_GREEN, 120, 38);
        JButton bDel = styledBtn("Delete",         BTN_RED,   120, 38);
        bAdd.addActionListener(e -> doAddDepartment());
        bUpd.addActionListener(e -> info("Department updated successfully!", "Updated"));
        bDel.addActionListener(e -> warn("Selected department has been deleted.", "Deleted"));
        btns.add(bAdd); btns.add(bUpd); btns.add(bDel);

        gc.gridy = 4; gc.gridx = 0; gc.gridwidth = 4; gc.insets = new Insets(16, 0, 0, 0);
        form.add(btns, gc);
        formCard.add(form, BorderLayout.CENTER);
        page.add(formCard, gbcFull(0, 1, new Insets(0, 0, 20, 0)));

        // ── Existing departments table ─────────────────────────────────────
        String[] cols = {"ID", "Department Name", "Branch", "Course", "Total Seats", "Status"};
        Object[][] rows = {
            {"D-001", "Computer Science",    "CSE", "B.Tech", "120", "Active"},
            {"D-002", "Electronics & Comm.", "ECE", "B.Tech", "90",  "Active"},
            {"D-003", "Information Tech.",   "IT",  "BCA",    "80",  "Active"},
            {"D-004", "Mechanical Engg.",    "ME",  "B.Tech", "100", "Active"},
            {"D-005", "Civil Engineering",   "CE",  "B.Tech", "60",  "Inactive"},
            {"D-006", "MBA Management",      "MBA", "MBA",    "30",  "Active"},
        };
        JPanel tCard = sectionCard("Existing Departments", STAT_A);
        tCard.add(scrollTable(styledTable(roModel(cols, rows)), 220), BorderLayout.CENTER);
        page.add(tCard, gbcFull(0, 2, new Insets(0, 0, 0, 0)));
        return scrollWrap(page);
    }

    // =========================================================================
    //  PAGE – MANAGE COURSES
    // =========================================================================
    private JScrollPane pageCourses() {
        JPanel page = pageShell();
        page.add(pageTitleRow("Manage Courses",
            "Add, update and remove courses across all departments."),
            gbcFull(0, 0, new Insets(0, 0, 22, 0)));

        JPanel formCard = sectionCard("Course Details", STAT_C);
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 18, 18, 18));

        JTextField fCName  = inputField("e.g. B.Tech Computer Science");
        JTextField fCDept  = inputField("e.g. CSE Department");
        JTextField fCDur   = inputField("e.g. 4 Years");
        JTextField fCType  = inputField("e.g. Undergraduate");

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        formRow4(form, gc, 0, "Course Name *",  fCName, "Department *", fCDept);
        formRow4(form, gc, 1, "Duration *",     fCDur,  "Course Type *", fCType);

        JPanel btns = hBtnPanel();
        JButton bAdd = styledBtn("Add Course",    BTN_BLUE,  140, 38);
        JButton bUpd = styledBtn("Update Course", BTN_GREEN, 140, 38);
        JButton bDel = styledBtn("Remove Course", BTN_RED,   140, 38);
        bAdd.addActionListener(e -> info("Course '" + fCName.getText().trim() + "' added!", "Added"));
        bUpd.addActionListener(e -> info("Course updated.", "Updated"));
        bDel.addActionListener(e -> warn("Course removed.", "Removed"));
        btns.add(bAdd); btns.add(bUpd); btns.add(bDel);

        gc.gridy = 4; gc.gridx = 0; gc.gridwidth = 4; gc.insets = new Insets(16, 0, 0, 0);
        form.add(btns, gc);
        formCard.add(form, BorderLayout.CENTER);
        page.add(formCard, gbcFull(0, 1, new Insets(0, 0, 20, 0)));

        String[] cols = {"Course ID", "Course Name", "Department", "Duration", "Type", "Status"};
        Object[][] rows = {
            {"C-001", "B.Tech CSE",   "Computer Science",    "4 Years", "UG",      "Active"},
            {"C-002", "M.Tech ECE",   "Electronics",         "2 Years", "PG",      "Active"},
            {"C-003", "BCA",          "Information Tech.",   "3 Years", "UG",      "Active"},
            {"C-004", "MBA",          "Management",          "2 Years", "PG",      "Active"},
            {"C-005", "Ph.D CS",      "Computer Science",    "3 Years", "Doctoral","Active"},
            {"C-006", "MCA",          "Information Tech.",   "2 Years", "PG",      "Active"},
        };
        JPanel tCard = sectionCard("All Courses", STAT_B);
        tCard.add(scrollTable(styledTable(roModel(cols, rows)), 220), BorderLayout.CENTER);
        page.add(tCard, gbcFull(0, 2, new Insets(0, 0, 0, 0)));
        return scrollWrap(page);
    }

    // =========================================================================
    //  PAGE – SEAT MANAGEMENT
    // =========================================================================
    private JScrollPane pageSeatMgmt() {
        JPanel page = pageShell();
        page.add(pageTitleRow("Seat Management",
            "Monitor seat allocation and utilization across all departments."),
            gbcFull(0, 0, new Insets(0, 0, 22, 0)));

        // Mini stat cards
        JPanel mini = new JPanel(new GridLayout(1, 3, 16, 0));
        mini.setOpaque(false);
        mini.add(miniStat("Total Seats",     String.valueOf(cntSeats),           STAT_B));
        mini.add(miniStat("Occupied Seats",  String.valueOf(cntSeats - cntRemain), STAT_D));
        mini.add(miniStat("Available Seats", String.valueOf(cntRemain),          STAT_C));
        page.add(mini, gbcFull(0, 1, new Insets(0, 0, 20, 0)));

        // Table
        String[] cols = {"Dept ID", "Department", "Total Seats", "Occupied", "Available", "Fill Rate"};
        Object[][] rows = {
            {"D-001", "Computer Science",    "120", "98",  "22",  "82%"},
            {"D-002", "Electronics & Comm.", "90",  "67",  "23",  "74%"},
            {"D-003", "Information Tech.",   "80",  "55",  "25",  "69%"},
            {"D-004", "Mechanical Engg.",    "100", "77",  "23",  "77%"},
            {"D-005", "Civil Engineering",   "60",  "60",  "0",   "100%"},
            {"D-006", "MBA Management",      "30",  "20",  "10",  "67%"},
        };
        JTable tbl = styledTable(roModel(cols, rows));
        // Colour fill-rate column
        tbl.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setFont(font(Font.BOLD, 12));
                setBorder(new EmptyBorder(6, 12, 6, 12));
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
                    String s = v != null ? v.toString() : "";
                    int pct = 0;
                    try { pct = Integer.parseInt(s.replace("%", "")); } catch (Exception ignored) {}
                    setForeground(pct >= 95 ? BTN_RED : pct >= 80 ? STAT_D : STAT_C);
                }
                return this;
            }
        });

        JPanel tCard = sectionCard("Department Seat Utilization", ACCENT);
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        btnBar.setOpaque(false);
        JButton bAdd = styledBtn("Allocate Seats", BTN_BLUE, 150, 34);
        bAdd.addActionListener(e -> info("Seat allocation updated.", "Updated"));
        btnBar.add(bAdd);
        tCard.add(btnBar, BorderLayout.SOUTH);
        tCard.add(scrollTable(tbl, 280), BorderLayout.CENTER);
        page.add(tCard, gbcFull(0, 2, new Insets(0, 0, 0, 0)));
        return scrollWrap(page);
    }

    // =========================================================================
    //  PAGE – VISITOR RECORDS
    // =========================================================================
    private JScrollPane pageVisitorRecords() {
        JPanel page = pageShell();
        page.add(pageTitleRow("Visitor Records",
            "Browse and manage all visitor registrations in the system."),
            gbcFull(0, 0, new Insets(0, 0, 22, 0)));

        String[] cols = {"Visitor ID", "Full Name", "Mobile", "Department",
                         "Course", "Purpose", "Visit Date", "Status"};
        Object[][] rows = {
            {"V-1001","Aarav Shah",     "9876543210","CSE","B.Tech","Admission Enquiry","08/05/2026","Active"},
            {"V-1002","Priya Mehta",    "9812345678","ECE","M.Tech","Fee Submission",   "08/05/2026","Active"},
            {"V-1003","Rohan Verma",    "9898765432","ME", "B.Tech","Meet Faculty",     "07/05/2026","Done"},
            {"V-1004","Sneha Patel",    "9765432109","IT", "BCA",   "Library Access",  "07/05/2026","Active"},
            {"V-1005","Karan Joshi",    "9654321098","CE", "B.Tech","Campus Tour",     "06/05/2026","Done"},
            {"V-1006","Riya Sharma",    "9543210987","MBA","MBA",   "Interview",       "06/05/2026","Active"},
            {"V-1007","Amit Kumar",     "9432109876","CSE","M.Tech","Cert. Collection","05/05/2026","Done"},
            {"V-1008","Pooja Gupta",    "9321098765","ECE","B.Tech","Admission Enquiry","05/05/2026","Active"},
            {"V-1009","Vikram Singh",   "9210987654","ME", "M.Tech","Fee Submission",  "04/05/2026","Done"},
            {"V-1010","Ananya Reddy",   "9109876543","IT", "MCA",   "Meet Faculty",   "04/05/2026","Active"},
            {"V-1011","Suresh Nair",    "9001234567","CE", "B.Tech","Certificate",    "03/05/2026","Done"},
            {"V-1012","Kavya Iyer",     "9876001234","CSE","BCA",   "Enquiry",        "03/05/2026","Active"},
        };
        mdlVisitor = roModel(cols, rows);
        JTable tbl  = styledTable(mdlVisitor);
        statusColumnRenderer(tbl, 7);

        JPanel tCard = sectionCard("All Visitor Records", ACCENT);
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        btnBar.setOpaque(false);
        JButton bExport = styledBtn("Export to CSV", BTN_TEAL, 140, 34);
        JButton bRefresh= styledBtn("Refresh",       BTN_SLATE, 100, 34);
        bExport.addActionListener(e -> info("Visitor records exported to CSV successfully.", "Exported"));
        bRefresh.addActionListener(e -> info("Records refreshed.", "Refreshed"));
        btnBar.add(bRefresh); btnBar.add(bExport);
        tCard.add(btnBar,             BorderLayout.SOUTH);
        tCard.add(scrollTable(tbl, 380), BorderLayout.CENTER);
        page.add(tCard, gbcFull(0, 1, new Insets(0, 0, 0, 0)));
        return scrollWrap(page);
    }

    // =========================================================================
    //  PAGE – SEARCH VISITOR
    // =========================================================================
    private JScrollPane pageSearchVisitor() {
        JPanel page = pageShell();
        page.add(pageTitleRow("Search Visitor",
            "Find visitor records instantly by name or mobile number."),
            gbcFull(0, 0, new Insets(0, 0, 22, 0)));

        JPanel formCard = sectionCard("Search Criteria", BTN_VIOLET);
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 18, 18, 18));

        fSrchName = inputField("Type visitor name…");
        fSrchMob  = inputField("Type mobile number…");

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        formRow4(form, gc, 0, "Search by Name", fSrchName, "Search by Mobile", fSrchMob);

        JPanel btns = hBtnPanel();
        JButton bSearch = styledBtn("Search",     BTN_VIOLET, 130, 38);
        JButton bClear  = styledBtn("Clear",      BTN_SLATE,  100, 38);
        bSearch.addActionListener(e -> doSearch());
        bClear.addActionListener(e -> { fSrchName.setText(""); fSrchMob.setText("");
            if (mdlSearch != null) mdlSearch.setRowCount(0); });
        btns.add(bSearch); btns.add(bClear);
        gc.gridy = 2; gc.gridx = 0; gc.gridwidth = 4; gc.insets = new Insets(16, 0, 0, 0);
        form.add(btns, gc);
        formCard.add(form, BorderLayout.CENTER);
        page.add(formCard, gbcFull(0, 1, new Insets(0, 0, 20, 0)));

        String[] cols = {"Visitor ID", "Name", "Mobile", "Department", "Purpose", "Visit Date", "Status"};
        mdlSearch = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable srchTbl = styledTable(mdlSearch);
        statusColumnRenderer(srchTbl, 6);
        JPanel rCard = sectionCard("Search Results", STAT_A);
        rCard.add(scrollTable(srchTbl, 240), BorderLayout.CENTER);
        page.add(rCard, gbcFull(0, 2, new Insets(0, 0, 0, 0)));
        return scrollWrap(page);
    }

    // =========================================================================
    //  PAGE – FACULTY MANAGEMENT
    // =========================================================================
    private JScrollPane pageFaculty() {
        JPanel page = pageShell();
        page.add(pageTitleRow("Faculty Management",
            "Register and manage faculty members and their cabin assignments."),
            gbcFull(0, 0, new Insets(0, 0, 22, 0)));

        JPanel formCard = sectionCard("Faculty Details", STAT_C);
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 18, 18, 18));

        fFacName  = inputField("e.g. Dr. Ramesh Kumar");
        fFacDept  = inputField("e.g. Computer Science");
        fFacDesig = inputField("e.g. Professor / HOD");
        fFacCabin = inputField("e.g. A-204");

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        formRow4(form, gc, 0, "Faculty Name *",  fFacName,  "Department *",   fFacDept);
        formRow4(form, gc, 1, "Designation *",   fFacDesig, "Cabin Number *", fFacCabin);

        JPanel btns = hBtnPanel();
        JButton bAdd = styledBtn("Add Faculty",    BTN_BLUE,  140, 38);
        JButton bRem = styledBtn("Remove Faculty", BTN_RED,   150, 38);
        bAdd.addActionListener(e -> doAddFaculty());
        bRem.addActionListener(e -> doRemoveFaculty());
        btns.add(bAdd); btns.add(bRem);
        gc.gridy = 4; gc.gridx = 0; gc.gridwidth = 4; gc.insets = new Insets(16, 0, 0, 0);
        form.add(btns, gc);
        formCard.add(form, BorderLayout.CENTER);
        page.add(formCard, gbcFull(0, 1, new Insets(0, 0, 20, 0)));

        String[] cols = {"Faculty ID", "Name", "Department", "Designation", "Cabin", "Status"};
        Object[][] rows = {
            {"F-001", "Dr. Ramesh Kumar", "CSE",  "Professor",      "A-101", "Active"},
            {"F-002", "Prof. Sita Devi",  "ECE",  "HOD",            "B-201", "Active"},
            {"F-003", "Dr. Mohan Lal",    "ME",   "Assoc. Prof.",   "C-102", "Active"},
            {"F-004", "Prof. Geeta Rao",  "IT",   "Asst. Professor","A-204", "Active"},
            {"F-005", "Dr. Anil Sharma",  "CE",   "Professor",      "D-301", "On Leave"},
            {"F-006", "Dr. Meena Joshi",  "MBA",  "HOD",            "E-101", "Active"},
        };
        mdlFaculty = new DefaultTableModel(rows, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = styledTable(mdlFaculty);
        statusColumnRenderer(tbl, 5);
        JPanel tCard = sectionCard("Faculty Members", STAT_B);
        tCard.add(scrollTable(tbl, 250), BorderLayout.CENTER);
        page.add(tCard, gbcFull(0, 2, new Insets(0, 0, 0, 0)));
        return scrollWrap(page);
    }

    // =========================================================================
    //  PAGE – REPORTS
    // =========================================================================
    private JScrollPane pageReports() {
        JPanel page = pageShell();
        page.add(pageTitleRow("Reports & Analytics",
            "Generate, preview, and export administrative reports."),
            gbcFull(0, 0, new Insets(0, 0, 22, 0)));

        JPanel grid = new JPanel(new GridLayout(2, 3, 18, 18));
        grid.setOpaque(false);

        Color[] clrs = {STAT_A, STAT_B, STAT_C, STAT_D, BTN_VIOLET, BTN_TEAL};
        String[][] rpts = {
            {"Daily Visitor Report",      "Summary of all visitors checked in today.",         "Generate"},
            {"Department Wise Report",    "Visitor distribution & fill rate per department.",  "Generate"},
            {"Export All Records",        "Export complete visitor data as a CSV file.",        "Export CSV"},
            {"Monthly Summary",           "Month-over-month visitor and seat usage trends.",   "Generate"},
            {"Faculty Activity Report",   "Faculty availability and visitor meeting log.",      "Generate"},
            {"Seat Utilization Report",   "Analyse seat fill rate across all departments.",    "Generate"},
        };

        for (int i = 0; i < rpts.length; i++) {
            final String rptName = rpts[i][0];
            grid.add(reportCard(rpts[i][0], rpts[i][1], rpts[i][2], clrs[i],
                e -> generateReport(rptName)));
        }
        page.add(grid, gbcFull(0, 1, new Insets(0, 0, 0, 0)));
        return scrollWrap(page);
    }

    private JPanel reportCard(String title, String desc, String btnLbl,
                               Color accent, ActionListener al) {
        JPanel card = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                // Shadow
                g2.setColor(new Color(0, 0, 0, 16));
                g2.fillRoundRect(3, 5, getWidth() - 6, getHeight() - 4, 16, 16);
                // Card body
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 16, 16);
                // Top accent bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth() - 4, 6, 16, 16);
                g2.fillRect(0, 4, getWidth() - 4, 6);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(0, 190));

        JLabel lTitle = label(title, Font.BOLD, 14, TXT_DARK);
        lTitle.setBounds(18, 22, 260, 22);
        card.add(lTitle);

        JLabel lDesc = new JLabel("<html><body style='width:200px'>" + desc + "</body></html>");
        lDesc.setFont(font(Font.PLAIN, 12));
        lDesc.setForeground(TXT_MUTED);
        lDesc.setBounds(18, 50, 260, 46);
        card.add(lDesc);

        JButton b = styledBtn(btnLbl, accent, 130, 36);
        b.addActionListener(al);
        b.setBounds(18, 108, 140, 36);
        card.add(b);
        return card;
    }

    // =========================================================================
    //  BUSINESS LOGIC
    // =========================================================================
    private void doAddDepartment() {
        String name   = fDeptName.getText().trim();
        String seats  = fDeptSeats.getText().trim();
        String branch = fBranch.getText().trim();
        String course = fCourse.getText().trim();

        if (name.isEmpty() || seats.isEmpty() || branch.isEmpty() || course.isEmpty()) {
            warn("Please fill in all required fields marked with *.", "Validation Error");
            return;
        }
        int s;
        try { s = Integer.parseInt(seats); }
        catch (NumberFormatException ex) {
            warn("Total Seats must be a valid number.", "Validation Error");
            return;
        }
        cntDepts++;
        cntSeats  += s;
        cntRemain += s;
        if (statDeptLbl   != null) statDeptLbl.setText(String.valueOf(cntDepts));
        if (statSeatLbl   != null) statSeatLbl.setText(String.valueOf(cntSeats));
        if (statRemainLbl != null) statRemainLbl.setText(String.valueOf(cntRemain));

        fDeptName.setText(""); fDeptSeats.setText("");
        fBranch.setText(""); fCourse.setText("");
        info("Department '" + name + "' added successfully!\nStats updated on Dashboard.", "Department Added");
    }

    // Search data pool (matches visitor records page)
    private static final Object[][] SEARCH_POOL = {
        {"V-1001","Aarav Shah",    "9876543210","CSE","Admission Enquiry","08/05/2026","Active"},
        {"V-1002","Priya Mehta",   "9812345678","ECE","Fee Submission",   "08/05/2026","Active"},
        {"V-1003","Rohan Verma",   "9898765432","ME", "Meet Faculty",     "07/05/2026","Done"},
        {"V-1004","Sneha Patel",   "9765432109","IT", "Library Access",  "07/05/2026","Active"},
        {"V-1005","Karan Joshi",   "9654321098","CE", "Campus Tour",     "06/05/2026","Done"},
        {"V-1006","Riya Sharma",   "9543210987","MBA","Interview",       "06/05/2026","Active"},
        {"V-1007","Amit Kumar",    "9432109876","CSE","Cert. Collection","05/05/2026","Done"},
        {"V-1008","Pooja Gupta",   "9321098765","ECE","Admission Enquiry","05/05/2026","Active"},
        {"V-1009","Vikram Singh",  "9210987654","ME", "Fee Submission",  "04/05/2026","Done"},
        {"V-1010","Ananya Reddy",  "9109876543","IT", "Meet Faculty",   "04/05/2026","Active"},
    };

    private void doSearch() {
        String byName = fSrchName.getText().trim().toLowerCase();
        String byMob  = fSrchMob.getText().trim();
        mdlSearch.setRowCount(0);

        for (Object[] r : SEARCH_POOL) {
            boolean nm = byName.isEmpty() || r[1].toString().toLowerCase().contains(byName);
            boolean mb = byMob.isEmpty()  || r[2].toString().contains(byMob);
            if (nm && mb)
                mdlSearch.addRow(new Object[]{r[0], r[1], r[2], r[3], r[4], r[5], r[6]});
        }

        if (mdlSearch.getRowCount() == 0)
            info("No visitors found matching your search criteria.", "No Results");
    }

    private void doAddFaculty() {
        String name  = fFacName.getText().trim();
        String dept  = fFacDept.getText().trim();
        String desig = fFacDesig.getText().trim();
        String cabin = fFacCabin.getText().trim();

        if (name.isEmpty() || dept.isEmpty() || desig.isEmpty() || cabin.isEmpty()) {
            warn("Please fill in all required fields marked with *.", "Validation Error");
            return;
        }
        String id = String.format("F-%03d", mdlFaculty.getRowCount() + 1);
        mdlFaculty.addRow(new Object[]{id, name, dept, desig, cabin, "Active"});
        fFacName.setText(""); fFacDept.setText(""); fFacDesig.setText(""); fFacCabin.setText("");
        info("Faculty member '" + name + "' added successfully!", "Faculty Added");
    }

    private void doRemoveFaculty() {
        if (mdlFaculty == null || mdlFaculty.getRowCount() == 0) {
            info("No faculty records to remove.", "Info"); return;
        }
        mdlFaculty.removeRow(mdlFaculty.getRowCount() - 1);
        info("Last faculty record removed successfully.", "Removed");
    }

    private void generateReport(String name) {
        String ts   = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss").format(new Date());
        int    rows = 50 + (int)(Math.random() * 200);
        JOptionPane.showMessageDialog(this,
            "<html><b>" + name + "</b><br><br>" +
            "Generated on :  " + ts + "<br>" +
            "Total Records :  " + rows + "<br>" +
            "Output Path  :  /reports/" + name.replaceAll(" ", "_").toLowerCase() + ".pdf" +
            "</html>",
            "Report Generated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleLogout() {
        int r = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to log out of GuestLog Admin?",
            "Confirm Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) System.exit(0);
    }

    // =========================================================================
    //  LIVE CLOCK
    // =========================================================================
    private void startClock() {
        SimpleDateFormat fmt = new SimpleDateFormat("EEE, dd MMM yyyy    hh:mm:ss a");
        Timer t = new Timer(true);
        t.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() {
                SwingUtilities.invokeLater(() -> {
                    if (lblClock != null) lblClock.setText(fmt.format(new Date()));
                });
            }
        }, 0, 1000);
    }

    // =========================================================================
    //  COMPONENT HELPERS
    // =========================================================================

    /** Blank page container with GridBagLayout + padding */
    private JPanel pageShell() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(PAGE_BG);
        p.setBorder(new EmptyBorder(26, 26, 26, 26));
        return p;
    }

    /** Wrap a page panel in a scroll pane */
    private JScrollPane scrollWrap(JPanel page) {
        JScrollPane sp = new JScrollPane(page);
        sp.setBorder(null);
        sp.getViewport().setBackground(PAGE_BG);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setUI(new FlatScrollBarUI(new Color(0xB0C4DE)));
        return sp;
    }

    /** GridBagConstraints spanning full width */
    private GridBagConstraints gbcFull(int x, int y, Insets ins) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = x; gc.gridy = y;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.insets = ins;
        return gc;
    }

    /** Page title + subtitle block */
    private JPanel pageTitleRow(String title, String sub) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);

        JLabel lt = new JLabel(title);
        lt.setFont(font(Font.BOLD, 22));
        lt.setForeground(TXT_DARK);

        JLabel ls = new JLabel(sub);
        ls.setFont(font(Font.PLAIN, 12));
        ls.setForeground(TXT_MUTED);
        ls.setBorder(new EmptyBorder(3, 0, 0, 0));

        p.add(lt); p.add(ls);
        return p;
    }

    /** Stat card for dashboard */
    private JPanel statCard(String title, JLabel numLbl, Color accent, String ico, String sub) {
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(new Color(0, 0, 0, 14));
                g2.fillRoundRect(3, 5, getWidth() - 6, getHeight() - 5, 16, 16);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 16, 16);
                // Left colour bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 6, getHeight() - 4, 6, 6);
                // Background bubble
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 16));
                g2.fillOval(getWidth() - 80, -20, 100, 100);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(0, 110));
        card.setBorder(new EmptyBorder(14, 18, 14, 14));

        GridBagConstraints gc = new GridBagConstraints();

        // Icon circle
        JPanel ico2 = iconCircle(ico, accent);
        gc.gridx = 0; gc.gridy = 0; gc.gridheight = 3;
        gc.insets = new Insets(0, 6, 0, 14); gc.anchor = GridBagConstraints.CENTER;
        card.add(ico2, gc);

        gc.gridheight = 1; gc.gridx = 1; gc.weightx = 1;

        JLabel tl = label(title.toUpperCase(), Font.BOLD, 9, TXT_MUTED);
        gc.gridy = 0; gc.anchor = GridBagConstraints.SOUTHWEST; gc.insets = new Insets(0, 0, 2, 0);
        card.add(tl, gc);

        gc.gridy = 1; gc.anchor = GridBagConstraints.WEST;
        card.add(numLbl, gc);

        JLabel sl = label(sub, Font.PLAIN, 10, TXT_MUTED);
        gc.gridy = 2; gc.anchor = GridBagConstraints.NORTHWEST;
        card.add(sl, gc);
        return card;
    }

    /** Mini stat card for Seat Management page */
    private JPanel miniStat(String title, String value, Color accent) {
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(3, 5, getWidth() - 6, getHeight() - 5, 16, 16);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(0, 90));
        card.setBorder(new EmptyBorder(14, 20, 14, 14));
        GridBagConstraints gc = new GridBagConstraints();
        JLabel tl = label(title.toUpperCase(), Font.BOLD, 9, TXT_MUTED);
        gc.gridx = 0; gc.gridy = 0; gc.insets = new Insets(0, 0, 4, 0); gc.anchor = GridBagConstraints.WEST;
        card.add(tl, gc);
        JLabel vl = label(value, Font.BOLD, 28, accent);
        gc.gridy = 1; gc.insets = new Insets(0, 0, 0, 0);
        card.add(vl, gc);
        return card;
    }

    /** Named section card with coloured header bar */
    private JPanel sectionCard(String title, Color accent) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(new Color(0, 0, 0, 14));
                g2.fillRoundRect(3, 5, getWidth() - 6, getHeight() - 5, 16, 16);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(0, 0, 4, 4));

        JPanel hdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() + 12, 16, 16);
                g2.dispose();
            }
        };
        hdr.setOpaque(false);
        hdr.setPreferredSize(new Dimension(0, 42));
        JLabel lbl = label(title, Font.BOLD, 13, Color.WHITE);
        hdr.add(lbl);
        card.add(hdr, BorderLayout.NORTH);
        return card;
    }

    /** Icon circle badge */
    private JPanel iconCircle(String letter, Color accent) {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 22));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(accent);
                g2.setFont(font(Font.BOLD, 16));
                drawCentred(g2, letter, getWidth(), getHeight());
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(52, 52));
        p.setMaximumSize(new Dimension(52, 52));
        return p;
    }

    /** JLabel number for stat card */
    private JLabel numLbl(String val, Color clr) {
        JLabel l = new JLabel(val);
        l.setFont(font(Font.BOLD, 28));
        l.setForeground(clr);
        return l;
    }

    /** Input text field with placeholder */
    private JTextField inputField(String placeholder) {
        JTextField tf = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = aa(g);
                    g2.setColor(TXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    Insets ins = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    int y = ins.top + (getHeight() - ins.top - ins.bottom - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, ins.left + 2, y);
                    g2.dispose();
                }
            }
        };
        tf.setFont(font(Font.PLAIN, 13));
        tf.setForeground(TXT_BODY);
        tf.setBackground(INPUT_BG);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1),
            new EmptyBorder(7, 10, 7, 10)));
        tf.setPreferredSize(new Dimension(200, 38));
        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT, 2),
                    new EmptyBorder(6, 9, 6, 9)));
                tf.repaint();
            }
            @Override public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_CLR, 1),
                    new EmptyBorder(7, 10, 7, 10)));
                tf.repaint();
            }
        });
        return tf;
    }

    /** Coloured action button with hover/press effect */
    private JButton styledBtn(String text, Color bg, int w, int h) {
        JButton btn = new JButton(text) {
            private boolean hover = false, press = false;
            {
                setOpaque(false); setContentAreaFilled(false);
                setBorderPainted(false); setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
                    @Override public void mouseExited (MouseEvent e) { hover = false; press = false; repaint(); }
                    @Override public void mousePressed(MouseEvent e) { press = true;  repaint(); }
                    @Override public void mouseReleased(MouseEvent e){ press = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                int pw = getWidth(), ph = getHeight();
                Color fill = press ? bg.darker().darker() : hover ? bg.darker() : bg;
                if (!press) {
                    g2.setColor(new Color(0, 0, 0, 30));
                    g2.fillRoundRect(2, 4, pw - 4, ph - 3, 10, 10);
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, press ? 2 : 0, pw - 2, ph - (press ? 4 : 2), 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(font(Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (pw - 2 - fm.stringWidth(getText())) / 2;
                int ty = (press ? 2 : 0) + (ph - (press ? 4 : 2) - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        if (w > 0) btn.setPreferredSize(new Dimension(w, h));
        btn.setFont(font(Font.BOLD, 12));
        return btn;
    }

    /** Horizontal button panel (left-aligned, no background) */
    private JPanel hBtnPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);
        return p;
    }

    /** 4-column label-field-label-field form row */
    private void formRow4(JPanel form, GridBagConstraints gc, int row,
                           String l1, JComponent f1, String l2, JComponent f2) {
        gc.gridwidth = 1;
        gc.gridy  = row * 2;
        gc.gridx  = 0; gc.weightx = 0.15; gc.insets = new Insets(0, 0, 4, 8);
        form.add(formLabel(l1), gc);
        gc.gridx  = 1; gc.weightx = 0.35; gc.insets = new Insets(0, 0, 4, 18);
        form.add(f1, gc);
        gc.gridx  = 2; gc.weightx = 0.15; gc.insets = new Insets(0, 0, 4, 8);
        form.add(formLabel(l2), gc);
        gc.gridx  = 3; gc.weightx = 0.35; gc.insets = new Insets(0, 0, 4, 0);
        form.add(f2, gc);
    }

    private JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 12));
        l.setForeground(TXT_BODY);
        return l;
    }

    // ── Table helpers ──────────────────────────────────────────────────────────

    private DefaultTableModel roModel(String[] cols, Object[][] rows) {
        return new DefaultTableModel(rows, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JTable styledTable(TableModel model) {
        JTable tbl = new JTable(model);
        tbl.setFont(font(Font.PLAIN, 12));
        tbl.setForeground(TXT_BODY);
        tbl.setBackground(Color.WHITE);
        tbl.setRowHeight(34);
        tbl.setShowGrid(false);
        tbl.setIntercellSpacing(new Dimension(0, 0));
        tbl.setSelectionBackground(ACCENT_LT);
        tbl.setSelectionForeground(ACCENT);
        tbl.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader hdr = tbl.getTableHeader();
        hdr.setFont(font(Font.BOLD, 11));
        hdr.setForeground(TXT_DARK);
        hdr.setBackground(new Color(0xF1F5F9));
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
        hdr.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) hdr.getDefaultRenderer())
            .setHorizontalAlignment(SwingConstants.LEFT);

        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setFont(font(Font.PLAIN, 12));
                setBorder(new EmptyBorder(6, 12, 6, 12));
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
                    setForeground(TXT_BODY);
                }
                return this;
            }
        });
        return tbl;
    }

    /** Applies coloured badge renderer to the Status column */
    private void statusColumnRenderer(JTable tbl, int col) {
        tbl.getColumnModel().getColumn(col).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col2) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col2);
                setFont(font(Font.BOLD, 11));
                setBorder(new EmptyBorder(4, 10, 4, 10));
                setHorizontalAlignment(SwingConstants.CENTER);
                String s = v != null ? v.toString() : "";
                if (!sel) {
                    boolean active   = s.equalsIgnoreCase("Active");
                    boolean done     = s.equalsIgnoreCase("Done");
                    boolean onLeave  = s.equalsIgnoreCase("On Leave");
                    if      (active)  { setBackground(new Color(0xD1FAE5)); setForeground(STAT_C); }
                    else if (done)    { setBackground(new Color(0xDCEEFB)); setForeground(STAT_B); }
                    else if (onLeave) { setBackground(new Color(0xFEF3C7)); setForeground(STAT_D); }
                    else              { setBackground(new Color(0xFEE2E2)); setForeground(BTN_RED); }
                }
                return this;
            }
        });
    }

    private JScrollPane scrollTable(JTable tbl, int preferredH) {
        JScrollPane sp = new JScrollPane(tbl);
        sp.setPreferredSize(new Dimension(0, preferredH));
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUI(new FlatScrollBarUI(new Color(0xB0C4DE)));
        return sp;
    }

    // ── Message helpers ────────────────────────────────────────────────────────
    private void info(String msg, String title) {
        JOptionPane.showMessageDialog(this, msg, title, JOptionPane.INFORMATION_MESSAGE);
    }
    private void warn(String msg, String title) {
        JOptionPane.showMessageDialog(this, msg, title, JOptionPane.WARNING_MESSAGE);
    }

    // ── Font / Graphics helpers ────────────────────────────────────────────────
    private Font font(int style, int size) {
        return new Font(FF, style, size);
    }

    private JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    /** Anti-aliased Graphics2D with text AA */
    private Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        return g2;
    }

    /** Draw a string centred inside a box */
    private void drawCentred(Graphics2D g2, String s, int w, int h) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(s, (w - fm.stringWidth(s)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
    }

    // =========================================================================
    //  FLAT SCROLL BAR
    // =========================================================================
    static class FlatScrollBarUI extends BasicScrollBarUI {
        private final Color thumbClr;
        FlatScrollBarUI(Color c) { this.thumbClr = c; }
        @Override protected void configureScrollBarColors() {
            thumbColor = thumbClr;
            trackColor = new Color(0, 0, 0, 0);
        }
        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbClr);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(new Color(0, 0, 0, 0));
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }

    // =========================================================================
    //  GLOBAL UI DEFAULTS  (applied once before any Swing component is created)
    // =========================================================================
    private static void setGlobalDefaults() {
        Font f = new Font(resolveFontFamily(), Font.PLAIN, 13);

        // Combo box / List
        UIManager.put("ComboBox.font",                f);
        UIManager.put("ComboBox.background",          new Color(0xF8FAFC));
        UIManager.put("ComboBox.foreground",          new Color(0x374151));
        UIManager.put("ComboBox.selectionBackground", new Color(0xEFF6FF));
        UIManager.put("ComboBox.selectionForeground", new Color(0x2563EB));
        UIManager.put("List.font",                    f);
        UIManager.put("List.background",              Color.WHITE);
        UIManager.put("List.foreground",              new Color(0x374151));
        UIManager.put("List.selectionBackground",     new Color(0xEFF6FF));
        UIManager.put("List.selectionForeground",     new Color(0x2563EB));
        UIManager.put("PopupMenu.background",         Color.WHITE);
        // Table
        UIManager.put("Table.font",                   f);
        UIManager.put("Table.focusCellBackground",    new Color(0xEFF6FF));
        UIManager.put("Table.focusCellForeground",    new Color(0x374151));
        UIManager.put("TableHeader.font",             new Font(resolveFontFamily(), Font.BOLD, 11));
        UIManager.put("TableHeader.background",       new Color(0xF1F5F9));
        UIManager.put("TableHeader.foreground",       new Color(0x1E293B));
        // Scroll / Panel
        UIManager.put("ScrollPane.background",        new Color(0xF1F5F9));
        UIManager.put("Viewport.background",          new Color(0xF1F5F9));
        UIManager.put("Panel.background",             new Color(0xF1F5F9));
        // Text
        UIManager.put("TextField.caretForeground",    new Color(0x2563EB));
        UIManager.put("TextArea.caretForeground",     new Color(0x2563EB));
    }

    // =========================================================================
    //  MAIN
    // =========================================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Cross-platform LAF gives full control over UIManager colours
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            setGlobalDefaults();
            new AdminDashboard();
        });
    }
}
