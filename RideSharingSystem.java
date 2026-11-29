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
Rides_by_pickUp_Datetime = new BSTIBST<IDateTime, IBST<Integer, IRide>>();
}
}
