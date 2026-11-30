import java.util.ArrayList;
import java.util.Scanner;

/**
 * Class that executes the StaffOptions From StaffSubMenu
 * @author Hannah Travis
 * @author Edited by Connor Heck
 */
public class StaffOptions {
    
    private final Scanner scanner;
    private Staff staff;
    private final MaintenanceRequestManager requestManager;
    private StaffManager staffManager;

    /**
     * Constructor method - sets initial values for option processing
     * @param scanner user input scanner
     * @param staffManager manager passed for functional use
     * @param requestManager manager passed for function use
     */
    public StaffOptions(Scanner scanner, StaffManager staffManager, MaintenanceRequestManager requestManager) {
        this.scanner = scanner;
        this.staffManager = staffManager;
        this.requestManager = requestManager;
    }
    
    /**
     * Views maintenance requests assigned to specific staff members
     */
    public void viewMaintenanceReq() {
        
        ArrayList<MaintenanceRequest> myRequests = requestManager.requestsForStaff(staff);
        if (myRequests.isEmpty()) {
            System.out.println("No maintenance requests assigned to you.");
            return;
        }
        for (int i = 0; i < myRequests.size(); i++) {
            System.out.println("Request #" + (i + 1));
            myRequests.get(i).displayMaintenanceReqInfo();
        }
    }
    
    /**
     * Lets the staff member pick an assigned request and update its status
     */
    public void updateRequest() {

        ArrayList<MaintenanceRequest> myRequests = requestManager.requestsForStaff(staff);
        if (myRequests.isEmpty()) {
            System.out.println("No maintenance requests to update.");
            return;
        }
        
        requestManager.displayNumberedList(myRequests);
        System.out.print("Enter the number of the request you want to update: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice < 1 || choice > myRequests.size()) {
            System.out.println("Invalid selection.");
            return;
        }
        MaintenanceRequest selectedRequest = myRequests.get(choice - 1);
        
        System.out.println("Current Status: " + selectedRequest.getStatus());
        System.out.print("Enter new status: ");
        String newStatus = scanner.nextLine();
        staff.updateStatus(selectedRequest, newStatus);
        System.out.println("Status updated to: " + selectedRequest.getStatus());
    }
    
    /**
     * Prints the personal information for a staff member
     */
    public void viewPersonalInfo() {
        System.out.println("=========================================");
        System.out.println("           STAFF PERSONAL INFO           ");
        System.out.println("=========================================");
        staff.displayInfo();
        System.out.println("=========================================");
    }

    /**
     * Allows the staff member to Update their Personal information
     */
    public void updatePersonalInfo() {
        System.out.println("1. Name - " + staff.getName());
        System.out.println("2. Phone - " + staff.getPhone());
        System.out.println("3. Role - " + staff.getRole());

        System.out.println("Select the number you want to Update: ");
        int updChoice = scanner.nextInt();
        scanner.nextLine();

        switch (updChoice) {
            case 1:
                System.out.print("Enter new name: ");
                String newName = scanner.nextLine();
                staff.setName(newName);
                System.out.println("Name updated.");
                break;
            case 2:
                System.out.print("Enter new phone: ");
                String newPhone = scanner.nextLine();
                staff.setPhone(newPhone);
                System.out.println("Phone updated.");
                break;
            case 3:
                System.out.print("Enter new role: ");
                String newRole = scanner.nextLine();
                staff.setRole(newRole);
                System.out.println("Role updated.");
                break;
            default:
                System.out.println("Invalid option. Please try again.");
                break;
        }

    }
    
    /**
     * Assigns a staff member in a logged-in status
     * @param staff 
     */
    public void setStaff(Staff staff) {
        this.staff = staff;
    }
}
