import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
/**
 *
 * @author Connor (Admin)
 */
public class MainFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainFrame.class.getName());
    private ManagerManager managerManager = new ManagerManager();
    private StaffManager staffManager = new StaffManager();
    private TenantManager tenantManager = new TenantManager();
    private PropertyManager propertyManager = new PropertyManager();
    private LeaseManager leaseManager = new LeaseManager();
    private CustomerFeedbackManager feedbackManager = new CustomerFeedbackManager();
    private MaintenanceRequestManager requestManager = new MaintenanceRequestManager();
    private javax.swing.table.DefaultTableModel managerTableModel;
    private javax.swing.table.DefaultTableModel staffTableModel;
    private javax.swing.table.DefaultTableModel propertyTableModel;
    private javax.swing.table.DefaultTableModel tenantTableModel;
    private javax.swing.table.DefaultTableModel leaseTableModel;
    private javax.swing.table.DefaultTableModel requestTableModel;
    private java.util.HashMap<Lease, Manager> leaseManagers = new java.util.HashMap<>();
    private ArrayList<Property> tenantPropertyChoices = new ArrayList<>();
    private ArrayList<Tenant> leaseTenantChoices = new ArrayList<>();
    private ArrayList<Property> leasePropertyChoices = new ArrayList<>();
 
    private Manager loggedManager;
    private Staff loggedStaff;
    private Tenant loggedTenant;
 
    /**
     * Constructor method - Creates new form MainFrame
     */
    public MainFrame() {
        loadAllData();
        initComponents();
        setupManagerTable();
        setupManagementCards();
        EditNameBTN.setVisible(false);
        EditPhoneBTN.setVisible(false);
        EditRoleBTN.setVisible(false);
        jLabel37.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel38.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel39.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel40.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel41.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel46.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel47.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel48.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel49.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel50.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel51.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel52.setBackground(new java.awt.Color(255, 255, 255, 200));
        jLabel53.setBackground(new java.awt.Color(255, 255, 255, 200));
        managerLabel.setBackground(new java.awt.Color(255, 255, 255, 200));
        staffLabel.setBackground(new java.awt.Color(255, 255, 255, 200));
        tenantLabel.setBackground(new java.awt.Color(255, 255, 255, 200));
        wireTenantButtons();
        setLocationRelativeTo(null);
        showCard("home");
    }
    
    
    private void showCard(String name) {
        ((java.awt.CardLayout) cardPanel.getLayout()).show(cardPanel, name);
    }
 
    private void loadAllData() {
        new File("data").mkdirs();
 
        for (String[] file : readRows("data/managers.csv")) {
            if (file.length >= 4) {
                managerManager.addManager(new Manager(Integer.parseInt(file[0].trim()), file[1], file[2], file[3]));
            }
        }
        if (managerManager.getManagers().isEmpty()) {
            managerManager.addManager(new Manager(1001, "Admin", "555-572-5757", "admin@propertymanager.sys"));
            saveManagers();
        }
 
        for (String[] file : readRows("data/staff.csv")) {
            if (file.length >= 5) {
                Manager supervisor = findManager(Integer.parseInt(file[4].trim()));
                if (supervisor == null) supervisor = managerManager.getManager(0);
                Staff s = new Staff(file[3], supervisor, Integer.parseInt(file[0].trim()), file[1], file[2]);
                staffManager.addStaff(s);
                supervisor.addStaff(s);
            }
        }
        if (staffManager.getAllStaff().isEmpty()) {
            Manager supervisor = managerManager.getManager(0);
            Staff staff = new Staff("Maintenance", supervisor, 2001, "Adam", "555-773-5068");
            staffManager.addStaff(staff);
            supervisor.addStaff(staff);
            saveStaff();
        }
 
        for (String[] file : readRows("data/tenants.csv")) {
            if (file.length >= 4) {
                tenantManager.addTenant(new Tenant(Integer.parseInt(file[0].trim()), file[1], file[2], file[3]));
            }
        }
        if (tenantManager.getTenants().isEmpty()) {
            tenantManager.addTenant(new Tenant(3001, "Eve", "555-988-3020", "eve@something.sys"));
            saveTenants();
        }
 
        for (String[] row : readRows("data/properties.csv")) {
            if (row.length >= 6) {
                propertyManager.addProperty(new Property(row[1], Float.parseFloat(row[2].trim()), false, null,
                        Integer.parseInt(row[4].trim()), Integer.parseInt(row[5].trim())));
            }
        }
 
        // link each tenant to their property (PropertyID column in tenants.csv)
        for (String[] row : readRows("data/tenants.csv")) {
            if (row.length >= 5 && !row[4].trim().isEmpty()) {
                Tenant t = tenantManager.findTenant(Integer.parseInt(row[0].trim()));
                Property p = findProperty(Integer.parseInt(row[4].trim()));
                if (t != null && p != null) p.setTenant(t);
            }
        }
        for (String[] row : readRows("data/leases.csv")) {
            if (row.length >= 7) {
                Manager m = findManager(Integer.parseInt(row[1].trim()));
                if (m == null) m = managerManager.getManager(0);
                Tenant t = tenantManager.findTenant(Integer.parseInt(row[2].trim()));
                Property p = findProperty(Integer.parseInt(row[3].trim()));
                if (t == null || p == null) continue;
                Lease lease = new Lease(m, t, row[4], p, Integer.parseInt(row[5].trim()));
                lease.setSecurityDeposit(Integer.parseInt(row[6].trim()));
                leaseManager.addLease(lease);
                leaseManagers.put(lease, m);
                t.setLease(lease);
                p.setTenant(t);
            }
        }
        for (String[] row : readRows("data/rent_records.csv")) {
    if (row.length >= 5) {
        Tenant t = tenantManager.findTenant(Integer.parseInt(row[1].trim()));
        if (t != null && t.getProperty() != null) {
            t.getProperty().setRentRecord(new Rent(Float.parseFloat(row[2].trim()),
                    Float.parseFloat(row[3].trim()), row[4], t));
        }
    }
}
        for (String[] row : readRows("data/feedback.csv")) {
            if (row.length >= 4) {
                feedbackManager.addFeedback(new CustomerFeedback(Integer.parseInt(row[1].trim()),
                        Integer.parseInt(row[2].trim()), row[3]));
            }
        }
 
        for (String[] row : readRows("data/maintenance_requests.csv")) {
            if (row.length >= 6) {
                Property p = findProperty(Integer.parseInt(row[1].trim()));
                if (p == null) continue;
                MaintenanceRequest req = new MaintenanceRequest(p, row[2], row[3], row[4]);
                if (!row[5].trim().isEmpty()) req.setAssignedStaff(findStaff(Integer.parseInt(row[5].trim())));
                requestManager.addRequeset(req);
                if (p.getTenant() != null) p.getTenant().getRequest().add(req);
            }
        }
    }
 
    private void saveManagers() {
        ArrayList<String> rows = new ArrayList<>();
        for (Manager manager : managerManager.getManagers()) {
            rows.add(manager.getID() + "," + manager.getName() + "," + manager.getPhone() + "," + manager.getEmail());
        }
        writeRows("data/managers.csv", "ID,Name,Phone,Email", rows);
    }
 
    private void saveStaff() {
        ArrayList<String> rows = new ArrayList<>();
        for (Staff staff : staffManager.getAllStaff()) {
            int supervisorID = (staff.getSupervisor() == null) ? 0 : staff.getSupervisor().getID();
            rows.add(staff.getID() + "," + staff.getName() + "," + staff.getPhone() + "," + staff.getRole() + "," + supervisorID);
        }
        writeRows("data/staff.csv", "ID,Name,Phone,Role,SupervisorID", rows);
    }
 
    private void saveTenants() {
        List<String> rows = new ArrayList<>();
        for (Tenant tenant : tenantManager.getTenants()) {
            String propId = (tenant.getProperty() == null) ? "" : String.valueOf(propertyId(tenant.getProperty()));
            String leaseIdText = (tenant.getLease() == null) ? "" : String.valueOf(leaseId(tenant.getLease()));
            rows.add(tenant.getID() + "," + tenant.getName() + "," + tenant.getPhone() + "," + tenant.getEmail()
                    + "," + propId + "," + leaseIdText);
        }
        writeRows("data/tenants.csv", "ID,Name,Phone,Email,PropertyID,LeaseID", rows);
    }
 
    private Manager findManager(int id) {
        for (Manager manager : managerManager.getManagers()) {
            if (manager.getID() == id) return manager;
        }
        return null;
    }
 
    private List<String[]> readRows(String path) {
        List<String[]> rows = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) return rows;
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line = in.readLine(); // skip header
            while ((line = in.readLine()) != null) {
                if (!line.trim().isEmpty()) rows.add(line.split(",", -1));
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not read " + path + ": " + e.getMessage());
        }
        return rows;
    }
 
    private void writeRows(String path, String header, List<String> rows) {
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            out.println(header);
            for (String row : rows) out.println(row);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save " + path + ": " + e.getMessage());
        }
    }
 
    // ===== Tenant options: View Property, Leave Feedback, Submit Maintenance Request =====
 
    private void wireTenantButtons() {
    btnViewProperty.addActionListener(e -> viewMyProperty());
    btnLeaveFeedback.addActionListener(e -> leaveFeedback());
    btnSubmitMxReq.addActionListener(e -> submitMaintenanceRequest());
    btnTenViewMxReq.addActionListener(e -> viewMyRequests());
    btnViewLease.addActionListener(e -> viewMyLease());
    btnPayRent.addActionListener(e -> payRent());
    btnTenViewInfo.addActionListener(e -> viewMyInfo());
    btnTenUpdateInfo.addActionListener(e -> updateMyInfo());
}
 
    private Property findProperty(int id) {
        int index = id - 1;
        if (index < 0 || index >= propertyManager.getProperties().size()) return null;
        return propertyManager.getProperties().get(index);
    }
 
    private int propertyId(Property p) {
        return propertyManager.getProperties().indexOf(p) + 1;
    }
 
    private Staff findStaff(int id) {
        for (Staff s : staffManager.getAllStaff()) {
            if (s.getID() == id) return s;
        }
        return null;
    }
 
    private String clean(String text) {
        return text.replace(",", ";").replace("\n", " ").replace("\r", " ");
    }
 
    private void saveFeedback() {
        List<String> rows = new ArrayList<>();
        int id = 1;
        for (CustomerFeedback f : feedbackManager.getAllFeedback()) {
            rows.add(id + "," + f.getTenantID() + "," + f.getRating() + "," + clean(f.getFeedback()));
            id++;
        }
        writeRows("data/feedback.csv", "FeedbackID,TenantID,Rating,Comments", rows);
    }
 
    private void saveRequests() {
        List<String> rows = new ArrayList<>();
        int id = 1;
        for (MaintenanceRequest r : requestManager.getAllRequests()) {
            String staffId = (r.getAssignedStaff() == null) ? "" : String.valueOf(r.getAssignedStaff().getID());
            rows.add(id + "," + propertyId(r.getAddress()) + "," + clean(r.getDateOfRequest()) + ","
                    + clean(r.getStatus()) + "," + clean(r.getIssue()) + "," + staffId);
            id++;
        }
        writeRows("data/maintenance_requests.csv", "RequestID,PropertyID,Date,Status,Issue,AssignedStaffID", rows);
    }
 
    private void viewMyProperty() {
        if (loggedTenant == null) return;
        Property p = loggedTenant.getProperty();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No property on file.");
            return;
        }
        String text = "Address: " + p.getAddress() + "\n"
                + "Size: " + p.getNumBed() + " bed / " + p.getNumBath() + " bath\n"
                + "Rent: $" + p.getRent() + "\n"
                + "Occupied: " + (p.getOccupiedStatus() ? "Yes" : "No");
        JOptionPane.showMessageDialog(this, text, "My Property", JOptionPane.PLAIN_MESSAGE);
    }
 
    private void leaveFeedback() {
        if (loggedTenant == null) return;
        String[] ratings = {"1", "2", "3", "4", "5"};
        Object choice = JOptionPane.showInputDialog(this, "Rating (1-5):", "Leave Feedback",
                JOptionPane.QUESTION_MESSAGE, null, ratings, ratings[4]);
        if (choice == null) return;
        int rating = Integer.parseInt((String) choice);
        String comments = JOptionPane.showInputDialog(this, "Comments:");
        if (comments == null) return;
        feedbackManager.addFeedback(new CustomerFeedback(loggedTenant.getID(), rating, comments.trim()));
        saveFeedback();
        JOptionPane.showMessageDialog(this, "Thanks for the feedback!");
    }
 
    private void submitMaintenanceRequest() {
        if (loggedTenant == null) return;
        if (loggedTenant.getProperty() == null) {
            JOptionPane.showMessageDialog(this, "You aren't assigned to a property, so a request can't be submitted.");
            return;
        }
        String issue = JOptionPane.showInputDialog(this, "Describe the issue:");
        if (issue == null) return;
        issue = issue.trim();
        if (issue.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No issue entered.");
            return;
        }
        String date = java.time.LocalDate.now().toString();
        MaintenanceRequest request = loggedTenant.submitRequest(date, issue);
        if (request != null) {
            requestManager.addRequeset(request);
            saveRequests();
            JOptionPane.showMessageDialog(this, "Maintenance request submitted.");
        }
    }
 
    private <T extends User> T pickUser(String role, List<T> users) {
        if (users.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No " + role.toLowerCase() + " users in the system.");
            return null;
        }
        String[] labels = new String[users.size()];
        for (int i = 0; i < users.size(); i++) {
            labels[i] = users.get(i).getID() + " - " + users.get(i).getName();
        }
        Object choice = JOptionPane.showInputDialog(this, "Select a user:", role + " Login",
                JOptionPane.QUESTION_MESSAGE, null, labels, labels[0]);
        if (choice == null) return null;
        for (int i = 0; i < labels.length; i++) {
            if (labels[i].equals(choice)) return users.get(i);
        }
        return null;
    }
    
    /**
     * Sets up initialization of the table in the Manager Management pane
     */
    private void setupManagerTable() {
        managerTableModel = new javax.swing.table.DefaultTableModel(
                new Object[] {"ID", "Name", "Phone", "Email"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // changes go through the text fields, not the table
            }
        };
        tblManagers.setModel(managerTableModel);
        tblManagers.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblManagers.setAutoCreateRowSorter(true); // click a column header to sort
        tblManagers.setRowHeight(26);
        tblManagers.setFillsViewportHeight(true);
        tblManagers.getTableHeader().setReorderingAllowed(false);
        tblManagers.getTableHeader().setFont(
                tblManagers.getTableHeader().getFont().deriveFont(java.awt.Font.BOLD));
        tblManagers.getColumnModel().getColumn(0).setMaxWidth(80);
    }
    
    // ==== Staff Options: View/Update Maintenace Req, View/Update Personal Info ====
 
    private void loadMaintenanceReqTXT(ArrayList<MaintenanceRequest> requests){
        String text = "" ;
        for(MaintenanceRequest req : requests){
            text += "Property: " + req.getAddress().getAddress() +"\n";
            text += "Date of Request: " + req.getDateOfRequest()+"\n";
            text += "Status: " + req.getStatus()+ "\n";
            text += "Issue: " + req.getIssue() + "\n";
            text += "-------------------------------------\n";
        }
        MaintenanceReqTXT.setText(text);      
    }

    private javax.swing.table.DefaultTableModel readOnlyModel(String... columns) {
        return new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
    
    private void styleTable(javax.swing.JTable table, javax.swing.table.DefaultTableModel model) {
        table.setModel(model);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(java.awt.Font.BOLD));
        table.getColumnModel().getColumn(0).setMaxWidth(80);
    }
    
    private int selectedId(javax.swing.JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) return -1;
        return (Integer) table.getModel().getValueAt(table.convertRowIndexToModel(row), 0);
    }
    
    private void warn(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }
    
    @SuppressWarnings("unchecked")
    private List<Lease> allLeases() {
        return (List<Lease>) leaseManager.getLeases();
    }
    
    private Tenant tenantOf(Lease lease) {
        for (Tenant t : tenantManager.getTenants()) {
            if (t.getLease() == lease) return t;
        }
        return null;
    }
    
    private int leaseId(Lease lease) {
        return allLeases().indexOf(lease) + 1;
    }
     
    private void setupManagementCards() {
        styleTable(tblStaff, staffTableModel = readOnlyModel("ID", "Name", "Phone", "Role", "Supervisor"));
        styleTable(tblProperties, propertyTableModel = readOnlyModel("ID", "Address", "Rent", "Beds", "Baths", "Status"));
        styleTable(tblTenants, tenantTableModel = readOnlyModel("ID", "Name", "Phone", "Email", "Property", "Lease"));
        styleTable(tblLeases, leaseTableModel = readOnlyModel("ID", "Tenant", "Property", "Manager", "Term", "Deposit", "Other Occupants"));
        styleTable(tblRequests, requestTableModel = readOnlyModel("ID", "Property", "Date", "Issue", "Status", "Assigned To"));
 
        cmbStaffRole.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[] {"Maintenance", "Groundskeeping", "Custodial", "Leasing Agent"}));
        cmbStaffRole.setEditable(true); // lets a manager type a role that isn't listed
 
        spnPropBeds.setModel(new javax.swing.SpinnerNumberModel(2, 0, 10, 1));
        spnPropBaths.setModel(new javax.swing.SpinnerNumberModel(1, 0, 10, 1));
        spnLeaseTerm.setModel(new javax.swing.SpinnerNumberModel(12, 1, 60, 1));
 
        cmbLeaseTenant.addActionListener(e -> refreshLeasePropertyChoices());
        chkMxHideClosed.addActionListener(e -> refreshRequestTable());
    }
    
    private void saveProperties() {
        List<String> rows = new ArrayList<>();
        for (Property p : propertyManager.getProperties()) {
            rows.add(propertyId(p) + "," + p.getAddress() + "," + p.getRent() + "," + p.getOccupiedStatus()
                    + "," + p.getNumBed() + "," + p.getNumBath());
        }
        writeRows("data/properties.csv", "PropertyID,Address,Rent,Occupied,Bedrooms,Bathrooms", rows);
    }
 
    private void saveLeases() {
        List<String> rows = new ArrayList<>();
        for (Lease lease : allLeases()) {
            Tenant t = tenantOf(lease);
            Manager m = leaseManagers.get(lease);
            rows.add(leaseId(lease) + "," + (m == null ? "" : m.getID()) + "," + (t == null ? "" : t.getID())
                    + "," + propertyId(lease.getAddress()) + "," + lease.getOtherOccupants()
                    + "," + lease.getTerm() + "," + lease.getSecurityDeposit());
        }
        writeRows("data/leases.csv", "LeaseID,ManagerID,TenantID,PropertyID,OtherOccupants,Term,SecurityDeposit", rows);
    }
    private void viewMyRequests() {
    if (loggedTenant == null) return;
    Property p = loggedTenant.getProperty();
    if (p == null) {
        JOptionPane.showMessageDialog(this, "No property on file.");
        return;
    }
    StringBuilder sb = new StringBuilder();
    for (MaintenanceRequest r : requestManager.getAllRequests()) {
        if (r.getAddress() == p) {
            sb.append("Date: ").append(r.getDateOfRequest()).append("\n")
              .append("Status: ").append(r.getStatus()).append("\n")
              .append("Issue: ").append(r.getIssue()).append("\n")
              .append("Assigned To: ")
              .append(r.getAssignedStaff() == null ? "Unassigned" : r.getAssignedStaff().getName())
              .append("\n\n");
        }
    }
    if (sb.length() == 0) sb.append("No maintenance requests found.");
    javax.swing.JTextArea area = new javax.swing.JTextArea(sb.toString(), 12, 40);
    area.setEditable(false);
    JOptionPane.showMessageDialog(this, new javax.swing.JScrollPane(area),
            "My Maintenance Requests", JOptionPane.PLAIN_MESSAGE);
}

private void viewMyLease() {
    if (loggedTenant == null) return;
    Lease l = loggedTenant.getLease();
    if (l == null) {
        JOptionPane.showMessageDialog(this, "No lease on file.");
        return;
    }
    String text = "Property: " + l.getAddress().getAddress() + "\n"
            + "Monthly Rent: " + money(l.getAddress().getRent()) + "\n"
            + "Term: " + l.getTerm() + "\n"
            + "Security Deposit: $" + l.getSecurityDeposit() + "\n"
            + "Other Occupants: " + l.getOtherOccupants();
    JOptionPane.showMessageDialog(this, text, "My Lease", JOptionPane.PLAIN_MESSAGE);
}

private void payRent() {
    if (loggedTenant == null) return;
    Property p = loggedTenant.getProperty();
    if (p == null) {
        JOptionPane.showMessageDialog(this, "You aren't assigned to a property.");
        return;
    }
    Rent rent = p.getRentRecord();
    if (rent == null) {
        rent = new Rent(p.getRent(), p.getRent(), "1st of Month", loggedTenant);
        p.setRentRecord(rent);
    }
    if (rent.getBalance() <= 0) {
        JOptionPane.showMessageDialog(this, "No balance due.");
        return;
    }
    String input = JOptionPane.showInputDialog(this,
            "Balance due: " + money(rent.getBalance()) + "\nPayment amount:");
    if (input == null) return;
    try {
        float amount = Float.parseFloat(input.trim().replace("$", ""));
        if (amount <= 0 || amount > rent.getBalance()) {
            JOptionPane.showMessageDialog(this, "Enter an amount above $0 and no more than the balance due.");
            return;
        }
        float newBalance = rent.makePayment(rent.getBalance(), amount);
        saveRent();
        JOptionPane.showMessageDialog(this, "Payment received. New balance: " + money(newBalance));
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Please enter a valid number.");
    }
}

private void viewMyInfo() {
    if (loggedTenant == null) return;
    String text = "ID: " + loggedTenant.getID() + "\n"
            + "Name: " + loggedTenant.getName() + "\n"
            + "Phone: " + loggedTenant.getPhone() + "\n"
            + "Email: " + loggedTenant.getEmail();
    JOptionPane.showMessageDialog(this, text, "My Information", JOptionPane.PLAIN_MESSAGE);
}

private void updateMyInfo() {
    if (loggedTenant == null) return;
    javax.swing.JTextField phoneField = new javax.swing.JTextField(loggedTenant.getPhone());
    javax.swing.JTextField emailField = new javax.swing.JTextField(loggedTenant.getEmail());
    Object[] form = {"Phone:", phoneField, "Email:", emailField};
    int result = JOptionPane.showConfirmDialog(this, form, "Update Personal Information",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result != JOptionPane.OK_OPTION) return;
    String phone = phoneField.getText().trim();
    String email = emailField.getText().trim();
    if (phone.isEmpty() || email.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Phone and email can't be blank.");
        return;
    }
    loggedTenant.setPhone(phone);
    loggedTenant.setEmail(email);
    saveTenants();
    JOptionPane.showMessageDialog(this, "Information updated.");
}
    private void saveRent() {
    List<String> rows = new ArrayList<>();
    int id = 1;
    for (Tenant t : tenantManager.getTenants()) {
        Property p = t.getProperty();
        if (p == null || p.getRentRecord() == null) continue;
        Rent r = p.getRentRecord();
        rows.add(id + "," + t.getID() + "," + r.getRentAmount() + "," + r.getBalance()
                + "," + clean(r.getDateDue()));
        id++;
    }
    writeRows("data/rent_records.csv", "RentID,TenantID,RentAmount,Balance,DateDue", rows);
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel42 = new javax.swing.JLabel();
        cardPanel = new javax.swing.JPanel();
        homePanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btnStaffOptions = new javax.swing.JButton();
        btnManagerOptions = new javax.swing.JButton();
        btnTenantOptions = new javax.swing.JButton();
        btnExit = new javax.swing.JButton();
        jLabel37 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        managerPanel = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        managerLabel = new javax.swing.JLabel();
        btnAddManager = new javax.swing.JButton();
        btnPropMgmt = new javax.swing.JButton();
        btnStaffMgmt = new javax.swing.JButton();
        btnTenantMgmt = new javax.swing.JButton();
        btnLeaseManagement = new javax.swing.JButton();
        btnMgrLogout = new javax.swing.JButton();
        btnMaintenanceManagement = new javax.swing.JButton();
        btnViewFeedback = new javax.swing.JButton();
        jLabel49 = new javax.swing.JLabel();
        jLabel43 = new javax.swing.JLabel();
        staffPanel = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        staffLabel = new javax.swing.JLabel();
        btnViewMxRequests = new javax.swing.JButton();
        btnStaffViewInfo = new javax.swing.JButton();
        btnStaffLogout = new javax.swing.JButton();
        jLabel50 = new javax.swing.JLabel();
        jLabel44 = new javax.swing.JLabel();
        tenantPanel = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        tenantLabel = new javax.swing.JLabel();
        btnSubmitMxReq = new javax.swing.JButton();
        btnTenViewMxReq = new javax.swing.JButton();
        btnViewLease = new javax.swing.JButton();
        btnViewProperty = new javax.swing.JButton();
        btnPayRent = new javax.swing.JButton();
        btnLeaveFeedback = new javax.swing.JButton();
        btnTenViewInfo = new javax.swing.JButton();
        btnTenUpdateInfo = new javax.swing.JButton();
        btnTenLogout = new javax.swing.JButton();
        jLabel51 = new javax.swing.JLabel();
        jLabel45 = new javax.swing.JLabel();
        staffoption1Panel = new javax.swing.JPanel();
        title = new javax.swing.JLabel();
        ReturnBtn = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        jScrollPane1 = new javax.swing.JScrollPane();
        MaintenanceReqTXT = new javax.swing.JTextArea();
        UpdateStatusBTN = new javax.swing.JButton();
        jLabel46 = new javax.swing.JLabel();
        staffoption2Panel = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        BackBTN = new javax.swing.JButton();
        staffIdLBL = new javax.swing.JLabel();
        staffNameLBL = new javax.swing.JLabel();
        staffPhoneLBL = new javax.swing.JLabel();
        staffRoleLBL = new javax.swing.JLabel();
        staffSupervisorLBL = new javax.swing.JLabel();
        LoggedinLBL = new javax.swing.JLabel();
        EditModeBTN = new javax.swing.JButton();
        EditNameBTN = new javax.swing.JButton();
        EditPhoneBTN = new javax.swing.JButton();
        EditRoleBTN = new javax.swing.JButton();
        jLabel54 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        mgrManagement = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblManagers = new javax.swing.JTable();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        fldMgrID = new javax.swing.JTextField();
        fldMgrName = new javax.swing.JTextField();
        fldMgrPhone = new javax.swing.JTextField();
        fldMgrEmail = new javax.swing.JTextField();
        btnAddMgr = new javax.swing.JButton();
        btnRemoveMgr = new javax.swing.JButton();
        btnMgrMgmtRet = new javax.swing.JButton();
        btnMgrClear = new javax.swing.JButton();
        jLabel47 = new javax.swing.JLabel();
        pnlStaffMgmt = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblStaff = new javax.swing.JTable();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        fldStaffID = new javax.swing.JTextField();
        fldStaffName = new javax.swing.JTextField();
        fldStaffPhone = new javax.swing.JTextField();
        cmbStaffRole = new javax.swing.JComboBox<>();
        btnStaffClear = new javax.swing.JButton();
        btnStaffAdd = new javax.swing.JButton();
        btnStaffRemove = new javax.swing.JButton();
        btnStaffMgmtRet = new javax.swing.JButton();
        jLabel48 = new javax.swing.JLabel();
        pnlTenantManagement = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblTenants = new javax.swing.JTable();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        fldTenID = new javax.swing.JTextField();
        fldTenName = new javax.swing.JTextField();
        fldTenPhone = new javax.swing.JTextField();
        fldTenEmail = new javax.swing.JTextField();
        cmbTenProperty = new javax.swing.JComboBox<>();
        btnTenClear = new javax.swing.JButton();
        btnTenAdd = new javax.swing.JButton();
        btnTenRemove = new javax.swing.JButton();
        btnTenMgmtRet = new javax.swing.JButton();
        jLabel52 = new javax.swing.JLabel();
        pnlPropertyManagement = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblProperties = new javax.swing.JTable();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        fldPropAddress = new javax.swing.JTextField();
        fldPropRent = new javax.swing.JTextField();
        spnPropBeds = new javax.swing.JSpinner();
        spnPropBaths = new javax.swing.JSpinner();
        btnPropClear = new javax.swing.JButton();
        btnPropAdd = new javax.swing.JButton();
        btnPropMgmtRet = new javax.swing.JButton();
        jLabel53 = new javax.swing.JLabel();
        pnlLeaseManagement = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        tblLeases = new javax.swing.JTable();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        cmbLeaseTenant = new javax.swing.JComboBox<>();
        cmbLeaseProperty = new javax.swing.JComboBox<>();
        fldLeaseOccupants = new javax.swing.JTextField();
        spnLeaseTerm = new javax.swing.JSpinner();
        fldLeaseDeposit = new javax.swing.JTextField();
        btnLeaseClear = new javax.swing.JButton();
        btnLeaseCreate = new javax.swing.JButton();
        btnLeaseClose = new javax.swing.JButton();
        btnLeaseMgmtRet = new javax.swing.JButton();
        jLabel39 = new javax.swing.JLabel();
        pnlMaintenanceManagement = new javax.swing.JPanel();
        jLabel34 = new javax.swing.JLabel();
        jScrollPane7 = new javax.swing.JScrollPane();
        tblRequests = new javax.swing.JTable();
        jLabel35 = new javax.swing.JLabel();
        chkMxHideClosed = new javax.swing.JCheckBox();
        btnMxAssign = new javax.swing.JButton();
        btnMxClose = new javax.swing.JButton();
        btnMxMgmtRet = new javax.swing.JButton();
        cmbMxStaff = new javax.swing.JComboBox<>();
        jLabel38 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        jMenuItem3 = new javax.swing.JMenuItem();

        jLabel42.setBackground(new java.awt.Color(255, 255, 255));
        jLabel42.setOpaque(true);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        cardPanel.setLayout(new java.awt.CardLayout());

        homePanel.setLayout(null);

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setFont(new java.awt.Font("Sylfaen", 1, 36)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Property Management System ");
        jLabel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(177, 219, 246), 3));
        jLabel1.setOpaque(true);
        homePanel.add(jLabel1);
        jLabel1.setBounds(-11, 40, 700, 88);

        jLabel2.setBackground(new java.awt.Color(255, 255, 255));
        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Please Select Your User Type:");
        jLabel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(242, 235, 158), 3));
        jLabel2.setOpaque(true);
        homePanel.add(jLabel2);
        jLabel2.setBounds(-6, 142, 690, 30);

        btnStaffOptions.setText("Staff Options");
        btnStaffOptions.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnStaffOptions.addActionListener(this::btnStaffOptionsActionPerformed);
        homePanel.add(btnStaffOptions);
        btnStaffOptions.setBounds(263, 251, 125, 37);

        btnManagerOptions.setText("Manager Options");
        btnManagerOptions.setToolTipText("");
        btnManagerOptions.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnManagerOptions.addActionListener(this::btnManagerOptionsActionPerformed);
        homePanel.add(btnManagerOptions);
        btnManagerOptions.setBounds(263, 196, 125, 37);

        btnTenantOptions.setText("Tenant Options");
        btnTenantOptions.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnTenantOptions.addActionListener(this::btnTenantOptionsActionPerformed);
        homePanel.add(btnTenantOptions);
        btnTenantOptions.setBounds(263, 306, 125, 38);

        btnExit.setText("Exit");
        btnExit.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnExit.addActionListener(this::btnExitActionPerformed);
        homePanel.add(btnExit);
        btnExit.setBounds(260, 390, 125, 38);

        jLabel37.setBackground(new java.awt.Color(255, 255, 255));
        jLabel37.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(177, 219, 246), 5));
        jLabel37.setOpaque(true);
        homePanel.add(jLabel37);
        jLabel37.setBounds(220, 180, 210, 280);

        jLabel36.setBackground(new java.awt.Color(255, 255, 255));
        jLabel36.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/pretty house.jpg"))); // NOI18N
        jLabel36.setText("jLabel36");
        jLabel36.setOpaque(true);
        homePanel.add(jLabel36);
        jLabel36.setBounds(0, 0, 680, 600);

        cardPanel.add(homePanel, "home");

        managerPanel.setLayout(null);

        jLabel3.setBackground(new java.awt.Color(231, 240, 246));
        jLabel3.setFont(new java.awt.Font("Sylfaen", 1, 26)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Manager Functions");
        jLabel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jLabel3.setOpaque(true);
        managerPanel.add(jLabel3);
        jLabel3.setBounds(0, 27, 676, 40);

        managerLabel.setBackground(new java.awt.Color(255, 255, 255));
        managerLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        managerLabel.setForeground(new java.awt.Color(0, 0, 51));
        managerLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        managerLabel.setText("Logged in as: [     ]");
        managerLabel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255)));
        managerLabel.setOpaque(true);
        managerPanel.add(managerLabel);
        managerLabel.setBounds(0, 73, 676, 30);

        btnAddManager.setText("Manager Management");
        btnAddManager.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnAddManager.addActionListener(this::btnAddManagerActionPerformed);
        managerPanel.add(btnAddManager);
        btnAddManager.setBounds(239, 132, 182, 42);

        btnPropMgmt.setText("Property Management");
        btnPropMgmt.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnPropMgmt.addActionListener(this::btnPropMgmtActionPerformed);
        managerPanel.add(btnPropMgmt);
        btnPropMgmt.setBounds(239, 277, 182, 44);

        btnStaffMgmt.setText("Staff Management");
        btnStaffMgmt.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnStaffMgmt.addActionListener(this::btnStaffMgmtActionPerformed);
        managerPanel.add(btnStaffMgmt);
        btnStaffMgmt.setBounds(239, 180, 182, 41);

        btnTenantMgmt.setText("Tenant Management");
        btnTenantMgmt.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnTenantMgmt.addActionListener(this::btnTenantMgmtActionPerformed);
        managerPanel.add(btnTenantMgmt);
        btnTenantMgmt.setBounds(239, 227, 182, 44);

        btnLeaseManagement.setText("Lease Management");
        btnLeaseManagement.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnLeaseManagement.addActionListener(this::btnLeaseManagementActionPerformed);
        managerPanel.add(btnLeaseManagement);
        btnLeaseManagement.setBounds(239, 327, 182, 44);

        btnMgrLogout.setText("Log Out");
        btnMgrLogout.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnMgrLogout.addActionListener(this::btnMgrLogoutActionPerformed);
        managerPanel.add(btnMgrLogout);
        btnMgrLogout.setBounds(280, 543, 97, 34);

        btnMaintenanceManagement.setText("Mx Request Management");
        btnMaintenanceManagement.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnMaintenanceManagement.addActionListener(this::btnMaintenanceManagementActionPerformed);
        managerPanel.add(btnMaintenanceManagement);
        btnMaintenanceManagement.setBounds(239, 377, 182, 41);

        btnViewFeedback.setText("View Tenant Feedback");
        btnViewFeedback.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnViewFeedback.addActionListener(this::btnViewFeedbackActionPerformed);
        managerPanel.add(btnViewFeedback);
        btnViewFeedback.setBounds(239, 424, 182, 40);

        jLabel49.setBackground(new java.awt.Color(255, 255, 255));
        jLabel49.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(177, 219, 246), 5));
        jLabel49.setOpaque(true);
        managerPanel.add(jLabel49);
        jLabel49.setBounds(190, 120, 280, 470);

        jLabel43.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/pretty house.jpg"))); // NOI18N
        jLabel43.setText("jLabel36");
        managerPanel.add(jLabel43);
        jLabel43.setBounds(0, 0, 680, 600);

        cardPanel.add(managerPanel, "manager");

        staffPanel.setLayout(null);

        jLabel4.setBackground(new java.awt.Color(231, 240, 246));
        jLabel4.setFont(new java.awt.Font("Sylfaen", 1, 26)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Staff Functions");
        jLabel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jLabel4.setOpaque(true);
        staffPanel.add(jLabel4);
        jLabel4.setBounds(-4, 41, 690, 40);

        staffLabel.setBackground(new java.awt.Color(255, 255, 255));
        staffLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        staffLabel.setForeground(new java.awt.Color(0, 0, 51));
        staffLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        staffLabel.setText("Logged in as: [     ]");
        staffLabel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255)));
        staffLabel.setOpaque(true);
        staffPanel.add(staffLabel);
        staffLabel.setBounds(-4, 87, 690, 30);

        btnViewMxRequests.setText("View/Update Assigned Requests");
        btnViewMxRequests.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnViewMxRequests.addActionListener(this::btnViewMxRequestsActionPerformed);
        staffPanel.add(btnViewMxRequests);
        btnViewMxRequests.setBounds(230, 190, 190, 41);

        btnStaffViewInfo.setText("View/Update Personal Info");
        btnStaffViewInfo.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnStaffViewInfo.addActionListener(this::btnStaffViewInfoActionPerformed);
        staffPanel.add(btnStaffViewInfo);
        btnStaffViewInfo.setBounds(230, 240, 190, 41);

        btnStaffLogout.setText("Log Out");
        btnStaffLogout.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnStaffLogout.addActionListener(this::btnStaffLogoutActionPerformed);
        staffPanel.add(btnStaffLogout);
        btnStaffLogout.setBounds(280, 350, 97, 36);

        jLabel50.setBackground(new java.awt.Color(255, 255, 255));
        jLabel50.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(177, 219, 246), 5));
        jLabel50.setOpaque(true);
        staffPanel.add(jLabel50);
        jLabel50.setBounds(190, 140, 280, 280);

        jLabel44.setBackground(new java.awt.Color(255, 255, 255));
        jLabel44.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/pretty house.jpg"))); // NOI18N
        jLabel44.setText("jLabel36");
        jLabel44.setOpaque(true);
        staffPanel.add(jLabel44);
        jLabel44.setBounds(0, 0, 680, 600);

        cardPanel.add(staffPanel, "staff");

        tenantPanel.setLayout(null);

        jLabel5.setBackground(new java.awt.Color(231, 240, 246));
        jLabel5.setFont(new java.awt.Font("Sylfaen", 1, 26)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Tenant Functions");
        jLabel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jLabel5.setOpaque(true);
        tenantPanel.add(jLabel5);
        jLabel5.setBounds(-4, 41, 690, 50);

        tenantLabel.setBackground(new java.awt.Color(255, 255, 255));
        tenantLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tenantLabel.setForeground(new java.awt.Color(0, 0, 51));
        tenantLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        tenantLabel.setText("Logged in as: [     ]");
        tenantLabel.setOpaque(true);
        tenantPanel.add(tenantLabel);
        tenantLabel.setBounds(-4, 97, 690, 30);

        btnSubmitMxReq.setText("Submit Maintenance Request");
        btnSubmitMxReq.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        tenantPanel.add(btnSubmitMxReq);
        btnSubmitMxReq.setBounds(123, 250, 180, 38);

        btnTenViewMxReq.setText("View Maintenance Requests");
        btnTenViewMxReq.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        tenantPanel.add(btnTenViewMxReq);
        btnTenViewMxReq.setBounds(314, 250, 220, 38);

        btnViewLease.setText("View Lease");
        btnViewLease.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        tenantPanel.add(btnViewLease);
        btnViewLease.setBounds(122, 300, 180, 36);

        btnViewProperty.setText("View Property");
        btnViewProperty.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        tenantPanel.add(btnViewProperty);
        btnViewProperty.setBounds(314, 300, 220, 36);

        btnPayRent.setText("Pay Rent");
        btnPayRent.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        tenantPanel.add(btnPayRent);
        btnPayRent.setBounds(122, 348, 180, 35);

        btnLeaveFeedback.setText("Leave Feedback");
        btnLeaveFeedback.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        tenantPanel.add(btnLeaveFeedback);
        btnLeaveFeedback.setBounds(314, 348, 220, 35);

        btnTenViewInfo.setText("View Personal Information");
        btnTenViewInfo.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        tenantPanel.add(btnTenViewInfo);
        btnTenViewInfo.setBounds(122, 395, 180, 36);

        btnTenUpdateInfo.setText("Update Personal Information");
        btnTenUpdateInfo.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        tenantPanel.add(btnTenUpdateInfo);
        btnTenUpdateInfo.setBounds(314, 395, 220, 36);

        btnTenLogout.setText("Log Out");
        btnTenLogout.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnTenLogout.addActionListener(this::btnTenLogoutActionPerformed);
        tenantPanel.add(btnTenLogout);
        btnTenLogout.setBounds(270, 500, 93, 35);

        jLabel51.setBackground(new java.awt.Color(255, 255, 255));
        jLabel51.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(177, 219, 246), 5));
        jLabel51.setOpaque(true);
        tenantPanel.add(jLabel51);
        jLabel51.setBounds(80, 190, 500, 380);

        jLabel45.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/pretty house.jpg"))); // NOI18N
        jLabel45.setText("jLabel36");
        tenantPanel.add(jLabel45);
        jLabel45.setBounds(0, 0, 680, 600);

        cardPanel.add(tenantPanel, "tenant");

        staffoption1Panel.setBackground(new java.awt.Color(179, 220, 246));
        staffoption1Panel.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        staffoption1Panel.setLayout(null);

        title.setBackground(new java.awt.Color(233, 241, 246));
        title.setFont(new java.awt.Font("Sylfaen", 1, 26)); // NOI18N
        title.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        title.setText("Assigned Maintenance Request");
        title.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        title.setOpaque(true);
        staffoption1Panel.add(title);
        title.setBounds(-10, 20, 700, 42);

        ReturnBtn.setText("Return");
        ReturnBtn.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        ReturnBtn.addActionListener(this::ReturnBtnActionPerformed);
        staffoption1Panel.add(ReturnBtn);
        ReturnBtn.setBounds(40, 500, 132, 37);

        jSeparator1.setBackground(new java.awt.Color(255, 255, 255));
        jSeparator1.setForeground(new java.awt.Color(242, 235, 158));
        jSeparator1.setAlignmentX(1.0F);
        jSeparator1.setBorder(javax.swing.BorderFactory.createMatteBorder(242, 235, 158, 158, new java.awt.Color(242, 235, 158)));
        jSeparator1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jSeparator1.setPreferredSize(new java.awt.Dimension(0, 200));
        staffoption1Panel.add(jSeparator1);
        jSeparator1.setBounds(0, 70, 690, 10);

        MaintenanceReqTXT.setEditable(false);
        MaintenanceReqTXT.setColumns(20);
        MaintenanceReqTXT.setRows(5);
        jScrollPane1.setViewportView(MaintenanceReqTXT);

        staffoption1Panel.add(jScrollPane1);
        jScrollPane1.setBounds(20, 110, 640, 370);

        UpdateStatusBTN.setText("Update Requests");
        UpdateStatusBTN.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        UpdateStatusBTN.addActionListener(this::UpdateStatusBTNActionPerformed);
        staffoption1Panel.add(UpdateStatusBTN);
        UpdateStatusBTN.setBounds(220, 500, 138, 37);

        jLabel46.setBackground(new java.awt.Color(255, 255, 255));
        jLabel46.setOpaque(true);
        staffoption1Panel.add(jLabel46);
        jLabel46.setBounds(10, 90, 660, 470);

        cardPanel.add(staffoption1Panel, "staffoption1Panel");

        staffoption2Panel.setBackground(new java.awt.Color(177, 219, 246));
        staffoption2Panel.setLayout(null);

        jLabel6.setBackground(new java.awt.Color(233, 241, 246));
        jLabel6.setFont(new java.awt.Font("Sylfaen", 1, 26)); // NOI18N
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("Staff Personal Information");
        jLabel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jLabel6.setOpaque(true);
        staffoption2Panel.add(jLabel6);
        jLabel6.setBounds(-3, 24, 690, 40);

        BackBTN.setText("Return");
        BackBTN.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        BackBTN.addActionListener(this::BackBTNActionPerformed);
        staffoption2Panel.add(BackBTN);
        BackBTN.setBounds(47, 487, 160, 41);

        staffIdLBL.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        staffIdLBL.setText("Staff ID: ");
        staffoption2Panel.add(staffIdLBL);
        staffIdLBL.setBounds(160, 190, 370, 28);

        staffNameLBL.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        staffNameLBL.setText("Name: ");
        staffoption2Panel.add(staffNameLBL);
        staffNameLBL.setBounds(160, 240, 370, 36);

        staffPhoneLBL.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        staffPhoneLBL.setText("Phone:");
        staffoption2Panel.add(staffPhoneLBL);
        staffPhoneLBL.setBounds(160, 290, 410, 31);

        staffRoleLBL.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        staffRoleLBL.setText("Role: ");
        staffoption2Panel.add(staffRoleLBL);
        staffRoleLBL.setBounds(160, 340, 350, 41);

        staffSupervisorLBL.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        staffSupervisorLBL.setText("Supervisor: ");
        staffoption2Panel.add(staffSupervisorLBL);
        staffSupervisorLBL.setBounds(160, 400, 330, 42);

        LoggedinLBL.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        LoggedinLBL.setText("Logged in: ");
        staffoption2Panel.add(LoggedinLBL);
        LoggedinLBL.setBounds(80, 80, 196, 26);

        EditModeBTN.setText("Edit Mode");
        EditModeBTN.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        EditModeBTN.addActionListener(this::EditModeBTNActionPerformed);
        staffoption2Panel.add(EditModeBTN);
        EditModeBTN.setBounds(520, 80, 136, 34);

        EditNameBTN.setText("Edit Name");
        EditNameBTN.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        EditNameBTN.addActionListener(this::EditNameBTNActionPerformed);
        staffoption2Panel.add(EditNameBTN);
        EditNameBTN.setBounds(30, 240, 100, 30);

        EditPhoneBTN.setText("Edit Phone");
        EditPhoneBTN.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        EditPhoneBTN.addActionListener(this::EditPhoneBTNActionPerformed);
        staffoption2Panel.add(EditPhoneBTN);
        EditPhoneBTN.setBounds(30, 290, 100, 30);

        EditRoleBTN.setText("Edit Role");
        EditRoleBTN.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        EditRoleBTN.addActionListener(this::EditRoleBTNActionPerformed);
        staffoption2Panel.add(EditRoleBTN);
        EditRoleBTN.setBounds(30, 350, 102, 30);

        jLabel54.setBackground(new java.awt.Color(255, 255, 255));
        jLabel54.setOpaque(true);
        staffoption2Panel.add(jLabel54);
        jLabel54.setBounds(150, 170, 460, 300);

        jLabel40.setBackground(new java.awt.Color(255, 255, 255));
        jLabel40.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jLabel40.setOpaque(true);
        staffoption2Panel.add(jLabel40);
        jLabel40.setBounds(-7, 76, 700, 40);

        jLabel41.setBackground(new java.awt.Color(255, 255, 255));
        jLabel41.setOpaque(true);
        staffoption2Panel.add(jLabel41);
        jLabel41.setBounds(20, 150, 640, 410);

        cardPanel.add(staffoption2Panel, "staffoption2Panel");

        mgrManagement.setBackground(new java.awt.Color(177, 219, 246));
        mgrManagement.setLayout(null);

        jLabel7.setBackground(new java.awt.Color(231, 240, 246));
        jLabel7.setFont(new java.awt.Font("Sylfaen", 1, 26)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Manager Management");
        jLabel7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jLabel7.setOpaque(true);
        mgrManagement.add(jLabel7);
        jLabel7.setBounds(-4, 34, 690, 40);

        tblManagers.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tblManagers);

        mgrManagement.add(jScrollPane2);
        jScrollPane2.setBounds(249, 94, 419, 419);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("ID Number:");
        mgrManagement.add(jLabel8);
        jLabel8.setBounds(40, 160, 80, 20);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setText("Name:");
        mgrManagement.add(jLabel9);
        jLabel9.setBounds(80, 230, 50, 20);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel10.setText("Phone Number:");
        mgrManagement.add(jLabel10);
        jLabel10.setBounds(17, 304, 100, 20);

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel11.setText("Email:");
        mgrManagement.add(jLabel11);
        jLabel11.setBounds(80, 380, 50, 20);
        mgrManagement.add(fldMgrID);
        fldMgrID.setBounds(122, 160, 109, 22);
        mgrManagement.add(fldMgrName);
        fldMgrName.setBounds(122, 229, 109, 22);
        mgrManagement.add(fldMgrPhone);
        fldMgrPhone.setBounds(122, 304, 109, 22);
        mgrManagement.add(fldMgrEmail);
        fldMgrEmail.setBounds(122, 380, 109, 22);

        btnAddMgr.setText("Add New");
        btnAddMgr.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnAddMgr.addActionListener(this::btnAddMgrActionPerformed);
        mgrManagement.add(btnAddMgr);
        btnAddMgr.setBounds(80, 410, 130, 30);

        btnRemoveMgr.setText("Remove Selected");
        btnRemoveMgr.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnRemoveMgr.addActionListener(this::btnRemoveMgrActionPerformed);
        mgrManagement.add(btnRemoveMgr);
        btnRemoveMgr.setBounds(78, 451, 130, 30);

        btnMgrMgmtRet.setText("Return");
        btnMgrMgmtRet.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnMgrMgmtRet.addActionListener(this::btnMgrMgmtRetActionPerformed);
        mgrManagement.add(btnMgrMgmtRet);
        btnMgrMgmtRet.setBounds(80, 490, 130, 30);

        btnMgrClear.setText("Clear Fields");
        btnMgrClear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnMgrClear.addActionListener(this::btnMgrClearActionPerformed);
        mgrManagement.add(btnMgrClear);
        btnMgrClear.setBounds(122, 101, 110, 30);

        jLabel47.setBackground(new java.awt.Color(255, 255, 255));
        jLabel47.setOpaque(true);
        mgrManagement.add(jLabel47);
        jLabel47.setBounds(10, 80, 670, 480);

        cardPanel.add(mgrManagement, "mgrmanagement");

        pnlStaffMgmt.setBackground(new java.awt.Color(177, 219, 246));
        pnlStaffMgmt.setLayout(null);

        tblStaff.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(tblStaff);

        pnlStaffMgmt.add(jScrollPane3);
        jScrollPane3.setBounds(244, 143, 432, 445);

        jLabel12.setBackground(new java.awt.Color(231, 240, 246));
        jLabel12.setFont(new java.awt.Font("Sylfaen", 1, 26)); // NOI18N
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText("Staff Management");
        jLabel12.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jLabel12.setOpaque(true);
        pnlStaffMgmt.add(jLabel12);
        jLabel12.setBounds(-4, 19, 690, 40);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel13.setText("ID Number:");
        pnlStaffMgmt.add(jLabel13);
        jLabel13.setBounds(31, 184, 80, 20);

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel14.setText("Name:");
        pnlStaffMgmt.add(jLabel14);
        jLabel14.setBounds(64, 238, 50, 20);

        jLabel15.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel15.setText("Phone Number:");
        pnlStaffMgmt.add(jLabel15);
        jLabel15.setBounds(10, 290, 100, 20);

        jLabel16.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel16.setText("Role:");
        pnlStaffMgmt.add(jLabel16);
        jLabel16.setBounds(74, 347, 29, 20);
        pnlStaffMgmt.add(fldStaffID);
        fldStaffID.setBounds(111, 184, 118, 22);
        pnlStaffMgmt.add(fldStaffName);
        fldStaffName.setBounds(111, 238, 118, 22);
        pnlStaffMgmt.add(fldStaffPhone);
        fldStaffPhone.setBounds(111, 294, 118, 22);

        cmbStaffRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlStaffMgmt.add(cmbStaffRole);
        cmbStaffRole.setBounds(111, 347, 118, 22);

        btnStaffClear.setText("Clear Fields");
        btnStaffClear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnStaffClear.addActionListener(this::btnStaffClearActionPerformed);
        pnlStaffMgmt.add(btnStaffClear);
        btnStaffClear.setBounds(70, 120, 130, 30);

        btnStaffAdd.setText("Add New");
        btnStaffAdd.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnStaffAdd.addActionListener(this::btnStaffAddActionPerformed);
        pnlStaffMgmt.add(btnStaffAdd);
        btnStaffAdd.setBounds(59, 394, 130, 30);

        btnStaffRemove.setText("Remove Selected");
        btnStaffRemove.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnStaffRemove.addActionListener(this::btnStaffRemoveActionPerformed);
        pnlStaffMgmt.add(btnStaffRemove);
        btnStaffRemove.setBounds(59, 435, 130, 30);

        btnStaffMgmtRet.setText("Return");
        btnStaffMgmtRet.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnStaffMgmtRet.addActionListener(this::btnStaffMgmtRetActionPerformed);
        pnlStaffMgmt.add(btnStaffMgmtRet);
        btnStaffMgmtRet.setBounds(60, 480, 130, 30);

        jLabel48.setBackground(new java.awt.Color(255, 255, 255));
        jLabel48.setOpaque(true);
        pnlStaffMgmt.add(jLabel48);
        jLabel48.setBounds(10, 100, 670, 490);

        cardPanel.add(pnlStaffMgmt, "staffmanagement");

        pnlTenantManagement.setBackground(new java.awt.Color(177, 219, 246));
        pnlTenantManagement.setLayout(null);

        jLabel17.setBackground(new java.awt.Color(231, 240, 246));
        jLabel17.setFont(new java.awt.Font("Sylfaen", 1, 26)); // NOI18N
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("Tenant Management");
        jLabel17.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jLabel17.setOpaque(true);
        pnlTenantManagement.add(jLabel17);
        jLabel17.setBounds(-4, 20, 690, 40);

        tblTenants.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane4.setViewportView(tblTenants);

        pnlTenantManagement.add(jScrollPane4);
        jScrollPane4.setBounds(6, 72, 670, 257);

        jLabel18.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel18.setText("ID Number:");
        pnlTenantManagement.add(jLabel18);
        jLabel18.setBounds(49, 345, 80, 20);

        jLabel19.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel19.setText("Name:");
        pnlTenantManagement.add(jLabel19);
        jLabel19.setBounds(82, 373, 50, 20);

        jLabel20.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel20.setText("Phone Number:");
        pnlTenantManagement.add(jLabel20);
        jLabel20.setBounds(24, 401, 110, 20);

        jLabel21.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel21.setText("Email:");
        pnlTenantManagement.add(jLabel21);
        jLabel21.setBounds(86, 429, 40, 20);

        jLabel22.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel22.setText("Property:");
        pnlTenantManagement.add(jLabel22);
        jLabel22.setBounds(65, 457, 70, 20);
        pnlTenantManagement.add(fldTenID);
        fldTenID.setBounds(129, 345, 152, 22);
        pnlTenantManagement.add(fldTenName);
        fldTenName.setBounds(129, 373, 152, 22);
        pnlTenantManagement.add(fldTenPhone);
        fldTenPhone.setBounds(129, 401, 152, 22);
        pnlTenantManagement.add(fldTenEmail);
        fldTenEmail.setBounds(129, 429, 152, 22);

        cmbTenProperty.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlTenantManagement.add(cmbTenProperty);
        cmbTenProperty.setBounds(129, 457, 152, 22);

        btnTenClear.setText("Clear Fields");
        btnTenClear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnTenClear.addActionListener(this::btnTenClearActionPerformed);
        pnlTenantManagement.add(btnTenClear);
        btnTenClear.setBounds(456, 410, 140, 30);

        btnTenAdd.setText("Add New");
        btnTenAdd.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnTenAdd.addActionListener(this::btnTenAddActionPerformed);
        pnlTenantManagement.add(btnTenAdd);
        btnTenAdd.setBounds(456, 451, 140, 30);

        btnTenRemove.setText("Remove Selected");
        btnTenRemove.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnTenRemove.addActionListener(this::btnTenRemoveActionPerformed);
        pnlTenantManagement.add(btnTenRemove);
        btnTenRemove.setBounds(456, 492, 140, 30);

        btnTenMgmtRet.setText("Return");
        btnTenMgmtRet.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnTenMgmtRet.addActionListener(this::btnTenMgmtRetActionPerformed);
        pnlTenantManagement.add(btnTenMgmtRet);
        btnTenMgmtRet.setBounds(454, 533, 140, 30);

        jLabel52.setBackground(new java.awt.Color(255, 255, 255));
        jLabel52.setOpaque(true);
        pnlTenantManagement.add(jLabel52);
        jLabel52.setBounds(10, 100, 660, 490);

        cardPanel.add(pnlTenantManagement, "tenantmanagement");

        pnlPropertyManagement.setBackground(new java.awt.Color(177, 219, 246));
        pnlPropertyManagement.setLayout(null);

        jLabel23.setBackground(new java.awt.Color(233, 241, 246));
        jLabel23.setFont(new java.awt.Font("Sylfaen", 1, 26)); // NOI18N
        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel23.setText("Property Management");
        jLabel23.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jLabel23.setOpaque(true);
        pnlPropertyManagement.add(jLabel23);
        jLabel23.setBounds(-4, 11, 690, 40);

        tblProperties.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane5.setViewportView(tblProperties);

        pnlPropertyManagement.add(jScrollPane5);
        jScrollPane5.setBounds(6, 57, 670, 258);

        jLabel24.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel24.setText("Address:");
        pnlPropertyManagement.add(jLabel24);
        jLabel24.setBounds(83, 357, 60, 20);

        jLabel25.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel25.setText("Rent: $");
        pnlPropertyManagement.add(jLabel25);
        jLabel25.setBounds(94, 391, 50, 20);

        jLabel26.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel26.setText("Number of Beds:");
        pnlPropertyManagement.add(jLabel26);
        jLabel26.setBounds(31, 425, 110, 20);

        jLabel27.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel27.setText("Number of Baths:");
        pnlPropertyManagement.add(jLabel27);
        jLabel27.setBounds(27, 460, 120, 20);
        pnlPropertyManagement.add(fldPropAddress);
        fldPropAddress.setBounds(144, 357, 196, 22);
        pnlPropertyManagement.add(fldPropRent);
        fldPropRent.setBounds(144, 391, 87, 22);
        pnlPropertyManagement.add(spnPropBeds);
        spnPropBeds.setBounds(144, 425, 64, 22);
        pnlPropertyManagement.add(spnPropBaths);
        spnPropBaths.setBounds(144, 460, 64, 22);

        btnPropClear.setText("Clear Fields");
        btnPropClear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnPropClear.addActionListener(this::btnPropClearActionPerformed);
        pnlPropertyManagement.add(btnPropClear);
        btnPropClear.setBounds(466, 367, 120, 30);

        btnPropAdd.setText("Add New");
        btnPropAdd.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnPropAdd.addActionListener(this::btnPropAddActionPerformed);
        pnlPropertyManagement.add(btnPropAdd);
        btnPropAdd.setBounds(466, 417, 120, 30);

        btnPropMgmtRet.setText("Return");
        btnPropMgmtRet.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnPropMgmtRet.addActionListener(this::btnPropMgmtRetActionPerformed);
        pnlPropertyManagement.add(btnPropMgmtRet);
        btnPropMgmtRet.setBounds(465, 473, 120, 30);

        jLabel53.setBackground(new java.awt.Color(255, 255, 255));
        jLabel53.setOpaque(true);
        pnlPropertyManagement.add(jLabel53);
        jLabel53.setBounds(10, 100, 660, 490);

        cardPanel.add(pnlPropertyManagement, "propertymanagement");

        pnlLeaseManagement.setBackground(new java.awt.Color(177, 219, 246));
        pnlLeaseManagement.setLayout(null);

        tblLeases.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane6.setViewportView(tblLeases);

        pnlLeaseManagement.add(jScrollPane6);
        jScrollPane6.setBounds(6, 101, 670, 293);

        jLabel28.setBackground(new java.awt.Color(236, 242, 246));
        jLabel28.setFont(new java.awt.Font("Sylfaen", 1, 26)); // NOI18N
        jLabel28.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel28.setText("Lease Management");
        jLabel28.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jLabel28.setOpaque(true);
        pnlLeaseManagement.add(jLabel28);
        jLabel28.setBounds(-10, 10, 700, 50);

        jLabel29.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel29.setText("Tenant:");
        pnlLeaseManagement.add(jLabel29);
        jLabel29.setBounds(103, 426, 60, 20);

        jLabel30.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel30.setText("Property:");
        pnlLeaseManagement.add(jLabel30);
        jLabel30.setBounds(92, 455, 70, 20);

        jLabel31.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel31.setText("Other Occupants:");
        pnlLeaseManagement.add(jLabel31);
        jLabel31.setBounds(42, 484, 120, 20);

        jLabel32.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel32.setText("Term (months):");
        pnlLeaseManagement.add(jLabel32);
        jLabel32.setBounds(51, 513, 110, 20);

        jLabel33.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel33.setText("Security Deposit: $");
        pnlLeaseManagement.add(jLabel33);
        jLabel33.setBounds(30, 541, 130, 20);

        cmbLeaseTenant.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlLeaseManagement.add(cmbLeaseTenant);
        cmbLeaseTenant.setBounds(170, 426, 172, 22);

        cmbLeaseProperty.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlLeaseManagement.add(cmbLeaseProperty);
        cmbLeaseProperty.setBounds(170, 455, 172, 22);
        pnlLeaseManagement.add(fldLeaseOccupants);
        fldLeaseOccupants.setBounds(170, 484, 172, 22);
        pnlLeaseManagement.add(spnLeaseTerm);
        spnLeaseTerm.setBounds(170, 513, 64, 22);
        pnlLeaseManagement.add(fldLeaseDeposit);
        fldLeaseDeposit.setBounds(170, 541, 106, 22);

        btnLeaseClear.setText("Clear Fields");
        btnLeaseClear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnLeaseClear.addActionListener(this::btnLeaseClearActionPerformed);
        pnlLeaseManagement.add(btnLeaseClear);
        btnLeaseClear.setBounds(450, 420, 140, 30);

        btnLeaseCreate.setText("Create New Lease");
        btnLeaseCreate.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnLeaseCreate.addActionListener(this::btnLeaseCreateActionPerformed);
        pnlLeaseManagement.add(btnLeaseCreate);
        btnLeaseCreate.setBounds(450, 460, 140, 30);

        btnLeaseClose.setText("Close Selected");
        btnLeaseClose.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnLeaseClose.addActionListener(this::btnLeaseCloseActionPerformed);
        pnlLeaseManagement.add(btnLeaseClose);
        btnLeaseClose.setBounds(450, 500, 140, 30);

        btnLeaseMgmtRet.setText("Return");
        btnLeaseMgmtRet.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnLeaseMgmtRet.addActionListener(this::btnLeaseMgmtRetActionPerformed);
        pnlLeaseManagement.add(btnLeaseMgmtRet);
        btnLeaseMgmtRet.setBounds(450, 540, 120, 30);

        jLabel39.setBackground(new java.awt.Color(255, 255, 255));
        jLabel39.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 5));
        jLabel39.setOpaque(true);
        pnlLeaseManagement.add(jLabel39);
        jLabel39.setBounds(10, 410, 660, 170);

        cardPanel.add(pnlLeaseManagement, "leasemanagement");

        pnlMaintenanceManagement.setBackground(new java.awt.Color(177, 219, 246));
        pnlMaintenanceManagement.setLayout(null);

        jLabel34.setBackground(new java.awt.Color(236, 242, 246));
        jLabel34.setFont(new java.awt.Font("Sylfaen", 1, 26)); // NOI18N
        jLabel34.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel34.setText("Maintenance Request Management");
        jLabel34.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        jLabel34.setOpaque(true);
        pnlMaintenanceManagement.add(jLabel34);
        jLabel34.setBounds(-10, 20, 700, 50);

        tblRequests.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane7.setViewportView(tblRequests);

        pnlMaintenanceManagement.add(jScrollPane7);
        jScrollPane7.setBounds(224, 98, 440, 480);

        jLabel35.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel35.setText("Assign to:");
        pnlMaintenanceManagement.add(jLabel35);
        jLabel35.setBounds(23, 228, 70, 20);

        chkMxHideClosed.setText("Hide Closed Requests");
        pnlMaintenanceManagement.add(chkMxHideClosed);
        chkMxHideClosed.setBounds(23, 182, 140, 20);

        btnMxAssign.setText("Assign to Selected Staff");
        btnMxAssign.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnMxAssign.addActionListener(this::btnMxAssignActionPerformed);
        pnlMaintenanceManagement.add(btnMxAssign);
        btnMxAssign.setBounds(50, 281, 160, 40);

        btnMxClose.setText("Close Selected Request");
        btnMxClose.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnMxClose.addActionListener(this::btnMxCloseActionPerformed);
        pnlMaintenanceManagement.add(btnMxClose);
        btnMxClose.setBounds(50, 330, 160, 40);

        btnMxMgmtRet.setText("Return");
        btnMxMgmtRet.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(177, 219, 246), 3, true));
        btnMxMgmtRet.addActionListener(this::btnMxMgmtRetActionPerformed);
        pnlMaintenanceManagement.add(btnMxMgmtRet);
        btnMxMgmtRet.setBounds(50, 520, 150, 40);

        cmbMxStaff.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlMaintenanceManagement.add(cmbMxStaff);
        cmbMxStaff.setBounds(92, 228, 114, 22);

        jLabel38.setBackground(new java.awt.Color(255, 255, 255));
        jLabel38.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 5));
        jLabel38.setOpaque(true);
        pnlMaintenanceManagement.add(jLabel38);
        jLabel38.setBounds(13, 86, 660, 500);

        cardPanel.add(pnlMaintenanceManagement, "maintenancemanagement");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 680, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 600, Short.MAX_VALUE)
        );

        cardPanel.add(jPanel1, "card14");

        jMenu1.setText("File");

        jMenuItem1.setText("Main Menu");
        jMenuItem1.addActionListener(this::jMenuItem1ActionPerformed);
        jMenu1.add(jMenuItem1);

        jMenuItem2.setText("Exit");
        jMenuItem2.addActionListener(this::jMenuItem2ActionPerformed);
        jMenu1.add(jMenuItem2);

        jMenuBar1.add(jMenu1);

        jMenu2.setText("Help");

        jMenuItem3.setText("About");
        jMenuItem3.addActionListener(this::jMenuItem3ActionPerformed);
        jMenu2.add(jMenuItem3);

        jMenuBar1.add(jMenu2);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(cardPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(cardPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnManagerOptionsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManagerOptionsActionPerformed
        Manager manager = pickUser("Manager", managerManager.getManagers());
        if (manager != null) {
            loggedManager = manager;
            managerLabel.setText("Logged in as: " + manager.getName());
            showCard("manager");
        }
    }//GEN-LAST:event_btnManagerOptionsActionPerformed

    private void btnStaffOptionsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffOptionsActionPerformed
        Staff staff = pickUser("Staff", staffManager.getAllStaff());
        if (staff != null) {
            loggedStaff = staff;
            staffLabel.setText("Logged in as: " + staff.getName());
            showCard("staff");
        }
    }//GEN-LAST:event_btnStaffOptionsActionPerformed

    private void btnTenantOptionsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTenantOptionsActionPerformed
        Tenant tenant = pickUser("Tenant", tenantManager.getTenants());
        if (tenant != null) {
            loggedTenant = tenant;
            tenantLabel.setText("Logged in as: " + tenant.getName());
            showCard("tenant");
        }
    }//GEN-LAST:event_btnTenantOptionsActionPerformed

    private void btnExitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExitActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btnExitActionPerformed

    private void btnMgrLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMgrLogoutActionPerformed
        showCard("home");
    }//GEN-LAST:event_btnMgrLogoutActionPerformed

    private void btnStaffLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffLogoutActionPerformed
        showCard("home");
    }//GEN-LAST:event_btnStaffLogoutActionPerformed

    private void btnTenLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTenLogoutActionPerformed
        showCard("home");
    }//GEN-LAST:event_btnTenLogoutActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        showCard("home");
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        System.exit(0);
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        JOptionPane.showMessageDialog(this, "Property Management System\nCSCI 2210 Final Project");
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void btnViewMxRequestsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewMxRequestsActionPerformed
        ArrayList<MaintenanceRequest> requests = requestManager.requestsForStaff(loggedStaff);
        if (requests == null || requests.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,"There are currently no maintenance requests.",
                    "No Requests",javax.swing.JOptionPane.INFORMATION_MESSAGE);
        } else {
            loadMaintenanceReqTXT(requests);
            showCard("staffoption1Panel");
        }
    }//GEN-LAST:event_btnViewMxRequestsActionPerformed

    private void ReturnBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ReturnBtnActionPerformed
        showCard("staff");
    }//GEN-LAST:event_ReturnBtnActionPerformed

    private void UpdateStatusBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UpdateStatusBTNActionPerformed
        ArrayList<MaintenanceRequest> requests = requestManager.requestsForStaff(loggedStaff);
        String[] reqChoices = new String[requests.size()];
        for (int i = 0; i < requests.size(); i++) {
            MaintenanceRequest r = requests.get(i);
            reqChoices[i] = (i + 1) + ". " + r.getIssue() + " (" + r.getStatus() + ")";
        }
        String pickedRequest = (String) javax.swing.JOptionPane.showInputDialog(
                this,"Select a maintenance request to update:","Update Request Status",javax.swing.JOptionPane.QUESTION_MESSAGE,
                null,reqChoices,reqChoices[0]);
        //if staff choses to cancel
        if (pickedRequest == null) {
            return;
        }
        String[] statusChoices = {"Open", "In Progress", "Done"};
        String newStatus = (String) javax.swing.JOptionPane.showInputDialog(
                this,"Select new status for:\n" + pickedRequest,"Choose New Status",
                javax.swing.JOptionPane.QUESTION_MESSAGE,null,statusChoices,statusChoices[1]);
        if (newStatus == null) {
            return;
        }
        int selectedIndex = Integer.parseInt(pickedRequest.split("\\.")[0]) - 1;
        MaintenanceRequest target = requests.get(selectedIndex);
        target.setStatus(newStatus);
        saveRequests();//saves to file
        loadMaintenanceReqTXT(requests);
        javax.swing.JOptionPane.showMessageDialog(this, "Status updated to: " + newStatus);
    }//GEN-LAST:event_UpdateStatusBTNActionPerformed

    private void BackBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BackBTNActionPerformed
        EditNameBTN.setVisible(false);
        EditPhoneBTN.setVisible(false);
        EditRoleBTN.setVisible(false);
        showCard("staff");
    }//GEN-LAST:event_BackBTNActionPerformed

    private void btnStaffViewInfoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffViewInfoActionPerformed
        LoggedinLBL.setText("Logged in: " + loggedStaff.getName());
        
        staffIdLBL.setText("Staff ID: " + loggedStaff.getID());
        staffNameLBL.setText("Name: " + loggedStaff.getName());
        staffPhoneLBL.setText("Phone: " + loggedStaff.getPhone());
        staffRoleLBL.setText("Role: " + loggedStaff.getRole());
        staffSupervisorLBL.setText("Supervisor: " + loggedStaff.getSupervisor());
        
        showCard("staffoption2Panel");
    }//GEN-LAST:event_btnStaffViewInfoActionPerformed

    private void EditModeBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EditModeBTNActionPerformed
        boolean show = !EditNameBTN.isVisible();
        EditNameBTN.setVisible(show);
        EditPhoneBTN.setVisible(show);
        EditRoleBTN.setVisible(show);
    }//GEN-LAST:event_EditModeBTNActionPerformed

    private void EditNameBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EditNameBTNActionPerformed
        String newName = javax.swing.JOptionPane.showInputDialog(this,"Enter new name:",loggedStaff.getName());
        if (newName != null && !newName.trim().isEmpty()) {
            loggedStaff.setName(newName.trim());
            saveStaff();
            staffNameLBL.setText("Name: " + loggedStaff.getName());
            LoggedinLBL.setText("Logged in: " + loggedStaff.getName());
        }
    }//GEN-LAST:event_EditNameBTNActionPerformed

    private void EditRoleBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EditRoleBTNActionPerformed
        String newRole = javax.swing.JOptionPane.showInputDialog(
                this,
                "Enter new role:",
                loggedStaff.getRole()
        );
        if (newRole != null && !newRole.trim().isEmpty()) {
            loggedStaff.setName(newRole.trim());
            saveStaff();
            staffRoleLBL.setText("Role: " + loggedStaff.getRole());
        }
    }//GEN-LAST:event_EditRoleBTNActionPerformed

    private void EditPhoneBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EditPhoneBTNActionPerformed
        String newPhone = javax.swing.JOptionPane.showInputDialog(
                this,
                "Enter new Phone:",
                loggedStaff.getPhone()
        );
        if (newPhone != null && !newPhone.trim().isEmpty()) {
            loggedStaff.setName(newPhone.trim());
            saveStaff();
            staffPhoneLBL.setText("Phone: " + loggedStaff.getPhone());
        }
    }//GEN-LAST:event_EditPhoneBTNActionPerformed

    private void btnAddManagerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddManagerActionPerformed
        refreshManagerTable();
        clearManagerFields();
        showCard("mgrmanagement");
    }//GEN-LAST:event_btnAddManagerActionPerformed

    private void btnMgrClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMgrClearActionPerformed
        clearManagerFields();
    }//GEN-LAST:event_btnMgrClearActionPerformed

    private void btnAddMgrActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddMgrActionPerformed
        String mgrIDText = fldMgrID.getText().trim();
        String mgrName = fldMgrName.getText().trim();
        String mgrPhone = fldMgrPhone.getText().trim();
        String mgrEmail = fldMgrEmail.getText().trim();
        
        if (mgrIDText.isEmpty() || mgrName.isEmpty() || mgrPhone.isEmpty() || mgrEmail.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter all information.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if ((mgrIDText + mgrName + mgrPhone + mgrPhone + mgrEmail).contains(",")) {
            JOptionPane.showMessageDialog(this, "Do not use commas in any field.", "Invalid character", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id;
        try {
            id = Integer.parseInt(mgrIDText);
        } catch(NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID must be an integer", "Invalid ID", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (findManager(id) != null) {
            JOptionPane.showMessageDialog(this, "ID " + id + " is already in use.", "Duplicate ID", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!mgrEmail.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        managerManager.addManager(new Manager(id, mgrName, mgrPhone, mgrEmail));
        saveManagers();
        refreshManagerTable();
        clearManagerFields();
        JOptionPane.showMessageDialog(this, "Manager " + mgrName + " added successfully.");    
    }//GEN-LAST:event_btnAddMgrActionPerformed

    private void btnRemoveMgrActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveMgrActionPerformed
        int row = tblManagers.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a manager in the table first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) managerTableModel.getValueAt(tblManagers.convertRowIndexToModel(row), 0);
        
        Manager selected = findManager(id);
        
        if (selected == null) return;
 
        if (selected == loggedManager) {
            JOptionPane.showMessageDialog(this, "You cannot remove yourself.",
                    "Not Allowed", JOptionPane.ERROR_MESSAGE);
            return;
        }
 
        ArrayList<Staff> supervised = new ArrayList<>();
        for (Staff staff : staffManager.getAllStaff()) {
            if (staff.getSupervisor() == selected) supervised.add(staff);
        }
        String message = "Remove " + selected.getName() + " (ID " + id + ")?";
        if (!supervised.isEmpty()) {
            message += "\nTheir " + supervised.size() + " staff member(s) will be reassigned to you.";
        }
        int answer = JOptionPane.showConfirmDialog(this, message, "Confirm Removal",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
 
        for (Staff staff : supervised) {
            loggedManager.addStaff(staff); // Manager.addStaff() also sets the supervisor
        }
        managerManager.removeManager(selected);
        saveManagers();
        if (!supervised.isEmpty()) saveStaff();
        refreshManagerTable();
        clearManagerFields();
    
    }//GEN-LAST:event_btnRemoveMgrActionPerformed

    private void btnMgrMgmtRetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMgrMgmtRetActionPerformed
        showCard("manager");
    }//GEN-LAST:event_btnMgrMgmtRetActionPerformed

    private void btnMxMgmtRetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMxMgmtRetActionPerformed
        showCard("manager");
    }//GEN-LAST:event_btnMxMgmtRetActionPerformed

    private void btnLeaseMgmtRetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLeaseMgmtRetActionPerformed
        showCard("manager");
    }//GEN-LAST:event_btnLeaseMgmtRetActionPerformed

    private void btnPropMgmtRetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPropMgmtRetActionPerformed
        showCard("manager");
    }//GEN-LAST:event_btnPropMgmtRetActionPerformed

    private void btnTenMgmtRetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTenMgmtRetActionPerformed
        showCard("manager");
    }//GEN-LAST:event_btnTenMgmtRetActionPerformed

    private void btnStaffMgmtRetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffMgmtRetActionPerformed
        showCard("manager");
    }//GEN-LAST:event_btnStaffMgmtRetActionPerformed

    private void btnStaffMgmtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffMgmtActionPerformed
        refreshStaffTable();
        clearStaffFields();
        showCard("staffmanagement");
    }//GEN-LAST:event_btnStaffMgmtActionPerformed

    private void btnTenantMgmtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTenantMgmtActionPerformed
        refreshTenantTable();
        clearTenantFields();
        showCard("tenantmanagement");
    }//GEN-LAST:event_btnTenantMgmtActionPerformed

    private void btnPropMgmtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPropMgmtActionPerformed
        refreshPropertyTable();
        clearPropertyFields();
        showCard("propertymanagement");
    }//GEN-LAST:event_btnPropMgmtActionPerformed

    private void btnLeaseManagementActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLeaseManagementActionPerformed
        refreshLeaseTable();
        clearLeaseFields();
        showCard("leasemanagement");
    }//GEN-LAST:event_btnLeaseManagementActionPerformed

    private void btnMaintenanceManagementActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMaintenanceManagementActionPerformed
        ArrayList<String> labels = new ArrayList<>();
        for (Staff s : staffManager.getAllStaff()) {
            labels.add(s.getName() + " (" + s.getRole() + ")");
        }
        cmbMxStaff.setModel(new javax.swing.DefaultComboBoxModel<>(labels.toArray(new String[0])));
        refreshRequestTable();
        showCard("maintenancemanagement");
    }//GEN-LAST:event_btnMaintenanceManagementActionPerformed

    private void btnStaffAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffAddActionPerformed
        String staffIDText = fldStaffID.getText().trim();
        String staffName = fldStaffName.getText().trim();
        String staffPhone = fldStaffPhone.getText().trim();
        Object roleItem = cmbStaffRole.getSelectedItem();
        String role = (roleItem == null) ? "" : roleItem.toString().trim();
 
        if (staffIDText.isEmpty() || staffName.isEmpty() || staffPhone.isEmpty() || role.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter all information.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ((staffIDText + staffName + staffPhone + staffPhone).contains(",")) {
            JOptionPane.showMessageDialog(this, "Do not use commas in any field.", "Invalid character", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id;
        try {
            id = Integer.parseInt(staffIDText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID must be an integer", "Invalid ID", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (findStaff(id) != null) {
            JOptionPane.showMessageDialog(this, "ID " + id + " is already in use.", "Duplicate ID", JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        Staff staff = new Staff(role, loggedManager, id, staffName, staffPhone);
        staffManager.addStaff(staff);
        loggedManager.addStaff(staff);
        saveStaff();
        refreshStaffTable();
        clearStaffFields();
        JOptionPane.showMessageDialog(this, "Staff member " + staffName + " added successfully.");
    }//GEN-LAST:event_btnStaffAddActionPerformed

    private void btnStaffClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffClearActionPerformed
        clearStaffFields();
    }//GEN-LAST:event_btnStaffClearActionPerformed

    private void btnStaffRemoveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffRemoveActionPerformed
        int id = selectedId(tblStaff);
        if (id == -1) {
            warn("Select a staff member in the table first.", "No Selection");
            return;
        }
        if (staffManager.getAllStaff().size() == 1) {
            warn("At least one staff member must remain in the system.", "Not Allowed");
            return;
        }
        Staff staff = findStaff(id);
        List<MaintenanceRequest> assigned = requestManager.requestsForStaff(staff);
        int open = 0;
        for (MaintenanceRequest r : assigned) {
            if (!r.getStatus().equalsIgnoreCase("Closed")) open++;
        }
 
        String message = "Remove " + staff.getName() + " (ID " + id + ") from staff?";
        if (open > 0) {
            message += "\nTheir " + open + " open maintenance request(s) will become unassigned.";
        }
        int answer = JOptionPane.showConfirmDialog(this, message, "Confirm Removal",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
 
        for (MaintenanceRequest r : assigned) {
            r.setAssignedStaff(null);
            if (!r.getStatus().equalsIgnoreCase("Closed")) r.setStatus("incomplete");
        }
        if (staff.getSupervisor() != null) staff.getSupervisor().getStaffList().remove(staff);
        staffManager.getAllStaff().remove(staff);
 
        saveStaff();
        if (!assigned.isEmpty()) saveRequests();
        refreshStaffTable();
        clearStaffFields();
    }//GEN-LAST:event_btnStaffRemoveActionPerformed

    private void btnPropClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPropClearActionPerformed
        clearPropertyFields();
    }//GEN-LAST:event_btnPropClearActionPerformed

    private void btnPropAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPropAddActionPerformed
        String address = fldPropAddress.getText().trim();
        String rentText = fldPropRent.getText().trim().replace("$", "");
        int beds = ((Number) spnPropBeds.getValue()).intValue();
        int baths = ((Number) spnPropBaths.getValue()).intValue();
 
        if (address.isEmpty() || rentText.isEmpty()) {
            warn("Please enter the address and monthly rent.", "Missing Information");
            return;
        }
        if ((address + rentText).contains(",")) {
            warn("Commas aren't allowed in the address.", "Invalid Character");
            return;
        }
        float rent;
        try {
            rent = Float.parseFloat(rentText);
        } catch (NumberFormatException e) {
            warn("Rent must be a number, like 1250 or 1250.50.", "Invalid Rent");
            return;
        }
        if (rent <= 0) {
            warn("Rent must be more than $0.", "Invalid Rent");
            return;
        }
        if (propertyManager.findProperty(address) != null) {
            warn("That address is already in the system.", "Duplicate Property");
            return;
        }
 
        Property property = new Property(address, rent, false);
        property.setSize(beds, baths);
        property.setRentRecord(new Rent(rent, rent, "1st of Month", null));
        propertyManager.addProperty(property);
        saveProperties();
        refreshPropertyTable();
        clearPropertyFields();
        JOptionPane.showMessageDialog(this, address + " was added.");
    }//GEN-LAST:event_btnPropAddActionPerformed

    private void btnTenClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTenClearActionPerformed
        clearTenantFields();
    }//GEN-LAST:event_btnTenClearActionPerformed

    private void btnTenAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTenAddActionPerformed
        String tenIDText = fldTenID.getText().trim();
        String tenName = fldTenName.getText().trim();
        String tenPhone = fldTenPhone.getText().trim();
        String tenEmail = fldTenEmail.getText().trim();
 
        if (tenIDText.isEmpty() || tenName.isEmpty() || tenPhone.isEmpty() || tenEmail.isEmpty()) {
            warn("Please fill in all four fields.", "Missing Information");
            return;
        }
        if ((tenIDText + tenName + tenPhone + tenEmail).contains(",")) {
            warn("Commas aren't allowed in any field.", "Invalid Character");
            return;
        }
        int id;
        try {
            id = Integer.parseInt(tenIDText);
        } catch (NumberFormatException e) {
            warn("The ID must be a whole number.", "Invalid ID");
            return;
        }
        if (tenantManager.findTenant(id) != null) {
            warn("Tenant ID " + id + " is already in use.", "Duplicate ID");
            return;
        }
        if (!tenEmail.contains("@")) {
            warn("Please enter a valid email address.", "Invalid Email");
            return;
        }
 
        Tenant tenant = new Tenant(id, tenName, tenPhone, tenEmail);
        tenantManager.addTenant(tenant);
        int choice = cmbTenProperty.getSelectedIndex(); // 0 is "None"
        if (choice > 0) {
            tenantPropertyChoices.get(choice - 1).setTenant(tenant); // also sets tenant.setProperty()
            saveProperties();
        }
        saveTenants();
        refreshTenantTable();
        clearTenantFields();
        JOptionPane.showMessageDialog(this, "Tenant " + tenName + " was added successfully.");
    }//GEN-LAST:event_btnTenAddActionPerformed

    private void btnTenRemoveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTenRemoveActionPerformed
        int id = selectedId(tblTenants);
        if (id == -1) {
            warn("Select a tenant in the table first.", "No Selection");
            return;
        }
        Tenant tenant = tenantManager.findTenant(id);
        if (tenant.getLease() != null) {
            warn(tenant.getName() + " has an active lease.\nUse \"Close Selected Lease\" on the Leases screen to move them out.",
                    "Active Lease");
            return;
        }
        if (tenantManager.getTenants().size() == 1) {
            warn("At least one tenant must remain in the system.", "Not Allowed");
            return;
        }
        String message = "Remove " + tenant.getName() + " (ID " + id + ")?";
        if (tenant.getProperty() != null) {
            message += "\n" + tenant.getProperty().getAddress() + " will become vacant.";
        }
        int answer = JOptionPane.showConfirmDialog(this, message, "Confirm Removal",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
 
        boolean hadProperty = tenant.getProperty() != null;
        if (hadProperty) tenant.getProperty().setTenant(null);
        tenantManager.getTenants().remove(tenant);
 
        saveTenants();
        if (hadProperty) saveProperties();
        refreshTenantTable();
        clearTenantFields();
    }//GEN-LAST:event_btnTenRemoveActionPerformed

    private void btnLeaseClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLeaseClearActionPerformed
        clearLeaseFields();
    }//GEN-LAST:event_btnLeaseClearActionPerformed

    private void btnLeaseCreateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLeaseCreateActionPerformed
        int tenantIndex = cmbLeaseTenant.getSelectedIndex();
        int propertyIndex = cmbLeaseProperty.getSelectedIndex();
        if (tenantIndex < 0) {
            warn("Every tenant already has a lease. Add a new tenant first.", "No Tenant Available");
            return;
        }
        if (propertyIndex < 0) {
            warn("There are no vacant properties. Add a property first.", "No Property Available");
            return;
        }
        String occupants = fldLeaseOccupants.getText().trim();
        String depositText = fldLeaseDeposit.getText().trim().replace("$", "");
        int term = ((Number) spnLeaseTerm.getValue()).intValue();
 
        if (depositText.isEmpty()) {
            warn("Please enter the security deposit.", "Missing Information");
            return;
        }
        if (occupants.contains(",")) {
            warn("Use semicolons instead of commas between occupant names.", "Invalid Character");
            return;
        }
        int deposit;
        try {
            deposit = Integer.parseInt(depositText);
        } catch (NumberFormatException e) {
            warn("The deposit must be a whole dollar amount, like 1500.", "Invalid Deposit");
            return;
        }
        if (deposit < 0) {
            warn("The deposit can't be negative.", "Invalid Deposit");
            return;
        }
        if (occupants.isEmpty()) occupants = "None";
 
        Tenant tenant = leaseTenantChoices.get(tenantIndex);
        Property property = leasePropertyChoices.get(propertyIndex);
 
        // If the tenant is moving from another property, free that one up first
        if (tenant.getProperty() != null && tenant.getProperty() != property) {
            tenant.getProperty().setTenant(null);
        }
 
        // Same steps as ManagerOptions.createNewLease(), for an existing tenant
        Lease lease = new Lease(loggedManager, tenant, occupants, property, term);
        lease.setSecurityDeposit(deposit);
        leaseManager.addLease(lease);
        leaseManagers.put(lease, loggedManager);
        tenant.setLease(lease);
        property.setTenant(tenant);
 
        saveLeases();
        saveTenants();
        saveProperties();
        refreshLeaseTable();
        clearLeaseFields();
        JOptionPane.showMessageDialog(this, "Lease created for " + tenant.getName() + " at " + property.getAddress() + ".");
    }//GEN-LAST:event_btnLeaseCreateActionPerformed

    private void btnLeaseCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLeaseCloseActionPerformed
        int id = selectedId(tblLeases);
        if (id == -1) {
            warn("Select a lease in the table first.", "No Selection");
            return;
        }
        Lease lease = allLeases().get(id - 1);
        Tenant tenant = tenantOf(lease);
        String who = (tenant == null) ? "this tenant" : tenant.getName();
        int answer = JOptionPane.showConfirmDialog(this,
                "Close the lease at " + lease.getAddress().getAddress() + "?\n"
                + who + " will be moved out and removed from the system.",
                "Confirm Move-Out", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
 
        // Same steps as ManagerOptions.closeLease()
        leaseManager.removeLease(lease);
        leaseManagers.remove(lease);
        lease.getAddress().setTenant(null);
        if (tenant != null) tenantManager.getTenants().remove(tenant);
 
        saveLeases();
        saveTenants();
        saveProperties();
        refreshLeaseTable();
        clearLeaseFields();
    }//GEN-LAST:event_btnLeaseCloseActionPerformed

    private void btnMxAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMxAssignActionPerformed
        MaintenanceRequest request = selectedRequest();
        if (request == null) return;
        if (request.getStatus().equalsIgnoreCase("Closed")) {
            warn("That request is already closed.", "Request Closed");
            return;
        }
        int staffIndex = cmbMxStaff.getSelectedIndex();
        if (staffIndex < 0) {
            warn("There are no staff members to assign. Add staff first.", "No Staff");
            return;
        }
        Staff staff = staffManager.getAllStaff().get(staffIndex);
        loggedManager.assignRequest(request, staff); // sets the staff member and status "Assigned"
        saveRequests();
        refreshRequestTable();
        JOptionPane.showMessageDialog(this, "Request assigned to " + staff.getName() + ".");
    }//GEN-LAST:event_btnMxAssignActionPerformed

    private void btnMxCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMxCloseActionPerformed
        MaintenanceRequest request = selectedRequest();
        if (request == null) return;
        if (request.getStatus().equalsIgnoreCase("Closed")) {
            warn("That request is already closed.", "Request Closed");
            return;
        }
        loggedManager.closeRequest(request); // sets status "Closed"
        saveRequests();
        refreshRequestTable();
    }//GEN-LAST:event_btnMxCloseActionPerformed

    private void btnViewFeedbackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewFeedbackActionPerformed
        List<CustomerFeedback> feedback = feedbackManager.getAllFeedback();
        if (feedback.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No feedback has been submitted yet.", "Tenant Feedback",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        javax.swing.table.DefaultTableModel model = readOnlyModel("#", "Tenant", "Rating", "Comments");
        int total = 0;
        for (int i = 0; i < feedback.size(); i++) {
            CustomerFeedback f = feedback.get(i);
            Tenant t = tenantManager.findTenant(f.getTenantID());
            String stars = "★".repeat(f.getRating()) + "☆".repeat(5 - f.getRating());
            String comments = f.getFeedback().isEmpty() ? "(no comments)" : f.getFeedback();
            model.addRow(new Object[] {i + 1, (t == null) ? "Former tenant" : t.getName(), stars, comments});
            total += f.getRating();
        }
        javax.swing.JTable table = new javax.swing.JTable();
        styleTable(table, model);
        table.getColumnModel().getColumn(2).setMaxWidth(110);
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(table);
        scroll.setPreferredSize(new java.awt.Dimension(620, 280));
 
        String average = String.format("Average rating: %.1f / 5  (%d responses)", (float) total / feedback.size(), feedback.size());
        JOptionPane.showMessageDialog(this, new Object[] {average, scroll}, "Tenant Feedback", JOptionPane.PLAIN_MESSAGE);
    }//GEN-LAST:event_btnViewFeedbackActionPerformed

    /**
     * Sets values of the manager table
     */
    private void refreshManagerTable() {
        managerTableModel.setRowCount(0);
        for (Manager manager : managerManager.getManagers()) {
            managerTableModel.addRow(new Object[] {manager.getID(), manager.getName(), manager.getPhone(), manager.getEmail()});
        }
    }
    
    /**
     * Empties entry fields
     */
    private void clearManagerFields() {
        fldMgrID.setText(String.valueOf(nextManagerID()));
        fldMgrName.setText("");
        fldMgrPhone.setText("");
        fldMgrEmail.setText("");
        tblManagers.clearSelection();
        fldMgrName.requestFocusInWindow();
    }
    
    /**
     * Sets next Manager User ID
     * @return next available manager ID
     */
    private int nextManagerID() {
        int max = 1000;
        
        for (Manager manager : managerManager.getManagers()) {
            if (manager.getID() > max) {
                max = manager.getID();
            }
        }
        return max + 1;
    }
    
    private void refreshStaffTable() {
        staffTableModel.setRowCount(0);
        for (Staff s : staffManager.getAllStaff()) {
            String supervisor = (s.getSupervisor() == null) ? "None" : s.getSupervisor().getName();
            staffTableModel.addRow(new Object[] {s.getID(), s.getName(), s.getPhone(), s.getRole(), supervisor});
        }
    }
 
    private void clearStaffFields() {
        fldStaffID.setText(String.valueOf(nextStaffID()));
        fldStaffName.setText("");
        fldStaffPhone.setText("");
        cmbStaffRole.setSelectedIndex(0);
        tblStaff.clearSelection();
    }
    
    private int nextStaffID() {
        int max = 2000;
        
        for (Staff staff : staffManager.getAllStaff()) {
            if (staff.getID() > max) {
                max = staff.getID();
            }
        }
        return max + 1;
    }
    
    private void refreshPropertyTable() {
        propertyTableModel.setRowCount(0);
        for (Property p : propertyManager.getProperties()) {
            String status = (p.getTenant() == null) ? "Vacant" : "Occupied - " + p.getTenant().getName();
            propertyTableModel.addRow(new Object[] {propertyId(p), p.getAddress(), money(p.getRent()),
                    p.getNumBed(), p.getNumBath(), status});
        }
    }
 
    private void clearPropertyFields() {
        fldPropAddress.setText("");
        fldPropRent.setText("");
        spnPropBeds.setValue(2);
        spnPropBaths.setValue(1);
        tblProperties.clearSelection();
    }
    
    private String money(float amount) {
        return String.format("$%,.2f", amount);
    }
    
    private void refreshTenantTable() {
        tenantTableModel.setRowCount(0);
        for (Tenant t : tenantManager.getTenants()) {
            String property = (t.getProperty() == null) ? "None" : t.getProperty().getAddress();
            String lease = (t.getLease() == null) ? "No" : "Yes";
            tenantTableModel.addRow(new Object[] {t.getID(), t.getName(), t.getPhone(), t.getEmail(), property, lease});
        }
    }
 
    /** Fills the property drop-down with "None" plus every vacant property. */
    private void refreshTenantPropertyChoices() {
        tenantPropertyChoices.clear();
        List<String> labels = new ArrayList<>();
        labels.add("None");
        for (Property p : propertyManager.getProperties()) {
            if (p.getTenant() == null) {
                tenantPropertyChoices.add(p);
                labels.add(p.getAddress());
            }
        }
        cmbTenProperty.setModel(new javax.swing.DefaultComboBoxModel<>(labels.toArray(new String[0])));
    }
 
    private void clearTenantFields() {
        fldTenID.setText(String.valueOf(nextTenantID()));
        fldTenName.setText("");
        fldTenPhone.setText("");
        fldTenEmail.setText("");
        refreshTenantPropertyChoices();
        tblTenants.clearSelection();
    }
    
    private int nextTenantID() {
        int max = 3000;
        
        for (Tenant tenant : tenantManager.getTenants()) {
            if (tenant.getID() > max) {
                max = tenant.getID();
            }
        }
        return max + 1;
    }
    
    private void refreshLeaseTable() {
        leaseTableModel.setRowCount(0);
        for (Lease lease : allLeases()) {
            Tenant t = tenantOf(lease);
            Manager m = leaseManagers.get(lease);
            leaseTableModel.addRow(new Object[] {leaseId(lease),
                    (t == null) ? "?" : t.getName(),
                    lease.getAddress().getAddress(),
                    (m == null) ? "?" : m.getName(),
                    lease.getTerm() + " months",
                    "$" + lease.getSecurityDeposit(),
                    lease.getOtherOccupants()});
        }
    }
 
    /** Tenant drop-down: only tenants who don't have a lease yet. */
    private void refreshLeaseTenantChoices() {
        leaseTenantChoices.clear();
        List<String> labels = new ArrayList<>();
        for (Tenant t : tenantManager.getTenants()) {
            if (t.getLease() == null) {
                leaseTenantChoices.add(t);
                labels.add(t.getID() + " - " + t.getName());
            }
        }
        cmbLeaseTenant.setModel(new javax.swing.DefaultComboBoxModel<>(labels.toArray(new String[0])));
        refreshLeasePropertyChoices();
    }
 
    /** Property drop-down: the chosen tenant's own property (if any) plus every vacant property. */
    private void refreshLeasePropertyChoices() {
        leasePropertyChoices.clear();
        List<String> labels = new ArrayList<>();
        int index = cmbLeaseTenant.getSelectedIndex();
        Tenant tenant = (index >= 0 && index < leaseTenantChoices.size()) ? leaseTenantChoices.get(index) : null;
        for (Property p : propertyManager.getProperties()) {
            if (p.getTenant() == null || p.getTenant() == tenant) {
                leasePropertyChoices.add(p);
                labels.add(p.getAddress() + "  (" + money(p.getRent()) + "/mo)");
            }
        }
        cmbLeaseProperty.setModel(new javax.swing.DefaultComboBoxModel<>(labels.toArray(new String[0])));
        if (tenant != null && tenant.getProperty() != null) {
            cmbLeaseProperty.setSelectedIndex(leasePropertyChoices.indexOf(tenant.getProperty()));
        }
    }
 
    private void clearLeaseFields() {
        refreshLeaseTenantChoices();
        fldLeaseOccupants.setText("");
        spnLeaseTerm.setValue(12);
        fldLeaseDeposit.setText("");
        tblLeases.clearSelection();
    }
    
    private void refreshRequestTable() {
        requestTableModel.setRowCount(0);
        List<MaintenanceRequest> requests = requestManager.getAllRequests();
        for (int i = 0; i < requests.size(); i++) {
            MaintenanceRequest r = requests.get(i);
            if (chkMxHideClosed.isSelected() && r.getStatus().equalsIgnoreCase("Closed")) continue;
            String staff = (r.getAssignedStaff() == null) ? "Unassigned" : r.getAssignedStaff().getName();
            requestTableModel.addRow(new Object[] {i + 1, r.getAddress().getAddress(), r.getDateOfRequest(),
                    r.getIssue(), r.getStatus(), staff});
        }
    }
 
    private MaintenanceRequest selectedRequest() {
        int id = selectedId(tblRequests);
        if (id == -1) {
            warn("Select a request in the table first.", "No Selection");
            return null;
        }
        return requestManager.getAllRequests().get(id - 1);
    }
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MainFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BackBTN;
    private javax.swing.JButton EditModeBTN;
    private javax.swing.JButton EditNameBTN;
    private javax.swing.JButton EditPhoneBTN;
    private javax.swing.JButton EditRoleBTN;
    private javax.swing.JLabel LoggedinLBL;
    private javax.swing.JTextArea MaintenanceReqTXT;
    private javax.swing.JButton ReturnBtn;
    private javax.swing.JButton UpdateStatusBTN;
    private javax.swing.JButton btnAddManager;
    private javax.swing.JButton btnAddMgr;
    private javax.swing.JButton btnExit;
    private javax.swing.JButton btnLeaseClear;
    private javax.swing.JButton btnLeaseClose;
    private javax.swing.JButton btnLeaseCreate;
    private javax.swing.JButton btnLeaseManagement;
    private javax.swing.JButton btnLeaseMgmtRet;
    private javax.swing.JButton btnLeaveFeedback;
    private javax.swing.JButton btnMaintenanceManagement;
    private javax.swing.JButton btnManagerOptions;
    private javax.swing.JButton btnMgrClear;
    private javax.swing.JButton btnMgrLogout;
    private javax.swing.JButton btnMgrMgmtRet;
    private javax.swing.JButton btnMxAssign;
    private javax.swing.JButton btnMxClose;
    private javax.swing.JButton btnMxMgmtRet;
    private javax.swing.JButton btnPayRent;
    private javax.swing.JButton btnPropAdd;
    private javax.swing.JButton btnPropClear;
    private javax.swing.JButton btnPropMgmt;
    private javax.swing.JButton btnPropMgmtRet;
    private javax.swing.JButton btnRemoveMgr;
    private javax.swing.JButton btnStaffAdd;
    private javax.swing.JButton btnStaffClear;
    private javax.swing.JButton btnStaffLogout;
    private javax.swing.JButton btnStaffMgmt;
    private javax.swing.JButton btnStaffMgmtRet;
    private javax.swing.JButton btnStaffOptions;
    private javax.swing.JButton btnStaffRemove;
    private javax.swing.JButton btnStaffViewInfo;
    private javax.swing.JButton btnSubmitMxReq;
    private javax.swing.JButton btnTenAdd;
    private javax.swing.JButton btnTenClear;
    private javax.swing.JButton btnTenLogout;
    private javax.swing.JButton btnTenMgmtRet;
    private javax.swing.JButton btnTenRemove;
    private javax.swing.JButton btnTenUpdateInfo;
    private javax.swing.JButton btnTenViewInfo;
    private javax.swing.JButton btnTenViewMxReq;
    private javax.swing.JButton btnTenantMgmt;
    private javax.swing.JButton btnTenantOptions;
    private javax.swing.JButton btnViewFeedback;
    private javax.swing.JButton btnViewLease;
    private javax.swing.JButton btnViewMxRequests;
    private javax.swing.JButton btnViewProperty;
    private javax.swing.JPanel cardPanel;
    private javax.swing.JCheckBox chkMxHideClosed;
    private javax.swing.JComboBox<String> cmbLeaseProperty;
    private javax.swing.JComboBox<String> cmbLeaseTenant;
    private javax.swing.JComboBox<String> cmbMxStaff;
    private javax.swing.JComboBox<String> cmbStaffRole;
    private javax.swing.JComboBox<String> cmbTenProperty;
    private javax.swing.JTextField fldLeaseDeposit;
    private javax.swing.JTextField fldLeaseOccupants;
    private javax.swing.JTextField fldMgrEmail;
    private javax.swing.JTextField fldMgrID;
    private javax.swing.JTextField fldMgrName;
    private javax.swing.JTextField fldMgrPhone;
    private javax.swing.JTextField fldPropAddress;
    private javax.swing.JTextField fldPropRent;
    private javax.swing.JTextField fldStaffID;
    private javax.swing.JTextField fldStaffName;
    private javax.swing.JTextField fldStaffPhone;
    private javax.swing.JTextField fldTenEmail;
    private javax.swing.JTextField fldTenID;
    private javax.swing.JTextField fldTenName;
    private javax.swing.JTextField fldTenPhone;
    private javax.swing.JPanel homePanel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel50;
    private javax.swing.JLabel jLabel51;
    private javax.swing.JLabel jLabel52;
    private javax.swing.JLabel jLabel53;
    private javax.swing.JLabel jLabel54;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel managerLabel;
    private javax.swing.JPanel managerPanel;
    private javax.swing.JPanel mgrManagement;
    private javax.swing.JPanel pnlLeaseManagement;
    private javax.swing.JPanel pnlMaintenanceManagement;
    private javax.swing.JPanel pnlPropertyManagement;
    private javax.swing.JPanel pnlStaffMgmt;
    private javax.swing.JPanel pnlTenantManagement;
    private javax.swing.JSpinner spnLeaseTerm;
    private javax.swing.JSpinner spnPropBaths;
    private javax.swing.JSpinner spnPropBeds;
    private javax.swing.JLabel staffIdLBL;
    private javax.swing.JLabel staffLabel;
    private javax.swing.JLabel staffNameLBL;
    private javax.swing.JPanel staffPanel;
    private javax.swing.JLabel staffPhoneLBL;
    private javax.swing.JLabel staffRoleLBL;
    private javax.swing.JLabel staffSupervisorLBL;
    private javax.swing.JPanel staffoption1Panel;
    private javax.swing.JPanel staffoption2Panel;
    private javax.swing.JTable tblLeases;
    private javax.swing.JTable tblManagers;
    private javax.swing.JTable tblProperties;
    private javax.swing.JTable tblRequests;
    private javax.swing.JTable tblStaff;
    private javax.swing.JTable tblTenants;
    private javax.swing.JLabel tenantLabel;
    private javax.swing.JPanel tenantPanel;
    private javax.swing.JLabel title;
    // End of variables declaration//GEN-END:variables
}