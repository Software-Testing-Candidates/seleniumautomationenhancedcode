package testPages;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

import org.testng.annotations.Test;
import pageObjects.LoginPageObjects2;
import reusableComponents.ExcelOperations;
import testBase.TestBase;

public class LoginPage_Tests2 extends TestBase {

	String fileName = System.getProperty("user.dir") + "/src/test/resources/testData/LoginCombinations_Pos_Neg2.xlsx";
    String loginPageURL = "https://myevents4u.com/login";

    @Test
    public void testLoginCombinations() throws Exception
    {

    	ExcelOperations excel = new ExcelOperations(fileName, "Sheet1");
        LoginPageObjects2 loginPageObjects2 = new LoginPageObjects2(driver);

        int totalRows = excel.getRowCount();
        System.out.println("Total Excel Rows: " + totalRows);

        for (int i = 1; i <= totalRows; i++) {
            System.out.println("\n=== 🧾 Executing Test Data Row: " + i + " ===");

            HashMap<String, String> data = excel.getTestDataInMap(i);
            String scenario = data.get("Scenario");
            String email = data.get("Email");
            String password = data.get("Password");
            String expectedResult = data.get("ExpectedResult");

            System.out.println("Scenario: " + scenario);
            System.out.println("Email: " + email);
            System.out.println("Password: " + (password == null || password.isEmpty() ? "<empty>" : "*****"));

            // Always start from login page to avoid stale state
            loginPageObjects2.resetToLoginPage(loginPageURL);
            Thread.sleep(1000);

            long startTime = System.currentTimeMillis();

            // Enter credentials and click
            loginPageObjects2.enterEmail(email);
            loginPageObjects2.enterPassword(password);

            try {
                loginPageObjects2.clickLoginButton();
            } catch (Exception e) {
                System.out.println("⚠️ Login button not clickable for Row " + i + " : " + e.getMessage());
            }

            // Wait a short time for any UI changes
            Thread.sleep(1500);

            // Determine actual outcome: readable message and normalized outcome when possible
            String actualResultMessage;
            boolean dashboardOpened = loginPageObjects2.isDashboardOpened();
            if (dashboardOpened) {
                actualResultMessage = "Dashboard";
            } else {
                actualResultMessage = loginPageObjects2.getErrorMessage();
                if (actualResultMessage == null || actualResultMessage.trim().isEmpty()) {
                    actualResultMessage = "No visible error message";
                }
            }

            long endTime = System.currentTimeMillis();
            String executionTime = (endTime - startTime) + "ms";

            // Determine pass/fail depending on expectedResult format
            String status;
            // Normalize expected if present
            String expectedNorm = (expectedResult == null) ? "" : expectedResult.trim();

            if (expectedNorm.equalsIgnoreCase("positive") || expectedNorm.equalsIgnoreCase("negative")) {
                // Compare normalized outcomes
                String actualNorm = dashboardOpened ? "Positive" : "Negative";
                status = actualNorm.equalsIgnoreCase(expectedNorm) ? "PASS" : "FAIL";
                System.out.println("Expected (norm): " + expectedNorm + " | Actual (norm): " + actualNorm);
            } else {
                // Expected is probably a message like "Dashboard" or specific error message
                if (actualResultMessage.trim().equalsIgnoreCase(expectedNorm)) {
                    status = "PASS";
                } else {
                    status = "FAIL";
                }
                System.out.println("Expected (msg): " + expectedNorm + " | Actual (msg): " + actualResultMessage);
            }

            // Log output
            System.out.println("Expected: " + expectedResult);
            System.out.println("Actual:   " + actualResultMessage);
            System.out.println("Status:   " + status);
            System.out.println("Execution time: " + executionTime);

         // ----------------- Write all outputs to Excel (per-row) -----------------
            try 
            {
                // Write status (PASS/FAIL)
                excel.writeResult(i, status);

                // Write actual result message (Dashboard, error message, etc.)
                excel.writeActualResult(i, actualResultMessage);

                // Write execution time (use existing no-arg method)
                excel.writeExecutionTime(i);

            } 
            catch (Exception e)
            {
                System.out.println("⚠️ Failed to write results for row " + i + " : " + e.getMessage());
            }
        }
    }
}   