import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * StudentGUI.java
 *
 * Main GUI class for the Student Management System.
 * Built with Java Swing — clean, professional layout using BorderLayout,
 * GridBagLayout, and a custom colour palette.
 *
 * Responsibilities:
 *   - Build and display all UI components
 *   - Handle button events (ActionListener)
 *   - Delegate all DB work to StudentDAO
 */
public class StudentGUI extends JFrame {

    // ── Colour palette ───────────────────────────────────────────────────────
    private static final Color CLR_PRIMARY   = new Color(25,  118, 210);   // blue
    private static final Color CLR_ACCENT    = new Color(0,   150, 136);   // teal (update)
    private static final Color CLR_DANGER    = new Color(211, 47,  47);    // red  (delete)
    private static final Color CLR_DARK      = new Color(33,  33,  33);    // near-black
    private static final Color CLR_SURFACE   = new Color(245, 247, 250);   // light background
    private static final Color CLR_WHITE     = Color.WHITE;
    private static final Color CLR_TABLE_HDR = new Color(25,  118, 210);

    // ── Input fields ─────────────────────────────────────────────────────────
    private JTextField txtName;
    private JTextField txtRollNo;
    private JTextField txtCourse;
    private JTextField txtSearch;   // search by roll number

    // ── Buttons ──────────────────────────────────────────────────────────────
    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnView;
    private JButton btnSearch;
    private JButton btnClear;

    // ── Table ────────────────────────────────────────────────────────────────
    private JTable           table;
    private DefaultTableModel tableModel;

    // ── DAO (database layer) ─────────────────────────────────────────────────
    private final StudentDAO dao = new StudentDAO();

    // ────────────────────────────────────────────────────────────────────────
    //  Constructor
    // ────────────────────────────────────────────────────────────────────────

    public StudentGUI() {
        setTitle("Student Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(800, 540));
        setLocationRelativeTo(null);               // centre on screen
        getContentPane().setBackground(CLR_SURFACE);
        setLayout(new BorderLayout(10, 10));

        add(buildHeader(),    BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(),BorderLayout.CENTER);

        setVisible(true);

        // Load all students when the window opens
        loadAllStudents();
    }

    // ────────────────────────────────────────────────────────────────────────
    //  UI Builders
    // ────────────────────────────────────────────────────────────────────────

    /** Top header bar */
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CLR_PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Student Management System");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(CLR_WHITE);

        JLabel subtitle = new JLabel("JDBC + Swing - College Project");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(200, 225, 255));

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);
        header.add(text, BorderLayout.WEST);
        return header;
    }

    /** Left panel — form + buttons */
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CLR_WHITE);
        panel.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 0, 1, new Color(220, 220, 225)),
                new EmptyBorder(20, 20, 20, 20)
        ));
        panel.setPreferredSize(new Dimension(270, 0));

        // ── Section: Student Details ─────────────────────────────────────
        panel.add(sectionLabel("STUDENT DETAILS"));
        panel.add(Box.createVerticalStrut(10));

        txtName   = styledField("e.g. Rahul Sharma");
        txtRollNo = styledField("e.g. CS2024001");
        txtCourse = styledField("e.g. B.Tech CSE");

        panel.add(fieldBlock("Full Name",    txtName));
        panel.add(Box.createVerticalStrut(10));
        panel.add(fieldBlock("Roll Number",  txtRollNo));
        panel.add(Box.createVerticalStrut(10));
        panel.add(fieldBlock("Course",       txtCourse));
        panel.add(Box.createVerticalStrut(18));

        // ── CRUD buttons ─────────────────────────────────────────────────
        btnAdd    = actionButton("  Add Student",    CLR_PRIMARY);
        btnUpdate = actionButton("  Update Student", CLR_ACCENT);
        btnDelete = actionButton("  Delete Student", CLR_DANGER);
        btnView   = actionButton("  View All",       CLR_DARK);
        btnClear  = plainButton ("  Clear Fields");

        panel.add(btnAdd);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnUpdate);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnDelete);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnView);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnClear);
        panel.add(Box.createVerticalStrut(24));

        // ── Section: Search ───────────────────────────────────────────────
        panel.add(sectionLabel("SEARCH BY ROLL NO."));
        panel.add(Box.createVerticalStrut(10));
        txtSearch = styledField("Enter roll number…");
        btnSearch = actionButton("  Search", new Color(100, 60, 180));

        panel.add(fieldBlock("Roll Number", txtSearch));
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnSearch);

        // ── Wire up action listeners ──────────────────────────────────────
        btnAdd.addActionListener(e -> handleAdd());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnView.addActionListener(e -> loadAllStudents());
        btnClear.addActionListener(e -> clearFields());
        btnSearch.addActionListener(e -> handleSearch());

        return panel;
    }

    /** Right panel — JTable inside a scroll pane */
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CLR_SURFACE);
        panel.setBorder(new EmptyBorder(15, 10, 15, 15));

        // Table model — non-editable cells
        String[] columns = {"ID", "Name", "Roll Number", "Course"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(187, 222, 251));
        table.setSelectionForeground(CLR_DARK);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(CLR_WHITE);

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);

        // Header style
        JTableHeader header = table.getTableHeader();
        header.setBackground(CLR_TABLE_HDR);
        header.setForeground(CLR_WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setReorderingAllowed(false);

        // Click on a row → populate the form fields
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtName.setText(tableModel.getValueAt(row, 1).toString());
                    txtRollNo.setText(tableModel.getValueAt(row, 2).toString());
                    txtCourse.setText(tableModel.getValueAt(row, 3).toString());
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 225)));
        scroll.getViewport().setBackground(CLR_WHITE);

        // Row count label at the bottom
        JLabel info = new JLabel(" Click a row to load it into the form for editing.");
        info.setFont(new Font("SansSerif", Font.ITALIC, 11));
        info.setForeground(new Color(130, 130, 140));

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(info,   BorderLayout.SOUTH);
        return panel;
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Event Handlers
    // ────────────────────────────────────────────────────────────────────────

    /** ADD — validate → insert → refresh table */
    private void handleAdd() {
        if (!validateFields()) return;

        Student s = new Student(
                txtName.getText().trim(),
                txtRollNo.getText().trim(),
                txtCourse.getText().trim()
        );

        if (dao.addStudent(s)) {
            showSuccess("Student added successfully!");
            clearFields();
            loadAllStudents();
        } else {
            showError("Failed to add student. Roll number may already exist.");
        }
    }

    /** UPDATE — validate → update by roll number → refresh */
    private void handleUpdate() {
        if (!validateFields()) return;

        Student s = new Student(
                txtName.getText().trim(),
                txtRollNo.getText().trim(),
                txtCourse.getText().trim()
        );

        if (dao.updateStudent(s)) {
            showSuccess("Student updated successfully!");
            clearFields();
            loadAllStudents();
        } else {
            showError("No student found with Roll No: " + txtRollNo.getText().trim());
        }
    }

    /** DELETE — confirm → delete by roll number → refresh */
    private void handleDelete() {
        String rollNo = txtRollNo.getText().trim();
        if (rollNo.isEmpty()) {
            showError("Please enter a Roll Number to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete student with Roll No: " + rollNo + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deleteStudent(rollNo)) {
                showSuccess("Student deleted successfully!");
                clearFields();
                loadAllStudents();
            } else {
                showError("No student found with Roll No: " + rollNo);
            }
        }
    }

    /** SEARCH — find single student by roll number, show in table */
    private void handleSearch() {
        String rollNo = txtSearch.getText().trim();
        if (rollNo.isEmpty()) {
            showError("Please enter a Roll Number to search.");
            return;
        }

        Student s = dao.getStudentByRollNo(rollNo);
        tableModel.setRowCount(0); // clear table

        if (s != null) {
            tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getRollNo(), s.getCourse()});
            // Also populate the form for convenience
            txtName.setText(s.getName());
            txtRollNo.setText(s.getRollNo());
            txtCourse.setText(s.getCourse());
        } else {
            showError("No student found with Roll No: " + rollNo);
        }
        txtSearch.setText("");
    }

    /** Load every student from DB into the JTable */
    private void loadAllStudents() {
        tableModel.setRowCount(0); // clear existing rows
        List<Student> students = dao.getAllStudents();
        for (Student s : students) {
            tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getRollNo(), s.getCourse()});
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Helpers
    // ────────────────────────────────────────────────────────────────────────

    /** Validates that Name, Roll No, and Course fields are not empty. */
    private boolean validateFields() {
        if (txtName.getText().trim().isEmpty()
                || txtRollNo.getText().trim().isEmpty()
                || txtCourse.getText().trim().isEmpty()) {
            showError("Please fill in all fields (Name, Roll Number, Course).");
            return false;
        }
        return true;
    }

    /** Clears the three main input fields. */
    private void clearFields() {
        txtName.setText("");
        txtRollNo.setText("");
        txtCourse.setText("");
        txtName.requestFocus();
        table.clearSelection();
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ── Widget factory methods ────────────────────────────────────────────────

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(new Color(120, 130, 145));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    /** Creates a label + field pair as a small vertical block. */
    private JPanel fieldBlock(String label, JTextField field) {
        JPanel block = new JPanel();
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        block.setOpaque(false);
        block.setAlignmentX(LEFT_ALIGNMENT);
        block.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(CLR_DARK);
        lbl.setAlignmentX(LEFT_ALIGNMENT);

        field.setAlignmentX(LEFT_ALIGNMENT);
        block.add(lbl);
        block.add(Box.createVerticalStrut(3));
        block.add(field);
        return block;
    }

    /** Creates a styled JTextField with placeholder hint. */
    private JTextField styledField(String hint) {
        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(200, 205, 215), 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        // Lightweight placeholder simulation
        field.setForeground(new Color(160, 160, 170));
        field.setText(hint);
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (field.getText().equals(hint)) {
                    field.setText("");
                    field.setForeground(CLR_DARK);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setForeground(new Color(160, 160, 170));
                    field.setText(hint);
                }
            }
        });
        return field;
    }

    /** Creates a coloured action button (full-width). */
    private JButton actionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(CLR_WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        // Hover darkening
        Color hover = bg.darker();
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            @Override public void mouseExited (MouseEvent e) { btn.setBackground(bg);   }
        });
        return btn;
    }

    /** A subtle plain button (for Clear). */
    private JButton plainButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(230, 232, 236));
        btn.setForeground(new Color(80, 80, 90));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        return btn;
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Entry point
    // ────────────────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        // Use the system Look & Feel for native window decorations
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Always create Swing components on the Event Dispatch Thread
        SwingUtilities.invokeLater(StudentGUI::new);
    }
}
