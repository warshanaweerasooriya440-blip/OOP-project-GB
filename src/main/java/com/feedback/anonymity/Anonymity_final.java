/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.anonymity;
import java.util.List;
import java.time.LocalDate; //again accessed here to test if an expired access code was entered.

/**
 *
 * @author pamit
 */

//this is the final code that latches all other previous classes to one main program.
//this code uses fake students as examples to prove the validity of the code
public class Anonymity_final {

public static void main(String[] args) {

        // Set up the parts (a SQL version of the repositories can be swapped in later)
        CodeRepository codeRepo = new SavedCodeRepository();
        ResponseRepository responseRepo = new SavedResponseRepository();
        AdminMessage notifier = new PrintingAdminMessage();
        AnonymityManager manager = new AnonymityManager(codeRepo, responseRepo, notifier, 5); //here 5 is the minimum number of students that should answer for a report to be generated.
        
        //below, it creates a random session ID, module code, Academic Year, LIC Identification, and the academic semester respectively.
        
        FeedbackSession session = new FeedbackSession("SES-1", "EC2493", 2, "LIC-1", "Semester 2 2026");

        //Assume there are 5 students inside the class (as 5 is the threshold number of students needed for a text file to be generated)
        
        List<String> codes = new AccessCodeGenerator().generateBatch(session.getSessionID(), 5, codeRepo); //creates 4 random access codes here and stores them in the code repository file.
        System.out.println("Codes to hand out: " + codes);

        System.out.println("\nStudent 1 submits:");
        trySubmit(manager, codes.get(0), session, List.of("5", "4", "Good lectures")); //random 3 responses has threshold responses is 3.

        System.out.println("\nStudent 1 trying the same access code for the second time:");
        trySubmit(manager, codes.get(0), session, List.of("5", "4", "Good lectures"));

        System.out.println("\nStudent using a fake code:");
        trySubmit(manager, "MammaMia", session, List.of("3","5","Tiring module"));

        System.out.println("\nStudent using an expired code:");
        codeRepo.save(new ExpiringAccessCode("OLDCODE1", session.getSessionID(), LocalDate.now().minusDays(1))); //register OLDCODE1 as an expired code.
        trySubmit(manager, "OLDCODE1", session, List.of("3"));

        System.out.println("\nReport with too few responses");
        tryReport(manager, session);

        System.out.println("\nStudents 2,3,4,5 submit there answers not in respective order:");
        trySubmit(manager, codes.get(1), session, List.of("4", "4", "Pretty interesting"));
        trySubmit(manager, codes.get(2), session, List.of("2", "4", "Hardworking instructors for the modules"));
        trySubmit(manager, codes.get(3), session, List.of("5", "5", "Having a great time!!"));
        trySubmit(manager, codes.get(4), session, List.of("3","N/A", "Laboratories are fun, lectures not so much"));

        System.out.println("\nReport with sufficient number of responses:");        
        tryReport(manager, session); //this line creates a report for those responses submitted, this occurs as the threshold number of responses was surpassed.
    }

    private static void trySubmit(AnonymityManager manager, String code, FeedbackSession session, List<String> answers) { //anonymity manager is needed here to check the eligibility of the access code, which was tested above for the same student entering his access code twice, or making a fake code, or submitting an expired code (all 3 possible choices of conflict).
        //preferrable use try here, in case it fails, so it can jump to 'catch'.
        try { //if an error is created here, the code jumps to catch which allows exceptions and prints the message
            manager.submit(code, session, answers); //this will mark the access code as used, and store the answers.
            System.out.println("Submitted OK."); //assurance for the submission going through and that you were eligibile for that response
        } 
        catch (IllegalArgumentException | IllegalStateException e) { //this acts out of there is any contradicting statement meaning the response did not go through for some KNOWN reason.
            System.out.println("Rejected: " + e.getMessage());
        }
    }

    private static void tryReport(AnonymityManager manager, FeedbackSession session) {
        try {
            List<AnonymousResponse> responses = manager.getReportResponses(session); //it asks for the responses and creates a list of it, if threshold responses, it returns the shuffled list.
            for (AnonymousResponse r : responses) { //to check for each response, this particular line was checked at by CLAUDE.
                System.out.println(r.getResponseID() + " -> " + r.GetListOfReplies()); //it prints the response ID generated due to UUIDs with the corresponding reply from the student.
            }
        } catch (IllegalArgumentException e) { //if any process fails it jumps here
            System.out.println("Report refused.");
        }
    }
}

