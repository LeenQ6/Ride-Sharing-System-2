public class RideSharingSystem implements IRideSharingSystem{

//Drivers
   IBST<Integer, IDriver> Drivers_by_Id;
   IBST<String, IDriver> Drivers_by_vehiclePlate;
   IBST<VehicleType, IBST<Integer, IDriver>> Drivers_by_vehicleType;
//Riders
   IBST<Integer, IRider> Riders_by_Id;
   IBST<String, IBST<Integer, IRider>> Riders_by_name;
   IBST<String, IBST<Integer, IRider>> Riders_by_homeCity;
//Rides
   BST<Integer, IRide> Rides_by_Id;
   IBST<String, IBST<Integer, IRide>> Rides_by_pickUp_location;
   IBST<IDateTime, IBST<Integer, IRide>> Rides_by_pickUp_Datetime;

   public RideSharingSystem (){
   //Drivers
      Drivers_by_Id = new BST<Integer, IDriver>();
      Drivers_by_vehiclePlate = new BST<String, IDriver>();
      Drivers_by_vehicleType = new BST<VehicleType, IBST<Integer, IDriver>>();
   //Riders
      Riders_by_Id = new BST<Integer, IRider>();
      Riders_by_name = new BST<String, IBST<Integer, IRider>>();
      Riders_by_homeCity = new BST<String, IBST<Integer, IRider>>();
   //Rides
      Rides_by_Id = new BST<Integer, IRide>();
      Rides_by_pickUp_location = new BST<String, IBST<Integer, IRide>>();
      Rides_by_pickUp_Datetime = new BST<IDateTime, IBST<Integer, IRide>>();
   }
   //insert the ride in the three ride indexes 
   private void addRideToIndexes(IRide ride){
      Rides_by_Id.insert(ride.getRideId(),ride);
   
      String loc=ride.getPickupLocation();
      if(Rides_by_pickUp_location.findKey(loc)){
         Rides_by_pickUp_location.retrieve().insert(ride.getRideId(),ride);
      }//end if
      else{
         IBST<Integer,IRide> inner=new BST<Integer, IRide>();
         inner.insert(ride.getRideId(),ride);
         Rides_by_pickUp_location.insert(loc,inner);
      
      }//end else
   
      IDateTime time=ride.getTimeSlot().getStart();
      if(Rides_by_pickUp_Datetime.findKey(time)){
         Rides_by_pickUp_Datetime.retrieve().insert(ride.getRideId(),ride);
      
      }//end if
      else{
         IBST<Integer,IRide> inner=new BST<Integer,IRide>();
         inner.insert(ride.getRideId(),ride);
         Rides_by_pickUp_Datetime.insert(time,inner);
      }//end else
   }//end method
   
   //remove the ride in the three ride indexes 
   private void removeRideFromIndexes(IRide ride){
      Rides_by_Id.removeKey(ride.getRideId());
   
      String loc=ride.getPickupLocation();
      if(Rides_by_pickUp_location.findKey(loc)){
         IBST<Integer,IRide> inner=Rides_by_pickUp_location.retrieve();
         inner.removeKey(ride.getRideId());
         if(inner.empty())
            Rides_by_pickUp_location.removeKey(loc);
      }//end if
   
      IDateTime time=ride.getTimeSlot().getStart();
      if(Rides_by_pickUp_Datetime.findKey(time)){
         IBST<Integer,IRide> inner=Rides_by_pickUp_Datetime.retrieve();
         inner.removeKey(ride.getRideId());
         if(inner.empty())
            Rides_by_pickUp_Datetime.removeKey(time);
      
      }//end if
   
   
   }//end method
   public boolean cancelRide(int rideId){
   
   boolean exist=Rides_by_Id.findKey(rideId);
   if(!exist)
   return false;
   else
   {
   IRide ride=Rides_by_Id.retrieve();
   ride.getDriver().getSchedule().removeKey(ride.getTimeSlot());
   if(ride instanceof PrivateRide){
   ((PrivateRide) ride).getRider().getSchedule().removeKey(ride.getTimeSlot());
   
   }//end if
   else{
   LinkedList<IRider>Ride_participants=((SharedRide) ride).getParticipants();
   if(!Ride_participants.empty()){
   Ride_participants.findfirst();
   while(true){
   Ride_participants.retrieve().getSchedule().removeKey(ride.getTimeSlot());
   
   if(Ride_participants.last())
   break;
   else
   Ride_participants.findnext();
   
   
   
   }//end while
   
   
   
   }//end if
   
   }//end inner else
   removeRideFromIndexes(ride);
   return true;
   }//end else
   
   
   
   
   
   
   }//end method
   
}//end class
