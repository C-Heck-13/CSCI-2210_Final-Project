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
 
    private Manager loggedManager;
    private Staff loggedStaff;
    private Tenant loggedTenant;
 
    /**
     * Constructor method - Creates new form MainFrame
     */
    public MainFrame() {
        loadAllData();
        initComponents();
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
            rows.add(tenant.getID() + "," + tenant.getName() + "," + tenant.getPhone() + "," + tenant.getEmail() + "," + propId + ",");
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
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        cardPanel = new javax.swing.JPanel();
        homePanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btnManagerOptions = new javax.swing.JButton();
        btnStaffOptions = new javax.swing.JButton();
        btnTenantOptions = new javax.swing.JButton();
        btnExit = new javax.swing.JButton();
        managerPanel = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        managerLabel = new javax.swing.JLabel();
        btnAddManager = new javax.swing.JButton();
        btnRemoveManager = new javax.swing.JButton();
        btnAddProperty = new javax.swing.JButton();
        btnViewProperties = new javax.swing.JButton();
        btnViewTenants = new javax.swing.JButton();
        btnViewStaff = new javax.swing.JButton();
        btnAddStaff = new javax.swing.JButton();
        btnNewTenant = new javax.swing.JButton();
        btnNewLease = new javax.swing.JButton();
        btnViewLeases = new javax.swing.JButton();
        btnCloseLease = new javax.swing.JButton();
        btnAssignMxReq = new javax.swing.JButton();
        btnCloseMxReq = new javax.swing.JButton();
        btnViewFeedback = new javax.swing.JButton();
        btnMgrLogout = new javax.swing.JButton();
        staffPanel = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        staffLabel = new javax.swing.JLabel();
        btnViewMxRequests = new javax.swing.JButton();
        btnUpdateMxRequest = new javax.swing.JButton();
        btnStaffViewInfo = new javax.swing.JButton();
        btnStaffUpdateInfo = new javax.swing.JButton();
        btnStaffLogout = new javax.swing.JButton();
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
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        jMenuItem3 = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        cardPanel.setLayout(new java.awt.CardLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Property Management System (Name Pending)");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Please Select Your User Type:");

        btnManagerOptions.setText("Manager Options");
        btnManagerOptions.addActionListener(this::btnManagerOptionsActionPerformed);

        btnStaffOptions.setText("Staff Options");
        btnStaffOptions.addActionListener(this::btnStaffOptionsActionPerformed);

        btnTenantOptions.setText("Tenant Options");
        btnTenantOptions.addActionListener(this::btnTenantOptionsActionPerformed);

        btnExit.setText("Exit");
        btnExit.addActionListener(this::btnExitActionPerformed);

        javax.swing.GroupLayout homePanelLayout = new javax.swing.GroupLayout(homePanel);
        homePanel.setLayout(homePanelLayout);
        homePanelLayout.setHorizontalGroup(
            homePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(homePanelLayout.createSequentialGroup()
                .addGroup(homePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 665, Short.MAX_VALUE)
                    .addGroup(homePanelLayout.createSequentialGroup()
                        .addGroup(homePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(homePanelLayout.createSequentialGroup()
                                .addGap(194, 194, 194)
                                .addComponent(jLabel2))
                            .addGroup(homePanelLayout.createSequentialGroup()
                                .addGap(263, 263, 263)
                                .addGroup(homePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(btnManagerOptions, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnStaffOptions, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnTenantOptions, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnExit, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        homePanelLayout.setVerticalGroup(
            homePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(homePanelLayout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addGap(29, 29, 29)
                .addComponent(btnManagerOptions, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnStaffOptions, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnTenantOptions, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnExit, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(138, Short.MAX_VALUE))
        );

        cardPanel.add(homePanel, "home");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Manager Functions");

        managerLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        managerLabel.setForeground(new java.awt.Color(0, 255, 51));
        managerLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        managerLabel.setText("Logged in as: [     ]");

        btnAddManager.setText("Add New Manager");

        btnRemoveManager.setText("Remove Manager");

        btnAddProperty.setText("Add Property");

        btnViewProperties.setText("View Properties");

        btnViewTenants.setText("View Tenants");

        btnViewStaff.setText("View Staff");

        btnAddStaff.setText("Add New Staff");

        btnNewTenant.setText("Add New Tenant");

        btnNewLease.setText("Create New Lease");

        btnViewLeases.setText("View All Leases");

        btnCloseLease.setText("Close Out Lease");

        btnAssignMxReq.setText("Assign Maintenance Request");

        btnCloseMxReq.setText("Close Maintenance Request");

        btnViewFeedback.setText("View Tenant Feedback");

        btnMgrLogout.setText("Log Out");
        btnMgrLogout.addActionListener(this::btnMgrLogoutActionPerformed);

        javax.swing.GroupLayout managerPanelLayout = new javax.swing.GroupLayout(managerPanel);
        managerPanel.setLayout(managerPanelLayout);
        managerPanelLayout.setHorizontalGroup(
            managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, managerPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(btnViewProperties, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnAddProperty, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnAddManager, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnRemoveManager, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnViewTenants, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnNewLease, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnViewLeases, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnAddStaff, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNewTenant, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(managerPanelLayout.createSequentialGroup()
                        .addGap(45, 45, 45)
                        .addComponent(btnMgrLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 51, Short.MAX_VALUE))
                    .addComponent(btnViewStaff, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnCloseLease, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnAssignMxReq, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCloseMxReq, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnViewFeedback, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(66, 66, 66))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, managerPanelLayout.createSequentialGroup()
                .addGroup(managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(managerLabel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        managerPanelLayout.setVerticalGroup(
            managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(managerPanelLayout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(managerLabel)
                .addGap(59, 59, 59)
                .addGroup(managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnAddManager, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnViewStaff, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnCloseLease, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, managerPanelLayout.createSequentialGroup()
                            .addGap(40, 40, 40)
                            .addComponent(btnRemoveManager, javax.swing.GroupLayout.DEFAULT_SIZE, 41, Short.MAX_VALUE))
                        .addGroup(managerPanelLayout.createSequentialGroup()
                            .addGap(40, 40, 40)
                            .addComponent(btnAssignMxReq, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addComponent(btnAddStaff, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddProperty, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNewTenant, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCloseMxReq, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnViewFeedback, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnViewProperties, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNewLease, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(managerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnViewTenants, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)
                    .addComponent(btnViewLeases, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(56, 56, 56)
                .addComponent(btnMgrLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40))
        );

        cardPanel.add(managerPanel, "manager");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Staff Functions");

        staffLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        staffLabel.setForeground(new java.awt.Color(0, 255, 51));
        staffLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        staffLabel.setText("Logged in as: [     ]");

        btnViewMxRequests.setText("View Assigned Requests");

        btnUpdateMxRequest.setText("Update Assigned Requests");

        btnStaffViewInfo.setText("View Personal Info");

        btnStaffUpdateInfo.setText("Update Personal Info");

        btnStaffLogout.setText("Log Out");
        btnStaffLogout.addActionListener(this::btnStaffLogoutActionPerformed);

        javax.swing.GroupLayout staffPanelLayout = new javax.swing.GroupLayout(staffPanel);
        staffPanel.setLayout(staffPanelLayout);
        staffPanelLayout.setHorizontalGroup(
            staffPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(staffPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(staffPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(staffPanelLayout.createSequentialGroup()
                        .addGroup(staffPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(staffLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, staffPanelLayout.createSequentialGroup()
                        .addGap(0, 253, Short.MAX_VALUE)
                        .addGroup(staffPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, staffPanelLayout.createSequentialGroup()
                                .addGroup(staffPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(btnStaffUpdateInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnUpdateMxRequest)
                                    .addComponent(btnStaffViewInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnViewMxRequests, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(243, 243, 243))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, staffPanelLayout.createSequentialGroup()
                                .addComponent(btnStaffLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(277, 277, 277))))))
        );
        staffPanelLayout.setVerticalGroup(
            staffPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(staffPanelLayout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(staffLabel)
                .addGap(78, 78, 78)
                .addComponent(btnViewMxRequests, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnUpdateMxRequest, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnStaffViewInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnStaffUpdateInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(52, 52, 52)
                .addComponent(btnStaffLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(83, Short.MAX_VALUE))
        );

        cardPanel.add(staffPanel, "staff");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Tenant Functions");

        tenantLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tenantLabel.setForeground(new java.awt.Color(0, 255, 51));
        tenantLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        tenantLabel.setText("Logged in as: [     ]");

        btnSubmitMxReq.setText("Submit Maintenance Request");

        btnTenViewMxReq.setText("View Maintenance Requests");

        btnViewLease.setText("View Lease");

        btnViewProperty.setText("View Property");

        btnPayRent.setText("Pay Rent");

        btnLeaveFeedback.setText("Leave Feedback");

        btnTenViewInfo.setText("View Personal Information");

        btnTenUpdateInfo.setText("Update Personal Information");

        btnTenLogout.setText("Log Out");
        btnTenLogout.addActionListener(this::btnTenLogoutActionPerformed);

        javax.swing.GroupLayout tenantPanelLayout = new javax.swing.GroupLayout(tenantPanel);
        tenantPanel.setLayout(tenantPanelLayout);
        tenantPanelLayout.setHorizontalGroup(
            tenantPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tenantPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(tenantPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tenantLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
            .addGroup(tenantPanelLayout.createSequentialGroup()
                .addGap(144, 144, 144)
                .addGroup(tenantPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnTenViewInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnPayRent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnViewLease, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnSubmitMxReq, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(tenantPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnTenUpdateInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnLeaveFeedback, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnViewProperty, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnTenViewMxReq, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(148, 148, 148))
            .addGroup(tenantPanelLayout.createSequentialGroup()
                .addGap(288, 288, 288)
                .addComponent(btnTenLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        tenantPanelLayout.setVerticalGroup(
            tenantPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tenantPanelLayout.createSequentialGroup()
                .addGap(59, 59, 59)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tenantLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 71, Short.MAX_VALUE)
                .addGroup(tenantPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSubmitMxReq, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTenViewMxReq, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(tenantPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnViewLease, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnViewProperty, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(tenantPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPayRent, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLeaveFeedback, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(tenantPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTenViewInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTenUpdateInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(77, 77, 77)
                .addComponent(btnTenLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(57, 57, 57))
        );

        cardPanel.add(tenantPanel, "tenant");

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
            .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
    private javax.swing.JButton btnAddManager;
    private javax.swing.JButton btnAddProperty;
    private javax.swing.JButton btnAddStaff;
    private javax.swing.JButton btnAssignMxReq;
    private javax.swing.JButton btnCloseLease;
    private javax.swing.JButton btnCloseMxReq;
    private javax.swing.JButton btnExit;
    private javax.swing.JButton btnLeaveFeedback;
    private javax.swing.JButton btnManagerOptions;
    private javax.swing.JButton btnMgrLogout;
    private javax.swing.JButton btnNewLease;
    private javax.swing.JButton btnNewTenant;
    private javax.swing.JButton btnPayRent;
    private javax.swing.JButton btnRemoveManager;
    private javax.swing.JButton btnStaffLogout;
    private javax.swing.JButton btnStaffOptions;
    private javax.swing.JButton btnStaffUpdateInfo;
    private javax.swing.JButton btnStaffViewInfo;
    private javax.swing.JButton btnSubmitMxReq;
    private javax.swing.JButton btnTenLogout;
    private javax.swing.JButton btnTenUpdateInfo;
    private javax.swing.JButton btnTenViewInfo;
    private javax.swing.JButton btnTenViewMxReq;
    private javax.swing.JButton btnTenantOptions;
    private javax.swing.JButton btnUpdateMxRequest;
    private javax.swing.JButton btnViewFeedback;
    private javax.swing.JButton btnViewLease;
    private javax.swing.JButton btnViewLeases;
    private javax.swing.JButton btnViewMxRequests;
    private javax.swing.JButton btnViewProperties;
    private javax.swing.JButton btnViewProperty;
    private javax.swing.JButton btnViewStaff;
    private javax.swing.JButton btnViewTenants;
    private javax.swing.JPanel cardPanel;
    private javax.swing.JPanel homePanel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JLabel managerLabel;
    private javax.swing.JPanel managerPanel;
    private javax.swing.JLabel staffLabel;
    private javax.swing.JPanel staffPanel;
    private javax.swing.JLabel tenantLabel;
    private javax.swing.JPanel tenantPanel;
    // End of variables declaration//GEN-END:variables
}
