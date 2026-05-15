package com.guestlog.ui.superadmin;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

public class SuperAdminDashboard extends JFrame {

	// ── Palette ──────────────────────────────────────────────────────────────
	private static final Color C_BG = new Color(10, 25, 60);
	private static final Color C_SIDEBAR = new Color(7, 18, 45);
	private static final Color C_CARD_BG = new Color(18, 40, 90);
	private static final Color C_HEADER = new Color(12, 30, 72);
	private static final Color C_ACCENT = new Color(64, 156, 255);
	private static final Color C_WHITE = Color.WHITE;
	private static final Color C_SUBTEXT = new Color(160, 185, 225);
	private static final Color C_SEP = new Color(30, 55, 110);
	private static final Color C_HOVER = new Color(30, 70, 160);
	private static final Color C_TABLE_HDR = new Color(20, 50, 110);
	private static final Color C_TABLE_ALT = new Color(15, 35, 80);

	private static final Color[] CARD_COLORS = { new Color(33, 150, 243), new Color(76, 175, 80),
			new Color(255, 152, 0), new Color(156, 39, 176), new Color(0, 188, 212), new Color(233, 30, 99),
			new Color(255, 87, 34), new Color(103, 194, 124) };

	private static final Font F_TITLE = new Font("Segoe UI", Font.BOLD, 20);
	private static final Font F_HEADER = new Font("Segoe UI", Font.BOLD, 13);
	private static final Font F_BODY = new Font("Segoe UI", Font.PLAIN, 12);
	private static final Font F_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
	private static final Font F_CARD_N = new Font("Segoe UI", Font.BOLD, 28);
	private static final Font F_CARD_L = new Font("Segoe UI", Font.PLAIN, 11);
	private static final Font F_SIDE = new Font("Segoe UI", Font.BOLD, 13);

	// ── State ─────────────────────────────────────────────────────────────────
	private JPanel contentArea;
	private JLabel clockLabel;
	private JButton activeBtn;

	// ═════════════════════════════════════════════════════════════════════════
	public SuperAdminDashboard() {
		setTitle("GuestLog — Super Admin Dashboard");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(1400, 860);
		setMinimumSize(new Dimension(1100, 700));
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(0, 0));
		getContentPane().setBackground(C_BG);

		add(buildHeader(), BorderLayout.NORTH);
		add(buildSidebar(), BorderLayout.WEST);

		contentArea = new JPanel(new BorderLayout());
		contentArea.setBackground(C_BG);
		add(contentArea, BorderLayout.CENTER);

		showPanel(buildDashboardPanel());
		startClock();
		setVisible(true);
	}

	// ─── Header ──────────────────────────────────────────────────────────────
	private JPanel buildHeader() {
		JPanel h = new JPanel(new BorderLayout());
		h.setBackground(C_HEADER);
		h.setPreferredSize(new Dimension(0, 64));
		h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_SEP));

		// Left – logo + title
		JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
		left.setOpaque(false);
		JLabel logo = new JLabel("◈");
		logo.setFont(new Font("Segoe UI", Font.BOLD, 26));
		logo.setForeground(C_ACCENT);
		JLabel title = new JLabel("GuestLog  Super Admin Panel");
		title.setFont(F_TITLE);
		title.setForeground(C_WHITE);
		left.add(logo);
		left.add(title);

		// Right – clock, notif, avatar
		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
		right.setOpaque(false);

		clockLabel = new JLabel();
		clockLabel.setFont(F_BODY);
		clockLabel.setForeground(C_SUBTEXT);

		JLabel notif = iconLabel("🔔", 18);
		JLabel avatar = new JLabel("SA");
		avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));
		avatar.setForeground(C_WHITE);
		avatar.setOpaque(true);
		avatar.setBackground(C_ACCENT);
		avatar.setPreferredSize(new Dimension(36, 36));
		avatar.setHorizontalAlignment(SwingConstants.CENTER);
		avatar.setBorder(new LineBorder(C_WHITE, 2));

		right.add(clockLabel);
		right.add(notif);
		right.add(avatar);

		h.add(left, BorderLayout.WEST);
		h.add(right, BorderLayout.EAST);
		// vertical centering
		left.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
		right.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
		return h;
	}

	// ─── Sidebar ─────────────────────────────────────────────────────────────
	private JPanel buildSidebar() {
		JPanel sb = new JPanel();
		sb.setBackground(C_SIDEBAR);
		sb.setPreferredSize(new Dimension(220, 0));
		sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
		sb.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, C_SEP));

		String[][] items = { { "⬛", "Dashboard" }, { "📊", "Visitor Analytics" }, { "📁", "Department Reports" },
				{ "🏢", "Branch Reports" }, { "🎯", "Purpose Reports" }, { "👤", "Admin Management" },
				{ "📋", "System Logs" }, { "📤", "Export Reports" }, { "⚙", "Settings" }, { "⏻", "Logout" } };

		sb.add(Box.createVerticalStrut(16));
		JLabel section = new JLabel("  NAVIGATION");
		section.setFont(new Font("Segoe UI", Font.BOLD, 10));
		section.setForeground(new Color(100, 130, 180));
		section.setAlignmentX(LEFT_ALIGNMENT);
		sb.add(section);
		sb.add(Box.createVerticalStrut(8));

		for (String[] item : items) {
			JButton btn = sidebarButton(item[0], item[1]);
			btn.addActionListener(e -> handleNav(item[1], btn));
			sb.add(btn);
			sb.add(Box.createVerticalStrut(2));
			if (item[1].equals("Export Reports")) {
				sb.add(Box.createVerticalStrut(12));
				JSeparator sep = new JSeparator();
				sep.setForeground(C_SEP);
				sep.setMaximumSize(new Dimension(200, 1));
				sb.add(sep);
				sb.add(Box.createVerticalStrut(12));
			}
		}
		sb.add(Box.createVerticalGlue());

		// Version footer
		JLabel ver = new JLabel("GuestLog v2.0  •  Super Admin");
		ver.setFont(new Font("Segoe UI", Font.PLAIN, 10));
		ver.setForeground(new Color(80, 110, 160));
		ver.setAlignmentX(CENTER_ALIGNMENT);
		sb.add(ver);
		sb.add(Box.createVerticalStrut(12));
		return sb;
	}

	private JButton sidebarButton(String icon, String label) {
		JButton btn = new JButton(icon + "  " + label) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				if (this == activeBtn) {
					g2.setColor(C_ACCENT);
					g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
				} else if (getModel().isRollover()) {
					g2.setColor(C_HOVER);
					g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
				}
				g2.dispose();
				super.paintComponent(g);
			}
		};
		btn.setFont(F_SIDE);
		btn.setForeground(C_WHITE);
		btn.setOpaque(false);
		btn.setContentAreaFilled(false);
		btn.setBorderPainted(false);
		btn.setFocusPainted(false);
		btn.setHorizontalAlignment(SwingConstants.LEFT);
		btn.setMaximumSize(new Dimension(210, 42));
		btn.setPreferredSize(new Dimension(210, 42));
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btn.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
		return btn;
	}

	// ─── Routing ─────────────────────────────────────────────────────────────
	private void handleNav(String label, JButton btn) {
		activeBtn = btn;
		switch (label) {
		case "Dashboard":
			showPanel(buildDashboardPanel());
			break;
		case "Visitor Analytics":
			showPanel(buildAnalyticsPanel());
			break;
		case "Department Reports":
			showPanel(buildDeptReportPanel());
			break;
		case "Branch Reports":
			showPanel(buildBranchReportPanel());
			break;
		case "Purpose Reports":
			showPanel(buildPurposeReportPanel());
			break;
		case "Admin Management":
			showPanel(buildAdminMgmtPanel());
			break;
		case "System Logs":
			showPanel(buildSystemLogPanel());
			break;
		case "Export Reports":
			showPanel(buildExportPanel());
			break;
		case "Settings":
			showPanel(buildSettingsPanel());
			break;
		case "Logout":
			confirmLogout();
			break;
		}
		repaint();
	}

	private void showPanel(JPanel p) {
		contentArea.removeAll();
		contentArea.add(p, BorderLayout.CENTER);
		contentArea.revalidate();
		contentArea.repaint();
	}

	// ═══════════════════════════ PANELS ══════════════════════════════════════

	// ─── Dashboard ───────────────────────────────────────────────────────────
	private JPanel buildDashboardPanel() {
		JPanel root = scrollRoot();

		root.add(sectionTitle("📊  Dashboard Overview"));
		root.add(Box.createVerticalStrut(14));

		// Stat cards
		String[][] cards = { { "247", "Total Visitors Today", "↑ 12% vs yesterday" },
				{ "1,438", "Weekly Visitors", "↑ 8% this week" }, { "5,812", "Monthly Visitors", "↑ 5% this month" },
				{ "14", "Total Departments", "2 added recently" }, { "8", "Total Branches", "All operational" },
				{ "23", "Active Admins", "3 currently online" }, { "153", "Remaining Seats", "Out of 400 total" },
				{ "62%", "System Usage", "Healthy load" } };

		JPanel grid = new JPanel(new GridLayout(2, 4, 14, 14));
		grid.setOpaque(false);
		grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
		for (int i = 0; i < cards.length; i++)
			grid.add(statCard(cards[i][0], cards[i][1], cards[i][2], CARD_COLORS[i]));
		root.add(grid);
		root.add(Box.createVerticalStrut(24));

		// Recent visitors table
		root.add(sectionTitle("🕐  Recent Visitors"));
		root.add(Box.createVerticalStrut(10));
		root.add(wrapTable(buildRecentVisitorsTable()));
		root.add(Box.createVerticalStrut(24));

		// Search bar
		root.add(sectionTitle("🔍  Search Visitors"));
		root.add(Box.createVerticalStrut(10));
		root.add(buildSearchSection());
		root.add(Box.createVerticalStrut(30));

		return root;
	}

	// ─── Visitor Analytics ───────────────────────────────────────────────────
	private JPanel buildAnalyticsPanel() {
		JPanel root = scrollRoot();
		root.add(sectionTitle("📊  Visitor Analytics"));
		root.add(Box.createVerticalStrut(16));

		JPanel cols = new JPanel(new GridLayout(1, 3, 14, 0));
		cols.setOpaque(false);
		cols.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

		cols.add(analyticsTable("Department Wise", new String[] { "Department", "Visitor Count" },
				new Object[][] { { "IT", 248 }, { "HR", 185 }, { "Finance", 132 }, { "Admin", 97 }, { "Legal", 74 },
						{ "Operations", 210 }, { "Sales", 163 } }));
		cols.add(analyticsTable("Branch Wise", new String[] { "Branch", "Visitor Count" },
				new Object[][] { { "Bhopal HQ", 320 }, { "Mumbai", 215 }, { "Delhi", 198 }, { "Pune", 143 },
						{ "Chennai", 127 }, { "Hyderabad", 109 }, { "Kolkata", 97 } }));
		cols.add(analyticsTable("Purpose Wise", new String[] { "Purpose", "Visitor Count" },
				new Object[][] { { "Meeting", 312 }, { "Delivery", 198 }, { "Interview", 145 }, { "Vendor", 123 },
						{ "Personal", 87 }, { "Support", 56 }, { "Audit", 34 } }));

		root.add(cols);
		root.add(Box.createVerticalStrut(30));
		return root;
	}

	// ─── Department Reports ──────────────────────────────────────────────────
	private JPanel buildDeptReportPanel() {
		JPanel root = scrollRoot();
		root.add(sectionTitle("📁  Department Reports"));
		root.add(Box.createVerticalStrut(16));
		String[] cols = { "Dept ID", "Department", "Total Visitors", "This Week", "This Month", "Avg Daily", "Status" };
		Object[][] data = { { "D001", "Information Technology", 2480, 312, 980, "35", "Active" },
				{ "D002", "Human Resources", 1850, 225, 780, "26", "Active" },
				{ "D003", "Finance & Accounts", 1320, 198, 560, "19", "Active" },
				{ "D004", "Administration", 970, 132, 410, "14", "Active" },
				{ "D005", "Legal & Compliance", 740, 88, 320, "11", "Active" },
				{ "D006", "Operations", 2100, 285, 870, "30", "Active" },
				{ "D007", "Sales & Marketing", 1630, 210, 670, "23", "Active" },
				{ "D008", "Engineering", 1420, 188, 590, "20", "Active" }, };
		root.add(wrapTable(styledTable(cols, data)));
		root.add(Box.createVerticalStrut(30));
		return root;
	}

	// ─── Branch Reports ──────────────────────────────────────────────────────
	private JPanel buildBranchReportPanel() {
		JPanel root = scrollRoot();
		root.add(sectionTitle("🏢  Branch Reports"));
		root.add(Box.createVerticalStrut(16));
		String[] cols = { "Branch ID", "Branch Name", "Location", "Total Visitors", "Active Admins", "Status" };
		Object[][] data = { { "B001", "Bhopal HQ", "Bhopal, MP", 3200, 8, "Operational" },
				{ "B002", "Mumbai Branch", "Mumbai, MH", 2150, 5, "Operational" },
				{ "B003", "Delhi Branch", "Delhi, DL", 1980, 4, "Operational" },
				{ "B004", "Pune Branch", "Pune, MH", 1430, 3, "Operational" },
				{ "B005", "Chennai Branch", "Chennai, TN", 1270, 3, "Operational" },
				{ "B006", "Hyderabad Branch", "Hyderabad, TS", 1090, 2, "Operational" },
				{ "B007", "Kolkata Branch", "Kolkata, WB", 970, 2, "Operational" },
				{ "B008", "Bengaluru Branch", "Bengaluru, KA", 820, 2, "Maintenance" }, };
		root.add(wrapTable(styledTable(cols, data)));
		root.add(Box.createVerticalStrut(30));
		return root;
	}

	// ─── Purpose Reports ─────────────────────────────────────────────────────
	private JPanel buildPurposeReportPanel() {
		JPanel root = scrollRoot();
		root.add(sectionTitle("🎯  Purpose Reports"));
		root.add(Box.createVerticalStrut(16));
		String[] cols = { "Purpose ID", "Visit Purpose", "Total Count", "% of Total", "Peak Hour", "Avg Duration" };
		Object[][] data = { { "P001", "Meeting", 3120, "28.4%", "11:00 AM", "45 min" },
				{ "P002", "Delivery", 1980, "18.0%", "10:00 AM", "12 min" },
				{ "P003", "Interview", 1450, "13.2%", "02:00 PM", "60 min" },
				{ "P004", "Vendor Visit", 1230, "11.2%", "03:00 PM", "30 min" },
				{ "P005", "Personal", 870, "7.9%", "12:00 PM", "20 min" },
				{ "P006", "Support", 560, "5.1%", "09:00 AM", "25 min" },
				{ "P007", "Audit", 340, "3.1%", "10:00 AM", "90 min" },
				{ "P008", "Training", 780, "7.1%", "09:30 AM", "180 min" },
				{ "P009", "Other", 650, "5.9%", "Varies", "—" }, };
		root.add(wrapTable(styledTable(cols, data)));
		root.add(Box.createVerticalStrut(30));
		return root;
	}

	// ─── Admin Management ────────────────────────────────────────────────────
	private JPanel buildAdminMgmtPanel() {
		JPanel root = scrollRoot();
		root.add(sectionTitle("👤  Admin Management"));
		root.add(Box.createVerticalStrut(16));

		// Form card
		JPanel form = roundedCard(C_CARD_BG);
		form.setLayout(new GridBagLayout());
		form.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(8, 12, 8, 12);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		String[] labels = { "Admin Name", "Username", "Password", "Role" };
		JComponent[] fields = new JComponent[4];
		for (int i = 0; i < 3; i++)
			fields[i] = styledField();
		JComboBox<String> roleBox = new JComboBox<>(
				new String[] { "Super Admin", "Branch Admin", "Viewer", "Auditor" });
		styleCombo(roleBox);
		fields[3] = roleBox;

		for (int i = 0; i < labels.length; i++) {
			gbc.gridx = (i % 2) * 2;
			gbc.gridy = i / 2;
			gbc.weightx = 0;
			JLabel l = new JLabel(labels[i]);
			l.setFont(F_BODY);
			l.setForeground(C_SUBTEXT);
			form.add(l, gbc);
			gbc.gridx++;
			gbc.weightx = 1;
			form.add(fields[i], gbc);
		}

		// Buttons row
		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.gridwidth = 4;
		gbc.weightx = 1;
		JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		btnRow.setOpaque(false);
		btnRow.add(accentBtn("➕  Add Admin", new Color(33, 150, 243)));
		btnRow.add(accentBtn("✏  Update Admin", new Color(76, 175, 80)));
		btnRow.add(accentBtn("🗑  Delete Admin", new Color(244, 67, 54)));
		form.add(btnRow, gbc);

		root.add(form);
		root.add(Box.createVerticalStrut(20));

		// Admin list table
		root.add(sectionTitle("   Registered Admins"));
		root.add(Box.createVerticalStrut(10));
		String[] cols = { "ID", "Admin Name", "Username", "Role", "Branch", "Status", "Last Login" };
		Object[][] data = { { "A001", "Rajesh Kumar", "rajesh.k", "Super Admin", "HQ", "Online", "Today 09:12" },
				{ "A002", "Priya Sharma", "priya.s", "Branch Admin", "Mumbai", "Offline", "Yesterday" },
				{ "A003", "Amit Verma", "amit.v", "Branch Admin", "Delhi", "Online", "Today 10:30" },
				{ "A004", "Sunita Patel", "sunita.p", "Viewer", "Pune", "Offline", "3 days ago" },
				{ "A005", "Kiran Rao", "kiran.r", "Auditor", "Chennai", "Online", "Today 08:45" }, };
		root.add(wrapTable(styledTable(cols, data)));
		root.add(Box.createVerticalStrut(30));
		return root;
	}

	// ─── System Logs ─────────────────────────────────────────────────────────
	private JPanel buildSystemLogPanel() {
		JPanel root = scrollRoot();
		root.add(sectionTitle("📋  System Logs"));
		root.add(Box.createVerticalStrut(16));

		JTextArea logArea = new JTextArea();
		logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
		logArea.setForeground(new Color(100, 220, 120));
		logArea.setBackground(new Color(5, 12, 30));
		logArea.setEditable(false);
		logArea.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
		logArea.setText("[2026-05-08 09:00:01]  INFO   → System started successfully\n"
				+ "[2026-05-08 09:01:14]  LOGIN  → Admin 'rajesh.k' logged in  (IP: 192.168.1.10)\n"
				+ "[2026-05-08 09:03:22]  INFO   → Visitor VIS-0841 registered  (Dept: IT)\n"
				+ "[2026-05-08 09:05:47]  INFO   → Visitor VIS-0842 registered  (Dept: HR)\n"
				+ "[2026-05-08 09:12:33]  LOGIN  → Admin 'amit.v' logged in  (IP: 192.168.1.25)\n"
				+ "[2026-05-08 09:18:10]  INFO   → Daily report generated by rajesh.k\n"
				+ "[2026-05-08 09:22:05]  INFO   → Visitor VIS-0843 registered  (Dept: Finance)\n"
				+ "[2026-05-08 09:30:44]  WARN   → Failed login attempt  (User: unknown, IP: 10.0.0.5)\n"
				+ "[2026-05-08 09:35:12]  INFO   → Admin 'sunita.p' password updated\n"
				+ "[2026-05-08 09:44:28]  INFO   → Visitor VIS-0844 checked out\n"
				+ "[2026-05-08 10:00:00]  INFO   → Scheduled backup completed\n"
				+ "[2026-05-08 10:08:45]  LOGIN  → Admin 'kiran.r' logged in  (IP: 192.168.2.14)\n"
				+ "[2026-05-08 10:15:30]  INFO   → PDF report exported by amit.v\n"
				+ "[2026-05-08 10:22:17]  INFO   → Visitor VIS-0845 registered  (Dept: Legal)\n"
				+ "[2026-05-08 10:30:05]  INFO   → Excel report exported by rajesh.k\n"
				+ "[2026-05-08 10:45:22]  INFO   → Department 'Procurement' added\n"
				+ "[2026-05-08 11:00:00]  INFO   → Hourly stats snapshot saved\n"
				+ "[2026-05-08 11:12:48]  INFO   → Visitor VIS-0846 registered  (Dept: Operations)\n"
				+ "[2026-05-08 11:30:33]  LOGOUT → Admin 'priya.s' session expired");

		JScrollPane sp = new JScrollPane(logArea);
		sp.setPreferredSize(new Dimension(0, 420));
		sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));
		sp.setBorder(new LineBorder(C_SEP, 1));
		root.add(sp);
		root.add(Box.createVerticalStrut(30));
		return root;
	}

	// ─── Export Reports ──────────────────────────────────────────────────────
	private JPanel buildExportPanel() {
		JPanel root = scrollRoot();
		root.add(sectionTitle("📤  Export Reports"));
		root.add(Box.createVerticalStrut(20));

		JPanel card = roundedCard(C_CARD_BG);
		card.setLayout(new GridLayout(2, 3, 16, 16));
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

		String[][] btns = { { "📅", "Generate Daily Report", "#2196F3" }, { "📆", "Generate Weekly Report", "#4CAF50" },
				{ "🗓", "Generate Monthly Report", "#FF9800" }, { "📄", "Export as PDF", "#E91E63" },
				{ "📊", "Export as Excel", "#673AB7" }, { "🖨", "Print Report", "#009688" }, };
		for (String[] b : btns) {
			Color c = Color.decode(b[2]);
			JButton btn = new JButton("<html><center>" + b[0] + "<br>" + b[1] + "</center></html>");
			btn.setFont(F_BODY);
			btn.setForeground(C_WHITE);
			btn.setBackground(c);
			btn.setFocusPainted(false);
			btn.setBorderPainted(false);
			btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			btn.addMouseListener(hoverDarken(btn, c));
			btn.addActionListener(e -> JOptionPane.showMessageDialog(this, b[1] + " initiated successfully.", "Report",
					JOptionPane.INFORMATION_MESSAGE));
			card.add(btn);
		}
		root.add(card);
		root.add(Box.createVerticalStrut(30));
		return root;
	}

	// ─── Settings ────────────────────────────────────────────────────────────
	private JPanel buildSettingsPanel() {
		JPanel root = scrollRoot();
		root.add(sectionTitle("⚙  Settings"));
		root.add(Box.createVerticalStrut(16));

		JPanel card = roundedCard(C_CARD_BG);
		card.setLayout(new GridBagLayout());
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
		GridBagConstraints g = new GridBagConstraints();
		g.insets = new Insets(10, 14, 10, 14);
		g.fill = GridBagConstraints.HORIZONTAL;

		String[][] settings = { { "System Name", "GuestLog Visitor Management System" },
				{ "Organization", "GuestLog Pvt Ltd" }, { "Admin Email", "admin@guestlog.in" },
				{ "Support Contact", "+91-98765-43210" }, { "Session Timeout", "30 minutes" },
				{ "Max Visitors/Day", "500" }, };
		for (int i = 0; i < settings.length; i++) {
			g.gridx = 0;
			g.gridy = i;
			g.weightx = 0;
			JLabel lbl = new JLabel(settings[i][0]);
			lbl.setFont(F_BODY);
			lbl.setForeground(C_SUBTEXT);
			card.add(lbl, g);
			g.gridx = 1;
			g.weightx = 1;
			JTextField tf = styledField();
			tf.setText(settings[i][1]);
			card.add(tf, g);
		}
		g.gridx = 0;
		g.gridy = settings.length;
		g.gridwidth = 2;
		JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		row.setOpaque(false);
		row.add(accentBtn("💾  Save Settings", new Color(33, 150, 243)));
		row.add(accentBtn("↺  Reset Defaults", new Color(120, 120, 140)));
		card.add(row, g);

		root.add(card);
		root.add(Box.createVerticalStrut(30));
		return root;
	}

	// ═══════════════════════════ HELPERS ═════════════════════════════════════

	/** Shared scroll root */
	private JPanel scrollRoot() {
		JPanel inner = new JPanel();
		inner.setBackground(C_BG);
		inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
		inner.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

		JScrollPane sp = new JScrollPane(inner, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
				JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		sp.setBorder(null);
		sp.getViewport().setBackground(C_BG);
		sp.getVerticalScrollBar().setUnitIncrement(16);

		JPanel wrapper = new JPanel(new BorderLayout());
		wrapper.setBackground(C_BG);
		wrapper.add(sp, BorderLayout.CENTER);

		// We return inner so callers can add children directly;
		// but we need to embed it — use a trick: store sp in inner
		inner.putClientProperty("scrollPane", sp);
		inner.putClientProperty("wrapper", wrapper);
		return inner;
	}

	@Override
	// Override showPanel to unwrap properly
	private void showPanel(JPanel p) {
		contentArea.removeAll();
		Object sp = p.getClientProperty("scrollPane");
		if (sp instanceof JScrollPane) {
			contentArea.add((JScrollPane) sp, BorderLayout.CENTER);
		} else {
			contentArea.add(p, BorderLayout.CENTER);
		}
		contentArea.revalidate();
		contentArea.repaint();
	}

	private JLabel sectionTitle(String text) {
		JLabel l = new JLabel(text);
		l.setFont(new Font("Segoe UI", Font.BOLD, 16));
		l.setForeground(C_WHITE);
		l.setAlignmentX(LEFT_ALIGNMENT);
		return l;
	}

	private JPanel statCard(String value, String label, String sub, Color accent) {
		JPanel p = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(C_CARD_BG);
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
				g2.setColor(accent);
				g2.fillRoundRect(0, 0, 6, getHeight(), 6, 6);
				g2.dispose();
			}
		};
		p.setLayout(new GridBagLayout());
		p.setOpaque(false);
		p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 16));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.anchor = GridBagConstraints.WEST;

		JLabel num = new JLabel(value);
		num.setFont(F_CARD_N);
		num.setForeground(accent);
		p.add(num, gbc);

		gbc.gridy = 1;
		JLabel lbl = new JLabel(label);
		lbl.setFont(F_CARD_L);
		lbl.setForeground(C_WHITE);
		p.add(lbl, gbc);

		gbc.gridy = 2;
		JLabel s = new JLabel(sub);
		s.setFont(new Font("Segoe UI", Font.PLAIN, 10));
		s.setForeground(C_SUBTEXT);
		p.add(s, gbc);

		return p;
	}

	private JTable buildRecentVisitorsTable() {
		String[] cols = { "Visitor ID", "Name", "Department", "Branch", "Purpose", "Visit Time", "Status" };
		Object[][] data = { { "VIS-0847", "Ananya Singh", "IT", "Bhopal HQ", "Meeting", "11:42 AM", "✅ Checked In" },
				{ "VIS-0846", "Rohit Mehta", "HR", "Mumbai", "Interview", "11:30 AM", "✅ Checked In" },
				{ "VIS-0845", "Fatima Khan", "Legal", "Delhi", "Vendor", "11:15 AM", "✅ Checked In" },
				{ "VIS-0844", "Suresh Naidu", "Finance", "Pune", "Delivery", "10:58 AM", "🚪 Checked Out" },
				{ "VIS-0843", "Pooja Agarwal", "Operations", "Chennai", "Meeting", "10:44 AM", "✅ Checked In" },
				{ "VIS-0842", "Deepak Joshi", "Sales", "Hyderabad", "Training", "10:30 AM", "✅ Checked In" },
				{ "VIS-0841", "Meena Pillai", "Admin", "Bhopal HQ", "Personal", "09:55 AM", "🚪 Checked Out" },
				{ "VIS-0840", "Vikas Tiwari", "Engineering", "Mumbai", "Audit", "09:40 AM", "🚪 Checked Out" }, };
		return styledTable(cols, data);
	}

	private JPanel buildSearchSection() {
		JPanel card = roundedCard(C_CARD_BG);
		card.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 12));
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

		JTextField nameF = styledField();
		nameF.setPreferredSize(new Dimension(180, 32));
		nameF.putClientProperty("hint", "Visitor Name");
		JTextField deptF = styledField();
		deptF.setPreferredSize(new Dimension(160, 32));
		JTextField dateF = styledField();
		dateF.setPreferredSize(new Dimension(130, 32));
		dateF.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));

		addPlaceholder(nameF, "Search Visitor Name...");
		addPlaceholder(deptF, "Search Department...");

		card.add(nameF);
		card.add(deptF);
		card.add(dateF);
		JButton srch = accentBtn("🔍  Search", C_ACCENT);
		srch.addActionListener(e -> JOptionPane.showMessageDialog(this, "Searching visitors…", "Search",
				JOptionPane.INFORMATION_MESSAGE));
		card.add(srch);
		return card;
	}

	private JPanel analyticsTable(String title, String[] cols, Object[][] data) {
		JPanel p = new JPanel(new BorderLayout(0, 8));
		p.setOpaque(false);
		JLabel t = new JLabel(title);
		t.setFont(F_HEADER);
		t.setForeground(C_WHITE);
		p.add(t, BorderLayout.NORTH);
		p.add(wrapTable(styledTable(cols, data)), BorderLayout.CENTER);
		return p;
	}

	private JTable styledTable(String[] cols, Object[][] data) {
		DefaultTableModel m = new DefaultTableModel(data, cols) {
			public boolean isCellEditable(int r, int c) {
				return false;
			}
		};
		JTable tbl = new JTable(m);
		tbl.setFont(F_BODY);
		tbl.setForeground(C_WHITE);
		tbl.setBackground(C_CARD_BG);
		tbl.setGridColor(C_SEP);
		tbl.setRowHeight(32);
		tbl.setShowVerticalLines(false);
		tbl.setSelectionBackground(C_HOVER);
		tbl.setSelectionForeground(C_WHITE);
		tbl.setIntercellSpacing(new Dimension(0, 1));

		JTableHeader th = tbl.getTableHeader();
		th.setFont(F_HEADER);
		th.setForeground(C_WHITE);
		th.setBackground(C_TABLE_HDR);
		th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_ACCENT));
		th.setReorderingAllowed(false);

		// Alternating rows
		tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row,
					int col) {
				super.getTableCellRendererComponent(t, v, sel, foc, row, col);
				setForeground(C_WHITE);
				setBackground(sel ? C_HOVER : (row % 2 == 0 ? C_CARD_BG : C_TABLE_ALT));
				setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
				return this;
			}
		});
		return tbl;
	}

	private JScrollPane wrapTable(JTable tbl) {
		JScrollPane sp = new JScrollPane(tbl);
		sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
		sp.setAlignmentX(LEFT_ALIGNMENT);
		sp.setBorder(new LineBorder(C_SEP, 1));
		sp.getViewport().setBackground(C_CARD_BG);
		return sp;
	}

	private JPanel roundedCard(Color bg) {
		JPanel p = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(bg);
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
				g2.dispose();
			}
		};
		p.setOpaque(false);
		p.setAlignmentX(LEFT_ALIGNMENT);
		p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
		return p;
	}

	private JTextField styledField() {
		JTextField f = new JTextField();
		f.setFont(F_BODY);
		f.setForeground(C_WHITE);
		f.setBackground(new Color(20, 45, 100));
		f.setCaretColor(C_WHITE);
		f.setBorder(BorderFactory.createCompoundBorder(new LineBorder(C_SEP, 1),
				BorderFactory.createEmptyBorder(4, 8, 4, 8)));
		f.setPreferredSize(new Dimension(200, 32));
		return f;
	}

	private void styleCombo(JComboBox<?> cb) {
		cb.setFont(F_BODY);
		cb.setForeground(C_WHITE);
		cb.setBackground(new Color(20, 45, 100));
		cb.setPreferredSize(new Dimension(200, 32));
	}

	private JButton accentBtn(String text, Color bg) {
		JButton b = new JButton(text);
		b.setFont(F_BODY);
		b.setForeground(C_WHITE);
		b.setBackground(bg);
		b.setFocusPainted(false);
		b.setBorderPainted(false);
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
		b.addMouseListener(hoverDarken(b, bg));
		return b;
	}

	private MouseAdapter hoverDarken(JButton btn, Color base) {
		return new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				btn.setBackground(base.darker());
			}

			@Override
			public void mouseExited(MouseEvent e) {
				btn.setBackground(base);
			}
		};
	}

	private JLabel iconLabel(String txt, int size) {
		JLabel l = new JLabel(txt);
		l.setFont(new Font("Segoe UI Emoji", Font.PLAIN, size));
		l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return l;
	}

	private void addPlaceholder(JTextField f, String ph) {
		f.setForeground(C_SUBTEXT);
		f.setText(ph);
		f.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				if (f.getText().equals(ph)) {
					f.setText("");
					f.setForeground(C_WHITE);
				}
			}

			@Override
			public void focusLost(FocusEvent e) {
				if (f.getText().isEmpty()) {
					f.setText(ph);
					f.setForeground(C_SUBTEXT);
				}
			}
		});
	}

	private void startClock() {
		new Timer(true).schedule(new TimerTask() {
			@Override
			public void run() {
				SwingUtilities.invokeLater(() -> clockLabel
						.setText(new SimpleDateFormat("EEE, dd MMM yyyy  |  hh:mm:ss a").format(new Date())));
			}
		}, 0, 1000);
	}

	private void confirmLogout() {
		int r = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout",
				JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (r == JOptionPane.YES_OPTION)
			System.exit(0);
	}

	// ─── Main ────────────────────────────────────────────────────────────────
	public static void main(String[] args) {
	    try {
	        UIManager.setLookAndFeel(
	            UIManager.getSystemLookAndFeelClassName()
	        );
	    } catch (Exception ignored) {
	    }
	    SwingUtilities.invokeLater(SuperAdminDashboard::new);
	}
}
