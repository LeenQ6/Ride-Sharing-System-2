public class PrivateRide extends Ride implements IPrivateRide{
   private final IRider rider;

   public PrivateRide(int rideId, String pickupLocation,String dropoffLocation, ITimeSlot timeSlot ,IRider rider, IDriver driver){
      super(rideId, pickupLocation, dropoffLocation,timeSlot, driver);
      this.rider=rider;
   
   }

   public IRider getRider(){
      return rider;
   }


   public boolean hasRider(int riderId){
      return rider !=null && rider.getId()==riderId;
   }

   public String toString(){
      return "PrivateRide[" +super.toString()+", Rider: "+(rider !=null? rider.getName() :"None") +"]";
   }


}//end class