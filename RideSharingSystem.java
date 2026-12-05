
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;   // Scanner only reads text; it is not a collection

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
	   private int nextRideId = 1;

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
	   @Override
	   public int loadRidersFromCSV(String ridersFilePath) {
		   int count = 0;
	        try {
	            Scanner file = new Scanner(new File(ridersFilePath));
	            while (file.hasNextLine()) {
	                String[] f = file.nextLine().split(",");
	                try {
	                    if (addRider(new Rider(Integer.parseInt(f[0]), f[1], f[2], f[3], f[4])))
	                        count++;
	                } catch (Exception e) {
	                    // a wrong line (bad phone, missing field, ...) is skipped
	                }
	            }
	            file.close();
	            return count;
	        } catch (FileNotFoundException e) {
	            return -1;
	        }
	    }
	   @Override
	   public int loadDriversFromCSV(String driversFilePath) {
		   int count = 0;
	        try {
	            Scanner file = new Scanner(new File(driversFilePath));
	            while (file.hasNextLine()) {
	                String[] f = file.nextLine().split(",");
	                try {
	                    VehicleType type = VehicleType.valueOf(f[4]);  // "SUV" -> VehicleType.SUV
	                    if (addDriver(new Driver(Integer.parseInt(f[0]), f[1], f[2], f[3], type)))
	                        count++;
	                } catch (Exception e) {
	                    // a wrong line (bad plate, unknown type, ...) is skipped
	                }
	            }
	            file.close();
	            return count;
	        } catch (FileNotFoundException e) {
	            return -1;
	        }
	    }
	   
	   @Override
	   public int loadRidesFromCSV(String ridesFilePath) {
		   int count = 0;
	        try {
	            Scanner file = new Scanner(new File(ridesFilePath));
	            while (file.hasNextLine()) {
	                String[] f = file.nextLine().split(",");
	                try {
	                    ITimeSlot slot = new TimeSlot(DateTime.parse(f[2]), DateTime.parse(f[3]));
	                    int driverId = Integer.parseInt(f[5]);    // the file gives the driver first,
	                    int rideId = -1;                          // the methods take the riders first
	                    if (f[0].equals("PRIVATE")) {
	                        int riderId = Integer.parseInt(f[6]);
	                        rideId = schedulePrivateRide(f[1], f[4], slot, riderId, driverId);
	                    } else if (f[0].equals("SHARED")) {
	                        String[] ids = f[6].split(";");       // "27;15" -> {"27", "15"}
	                        int[] riderIds = new int[ids.length];
	                        for (int i = 0; i < ids.length; i++)
	                            riderIds[i] = Integer.parseInt(ids[i]);
	                        rideId = scheduleSharedRide(f[1], f[4], slot, riderIds, driverId);
	                    }
	                    if (rideId != -1)
	                        count++;
	                } catch (Exception e) {
	                    // a wrong line (bad date, drop-off before pickup, ...) is skipped
	                }
	            }
	            file.close();
	            return count;
	        } catch (FileNotFoundException e) {
	            return -1;
	        }
	    }
	   
	   
	   @Override
	   public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId,
			int driverId) {
		   if (timeSlot == null)
	            return -1;
	        IRider rider = searchRiderById(riderId);
	        IDriver driver = searchDriverById(driverId);
	        // rule: the rider and the driver must exist
	        if (rider == null || driver == null)
	            return -1;
	        // rule: the rider must be free: one search in the schedule BST
	        if (rider.getSchedule().findKey(timeSlot))
	            return -1;
	        // rule: the driver must be free
	        if (driver.getSchedule().findKey(timeSlot))
	            return -1;
	 
	        IRide ride = new PrivateRide(nextRideId, pickupLocation, dropoffLocation, timeSlot,
	                                     rider, driver);
	        nextRideId++;
	        rider.getSchedule().insert(timeSlot, ride);
	        driver.getSchedule().insert(timeSlot, ride);
	        addRideToIndexes(ride);
	        return ride.getRideId();
	    }
	   @Override
	   public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds,
			int driverId) {
		   
		        if (timeSlot == null || riderIds == null)
		            return -1;
		        // rule: a shared ride has at least 2 riders
		        if (riderIds.length < 2)
		            return -1;
		        IDriver driver = searchDriverById(driverId);
		        // rule: the driver must exist and be free
		        if (driver == null || driver.getSchedule().findKey(timeSlot))
		            return -1;
		 
		        // The ride is built now, but it enters no schedule and no index before every check passes.
		        SharedRide ride = new SharedRide(nextRideId, pickupLocation, dropoffLocation, timeSlot,
		                                         driver);
		        IRider[] riders = new IRider[riderIds.length];
		        for (int i = 0; i < riderIds.length; i++) {
		            riders[i] = searchRiderById(riderIds[i]);
		            // rule: every rider must exist and be free
		            if (riders[i] == null || riders[i].getSchedule().findKey(timeSlot))
		                return -1;
		            // rule: the same rider cannot be listed twice (the participants BST refuses a repeated ID)
		            if (!ride.addParticipant(riders[i]))
		                return -1;
		        }
		 
		        nextRideId++;
		        for (int i = 0; i < riders.length; i++)
		            riders[i].getSchedule().insert(timeSlot, ride);
		        driver.getSchedule().insert(timeSlot, ride);
		        addRideToIndexes(ride);
		        return ride.getRideId();
		    }
		   
	   @Override
	   public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
		   LinkedList<IDriver> result = new LinkedList<IDriver>();
	        if (timeSlot == null || vehicleType == null)
	            return result;
	        LinkedList<IDriver> drivers = searchDriversByVehicleType(vehicleType);
	        if (drivers.empty())
	            return result;
	        drivers.findfirst();
	        while (true) {
	            // rule: available = no ride of the schedule overlaps the slot (one findKey)
	            if (!drivers.retrieve().getSchedule().findKey(timeSlot))
	                result.insert(drivers.retrieve());
	            if (drivers.last())
	                break;
	            drivers.findnext();
	        }
	        return result;
	    }
	   
	   
	   @Override
	   public int nbKeyCompRiderById(int riderId) { 
		   return Riders_by_Id.nbKeyComp(riderId);
	    }
	   @Override
	   public int indexSize(IndexName index) {
		   switch (index) {
           case RIDERS_BY_ID:
               return Riders_by_Id.size();
           case RIDERS_BY_NAME:
               return Riders_by_name.size();
           case RIDERS_BY_HOME_CITY:
               return Riders_by_homeCity.size();
           case DRIVERS_BY_ID:
               return Drivers_by_Id.size();
           case DRIVERS_BY_PLATE:
               return Drivers_by_vehiclePlate.size();
           case DRIVERS_BY_VEHICLE_TYPE:
               return Drivers_by_vehicleType.size();
           case RIDES_BY_ID:
               return Rides_by_Id.size();
           case RIDES_BY_PICKUP_LOCATION:
               return Rides_by_pickUp_location.size();
           case RIDES_BY_PICKUP_TIME:
               return Rides_by_pickUp_Datetime.size();
       }
       return -1;
   }
	   
	   @Override
	   public int indexHeight(IndexName index) {
		     switch (index) {
	            case RIDERS_BY_ID:
	                return Riders_by_Id.height();
	            case RIDERS_BY_NAME:
	                return Riders_by_name.height();
	            case RIDERS_BY_HOME_CITY:
	                return Riders_by_homeCity.height();
	            case DRIVERS_BY_ID:
	                return Drivers_by_Id.height();
	            case DRIVERS_BY_PLATE:
	                return Drivers_by_vehiclePlate.height();
	            case DRIVERS_BY_VEHICLE_TYPE:
	                return Drivers_by_vehicleType.height();
	            case RIDES_BY_ID:
	                return Rides_by_Id.height();
	            case RIDES_BY_PICKUP_LOCATION:
	                return Rides_by_pickUp_location.height();
	            case RIDES_BY_PICKUP_TIME:
	                return Rides_by_pickUp_Datetime.height();
	        }
	        return -1;
	    }
	   
	}//end class
