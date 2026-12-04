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
   IBST<Integer, IRide> Rides_by_Id;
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

   //Add Riders
   public boolean addRider (IRider rider){
      if (rider == null)
         return false;
   
      boolean added = add_rider_by_Id (rider);
      if (added){
         add_rider_by_name (rider);
         add_rider_by_homeCity (rider);
         return true;
      }
      else
         return false;
   }

   private boolean add_rider_by_Id (IRider rider){
   
      return Riders_by_Id.insert (rider.getId(), rider);
   }

   private boolean add_rider_by_name (IRider rider){
   
      boolean foundName = Riders_by_name.findKey(rider.getName());
      if (!foundName){
         IBST<Integer, IRider> inner_tree = new BST<Integer, IRider>();
         inner_tree.insert(rider.getId(), rider);
         Riders_by_name.insert(rider.getName(), inner_tree);
         return true;}
      
      else{
         IBST<Integer, IRider> inner_tree = Riders_by_name.retrieve();
         inner_tree.insert(rider.getId(), rider);
         return true;}
   }

   private boolean add_rider_by_homeCity (IRider rider){
   
      boolean foundHomeCity = Riders_by_homeCity.findKey(rider.getHomeCity());
      if (!foundHomeCity){
         IBST<Integer, IRider> inner_tree = new BST<Integer, IRider>();
         inner_tree.insert(rider.getId(), rider);
         Riders_by_homeCity.insert(rider.getHomeCity(), inner_tree);
         return true;}
      
      else{
         IBST<Integer, IRider> inner_tree = Riders_by_homeCity.retrieve();
         inner_tree.insert(rider.getId(), rider);
         return true;}
   }
//Search Rider

   public IRider searchRiderById (int riderId){
   
      if (Riders_by_Id.findKey (riderId))
         return Riders_by_Id.retrieve();
      else
         return null;
   }

   public LinkedList<IRider> searchRidersByName (String fullName){
   
      if (Riders_by_name.findKey(fullName))
         return Riders_by_name.retrieve().inOrder();
      else
         return new LinkedList<IRider>();
   }

   public LinkedList<IRider> searchRidersByHomeCity (String homeCity){
   
      if (Riders_by_homeCity.findKey(homeCity))
         return Riders_by_homeCity.retrieve().inOrder();
      else
         return new LinkedList<IRider>();
   }
//Get all riders, stored by id
   public LinkedList<IRider> getAllRiders (){
      return Riders_by_Id.inOrder();}

//Remove Rider
   public boolean removeRider (int riderId){
   
      boolean found = Riders_by_Id.findKey (riderId);
   
      if (!found)
         return false;
      else{
         IRider rider = Riders_by_Id.retrieve();
         IBST <ITimeSlot, IRide> schedule = rider.getSchedule();
         if (!schedule.empty()){
         
            LinkedList <IRide> rider_rides =  schedule.inOrder();
            rider_rides.findfirst();
         
            while (true){
               IRide ride = rider_rides.retrieve();
               if (ride instanceof PrivateRide)
                  cancelRide (ride.getRideId());
               else{
                  ((SharedRide)ride).removeParticipantById (riderId);
                  if (((SharedRide)ride).getParticipants().empty())
                     cancelRide (ride.getRideId());
                     }
            
               if (!rider_rides.last())
                  rider_rides.findnext();
               else
                  break;}
         }
         Riders_by_Id.removeKey (riderId);
      
         boolean foundName = Riders_by_name.findKey (rider.getName());
      
         if (foundName){
            IBST <Integer, IRider> inner_tree1 = Riders_by_name.retrieve();
            inner_tree1.removeKey (rider.getId());
            if (inner_tree1.empty())
               Riders_by_name.removeKey (rider.getName());}
      
         boolean foundHomeCity = Riders_by_homeCity.findKey (rider.getHomeCity());
      
         if (foundHomeCity){
            IBST <Integer, IRider> inner_tree2 = Riders_by_homeCity.retrieve();
            inner_tree2.removeKey (rider.getId());
            if (inner_tree2.empty())
               Riders_by_homeCity.removeKey (rider.getHomeCity());}
         return true;
         }
   }
//Add Driver
   public boolean addDriver (IDriver driver){
      if (driver == null)
         return false;
   
    if (Drivers_by_Id.findKey(driver.getId()))
    return false;
    if (Drivers_by_vehiclePlate.findKey(driver.getVehiclePlate()))
    return false;
    
    add_driver_by_Id (driver);
    add_driver_by_vehiclePlate (driver);
    add_driver_by_vehicleType (driver); 
    return true;   
   }

   private boolean add_driver_by_Id (IDriver driver){
   
      return Drivers_by_Id.insert (driver.getId(), driver);
   } 

   private boolean add_driver_by_vehiclePlate (IDriver driver){
   
      return Drivers_by_vehiclePlate.insert (driver.getVehiclePlate(), driver);
   } 

   private boolean add_driver_by_vehicleType (IDriver driver){
   
      boolean foundVehicleType = Drivers_by_vehicleType.findKey(driver.getVehicleType());
      if (!foundVehicleType){
         IBST<Integer, IDriver> inner_tree = new BST<Integer, IDriver>();
         inner_tree.insert(driver.getId(), driver);
         Drivers_by_vehicleType.insert(driver.getVehicleType(), inner_tree);
         return true;}
      
      else{
         IBST<Integer, IDriver> inner_tree = Drivers_by_vehicleType.retrieve();
         inner_tree.insert(driver.getId(), driver);
         return true;}
   }

//Search Driver
   public IDriver searchDriverById (int driverId){
   
      if (Drivers_by_Id.findKey (driverId))
         return Drivers_by_Id.retrieve();
      else
         return null;
   }

   public LinkedList<IDriver> searchDriversByVehicleType (VehicleType vehicleType){
   
      if (Drivers_by_vehicleType.findKey(vehicleType))
         return Drivers_by_vehicleType.retrieve().inOrder();
      else
         return new LinkedList<IDriver>();
   }
//Get all drivers, stored by id
   public LinkedList<IDriver> getAllDrivers (){
      return Drivers_by_Id.inOrder();
   }

//Remove Driver
   public boolean removeDriver (int driverId){ 
   
      boolean found = Drivers_by_Id.findKey (driverId);
      if (!found)
         return false;
      else
      {
         IDriver driver = Drivers_by_Id.retrieve();
         IBST <ITimeSlot, IRide> schedule = driver.getSchedule();
      
         if (!schedule.empty()){
            LinkedList <IRide> driver_rides = schedule.inOrder();
      
         driver_rides.findfirst();
      
         while (true){
         
            IRide ride = driver_rides.retrieve();
            cancelRide (ride.getRideId());
         
            if (!driver_rides.last())
               driver_rides.findnext();
            else
               break;}
      }
      Drivers_by_Id.removeKey (driverId);
   
      boolean foundVehiclePlate = Drivers_by_vehiclePlate.findKey (driver.getVehiclePlate());
   
      if (foundVehiclePlate)
         Drivers_by_vehiclePlate.removeKey (driver.getVehiclePlate());
   
      boolean foundVehicleType = Drivers_by_vehicleType.findKey (driver.getVehicleType());
   
      if (foundVehicleType){
         IBST <Integer, IDriver> inner_tree = Drivers_by_vehicleType.retrieve();
         inner_tree.removeKey (driver.getId());
         if (inner_tree.empty())
            Drivers_by_vehicleType.removeKey (driver.getVehicleType());}
   
      return true;
      }
   }


   public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation){
      if(Rides_by_pickUp_location.findKey(pickupLocation))
         return Rides_by_pickUp_location.retrieve().inOrder();
      return new LinkedList<IRide>();
   }//end method
   
   public LinkedList<IRider> getSharedRideParticipants(int rideId){
      if(Rides_by_Id.findKey(rideId)){
         IRide ride=Rides_by_Id.retrieve();
         if(ride instanceof ISharedRide)
            return ((ISharedRide) ride).getParticipants();
      
      }//end if
      return new LinkedList<IRider>();
   
   }//end method
   
   public LinkedList<IRide> getAllRidesAlphabetically(){
      LinkedList<IRide> result=new LinkedList<IRide>();
      LinkedList<IBST<Integer,IRide>> inners=Rides_by_pickUp_location.inOrder();
   
      if(inners.empty())
         return result;
      inners.findfirst();
      while(true){
         LinkedList<IRide> rides=inners.retrieve().inOrder();
         if(!rides.empty()){
            rides.findfirst();
            while(true){
               result.insert(rides.retrieve());
               if(rides.last())
                  break;
               rides.findnext();
            }//end 
         }//end if
         if(inners.last())
            break;
         inners.findnext();
      }//end while
      return result;
   }//end method

 
   public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to){
      LinkedList<IRide> result=new LinkedList<IRide>();
      LinkedList<IBST<Integer,IRide>> inners=Rides_by_pickUp_Datetime.rangeSearch(from, to);
   
      if(inners.empty())
         return result;
      inners.findfirst();
      while(true){
         LinkedList<IRide> rides=inners.retrieve().inOrder();
         if(!rides.empty()){
            rides.findfirst();
            while(true){
               result.insert(rides.retrieve());
               if(rides.last())
                  break;
               rides.findnext();
            }//end 
         }//end if
         if(inners.last())
            break;
         inners.findnext();
      }//end while
      return result;
   }//end method
   
   public LinkedList<IRide> searchRidesByRiderName(String riderName){
      IBST<Integer, IRide> found=new BST<Integer,IRide>();
   
      if(!Riders_by_name.findKey(riderName))
         return found.inOrder();
      LinkedList<IRider> riders=Riders_by_name.retrieve().inOrder();
   
      riders.findfirst();
      while(true){
         LinkedList<IRide> schedule=riders.retrieve().getSchedule().inOrder();
         if(!schedule.empty()){
            schedule.findfirst();
            while(true){
               IRide ride=schedule.retrieve();
               found.insert(ride.getRideId(), ride);
               if(schedule.last())
                  break;
               schedule.findnext();
            }//end
         }//end if
         if(riders.last())
            break;
         riders.findnext();
      
      }//end while
      return found.inOrder();
   
   }//end method
   
}//end class
