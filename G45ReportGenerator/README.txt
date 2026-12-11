G45 REPORT GENERATOR - TEXT VERSION

IMPORTANT:
This project generates a plain text report (.txt) only. It does not generate PDF files.

Main generator class:
com.feedback.report.generator.TextReportGenerator

The class implements ReportGenerator and uses the required method:
byte[] generate(ReportData data)

ReportService is configured to use TextReportGenerator. ReportFileNamer creates
.txt filenames. The generated text report is saved by FileReportStorage in the
reports folder.

To run:
1. Open this Maven project in NetBeans.
2. Build the project.
3. Run G45_Report_Generator.java or ReportService.java as appropriate.
4. Check the reports folder for the generated .txt file.
