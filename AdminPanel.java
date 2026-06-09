import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;

public class AdminPanel extends JDialog {
    private DefaultTableModel userModel;
    private DefaultTableModel capsuleModel;
    private JTable userTable;
    private JTable capsuleTable;
    private JLabel totalUsersLbl;
    private JLabel totalCapsulesLbl;

    public AdminPanel(Frame owner) {
        super(owner, "Digital Time Capsule - Admin Control Center", true);
        setSize(700, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        ThemeManager.Theme theme = ThemeManager.getCurrentTheme();
        getContentPane().setBackground(theme.bg);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(theme.panelBg);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("🛡️ ADMIN CONTROL PANEL");
        ThemeManager.styleLabel(title, true);
        headerPanel.add(title, BorderLayout.WEST);

        // Close button
        JButton btnClose = new JButton("Close Panel");
        ThemeManager.styleButton(btnClose);
        btnClose.addActionListener(e -> dispose());
        headerPanel.add(btnClose, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Center tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(theme.panelBg);
        tabbedPane.setForeground(theme.text);

        // Tab 1: Users
        JPanel usersTab = new JPanel(new BorderLayout());
        usersTab.setBackground(theme.bg);
        usersTab.setBorder(new EmptyBorder(10, 15, 10, 15));

        userModel = new DefaultTableModel(new String[]{"Username", "Email", "Verified", "Joined Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userModel);
        styleTable(userTable);
        JScrollPane scrollUsers = new JScrollPane(userTable);
        usersTab.add(scrollUsers, BorderLayout.CENTER);

        JPanel userActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        userActions.setOpaque(false);
        
        JButton btnDeleteUser = new JButton("❌ Delete Selected User");
        ThemeManager.styleButton(btnDeleteUser);
        btnDeleteUser.setBackground(new Color(192, 57, 43));
        btnDeleteUser.addActionListener(e -> deleteSelectedUser());
        userActions.add(btnDeleteUser);
        
        usersTab.add(userActions, BorderLayout.SOUTH);

        tabbedPane.addTab("👤 Registered Users", usersTab);

        // Tab 2: Capsules
        JPanel capsulesTab = new JPanel(new BorderLayout());
        capsulesTab.setBackground(theme.bg);
        capsulesTab.setBorder(new EmptyBorder(10, 15, 10, 15));

        capsuleModel = new DefaultTableModel(new String[]{"Title", "Owner", "Category", "Unlock Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        capsuleTable = new JTable(capsuleModel);
        styleTable(capsuleTable);
        JScrollPane scrollCapsules = new JScrollPane(capsuleTable);
        capsulesTab.add(scrollCapsules, BorderLayout.CENTER);

        JPanel capsuleActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        capsuleActions.setOpaque(false);
        
        JButton btnDeleteCapsule = new JButton("🗑️ Delete Selected Capsule");
        ThemeManager.styleButton(btnDeleteCapsule);
        btnDeleteCapsule.setBackground(new Color(192, 57, 43));
        btnDeleteCapsule.addActionListener(e -> deleteSelectedCapsule());
        capsuleActions.add(btnDeleteCapsule);
        
        capsulesTab.add(capsuleActions, BorderLayout.SOUTH);

        tabbedPane.addTab("📦 Time Capsules", capsulesTab);

        add(tabbedPane, BorderLayout.CENTER);

        // Footer Stats bar
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        footer.setBackground(theme.panelBg);
        
        totalUsersLbl = new JLabel("Total Users: 0");
        totalUsersLbl.setForeground(theme.accentSec);
        totalUsersLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        totalCapsulesLbl = new JLabel("Total Capsules: 0");
        totalCapsulesLbl.setForeground(theme.accent);
        totalCapsulesLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));

        footer.add(totalUsersLbl);
        footer.add(totalCapsulesLbl);
        add(footer, BorderLayout.SOUTH);

        loadData();
        setVisible(true);
    }

    private void styleTable(JTable table) {
        ThemeManager.Theme t = ThemeManager.getCurrentTheme();
        table.setBackground(t.panelBg);
        table.setForeground(t.text);
        table.setGridColor(t.accent.darker());
        table.setSelectionBackground(t.accent);
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(25);

        JTableHeader header = table.getTableHeader();
        header.setBackground(t.bg);
        header.setForeground(t.accent);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private void loadData() {
        userModel.setRowCount(0);
        capsuleModel.setRowCount(0);

        UserManager.loadUsers();
        CapsuleManager.loadCapsules();

        // Populate users
        for (User u : UserManager.users) {
            userModel.addRow(new Object[]{
                    u.username,
                    u.email,
                    u.isVerified ? "Yes" : "No",
                    u.joinedDate != null ? u.joinedDate.toString() : "N/A"
            });
        }

        // Populate capsules
        for (Capsule c : CapsuleManager.capsules) {
            capsuleModel.addRow(new Object[]{
                    c.title,
                    c.username,
                    c.category,
                    c.unlockDate
            });
        }

        totalUsersLbl.setText("Total Registered Users: " + UserManager.users.size());
        totalCapsulesLbl.setText("Total Time Capsules Sealed: " + CapsuleManager.capsules.size());
    }

    private void deleteSelectedUser() {
        int row = userTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String uname = (String) userModel.getValueAt(row, 0);
        if (uname.equalsIgnoreCase("admin")) {
            JOptionPane.showMessageDialog(this, "You cannot delete the primary admin account!", "Action Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int chk = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete user '" + uname + "'? This will wipe their profile.", "Wipe Account", JOptionPane.YES_NO_OPTION);
        if (chk == JOptionPane.YES_OPTION) {
            UserManager.deleteUser(uname);
            
            // Wiping user's capsules as well
            ArrayList<Capsule> list = CapsuleManager.getUserCapsules(uname);
            for (Capsule c : list) {
                CapsuleManager.deleteCapsule(c);
            }

            loadData();
            JOptionPane.showMessageDialog(this, "User '" + uname + "' and all their capsules have been deleted.");
        }
    }

    private void deleteSelectedCapsule() {
        int row = capsuleTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a capsule to delete.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String title = (String) capsuleModel.getValueAt(row, 0);
        String owner = (String) capsuleModel.getValueAt(row, 1);

        int chk = JOptionPane.showConfirmDialog(this, "Delete time capsule '" + title + "' owned by '" + owner + "'?", "Delete Capsule", JOptionPane.YES_NO_OPTION);
        if (chk == JOptionPane.YES_OPTION) {
            // Find match
            Capsule match = null;
            for (Capsule c : CapsuleManager.capsules) {
                if (c.title.equals(title) && c.username.equals(owner)) {
                    match = c;
                    break;
                }
            }
            if (match != null) {
                CapsuleManager.deleteCapsule(match);
                loadData();
                JOptionPane.showMessageDialog(this, "Time capsule '" + title + "' deleted successfully.");
            }
        }
    }
}
