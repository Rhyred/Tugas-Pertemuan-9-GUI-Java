package com.robi.app;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CrudPanel extends JPanel {
    private final DatabaseManager dbManager;

    // Connection components
    private final JTextField txtHost;
    private final JTextField txtPort;
    private final JTextField txtDatabase;
    private final JTextField txtUser;
    private final JPasswordField txtPassword;
    private final JButton btnConnect;
    private final JButton btnDisconnect;
    private final JLabel lblStatus;

    // Student Form components
    private final JTextField txtNrp;
    private final JTextField txtNama;
    private final JTextField txtJurusan;
    private final JTextField txtEmail;
    private final JLabel lblSelectedId;

    // Action buttons
    private final JButton btnInsert;
    private final JButton btnUpdate;
    private final JButton btnDelete;
    private final JButton btnClear;

    // Table & Search
    private final JTextField txtSearch;
    private final JTable table;
    private final DefaultTableModel tableModel;

    // Status Log Bar
    private final JLabel lblLog;

    private int selectedStudentId = -1;

    public CrudPanel() {
        this.dbManager = new DatabaseManager();

        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Create main Split Pane: Left for connection & form, Right for data table
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setBackground(Theme.BG_DARK);
        splitPane.setBorder(null);
        splitPane.setDividerLocation(300);
        splitPane.setDividerSize(6);
        splitPane.setResizeWeight(0.35);
        splitPane.setContinuousLayout(true);

        // Left Container
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(Theme.BG_DARK);

        // 1. Connection Panel
        JPanel connPanel = new JPanel(new GridBagLayout());
        connPanel.setBackground(Theme.BG_PANEL);
        connPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BG_CARD, 1, true),
                "Database Connection",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                Theme.FONT_HEADER,
                Theme.ACCENT
            ),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        // Host
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        JLabel lblHost = new JLabel("Host:");
        Theme.styleLabel(lblHost, Theme.TEXT_MUTED, Theme.FONT_BODY);
        connPanel.add(lblHost, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtHost = new JTextField("localhost");
        Theme.styleTextField(txtHost);
        connPanel.add(txtHost, gbc);

        // Port
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        JLabel lblPort = new JLabel("Port:");
        Theme.styleLabel(lblPort, Theme.TEXT_MUTED, Theme.FONT_BODY);
        connPanel.add(lblPort, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtPort = new JTextField("5432");
        Theme.styleTextField(txtPort);
        connPanel.add(txtPort, gbc);

        // Database
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        JLabel lblDb = new JLabel("Database:");
        Theme.styleLabel(lblDb, Theme.TEXT_MUTED, Theme.FONT_BODY);
        connPanel.add(lblDb, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtDatabase = new JTextField("postgres");
        Theme.styleTextField(txtDatabase);
        connPanel.add(txtDatabase, gbc);

        // User
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        JLabel lblUser = new JLabel("Username:");
        Theme.styleLabel(lblUser, Theme.TEXT_MUTED, Theme.FONT_BODY);
        connPanel.add(lblUser, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtUser = new JTextField("postgres");
        Theme.styleTextField(txtUser);
        connPanel.add(txtUser, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.3;
        JLabel lblPass = new JLabel("Password:");
        Theme.styleLabel(lblPass, Theme.TEXT_MUTED, Theme.FONT_BODY);
        connPanel.add(lblPass, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        txtPassword = new JPasswordField();
        Theme.stylePasswordField(txtPassword);
        connPanel.add(txtPassword, gbc);

        // Connection Buttons and Status
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.insets = new Insets(10, 4, 4, 4);
        JPanel connBtnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        connBtnPanel.setBackground(Theme.BG_PANEL);

        btnConnect = new Theme.RoundedButton("Connect", Theme.SUCCESS, Theme.BG_DARK, 8);
        btnDisconnect = new Theme.RoundedButton("Disconnect", Theme.DANGER, Theme.BG_DARK, 8);
        btnDisconnect.setEnabled(false);

        connBtnPanel.add(btnConnect);
        connBtnPanel.add(btnDisconnect);
        connPanel.add(connBtnPanel, gbc);

        gbc.gridy = 6; gbc.insets = new Insets(4, 4, 4, 4);
        lblStatus = new JLabel("Status: Disconnected", SwingConstants.CENTER);
        Theme.styleLabel(lblStatus, Theme.DANGER, Theme.FONT_HEADER);
        connPanel.add(lblStatus, gbc);

        // 2. Student Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Theme.BG_PANEL);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.BG_CARD, 1, true),
                "Mahasiswa Data Form",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                Theme.FONT_HEADER,
                Theme.ACCENT
            ),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        // Form Fields
        GridBagConstraints gbcForm = new GridBagConstraints();
        gbcForm.fill = GridBagConstraints.HORIZONTAL;
        gbcForm.insets = new Insets(5, 4, 5, 4);

        // ID Label (Read-only status)
        gbcForm.gridx = 0; gbcForm.gridy = 0; gbcForm.weightx = 0.3;
        JLabel lblIdText = new JLabel("Selected ID:");
        Theme.styleLabel(lblIdText, Theme.TEXT_MUTED, Theme.FONT_BODY);
        formPanel.add(lblIdText, gbcForm);

        gbcForm.gridx = 1; gbcForm.weightx = 0.7;
        lblSelectedId = new JLabel("None (New Entry)");
        Theme.styleLabel(lblSelectedId, Theme.TEXT_PRIMARY, Theme.FONT_HEADER);
        formPanel.add(lblSelectedId, gbcForm);

        // NRP
        gbcForm.gridx = 0; gbcForm.gridy = 1; gbcForm.weightx = 0.3;
        JLabel lblNrp = new JLabel("NRP:");
        Theme.styleLabel(lblNrp, Theme.TEXT_MUTED, Theme.FONT_BODY);
        formPanel.add(lblNrp, gbcForm);

        gbcForm.gridx = 1; gbcForm.weightx = 0.7;
        txtNrp = new JTextField();
        Theme.styleTextField(txtNrp);
        formPanel.add(txtNrp, gbcForm);

        // Nama
        gbcForm.gridx = 0; gbcForm.gridy = 2; gbcForm.weightx = 0.3;
        JLabel lblNama = new JLabel("Nama:");
        Theme.styleLabel(lblNama, Theme.TEXT_MUTED, Theme.FONT_BODY);
        formPanel.add(lblNama, gbcForm);

        gbcForm.gridx = 1; gbcForm.weightx = 0.7;
        txtNama = new JTextField();
        Theme.styleTextField(txtNama);
        formPanel.add(txtNama, gbcForm);

        // Jurusan
        gbcForm.gridx = 0; gbcForm.gridy = 3; gbcForm.weightx = 0.3;
        JLabel lblJurusan = new JLabel("Jurusan:");
        Theme.styleLabel(lblJurusan, Theme.TEXT_MUTED, Theme.FONT_BODY);
        formPanel.add(lblJurusan, gbcForm);

        gbcForm.gridx = 1; gbcForm.weightx = 0.7;
        txtJurusan = new JTextField();
        Theme.styleTextField(txtJurusan);
        formPanel.add(txtJurusan, gbcForm);

        // Email
        gbcForm.gridx = 0; gbcForm.gridy = 4; gbcForm.weightx = 0.3;
        JLabel lblEmail = new JLabel("Email:");
        Theme.styleLabel(lblEmail, Theme.TEXT_MUTED, Theme.FONT_BODY);
        formPanel.add(lblEmail, gbcForm);

        gbcForm.gridx = 1; gbcForm.weightx = 0.7;
        txtEmail = new JTextField();
        Theme.styleTextField(txtEmail);
        formPanel.add(txtEmail, gbcForm);

        // Form Buttons
        gbcForm.gridx = 0; gbcForm.gridy = 5; gbcForm.gridwidth = 2; gbcForm.insets = new Insets(12, 4, 4, 4);
        JPanel formBtnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        formBtnPanel.setBackground(Theme.BG_PANEL);

        btnInsert = new Theme.RoundedButton("Insert", Theme.ACCENT, Theme.BG_DARK, 8);
        btnUpdate = new Theme.RoundedButton("Update", Theme.OPERATOR, Theme.BG_DARK, 8);
        btnDelete = new Theme.RoundedButton("Delete", Theme.DANGER, Theme.BG_DARK, 8);
        btnClear = new Theme.RoundedButton("Clear", Theme.BG_CARD, Theme.TEXT_PRIMARY, 8);

        formBtnPanel.add(btnInsert);
        formBtnPanel.add(btnUpdate);
        formBtnPanel.add(btnDelete);
        formBtnPanel.add(btnClear);
        formPanel.add(formBtnPanel, gbcForm);

        // Assemble Left Pane
        leftPanel.add(connPanel);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(formPanel);

        JScrollPane leftScrollPane = new JScrollPane(leftPanel);
        leftScrollPane.setBorder(null);
        leftScrollPane.setBackground(Theme.BG_DARK);
        leftScrollPane.getViewport().setBackground(Theme.BG_DARK);
        leftScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        leftScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        splitPane.setLeftComponent(leftScrollPane);

        // Right Panel (Table view and Search bar)
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(Theme.BG_DARK);

        // Search Bar container
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(Theme.BG_PANEL);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BG_CARD, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel lblSearch = new JLabel("Search:");
        Theme.styleLabel(lblSearch, Theme.TEXT_PRIMARY, Theme.FONT_HEADER);
        searchPanel.add(lblSearch, BorderLayout.WEST);

        txtSearch = new JTextField();
        Theme.styleTextField(txtSearch);
        txtSearch.putClientProperty("JTextField.placeholderText", "Search by NRP, Name, or Jurusan...");
        searchPanel.add(txtSearch, BorderLayout.CENTER);

        JButton btnSearchClear = new Theme.RoundedButton("Reset Search", Theme.BG_CARD, Theme.TEXT_PRIMARY, 6);
        searchPanel.add(btnSearchClear, BorderLayout.EAST);

        rightPanel.add(searchPanel, BorderLayout.NORTH);

        // Table initialization
        String[] columnNames = {"ID", "NRP", "Nama", "Jurusan", "Email"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only cells
            }
        };

        table = new JTable(tableModel);
        table.setBackground(Theme.BG_PANEL);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setFont(Theme.FONT_BODY);
        table.setRowHeight(28);
        table.setGridColor(Theme.BG_CARD);
        table.setSelectionBackground(Theme.ACCENT);
        table.setSelectionForeground(Theme.BG_DARK);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        // Header Styling
        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setBackground(Theme.BG_CARD);
        tableHeader.setForeground(Theme.ACCENT);
        tableHeader.setFont(Theme.FONT_HEADER);
        tableHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BG_DARK));
        tableHeader.setReorderingAllowed(false);

        // Column Alignment Renderers
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(Theme.BG_DARK);
        scrollPane.getViewport().setBackground(Theme.BG_PANEL);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BG_CARD, 1, true));
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        splitPane.setRightComponent(rightPanel);
        add(splitPane, BorderLayout.CENTER);

        // Status log bar at the bottom
        lblLog = new JLabel("System ready. Connect to PostgreSQL to perform database actions.");
        Theme.styleLabel(lblLog, Theme.TEXT_MUTED, Theme.FONT_BODY);
        lblLog.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BG_CARD),
            BorderFactory.createEmptyBorder(6, 4, 4, 4)
        ));
        add(lblLog, BorderLayout.SOUTH);

        // Initialize state (all fields/buttons disabled until connected)
        toggleFormInput(false);

        // ---- Event Handlers ----

        // 1. Connection events
        btnConnect.addActionListener(e -> connectToDb());
        btnDisconnect.addActionListener(e -> disconnectDb());

        // 2. CRUD events
        btnInsert.addActionListener(e -> insertStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearFormFields());

        // 3. Row Selection events
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelectedRow();
            }
        });

        // 4. Search Filter events (dynamic filter on type)
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filterData(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filterData(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filterData(); }

            private void filterData() {
                if (dbManager.isConnected()) {
                    refreshTable();
                }
            }
        });

        btnSearchClear.addActionListener(e -> {
            txtSearch.setText("");
            if (dbManager.isConnected()) {
                refreshTable();
            }
        });
    }

    /**
     * Toggles enabling of editing fields based on connection state.
     */
    private void toggleFormInput(boolean enabled) {
        txtNrp.setEnabled(enabled);
        txtNama.setEnabled(enabled);
        txtJurusan.setEnabled(enabled);
        txtEmail.setEnabled(enabled);

        btnInsert.setEnabled(enabled);
        btnUpdate.setEnabled(enabled);
        btnDelete.setEnabled(enabled);
        btnClear.setEnabled(enabled);
        txtSearch.setEnabled(enabled);
        table.setEnabled(enabled);

        if (!enabled) {
            clearFormFields();
        }
    }

    /**
     * Connects to PostgreSQL using input values.
     */
    private void connectToDb() {
        String host = txtHost.getText().trim();
        String portStr = txtPort.getText().trim();
        String dbName = txtDatabase.getText().trim();
        String user = txtUser.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (host.isEmpty() || portStr.isEmpty() || dbName.isEmpty() || user.isEmpty()) {
            logError("Connection properties cannot be blank.");
            JOptionPane.showMessageDialog(this, "All connection fields except password are required.", "Connection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portStr);
        } catch (NumberFormatException e) {
            logError("Invalid port number.");
            JOptionPane.showMessageDialog(this, "Port must be a valid integer.", "Connection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        lblLog.setText("Connecting to Database...");
        
        // Execute background thread to avoid locking GUI
        new Thread(() -> {
            try {
                dbManager.connect(host, port, dbName, user, pass);
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Connected");
                    lblStatus.setForeground(Theme.SUCCESS);
                    logSuccess("Connected to Database: " + dbName);
                    
                    btnConnect.setEnabled(false);
                    btnDisconnect.setEnabled(false); // Enable disconnect
                    btnDisconnect.setEnabled(true);
                    txtHost.setEnabled(false);
                    txtPort.setEnabled(false);
                    txtDatabase.setEnabled(false);
                    txtUser.setEnabled(false);
                    txtPassword.setEnabled(false);

                    toggleFormInput(true);
                    refreshTable();
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    logError("Connection failed: " + ex.getMessage());
                    JOptionPane.showMessageDialog(this, "Connection Failed:\n" + ex.getMessage(), "Database Connection Failure", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    /**
     * Disconnects from database.
     */
    private void disconnectDb() {
        dbManager.disconnect();
        lblStatus.setText("Status: Disconnected");
        lblStatus.setForeground(Theme.DANGER);
        logInfo("Disconnected from database.");

        btnConnect.setEnabled(true);
        btnDisconnect.setEnabled(false);
        txtHost.setEnabled(true);
        txtPort.setEnabled(true);
        txtDatabase.setEnabled(true);
        txtUser.setEnabled(true);
        txtPassword.setEnabled(true);

        toggleFormInput(false);
        tableModel.setRowCount(0);
    }

    /**
     * Fetches current data from DB and loads it into JTable.
     */
    private void refreshTable() {
        if (!dbManager.isConnected()) return;

        String search = txtSearch.getText().trim();
        new Thread(() -> {
            try {
                List<DatabaseManager.Mahasiswa> list = dbManager.getAll(search);
                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);
                    for (DatabaseManager.Mahasiswa m : list) {
                        tableModel.addRow(new Object[]{
                            m.id(), m.nrp(), m.nama(), m.jurusan(), m.email()
                        });
                    }
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> logError("Failed to fetch data: " + ex.getMessage()));
            }
        }).start();
    }

    /**
     * Inserts form values as a new record in DB.
     */
    private void insertStudent() {
        String nrp = txtNrp.getText().trim();
        String nama = txtNama.getText().trim();
        String jurusan = txtJurusan.getText().trim();
        String email = txtEmail.getText().trim();

        if (nrp.isEmpty() || nama.isEmpty() || jurusan.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All student form fields are required.", "Validation Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new Thread(() -> {
            try {
                dbManager.insert(nrp, nama, jurusan, email);
                SwingUtilities.invokeLater(() -> {
                    logSuccess("Student record added successfully!");
                    clearFormFields();
                    refreshTable();
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    if (ex.getSQLState().equals("23505")) { // unique_violation
                        JOptionPane.showMessageDialog(this, "NRP '" + nrp + "' already exists in database.", "Duplicate Error", JOptionPane.ERROR_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Database Insert Error:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                    logError("Insert failed: " + ex.getMessage());
                });
            }
        }).start();
    }

    /**
     * Updates the selected student record in DB.
     */
    private void updateStudent() {
        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nrp = txtNrp.getText().trim();
        String nama = txtNama.getText().trim();
        String jurusan = txtJurusan.getText().trim();
        String email = txtEmail.getText().trim();

        if (nrp.isEmpty() || nama.isEmpty() || jurusan.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All student fields must be filled to update.", "Validation Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new Thread(() -> {
            try {
                dbManager.update(selectedStudentId, nrp, nama, jurusan, email);
                SwingUtilities.invokeLater(() -> {
                    logSuccess("Student record ID " + selectedStudentId + " updated!");
                    clearFormFields();
                    refreshTable();
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Database Update Error:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    logError("Update failed: " + ex.getMessage());
                });
            }
        }).start();
    }

    /**
     * Deletes the selected student record.
     */
    private void deleteStudent() {
        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete student with NRP: " + txtNrp.getText() + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                try {
                    dbManager.delete(selectedStudentId);
                    SwingUtilities.invokeLater(() -> {
                        logSuccess("Student record deleted successfully!");
                        clearFormFields();
                        refreshTable();
                    });
                } catch (SQLException ex) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Database Delete Error:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        logError("Delete failed: " + ex.getMessage());
                    });
                }
            }).start();
        }
    }

    /**
     * Clears all fields and resets selected ID state.
     */
    private void clearFormFields() {
        txtNrp.setText("");
        txtNama.setText("");
        txtJurusan.setText("");
        txtEmail.setText("");
        lblSelectedId.setText("None (New Entry)");
        selectedStudentId = -1;
        table.clearSelection();
    }

    /**
     * Populate left fields from selected row in JTable.
     */
    private void populateFormFromSelectedRow() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            selectedStudentId = (int) table.getValueAt(selectedRow, 0);
            lblSelectedId.setText(String.valueOf(selectedStudentId));
            txtNrp.setText((String) table.getValueAt(selectedRow, 1));
            txtNama.setText((String) table.getValueAt(selectedRow, 2));
            txtJurusan.setText((String) table.getValueAt(selectedRow, 3));
            txtEmail.setText((String) table.getValueAt(selectedRow, 4));
            logInfo("Editing student ID: " + selectedStudentId);
        }
    }

    // Logger helpers
    private void logSuccess(String msg) {
        lblLog.setText("Success: " + msg);
        lblLog.setForeground(Theme.SUCCESS);
    }

    private void logError(String msg) {
        lblLog.setText("Error: " + msg);
        lblLog.setForeground(Theme.DANGER);
    }

    private void logInfo(String msg) {
        lblLog.setText("Info: " + msg);
        lblLog.setForeground(Theme.TEXT_MUTED);
    }
}
