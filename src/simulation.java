
public class simulation {

	
	private static simulation[] Hoteldays = null;
	public static int [] CustomerAdet = new int[366];
	public static double [] satisfactionrate = new double[366];
	public static double averagesatisfaction = 0;
	public static double totalsatisfaction = 0;
	public static int arrivedaycounter =0;
	
		public static void simulationdays(String arrivedate, String departureday) {

			System.out.println("\nSIMULATION\n");
			int[] Hoteldays = new int[Reservation.returnDays(departureday) - Reservation.returnDays(arrivedate) + 1];

			String[] arrive = arrivedate.split("\\.");
			int intarrive = Integer.parseInt(arrive[0]);
			arrivedaycounter = Reservation.returnDays(arrivedate);
			System.out.print("\nDays            :");
			for (int i = 0; i <= Reservation.returnDays(departureday) - Reservation.returnDays(arrivedate); i++) {

				Hoteldays[i] = intarrive;
				arrivedaycounter++;
				intarrive++;

				for(int j = 0 ;j<12;j++) {
					if (arrivedaycounter - months[j] == 1)
						intarrive = 1;
				}

				System.out.print(String.format("%9d", Hoteldays[i]));
			}

			System.out.print("\nCustomers       :");
			CustomersForDay(arrivedate, departureday);
			System.out.print("\nSatisfaction    :");
			Satisfaction(arrivedate, departureday);
			averagesatisfaction(arrivedate,departureday);
		}
		
		public static int [] months = { 31, 60, 91, 121, 152, 182, 213, 244, 274, 305, 335, 366 };
		public static void CustomersForDay(String arrivedate, String departureday) {
			
			for (int i = 0; i <= Reservation.returnDays(departureday) - Reservation.returnDays(arrivedate); i++) {
			CustomerAdet[Reservation.returnDays(arrivedate) + i - 1] =Reservation.getTotalCustomer()[Reservation.returnDays(arrivedate) + i - 1];
			// System.out.print(CustomerAdet[Reservation.returnDays(arrivedate) + i - 1]+ "      ");
			System.out.print(String.format("%9d", CustomerAdet[Reservation.returnDays(arrivedate) + i - 1]));
			
			}
		}
		
		public static void Satisfaction(String arrivedate, String departureday) {

            for (int i = 0; i <= Reservation.returnDays(departureday) - Reservation.returnDays(arrivedate); i++) {
                if((CustomerAdet[Reservation.returnDays(arrivedate) + i - 1])!= 0) {
                satisfactionrate[i] = ((StaffData.getCountHousekeeper()*300)/(CustomerAdet[Reservation.returnDays(arrivedate) + i - 1]));             
                if(satisfactionrate[i] >100)
                	satisfactionrate[i] = 100;
				totalsatisfaction += satisfactionrate[i];
                System.out.print(String.format("%8d%%", (int)satisfactionrate[i]));
                }
                else {
                    System.out.print("-"+"\t");
                }
            }
        }

        public static void averagesatisfaction(String arrivedate, String departureday) {

            averagesatisfaction = totalsatisfaction /(Reservation.returnDays(departureday) - Reservation.returnDays(arrivedate) + 1);
            if(averagesatisfaction !=0.0) {
                if(averagesatisfaction >100)
                	averagesatisfaction = 100;
                System.out.println(String.format("\nAverage Satisfaction = %3.2f%%", averagesatisfaction));
            }
            else
                System.out.print("-"+"\t");
		}
	
		public static simulation[] getHoteldays() {
			return Hoteldays;
		}
		public static void setHoteldays(simulation[] hoteldays) {
			Hoteldays = hoteldays;
		}
	
}