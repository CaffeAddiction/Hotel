public class StaffData {

    private static Staff[] employee;
    private static int Employee_id,CountReceptionist,CountAdministrator,CountHousekeeper,countEmployees;

    public StaffData(){
        employee = new Staff[500];
        Employee_id = CountAdministrator = CountHousekeeper = CountReceptionist = countEmployees = 0;
    }

    public void addEmployee(Staff id){
        if (countEmployees >= HotelApp.getStaffCapacity()){
            System.out.println("Can not add more employees.");
        }
        else{
            employee[Employee_id] = id;
            Employee_id++;
            countEmployees++;
            System.out.println("\nEmployee added.\n");
        }
    }

    public static boolean isWorking(){
        for (int i = 0; i < Employee_id; i++){
            if(employee[i].getTask() != null){
                if(employee[i].getTask().equalsIgnoreCase("administrator") || employee[i].getTask().equalsIgnoreCase("admin") ){CountAdministrator++;}
                else if(employee[i].getTask().equalsIgnoreCase("receptionist") ){CountReceptionist++;}
                else if(employee[i].getTask().equalsIgnoreCase("housekeeper")){CountHousekeeper++;}
            }
        }
        if (CountAdministrator >= 1 && CountHousekeeper >= 1 && CountReceptionist >= 1){return true;}
        else{return false;}
    }

    public static int getCountAdministrator() {
        return CountAdministrator;
    }
    public static int getCountHousekeeper() {
        return CountHousekeeper;
    }
    public static int getCountReceptionist() {
        return CountReceptionist;
    }

    public static double TotalSalary(){
        double totalsalary = 0;

        for(int i = 0; i < Employee_id; i++){
            totalsalary += employee[i].getSalary();
        }
        return totalsalary;
    }

    public void deleteEmployee(int id){
        id -= 1;
        employee[id] = new Staff();
        System.out.println(String.format("\nEmployee %d deleted\n",(id + 1)));
        countEmployees--;
    }
    

    public static int getEmployeeCount() { return Employee_id; }
    public static Staff getEmployee(int i) { return employee[i]; }

    public void list(){
        
        if(Employee_id == 0)
            System.out.println("There are no employees.\n");

        else {
            System.out.println("\n++++++ Employees List ++++++\n");
            for(int i = 0; i < Employee_id; i++){
                if (employee[i].getName() != null){

                System.out.println(String.format("    Employee #%d %s %s %-10s %-10s %-10s", (i + 1), employee[i].getName(), employee[i].getSurname(),
                employee[i].getGender(), employee[i].getBirthdate(), employee[i].getTask()));

                }
            }
        }
    }
}