public class SharedRide extends Ride implements ISharedRide{

   private IBST<Integer,IRider> participants;

   public SharedRide(int rideId,String pickupLocation, String dropoffLocation ,ITimeSlot timeSlot, IDriver driver){
   
      super(rideId, pickupLocation, dropoffLocation,timeSlot, driver);
      participants=new BST<Integer,IRider>();
   }
   
   public LinkedList<IRider> getParticipants(){
      return participants.inOrder();
   }
   

   public boolean addParticipant(IRider rider){
      if(rider==null){
         return false;
      }
      return participants.insert(rider.getId(), rider);
   }
    

   public boolean removeParticipantById(int riderId){
      return participants.removeKey(riderId);
   }
      
   public boolean isEmpty(){
      return participants.empty();
   }

   public boolean hasRider(int riderId){
      return participants.findKey(riderId);
   }
      
   public String toString() {
      String x="";
      LinkedList<IRider> list=participants.inOrder();
      if(list.empty()){
         x="NO riders.";
      }
      else{
         list.findfirst();
         while(true){
            x +=list.retrieve().getName();
            if(list.last())
               break;
            x +=", ";
            list.findnext();
         
         }//end while 
      
      
      
      
      }
      return "SharedRide[" +super.toString()+", Riders: " +x+ "]";
   }
}//end class