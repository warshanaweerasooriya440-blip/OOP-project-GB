package feedback.dean;

import java.util.Date;


//Store the details of the decisions made by dean.
public class ApprovalDecision {
    private final String reportId;      //Store the reportID
    private final String deanId;        //Store the DeanID
    private final boolean approved;     //Store the decision(If approved, True else False)
    private final String comment;       //Store the dean's comment
    private final Date decisionDate;    //Store the date
//Initialize the ApprovalDecision 
    public ApprovalDecision(String reportId, String deanId, boolean approved, String comment) {
        this.reportId = reportId;
        this.deanId = deanId;
        this.approved = approved;
        this.comment = comment;
        this.decisionDate = new Date();   //Record the date when the dean made the decision
    }
    
    //Get the value of a private variable(Getter method)
    //Obtain data in a controlled way, without accesing it directly from the outside.
    public String getReportId()  { return reportId; }   
    public String getDeanId()    { return deanId; }
    public boolean isApproved()  { return approved; }
    public String getComment()   { return comment; }
    public Date getDecisionDate(){return new Date(decisionDate.getTime());}   //Return the date object
    
//Get the deatails of an object as a String
    @Override
    public String toString() {                    
        return "ApprovalDecision{Report Id=" + reportId
                + ", Dean Id=" + deanId
                + ", Approved=" + approved 
                + ", Comment=" + comment
                + ", Decision Date=" + decisionDate + "}";
    }
}
