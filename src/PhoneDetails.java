    public class PhoneDetails {//SADECE TURK NUMARASI ISE CALISIR

        private String Number,CityCode,CountryCode;

        public PhoneDetails(String phone){

            try {
                CountryCode = phone.substring(0,3);
                CityCode = phone.substring(3,6); 
                Number = phone.substring(6,13);

            } catch (Exception e) {
                CountryCode = "X";
                CityCode = "X";
                Number = "X";
            }

        }
        public String getCountryCode() {return CountryCode;}
        public String getCityCode() {return CityCode;}
        public String getNumber() {return Number;}
    }