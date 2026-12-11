PropertyManagementSystem ReadMe:

Required Classes:
- MainFrame.java (Main GUI Class)
- MainFrame.form
- Main.java (Contains main method)
- Menu.java
- MainMenu.java
- ManagerSubMenu.java
- ManagerOptions.java
- Manager.java
- ManagerManager.java
- StaffSubMenu.java
- StaffOptions.java
- Staff.java
- StaffManager.java
- TenantSubMenu.java
- TenantOptions.java
- Tenant.java
- TenantManager.java
- CustomerFeedback.java
- CustomerFeedbackManager.java
- LeaseManager.java
- Lease.java
- Property.java
- PropertyManager.java
- Rent.java
- User.java
- MaintenanceRequest.java
- MaintenanceRequestManager.java

Required CSV Files for Persistent Storage:
- feedback.csv
- leases.csv
- maintenance_requests.csv
- managers.csv
- properties.csv
- rent_records.csv
- staff.csv
- tenants.csv
	*NOTE: managers, staff, and tentants CSV files will come pre-loaded with initial user 	information. Additional objects for the other CSV files can be constructed following the 	menus and prompts within the program.

Program Requirements:
	- Java 17 or newer
		*NOTE: Your system's Java version can be checked in a command prompt using:
						java -version

The program's executable Jar file will be stored in the project's Stage4 folder. Run the executable from this folder. The data folder stored alongside it contains the .csv files needed for initial and persistent information storage, allowing the program to allow the user to "pick up where they left off" when the program was last used. **NOTE: IT IS CRITICAL THE JAR FILE IS SAVED ALONGSIDE THIS DATA FOLDER. FAILURE TO DO SO WILL LEAD TO INCORRECT FUNCTIONING OF THE SYSTEM**

Options for running the program:
1.) Command line execution:
	- Navigate to the folder containing the Jar file using cd [File Path]
	- Run the file using the command: java -jar PropertyManagementSystem.jar
2.) Double click the executable file from the Stage4 folder
	- NOTE: Ensure Stage4 folder also contains data folder holding the above CSV files! This is 	  crucial for proper system function!