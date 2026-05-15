package com.guestlog.ui.visitor;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ModernVisitorRegistration extends JFrame {
	// ── Cross-platform font resolution ─────────────────────────────────────────
	private static final String FONT_FAMILY = resolveFontFamily();

	private static String resolveFontFamily() {
		String[] preferred = { "SF Pro Display", "Helvetica Neue", "Segoe UI", "Ubuntu", "DejaVu Sans", "SansSerif" };
		java.util.Set<String> avail = new java.util.HashSet<>();
		for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
			avail.add(f);
		for (String f : preferred)
			if (avail.contains(f))
				return f;
		return Font.SANS_SERIF;
	}

	// ── Colors ─────────────────────────────────────────────────────────────────
	private static final Color C_BG = new Color(0xF0F4F8);
	private static final Color C_HDR_TOP = new Color(0x0A1628);
	private static final Color C_HDR_BOT = new Color(0x1A3A7A);
	private static final Color C_ACCENT = new Color(0x2563EB);
	private static final Color C_ACCENT2 = new Color(0x38BDF8);
	private static final Color C_WHITE = Color.WHITE;
	private static final Color C_CARD = Color.WHITE;
	private static final Color C_LABEL = new Color(0x374151);
	private static final Color C_BORDER = new Color(0xCBD5E1);
	private static final Color C_INPUT = new Color(0xF8FAFC);
	private static final Color C_MUTED = new Color(0x94A3B8);
	private static final Color C_BLUE_LT = new Color(0xEFF6FF);
	private static final Color C_BTN_SUB = new Color(0x2563EB);
	private static final Color C_BTN_RST = new Color(0xD97706);
	private static final Color C_BTN_EXT = new Color(0xDC2626);
	private static final Color C_CARD1 = new Color(0x6366F1);
	private static final Color C_CARD2 = new Color(0xF43F5E);
	private static final Color C_CARD3 = new Color(0x10B981);
	private static final Color C_SEC_P = new Color(0x4F46E5);
	private static final Color C_SEC_A = new Color(0x0369A1);
	private static final Color C_SEC_V = new Color(0x047857);

	// ── Form fields ────────────────────────────────────────────────────────────
	private JTextField tfName, tfMobile, tfEmail, tfPrevQual, tfPct, tfPersonMeet, tfDate, tfTime;
	private JComboBox<String> cbGender, cbDept, cbCourse, cbBranch, cbPurpose;
	private JTextArea taAddress;

	// ── Seat counts ────────────────────────────────────────────────────────────
	private int totalSeats = 120, filledSeats = 47;
	private JLabel lblTotal, lblFilled, lblRemaining;

	// ═══════════════════════════════════════════════════════════════════════════
	public ModernVisitorRegistration() {
		setTitle("GuestLog - College Visitor Management System");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(1120, 860);
		setMinimumSize(new Dimension(960, 720));
		setLocationRelativeTo(null);
		setBackground(C_BG);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(C_BG);
		root.add(buildHeader(), BorderLayout.NORTH);
		root.add(buildBody(), BorderLayout.CENTER);
		setContentPane(root);
		setVisible(true);
	}

	// ══════════════════════════════════════════════════════════════════════════
	// HEADER
	// ══════════════════════════════════════════════════════════════════════════
	private JPanel buildHeader() {
		JPanel h = new JPanel(new BorderLayout()) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
				g2.setPaint(new GradientPaint(0, 0, C_HDR_TOP, getWidth(), getHeight(), C_HDR_BOT));
				g2.fillRect(0, 0, getWidth(), getHeight());
				g2.setColor(new Color(255, 255, 255, 14));
				for (int x = 20; x < getWidth(); x += 28)
					for (int y = 8; y < getHeight(); y += 28)
						g2.fillOval(x, y, 3, 3);
				g2.dispose();
			}
		};
		h.setPreferredSize(new Dimension(0, 90));
		h.setBorder(new EmptyBorder(0, 30, 0, 30));
		h.setOpaque(false);

		// Left panel
		JPanel left = new JPanel();
		left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
		left.setOpaque(false);
		left.setAlignmentY(Component.CENTER_ALIGNMENT);

		// Badge
		JPanel badge = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
				g2.setColor(new Color(255, 255, 255, 28));
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
				g2.setColor(C_ACCENT2);
				Font f = new Font(FONT_FAMILY, Font.BOLD, 20);
				g2.setFont(f);
				FontMetrics fm = g2.getFontMetrics();
				String s = "GL";
				g2.drawString(s, (getWidth() - fm.stringWidth(s)) / 2,
						(getHeight() + fm.getAscent() - fm.getDescent()) / 2);
				g2.dispose();
			}
		};
		badge.setOpaque(false);
		badge.setPreferredSize(new Dimension(50, 50));
		badge.setMaximumSize(new Dimension(50, 50));

		left.add(badge);
		left.add(Box.createHorizontalStrut(14));

		JPanel titles = new JPanel();
		titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
		titles.setOpaque(false);

		JLabel lTitle = new JLabel("GuestLog");
		lTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 26));
		lTitle.setForeground(C_WHITE);
		lTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lSub = new JLabel("Visitor Registration  |  College Management System");
		lSub.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
		lSub.setForeground(new Color(180, 210, 255));
		lSub.setAlignmentX(Component.LEFT_ALIGNMENT);

		titles.add(Box.createVerticalGlue());
		titles.add(lTitle);
		titles.add(Box.createVerticalStrut(3));
		titles.add(lSub);
		titles.add(Box.createVerticalGlue());
		left.add(titles);

		// Right panel
		JPanel right = new JPanel();
		right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
		right.setOpaque(false);

		JLabel lDate = new JLabel(new SimpleDateFormat("EEEE, dd MMMM yyyy").format(new Date()));
		lDate.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
		lDate.setForeground(new Color(180, 210, 255));
		lDate.setAlignmentX(Component.RIGHT_ALIGNMENT);

		JLabel lTime = new JLabel(new SimpleDateFormat("hh:mm a").format(new Date()));
		lTime.setFont(new Font(FONT_FAMILY, Font.BOLD, 20));
		lTime.setForeground(C_ACCENT2);
		lTime.setAlignmentX(Component.RIGHT_ALIGNMENT);

		right.add(Box.createVerticalGlue());
		right.add(lDate);
		right.add(Box.createVerticalStrut(4));
		right.add(lTime);
		right.add(Box.createVerticalGlue());

		h.add(left, BorderLayout.WEST);
		h.add(right, BorderLayout.EAST);
		return h;
	}

	// ══════════════════════════════════════════════════════════════════════════
	// BODY
	// ══════════════════════════════════════════════════════════════════════════
	private JScrollPane buildBody() {
		JPanel body = new JPanel(new GridBagLayout());
		body.setBackground(C_BG);
		body.setBorder(new EmptyBorder(22, 28, 24, 28));

		GridBagConstraints gc = new GridBagConstraints();
		gc.fill = GridBagConstraints.HORIZONTAL;
		gc.weightx = 1;
		gc.gridx = 0;

		gc.gridy = 0;
		gc.insets = new Insets(0, 0, 20, 0);
		body.add(buildSeats(), gc);
		gc.gridy = 1;
		gc.insets = new Insets(0, 0, 18, 0);
		body.add(twoCol(buildPersonal(), buildAcademic()), gc);
		gc.gridy = 2;
		gc.insets = new Insets(0, 0, 18, 0);
		body.add(buildVisit(), gc);
		gc.gridy = 3;
		gc.insets = new Insets(0, 0, 0, 0);
		body.add(buildButtons(), gc);
		gc.gridy = 4;
		gc.weighty = 1;
		body.add(Box.createVerticalGlue(), gc);

		JScrollPane sp = new JScrollPane(body);
		sp.setBorder(null);
		sp.getViewport().setBackground(C_BG);
		sp.getVerticalScrollBar().setUnitIncrement(16);
		sp.getVerticalScrollBar().setUI(new FlatScrollBarUI());
		return sp;
	}

	private JPanel twoCol(JPanel a, JPanel b) {
		JPanel p = new JPanel(new GridLayout(1, 2, 18, 0));
		p.setOpaque(false);
		p.add(a);
		p.add(b);
		return p;
	}

	// ══════════════════════════════════════════════════════════════════════════
	// SEAT DASHBOARD
	// ══════════════════════════════════════════════════════════════════════════
	private JPanel buildSeats() {
		JPanel row = new JPanel(new GridLayout(1, 3, 18, 0));
		row.setOpaque(false);
		lblTotal = numLabel(String.valueOf(totalSeats), C_CARD1);
		lblFilled = numLabel(String.valueOf(filledSeats), C_CARD2);
		lblRemaining = numLabel(String.valueOf(totalSeats - filledSeats), C_CARD3);
		row.add(seatCard("TOTAL SEATS", lblTotal, C_CARD1, "Registered Capacity", "T"));
		row.add(seatCard("FILLED SEATS", lblFilled, C_CARD2, "Currently Occupied", "F"));
		row.add(seatCard("REMAINING SEATS", lblRemaining, C_CARD3, "Available Slots", "R"));
		return row;
	}

	private JLabel numLabel(String v, Color c) {
		JLabel l = new JLabel(v);
		l.setFont(new Font(FONT_FAMILY, Font.BOLD, 30));
		l.setForeground(c);
		return l;
	}

	private JPanel seatCard(String title, JLabel num, Color accent, String sub, String ico) {
		JPanel card = new JPanel(new GridBagLayout()) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(new Color(0, 0, 0, 18));
				g2.fillRoundRect(3, 5, getWidth() - 6, getHeight() - 5, 16, 16);
				g2.setColor(C_CARD);
				g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 16, 16);
				g2.setColor(accent);
				g2.fillRect(0, 8, 6, getHeight() - 20);
				g2.fillRoundRect(0, 0, 6, 20, 6, 6);
				g2.fillRoundRect(0, getHeight() - 24, 6, 20, 6, 6);
				g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 18));
				g2.fillOval(getWidth() - 70, -10, 90, 90);
				g2.dispose();
			}
		};
		card.setOpaque(false);
		card.setPreferredSize(new Dimension(0, 108));
		card.setBorder(new EmptyBorder(16, 22, 16, 16));

		GridBagConstraints gc = new GridBagConstraints();

		// Icon circle
		JPanel iconBox = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
				g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 22));
				g2.fillOval(0, 0, getWidth(), getHeight());
				g2.setColor(accent);
				g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
				FontMetrics fm = g2.getFontMetrics();
				g2.drawString(ico, (getWidth() - fm.stringWidth(ico)) / 2,
						(getHeight() + fm.getAscent() - fm.getDescent()) / 2);
				g2.dispose();
			}
		};
		iconBox.setOpaque(false);
		iconBox.setPreferredSize(new Dimension(52, 52));
		iconBox.setMaximumSize(new Dimension(52, 52));

		gc.gridx = 0;
		gc.gridy = 0;
		gc.gridheight = 3;
		gc.insets = new Insets(0, 6, 0, 16);
		gc.anchor = GridBagConstraints.CENTER;
		card.add(iconBox, gc);

		gc.gridheight = 1;
		gc.gridx = 1;

		JLabel tl = new JLabel(title);
		tl.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
		tl.setForeground(C_MUTED);
		gc.gridy = 0;
		gc.insets = new Insets(0, 0, 2, 0);
		gc.anchor = GridBagConstraints.SOUTHWEST;
		card.add(tl, gc);

		gc.gridy = 1;
		gc.insets = new Insets(0, 0, 2, 0);
		gc.anchor = GridBagConstraints.WEST;
		card.add(num, gc);

		JLabel sl = new JLabel(sub);
		sl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
		sl.setForeground(C_MUTED);
		gc.gridy = 2;
		gc.insets = new Insets(0, 0, 0, 0);
		gc.anchor = GridBagConstraints.NORTHWEST;
		card.add(sl, gc);
		return card;
	}

	// ══════════════════════════════════════════════════════════════════════════
	// SECTION WRAPPER
	// ══════════════════════════════════════════════════════════════════════════
	private JPanel section(String title, Color hc, JPanel content) {
		JPanel card = new JPanel(new BorderLayout()) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(new Color(0, 0, 0, 16));
				g2.fillRoundRect(3, 5, getWidth() - 6, getHeight() - 5, 16, 16);
				g2.setColor(C_CARD);
				g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 16, 16);
				g2.dispose();
			}
		};
		card.setOpaque(false);
		card.setBorder(new EmptyBorder(0, 0, 4, 4));

		JPanel hdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0)) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(hc);
				g2.fillRoundRect(0, 0, getWidth(), getHeight() + 10, 16, 16);
				g2.dispose();
			}
		};
		hdr.setOpaque(false);
		hdr.setPreferredSize(new Dimension(0, 42));
		hdr.setBorder(new EmptyBorder(0, 14, 0, 14));

		JLabel lbl = new JLabel(title);
		lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
		lbl.setForeground(C_WHITE);
		hdr.add(lbl);

		card.add(hdr, BorderLayout.NORTH);
		card.add(content, BorderLayout.CENTER);
		return card;
	}

	// ══════════════════════════════════════════════════════════════════════════
	// PERSONAL DETAILS
	// ══════════════════════════════════════════════════════════════════════════
	private JPanel buildPersonal() {
		JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);
		form.setBorder(new EmptyBorder(16, 18, 18, 18));

		GridBagConstraints gc = new GridBagConstraints();
		gc.fill = GridBagConstraints.HORIZONTAL;
		gc.weightx = 1;

		tfName = field("e.g. Rahul Kumar Sharma");
		tfMobile = field("10-digit mobile number");
		tfEmail = field("example@college.edu");
		cbGender = combo("Select Gender", "Male", "Female", "Other", "Prefer not to say");
		taAddress = new JTextArea(3, 20);
		taAddress.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
		taAddress.setForeground(C_LABEL);
		taAddress.setBackground(C_INPUT);
		taAddress.setLineWrap(true);
		taAddress.setWrapStyleWord(true);
		taAddress.setBorder(new EmptyBorder(8, 10, 8, 10));

		int r = 0;
		row(form, gc, r++, "Full Name *", tfName);
		row(form, gc, r++, "Mobile Number *", tfMobile);
		row(form, gc, r++, "Email Address", tfEmail);
		row(form, gc, r++, "Gender", cbGender);

		gc.gridy = r * 2;
		gc.insets = new Insets(0, 0, 4, 0);
		form.add(label("Address"), gc);
		gc.gridy = r * 2 + 1;
		gc.insets = new Insets(0, 0, 6, 0);
		JScrollPane as = new JScrollPane(taAddress);
		as.setBorder(BorderFactory.createLineBorder(C_BORDER));
		form.add(as, gc);

		return section("Personal Details", C_SEC_P, form);
	}

	// ══════════════════════════════════════════════════════════════════════════
	// ACADEMIC DETAILS
	// ══════════════════════════════════════════════════════════════════════════
	private JPanel buildAcademic() {
		JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);
		form.setBorder(new EmptyBorder(16, 18, 18, 18));

		GridBagConstraints gc = new GridBagConstraints();
		gc.fill = GridBagConstraints.HORIZONTAL;
		gc.weightx = 1;

		cbDept = combo("Select Department", "Computer Science", "Electronics & Comm.", "Mechanical Engineering",
				"Civil Engineering", "Information Technology", "Electrical Engineering", "MBA", "MCA");
		cbCourse = combo("Select Course", "B.Tech", "M.Tech", "BCA", "MCA", "BBA", "MBA", "B.Sc", "M.Sc", "Ph.D");
		cbBranch = combo("Select Branch", "CSE", "IT", "ECE", "EE", "ME", "CE", "AIDS", "AIML", "IoT");
		tfPrevQual = field("e.g. 12th / Graduation");
		tfPct = field("e.g. 85.5 or 8.7 CGPA");

		int r = 0;
		row(form, gc, r++, "Department *", cbDept);
		row(form, gc, r++, "Course *", cbCourse);
		row(form, gc, r++, "Branch *", cbBranch);
		row(form, gc, r++, "Previous Qualification", tfPrevQual);
		row(form, gc, r, "Percentage / CGPA", tfPct);

		return section("Academic Details", C_SEC_A, form);
	}

	// ══════════════════════════════════════════════════════════════════════════
	// VISIT DETAILS
	// ══════════════════════════════════════════════════════════════════════════
	private JPanel buildVisit() {
		JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);
		form.setBorder(new EmptyBorder(16, 18, 18, 18));

		cbPurpose = combo("Select Purpose", "Admission Enquiry", "Fee Submission", "Meet Faculty", "Library Access",
				"Certificate Collection", "Interview", "Campus Tour", "Other");
		tfPersonMeet = field("Name of person / department");
		tfDate = field(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
		tfTime = field(new SimpleDateFormat("hh:mm a").format(new Date()));

		GridBagConstraints gc = new GridBagConstraints();
		gc.fill = GridBagConstraints.HORIZONTAL;
		gc.insets = new Insets(0, 6, 12, 6);

		gc.gridy = 0;
		gc.gridx = 0;
		gc.weightx = 0.18;
		form.add(label("Purpose of Visit *"), gc);
		gc.gridx = 1;
		gc.weightx = 0.32;
		form.add(cbPurpose, gc);
		gc.gridx = 2;
		gc.weightx = 0.18;
		form.add(label("Person To Meet *"), gc);
		gc.gridx = 3;
		gc.weightx = 0.32;
		form.add(tfPersonMeet, gc);

		gc.gridy = 1;
		gc.gridx = 0;
		gc.weightx = 0.18;
		form.add(label("Visit Date *"), gc);
		gc.gridx = 1;
		gc.weightx = 0.32;
		form.add(tfDate, gc);
		gc.gridx = 2;
		gc.weightx = 0.18;
		form.add(label("Visit Time *"), gc);
		gc.gridx = 3;
		gc.weightx = 0.32;
		form.add(tfTime, gc);

		return section("Visit Details", C_SEC_V, form);
	}

	// ══════════════════════════════════════════════════════════════════════════
	// BUTTONS
	// ══════════════════════════════════════════════════════════════════════════
	private JPanel buildButtons() {
		JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 4));
		bar.setOpaque(false);

		JButton bSub = btn("Submit Registration", C_BTN_SUB);
		JButton bRst = btn("Reset Form", C_BTN_RST);
		JButton bExt = btn("Exit", C_BTN_EXT);

		bSub.setPreferredSize(new Dimension(220, 46));
		bRst.setPreferredSize(new Dimension(180, 46));
		bExt.setPreferredSize(new Dimension(140, 46));

		bSub.addActionListener(e -> onSubmit());
		bRst.addActionListener(e -> onReset());
		bExt.addActionListener(e -> System.exit(0));

		bar.add(bSub);
		bar.add(bRst);
		bar.add(bExt);
		return bar;
	}

	// ══════════════════════════════════════════════════════════════════════════
	// COMPONENT FACTORIES
	// ══════════════════════════════════════════════════════════════════════════
	private JTextField field(String ph) {
		JTextField tf = new JTextField() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				if (getText().isEmpty() && !isFocusOwner()) {
					Graphics2D g2 = (Graphics2D) g.create();
					g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
					g2.setColor(C_MUTED);
					g2.setFont(getFont().deriveFont(Font.ITALIC));
					Insets ins = getInsets();
					FontMetrics fm = g2.getFontMetrics();
					int y = ins.top + (getHeight() - ins.top - ins.bottom - fm.getHeight()) / 2 + fm.getAscent();
					g2.drawString(ph, ins.left + 2, y);
					g2.dispose();
				}
			}
		};
		tf.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
		tf.setForeground(C_LABEL);
		tf.setBackground(C_INPUT);
		tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(C_BORDER, 1),
				new EmptyBorder(7, 10, 7, 10)));
		tf.setPreferredSize(new Dimension(180, 38));
		tf.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(C_ACCENT, 2),
						new EmptyBorder(6, 9, 6, 9)));
				tf.repaint();
			}

			@Override
			public void focusLost(FocusEvent e) {
				tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(C_BORDER, 1),
						new EmptyBorder(7, 10, 7, 10)));
				tf.repaint();
			}
		});
		return tf;
	}

	private JComboBox<String> combo(String prompt, String... items) {
		String[] all = new String[items.length + 1];
		all[0] = "-- " + prompt + " --";
		System.arraycopy(items, 0, all, 1, items.length);

		JComboBox<String> cb = new JComboBox<>(all);
		cb.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
		cb.setForeground(C_LABEL);
		cb.setBackground(C_INPUT);
		cb.setPreferredSize(new Dimension(180, 38));
		cb.setMaximumRowCount(10);

		// Full custom renderer - white bg, readable text, no system theme interference
		cb.setRenderer(new DefaultListCellRenderer() {
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
					boolean cellHasFocus) {
				// Do NOT call super - build from scratch to avoid macOS Aqua overrides
				setText(value == null ? "" : value.toString());
				setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
				setBorder(new EmptyBorder(7, 12, 7, 12));
				setOpaque(true);

				if (isSelected) {
					setBackground(C_BLUE_LT);
					setForeground(C_ACCENT);
				} else {
					setBackground(C_WHITE);
					setForeground(index == 0 ? C_MUTED : C_LABEL);
				}
				return this;
			}
		});

		return cb;
	}

	private JLabel label(String txt) {
		JLabel l = new JLabel(txt);
		l.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
		l.setForeground(C_LABEL);
		l.setBorder(new EmptyBorder(0, 0, 0, 6));
		return l;
	}

	private JButton btn(String txt, Color bg) {
		JButton b = new JButton(txt) {
			private boolean hover = false, press = false;
			{
				setOpaque(false);
				setContentAreaFilled(false);
				setBorderPainted(false);
				setFocusPainted(false);
				setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
				addMouseListener(new MouseAdapter() {
					@Override
					public void mouseEntered(MouseEvent e) {
						hover = true;
						repaint();
					}

					@Override
					public void mouseExited(MouseEvent e) {
						hover = false;
						press = false;
						repaint();
					}

					@Override
					public void mousePressed(MouseEvent e) {
						press = true;
						repaint();
					}

					@Override
					public void mouseReleased(MouseEvent e) {
						press = false;
						repaint();
					}
				});
			}

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
				int w = getWidth(), h = getHeight();
				Color fill = press ? bg.darker().darker() : hover ? bg.darker() : bg;
				if (!press) {
					g2.setColor(new Color(0, 0, 0, 32));
					g2.fillRoundRect(2, 4, w - 4, h - 3, 12, 12);
				}
				g2.setColor(fill);
				g2.fillRoundRect(0, press ? 2 : 0, w - 2, h - (press ? 4 : 2), 12, 12);
				g2.setColor(C_WHITE);
				g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
				FontMetrics fm = g2.getFontMetrics();
				int tx = (w - 2 - fm.stringWidth(getText())) / 2;
				int ty = (press ? 2 : 0) + (h - (press ? 4 : 2) - fm.getHeight()) / 2 + fm.getAscent();
				g2.drawString(getText(), tx, ty);
				g2.dispose();
			}
		};
		b.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
		return b;
	}

	private void row(JPanel p, GridBagConstraints gc, int r, String lbl, JComponent fld) {
		gc.gridy = r * 2;
		gc.insets = new Insets(0, 0, 4, 0);
		p.add(label(lbl), gc);
		gc.gridy = r * 2 + 1;
		gc.insets = new Insets(0, 0, 10, 0);
		p.add(fld, gc);
	}

	// ══════════════════════════════════════════════════════════════════════════
	// ACTIONS
	// ══════════════════════════════════════════════════════════════════════════
	private void onSubmit() {
		String name = tfName.getText().trim();
		String mobile = tfMobile.getText().trim();

		if (name.isEmpty() || mobile.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Please fill all mandatory fields (marked with *).", "Incomplete Form",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		String sql = "INSERT INTO visitors (full_name, mobile_number, email, gender, address, "
				+ "department, course, branch, qualification, percentage, "
				+ "purpose, person_to_meet, visit_date, visit_time, status) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Active')";

		try (java.sql.Connection con = java.sql.DriverManager.getConnection("jdbc:mysql://localhost:3306/guestlog",
				"root", "MYsql@123"); java.sql.PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, name);
			ps.setString(2, mobile);
			ps.setString(3, tfEmail.getText().trim());
			ps.setString(4, (String) cbGender.getSelectedItem());
			ps.setString(5, taAddress.getText().trim());
			ps.setString(6, (String) cbDept.getSelectedItem());
			ps.setString(7, (String) cbCourse.getSelectedItem());
			ps.setString(8, (String) cbBranch.getSelectedItem());
			ps.setString(9, tfPrevQual.getText().trim());
			ps.setString(10, tfPct.getText().trim());
			ps.setString(11, (String) cbPurpose.getSelectedItem());
			ps.setString(12, tfPersonMeet.getText().trim());
			ps.setString(13, tfDate.getText().trim());
			ps.setString(14, tfTime.getText().trim());

			ps.executeUpdate();

			if (filledSeats < totalSeats) {
				filledSeats++;
				lblFilled.setText(String.valueOf(filledSeats));
				lblRemaining.setText(String.valueOf(totalSeats - filledSeats));
			}

			JOptionPane.showMessageDialog(this,
					"Visitor registered successfully!\n\nName: " + name + "\nMobile: " + mobile, "Success",
					JOptionPane.INFORMATION_MESSAGE);
			onReset();

		} catch (java.sql.SQLException ex) {
			JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void onReset() {
		tfName.setText("");
		tfMobile.setText("");
		tfEmail.setText("");
		tfPrevQual.setText("");
		tfPct.setText("");
		tfPersonMeet.setText("");
		tfDate.setText(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
		tfTime.setText(new SimpleDateFormat("hh:mm a").format(new Date()));
		taAddress.setText("");
		cbGender.setSelectedIndex(0);
		cbDept.setSelectedIndex(0);
		cbCourse.setSelectedIndex(0);
		cbBranch.setSelectedIndex(0);
		cbPurpose.setSelectedIndex(0);
	}

	// ══════════════════════════════════════════════════════════════════════════
	// FLAT SCROLL BAR
	// ══════════════════════════════════════════════════════════════════════════
	static class FlatScrollBarUI extends BasicScrollBarUI {
		@Override
		protected void configureScrollBarColors() {
			thumbColor = new Color(0xB0C4DE);
			trackColor = new Color(0xF0F4F8);
		}

		@Override
		protected JButton createDecreaseButton(int o) {
			return zero();
		}

		@Override
		protected JButton createIncreaseButton(int o) {
			return zero();
		}

		private JButton zero() {
			JButton b = new JButton();
			b.setPreferredSize(new Dimension(0, 0));
			return b;
		}

		@Override
		protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(thumbColor);
			g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
			g2.dispose();
		}

		@Override
		protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
			g.setColor(trackColor);
			g.fillRect(r.x, r.y, r.width, r.height);
		}
	}

	// ══════════════════════════════════════════════════════════════════════════
	// GLOBAL DEFAULTS – fix combo/list colors before any component is created
	// ══════════════════════════════════════════════════════════════════════════
	private static void globalDefaults() {
		Font f = new Font(resolveFontFamily(), Font.PLAIN, 13);

		UIManager.put("ComboBox.background", new Color(0xF8FAFC));
		UIManager.put("ComboBox.foreground", new Color(0x374151));
		UIManager.put("ComboBox.selectionBackground", new Color(0xEFF6FF));
		UIManager.put("ComboBox.selectionForeground", new Color(0x2563EB));
		UIManager.put("ComboBox.font", f);
		UIManager.put("ComboBox.buttonBackground", new Color(0xF8FAFC));

		UIManager.put("List.background", Color.WHITE);
		UIManager.put("List.foreground", new Color(0x374151));
		UIManager.put("List.selectionBackground", new Color(0xEFF6FF));
		UIManager.put("List.selectionForeground", new Color(0x2563EB));
		UIManager.put("List.font", f);

		UIManager.put("PopupMenu.background", Color.WHITE);
		UIManager.put("PopupMenu.foreground", new Color(0x374151));
		UIManager.put("PopupMenuSeparator.background", new Color(0xE2E8F0));

		UIManager.put("Panel.background", new Color(0xF0F4F8));
		UIManager.put("ScrollPane.background", new Color(0xF0F4F8));
		UIManager.put("Viewport.background", new Color(0xF0F4F8));

		UIManager.put("TextField.font", f);
		UIManager.put("TextField.caretForeground", new Color(0x2563EB));
		UIManager.put("TextArea.font", f);
		UIManager.put("TextArea.caretForeground", new Color(0x2563EB));
	}

	// ══════════════════════════════════════════════════════════════════════════
	// MAIN
	// ══════════════════════════════════════════════════════════════════════════
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			try {
				// Cross-platform L&F gives full control over UIManager colors
				UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
			} catch (Exception ignored) {
			}
			globalDefaults();
			new ModernVisitorRegistration();
		});
	}
}