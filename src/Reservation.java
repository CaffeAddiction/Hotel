public class Reservation {
	private String dateofarrival;
	private String dateofdeparture;
	private int Room_id;
	private int Customer_id;
	private static Reservation[][] reservationDates = new Reservation[HotelApp.getRoomCapacity()][366];
	public static int[]  TotalCustomer = new int [366]; 
		

	public Reservation(int Customer_id, int Room_id, String dateofarrival, String dateofdeparture) {
		this.dateofarrival = dateofarrival;
		this.dateofdeparture = dateofdeparture;
		this.Customer_id = Customer_id;
		this.Room_id = Room_id;			
	}
	
	public static void getStatistics(){
		System.out.println("\nSTATISTICS\n");
		System.out.println("\n1 - The most reserved room = " + MostReservedRoom());
		System.out.println("2 -" + BestCustomer());
		System.out.print("3 - Income = ");
		boolean isReserved = false;

		for(int i = 0; i < RoomData.Room_id; i++){	
			int ReservedCount = 0;	
			isReserved = false;
			for(int j = 0; j < 366; j++){
				if (reservationDates[i][j] != null){
					isReserved = true;
					ReservedCount++;
				}
			}
			if (isReserved){
				if (ReservedCount * RoomData.room[i].getPrice() != 0){
					if (i != 0){System.out.print(" + " + ReservedCount * RoomData.room[i].getPrice());}
					else {System.out.print( ReservedCount * RoomData.room[i].getPrice());}}}
		}

		System.out.print(" = " + getIncome() + "\n");
		System.out.println(String.format("	   Salary = %.2f", StaffData.TotalSalary() * 12));
		System.out.println(String.format("	   Constant Expenses = %d", 10000 * 12));
		System.out.println(String.format("	   Profit = %d - %d - %d = %d", (int)getIncome(), (int)StaffData.TotalSalary() * 12,
		120000, (int)getProfit()));

		System.out.println("4 - Monthly Occupancy Rates: ");
		getOccupancy();
	}

	public static int returnDays(String date) {
		int returnn= 0;
		String[] Datedays = date.split("\\.");
		switch (Integer.parseInt(Datedays[1])) {
		case 1:
			returnn =  Integer.parseInt(Datedays[0]);
			break;
		case 2:
			returnn =  Integer.parseInt(Datedays[0]) + 31;
			break;
		case 3:
			returnn =  Integer.parseInt(Datedays[0]) + 60;
			break;
		case 4:
			returnn =  Integer.parseInt(Datedays[0]) + 91;
			break;
		case 5:
			returnn =  Integer.parseInt(Datedays[0]) + 121;
			break;
		case 6:
			returnn =  Integer.parseInt(Datedays[0]) + 152;
			break;
		case 7:
			returnn =  Integer.parseInt(Datedays[0]) + 182;
			break;
		case 8:
			returnn =  Integer.parseInt(Datedays[0]) + 213;
			break;
		case 9:
			returnn =  Integer.parseInt(Datedays[0]) + 244;
			break;
		case 10:
			returnn =  Integer.parseInt(Datedays[0]) + 274;
			break;
		case 11:
			returnn =  Integer.parseInt(Datedays[0]) + 305;
			break;
		case 12:
			returnn =  Integer.parseInt(Datedays[0]) + 335;
			break;
		}
		return returnn ;
	}

	public static double getIncome() {
		double income = 0;
		for(int i = 0; i < RoomData.Room_id; i++){
			int reservedCounter = 0;
			for(int j = 0; j < 366; j++){
				if (reservationDates[i][j] != null){
					reservedCounter+=1;
				}
			}
			// System.out.println(reservedCounter + " " + RoomData.room[i].getPrice()); //test
			income += reservedCounter * RoomData.room[i].getPrice();
		}
		return income;
	}

	public static int MostReservedRoom(){
		int reservedCounterTemp = 0;
		int mostreserved = 0;

		for(int i = 0; i < RoomData.Room_id; i++){
			int reservedCounter = 0;

			for(int j = 0; j < 366; j++){
				if (reservationDates[i][j] != null){
					reservedCounter+=1;
				}
			}
			if (reservedCounter >= reservedCounterTemp){
				mostreserved = i + 1;
				reservedCounterTemp = reservedCounter;
			}
		}
		return mostreserved;
	}

	public static double getProfit(){
		double profit = getIncome() - 12 * StaffData.TotalSalary() - 120000;
		return profit;
	}

	public static void getOccupancy(){
		int[] MonthlyOccupancy = new int[12];
		int[] NumberofRooms = new int[12];
		int[] Months = {31,29,31,30,31,30,31,31,30,31,30,31};
		int ReservedCount = 0;
		
		for(int i = 0; i < RoomData.Room_id; i++){
			boolean isused = false;
			for(int j = 0; j < 366; j++){
				if (reservationDates[i][j] != null){ReservedCount++;isused = true;}

				switch (j) {
					case 30:
						MonthlyOccupancy[0] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[0]+=1;isused = false;}
						break;
					case 59:
						MonthlyOccupancy[1] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[1]+=1;isused = false;}
						break;
					case 90:
						MonthlyOccupancy[2] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[2]+=1;isused = false;}
						break;	
					case 120:
						MonthlyOccupancy[3] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[3]+=1;isused = false;}
						break;	
					case 151:
						MonthlyOccupancy[4] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[4]+=1;isused = false;}
						break;	
					case 181:
						MonthlyOccupancy[5] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[5]+=1;isused = false;}
						break;	
					case 212:
						MonthlyOccupancy[6] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[6]+=1;isused = false;}
						break;	
					case 243:
						MonthlyOccupancy[7] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[7]+=1;isused = false;}
						break;	
					case 273:
						MonthlyOccupancy[8] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[8]+=1;isused = false;}
						break;	
					case 304:
						MonthlyOccupancy[9] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[9]+=1;isused = false;}
						break;	
					case 334:
						MonthlyOccupancy[10] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[10]+=1;isused = false;}
						break;	
					case 365:
						MonthlyOccupancy[11] += ReservedCount; ReservedCount = 0;
						if (isused){NumberofRooms[11]+=1;isused = false;}
						break;	
					default:
						break;
				}
			}
		}
		System.out.println(String.format("%-5d %-5d %-5d %-5d %-5d %-5d %-5d %-5d %-5d %-5d %-5d %-5d", 1, 2, 3, 4, 5,
		6, 7, 8, 9, 10, 11, 12));

		for (int k = 0; k < 12; k++){
			try {
			MonthlyOccupancy[k] = (100 * MonthlyOccupancy[k]) / (Months[k] * RoomData.Room_id);
			}
			catch (ArithmeticException e){
				MonthlyOccupancy[k] = 0;
			}
			System.out.print(String.format("%-5d ", MonthlyOccupancy[k]));
		}
		
	}
	public static String BestCustomer(){
		int BestCustomer,MostReserved,DayCount; BestCustomer = MostReserved = DayCount = 0;

		for(int i = 0; i < CustomerData.Customer_id; i++){
			DayCount = 0;
			for(int j = 0; j < RoomData.Room_id; j++){
				for (int k = 0; k < 366; k++){
					if (reservationDates[j][k] != null){
						if (reservationDates[j][k].getCustomer_id() == i + 1){
							DayCount++;
						}
					}
				}
			}	
			if (DayCount >= MostReserved){MostReserved = DayCount; BestCustomer = i;}
		}
		return (" Best customer is: Customer-" + (BestCustomer + 1) + " " + CustomerData.customer[BestCustomer].getName() + 
		" " + CustomerData.customer[BestCustomer].getSurname() + " " + MostReserved + " Days");
	}

	public static void searchRoom(String Date1,String Date2){
		boolean isAvailable = true;
		for (int i = 0; i < RoomData.Room_id  - 1; i++){
			isAvailable = true;
			for (int j = returnDays(Date1) - 1; j < returnDays(Date2) - 1; j++ ){
				if(reservationDates[i][j] != null){
					isAvailable = false;
					break;
				}
			}
			if (isAvailable){System.out.println("Room: " + (i+1) + " " + RoomData.room[i].getType() +  " " + RoomData.room[i].getAC() +
			 " " + RoomData.room[i].getB() + " " + RoomData.room[i].getPrice() + "TL"); }
		}
		System.out.println(" ");
	}

	public int getCustomer_id() {
		return Customer_id;
	}

	public int getRoom_id() {
		return Room_id;
	}

	public String dateofarrival() {
		return dateofarrival;
	}

	public String dateofdeparture() {
		return dateofdeparture;
	}

	public static void listReservation() {
		  int temp= 0;
    	  for(int i = 0 ; i < HotelApp.getRoomCapacity() ; i++) {   		
    		  for(int k = 0 ; k < 366 ; k++) {   			    		  
    			  if (reservationDates[i][k] != null){
    				  if(temp != reservationDates [i][k].Customer_id) {
    					  
        				  System.out.println("Room: " + reservationDates [i][k].Room_id +"   "+ 
						  CustomerData.customer[reservationDates[i][k].Customer_id - 1].getName() +
						   " " + CustomerData.customer[reservationDates[i][k].Customer_id - 1].getSurname() +
						   "    "+reservationDates[i][k].dateofarrival +" - "+ reservationDates[i][k].dateofdeparture+"\n");
            			  temp = reservationDates [i][k].Customer_id;				
    				  }

    			  }  
			     			     			      		    			  
    		  }
    		  
    	  }    	    	
       }

	public static void addReservation(int Customer_id, int Room_id, String dateofarrival, String dateofdeparture) {
        int Stay = returnDays(dateofdeparture) - returnDays(dateofarrival);

        boolean isEmpty = true;

        for (int i = returnDays(dateofarrival) - 1; i < returnDays(dateofdeparture) - 1; i++){
            if (reservationDates[Room_id - 1][i] != null){
                isEmpty = false;
                System.out.println("Room has already  been reserved.\n");
                break;
            }
            else if(Room_id > RoomData.Room_id){
                isEmpty = false;
                System.out.println("Room does not exist.\n");
                break;
            }
        }

        if (isEmpty){


            for(int j = 0; j < Stay; j++){
                reservationDates[Room_id - 1][returnDays(dateofarrival) + j - 1] = new Reservation(Customer_id, Room_id, dateofarrival, dateofdeparture);
                TotalCustomer[returnDays(dateofarrival) + j - 1]++;
            }
            setTotalCustomer(TotalCustomer);
            System.out.println("\nRoom reserved.\n");

        }
    }
	public static int[] getTotalCustomer() {
        return TotalCustomer;
    }


    public static void setTotalCustomer(int [] totalCustomer) {

            for(int i = 0 ; i<TotalCustomer.length;i++) {
                TotalCustomer[i] = totalCustomer[i];
            }

        }
}