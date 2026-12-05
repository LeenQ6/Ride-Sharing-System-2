public class TimeSlot implements ITimeSlot{

   private IDateTime start;
   private IDateTime end;

   public TimeSlot(IDateTime start, IDateTime end){
      if(start==null || end==null || start.compareTo(end)>=0)
         throw new IllegalArgumentException("start must be before end");
      this.start =start;
      this.end=end;
   
   }

   public int compareTo(ITimeSlot o){
      if(this.end.compareTo(o.getStart())<=0)
         return -1;
      if(this.start.compareTo(o.getEnd()) >=0)
         return 1;
      return 0;
   
   
   }

   public IDateTime getStart(){
      return start;
   }

   public IDateTime getEnd(){
      return end;
   }






}//end class