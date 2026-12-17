package feedback.shared;


 //Represents a dean who can review feedback reports.
 
public class Dean {
    private final String deanID;
    private final String name;
    private final boolean canApproveReports;

    public Dean(String deanID, String name, boolean canApproveReports) {
        if (deanID == null || deanID.isBlank()) {               //check whether dean's ID is empty
            System.out.println("Dean ID cannot be empty.");
        }
        if (name == null || name.isBlank()) {                  //check whether dean's name is empty
             System.out.println("Dean name cannot be empty.");
        }
    //assing values to instant variables
        this.deanID = deanID;
        this.name = name;
        this.canApproveReports = canApproveReports;
    }

    public String getDeanID() {             
        return deanID;                              //return the dean ID
    }

    public String getName() {
        return name;                                //returns the dean's name
    }

    public boolean canApprove() {
        return canApproveReports;                   //checks whether dean has permission to approve reports
    }

    public boolean Approve() {
        return canApproveReports;                  //reports approval permission
    }
}
