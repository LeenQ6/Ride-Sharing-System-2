public abstract class Ride implements IRide{

   private static int idCounter=1;
   protected final int rideId;
   protected final ITimeSlot RTimeSlot;
   protected String pickupLocation;
   protected String dropoffLocation;
   protected IDriver driver;
   

   public Ride(int rideID, String pickupLocation ,String dropoffLocation ,ITimeSlot slot,IDriver driver){
   
      this.rideId=idCounter++;
      this.pickupLocation=pickupLocation;
      this.dropoffLocation=dropoffLocation;
      this.driver=driver;
      RTimeSlot=slot;
   
   }//end constructor

   
   public int getRideId(){
      return rideId;
   }

   
   public String getPickupLocation(){
      return pickupLocation;
   }

   
   
   public String getDropoffLocation(){
      return dropoffLocation;
   }
   
   
   public ITimeSlot getTimeSlot(){
      return RTimeSlot;
   }

   

   
   public IDriver getDriver(){
      return driver;
   }

   public abstract boolean hasRider(int riderId);
   

   
   public int compareTo(IRide other){
      return this.rideId-other.getRideId();
   }

   
   public String toString(){
      return "RideID: "+rideId+", From: "+pickupLocation+" To: "+dropoffLocation+", Pickup: "+RTimeSlot.getStart().format()+", Dropoff: "+RTimeSlot.getEnd().format()+", Driver: "+(driver !=null? driver.getName() : "None");
   
   }




}//end class