public class DateDetails {

    private String Day,Month,Year;
    
    public DateDetails(String date){

        try {
            String[] Date = date.split("\\.");
            Day = Date[0];
            Month = Date[1];
            Year = Date[2];

        } catch (Exception e) {
            Day = "X";
            Month = "X";
            Year = "X";
        }

    }
    public String getDay() {return Day;}
    public String getMonth() {return Month;}
    public String getYear() {return Year;}
}