package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class LoginPageObjects2 {

    WebDriver driver;
    WebDriverWait wait;

    // Locators
    By usernameField = By.xpath("//input[@formcontrolname='emailId']");
    By passwordField = By.xpath("//input[@formcontrolname='password']");
    By loginButton = By.xpath("//button[contains(@class,'login-btn')]");
    By emailError = By.xpath("//mat-error[contains(text(), '*Email is required')]");
    By passwordError = By.xpath("//mat-error[contains(text(), '*Password is required')]");
    By snackBarAlert = By.xpath(
            "//div[contains(@class,'snackbar') or contains(@class,'Toastify') or " +
            "contains(text(),'User Details Not found') or contains(text(),'Password incorrect')]"
        ); // ✅ Snackbar alert locator
    
    public LoginPageObjects2(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Constructor
    //public LoginPageObjects2(WebDriver driver) {
      //  this.driver = driver;
        //this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    //}

    public void resetToLoginPage(String url) {
        try {
            driver.get(url);
            wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
        } catch (Exception e) {
            System.out.println("⚠️ Could not load login page: " + e.getMessage());
        }
    }

    public void enterEmail(String email) {
        WebElement emailBox = wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
        emailBox.clear();
        if (email != null) emailBox.sendKeys(email);
    }

    public void enterPassword(String password) {
        WebElement passBox = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField));
        passBox.clear();
        if (password != null) passBox.sendKeys(password);
    }

    public void clickLoginButton() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        button.click();
    }

    public boolean isDashboardOpened() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            wait.until(ExpectedConditions.urlContains("/verification_manager/dashboard"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ✅ New universal alert/snackbar error capture
    public String getErrorMessage() {
        try {
            // First check for snackbar alert like "Password incorrect." or "User Details Not found"
            WebElement alert = wait
                    .withTimeout(Duration.ofSeconds(3))
                    .until(ExpectedConditions.visibilityOfElementLocated(snackBarAlert));
            return alert.getText().trim();
        } catch (Exception e1) {
            // Then check field validation messages
            try {
                if (driver.findElement(emailError).isDisplayed()) {
                    return driver.findElement(emailError).getText().trim();
                } else if (driver.findElement(passwordError).isDisplayed()) {
                    return driver.findElement(passwordError).getText().trim();
                }
            } catch (Exception e2) {
                return "No visible error message";
            }
        }
        return "No visible error message";
    }
}
