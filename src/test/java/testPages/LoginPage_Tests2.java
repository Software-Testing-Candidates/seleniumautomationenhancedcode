package testPages;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

import org.testng.annotations.Test;
import pageObjects.LoginPageObjects2;
import reusableComponents.ExcelOperations;
import testBase.TestBase;

public class LoginPage_Tests2 extends TestBase {

    String fileName = "\\src\\test\\resources\\testData\\LoginCombinations_Pos_Neg2.xlsx";
    String loginPageURL = "http://194.195.112.44:4200/login";

    @Test
    public void testLoginCombinations() throws Exception {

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
            System.out.println("Password: " + password);

            // Always start from login page to avoid stale state
            loginPageObjects2.resetToLoginPage(loginPageURL);
            Thread.sleep(1000);

            loginPageObjects2.enterEmail(email);
            loginPageObjects2.enterPassword(password);

            try {
                loginPageObjects2.clickLoginButton();
                Thread.sleep(1500);
            } catch (Exception e) {
                System.out.println("⚠️ Login button not clickable for Row " + i);
            }

            String actualResult;

            // Determine actual outcome
            if (loginPageObjects2.isDashboardOpened()) {
                actualResult = "Dashboard";
            } else {
                actualResult = loginPageObjects2.getErrorMessage();
            }

            // Log output
            System.out.println("Expected: " + expectedResult);
            System.out.println("Actual:   " + actualResult);

            // ✅ Compare actual vs expected
            String status;
            if (actualResult.trim().equalsIgnoreCase(expectedResult.trim())) {
                status = "PASS";
                System.out.println("✅ PASS: Expected and actual match for scenario '" + scenario + "'");
            } else {
                status = "FAIL";
                System.out.println("❌ FAIL: Mismatch for scenario '" + scenario + "'");
                System.out.println("   Expected → " + expectedResult);
                System.out.println("   Actual   → " + actualResult);
            }

            // ✅ Write all outputs to Excel
            excel.writeResult(i, status);
            excel.writeActualResult(i, actualResult);  // <-- New addition
            excel.writeExecutionTime(i);               // <-- Writes timestamp

            Thread.sleep(1000);
        }

        System.out.println("\n=== ✅ All Excel rows executed successfully ===");
    }
}
