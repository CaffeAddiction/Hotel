public class Customers
{
    private String name,surname,adress,phone,gender,birthdate,City,district;

    public Customers(String inputName, String inputSurname, String inputAdress, String inputPhone, String inputGender,
     String inputBirthdate, String InputDistrict,String InputCity){
        name = inputName;
        surname = inputSurname;
        adress = inputAdress;
        phone = inputPhone;
        gender = inputGender;
        birthdate = inputBirthdate;
        district = InputDistrict;
        City = InputCity;
    }

    public String getName() {return name; }
    public String getSurname() {return surname; }
    public String getAdress() {return adress; }    
    public String getPhone() {return phone; } //TUm telefon numarasını çeker
    public String getGender() {return gender; }
    public String getBirthdate() {return birthdate; }
    public String getDistrict() {return district; }
    public String getCity() {return City; }
    
}