

	public class Driver extends Person implements IDriver{
		private final String vehiclePlate ; 
		private final VehicleType vehicleType ;

		public Driver(int id , String name , String phoneNumber , String vehiclePlate , VehicleType vehicleType ){
		super(id , name , phoneNumber);
		validVehiclePlate(vehiclePlate); 
      this.vehiclePlate = vehiclePlate;
		this.vehicleType = vehicleType;}

		public String getVehiclePlate(){
		return vehiclePlate;}

		public void validVehiclePlate(String vehiclePlate){
		if (vehiclePlate == null || vehiclePlate.length() != 7)
		throw new IllegalArgumentException("The Vehicle Plate Must Consist of 3 Uppercase Letters Followed by 4 Digits");

		for ( int i = 0 ; i < 3 ; i++)
		if ( !Character.isUpperCase(vehiclePlate.charAt(i)))
		throw new IllegalArgumentException("The Vehicle Plate Must Start With 3 Uppercase Letters");


		for ( int i = 3 ; i < 7 ; i++)
		if ( !Character.isDigit(vehiclePlate.charAt(i)))
		throw new IllegalArgumentException("The Vehicle Plate Must End With 4 Digits");
      } 

		public VehicleType getVehicleType(){
		return vehicleType;}

		public int compareTo(IDriver other){
		return this.id - other.getId();}

		public String toString(){
		return super.toString()+", vehicle Plate: " +vehiclePlate+", vehicle Type: " +vehicleType;}
		}
