public class Staff {
    private String name,surname,adress,phone,gender,birthdate,City,District,task;
    public double salary;
      
    public Staff(String inputName, String inputSurname, String inputAdress, String inputPhone, String inputGender,
     String inputBirthdate, String inputCity, String inputDistrict, String inputTask, double inputSalary){
        name = inputName;
        surname = inputSurname;
        adress = inputAdress;
        phone = inputPhone;
        gender = inputGender;
        birthdate = inputBirthdate;
        City = inputCity;
        District = inputDistrict;
        task = inputTask;
        salary = inputSalary;
    }

    public String getName() {return name; }
    public String getSurname() {return surname; }
    public String getAdress() {return adress; }    
    public String getPhone() {return phone; }
    public String getGender() {return gender; }
    public String getBirthdate() {return birthdate; }
    public String getCity() {return City; }
    public String getDistrict() {return District; }
    public String getTask() {return task; }
    public double getSalary() {return salary; }
    public Staff(){}

}

