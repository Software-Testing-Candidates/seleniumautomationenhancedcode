package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

public class LoginPageObjects2 {

    WebDriver driver;
    WebDriverWait wait;

    // ---------- Robust Locators ----------
    // Email input: match by type=email OR placeholder contains 'email' OR formcontrolname contains 'email'
    By usernameField = By.xpath(
        "//input[@type='email' or contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'email') " +
        "or contains(translate(@formcontrolname,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'email')]"
    );

    // Password input: match by type=password OR placeholder contains 'password' OR formcontrolname contains 'password'
    By passwordField = By.xpath(
        "//input[@type='password' or contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'password') " +
        "or contains(translate(@formcontrolname,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'password')]"
    );

    // Login button: match by visible text 'Log in' or 'Login' or a class containing 'login'
    By loginButton = By.xpath(
        "//button[normalize-space()='Log in' or normalize-space()='Login' or contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'login')]"
    );

    // Field validation messages (keeps existing patterns - safe to keep)
    By emailError = By.xpath("//mat-error[contains(text(), '*Email is required') or contains(., 'Email is required')]");
    By passwordError = By.xpath("//mat-error[contains(text(), '*Password is required') or contains(., 'Password is required')]");

    // Snackbar / toast / alert locator (generic)
    By snackBarAlert = By.xpath(
        "//div[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'snack') " +
        "or contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'toast') " +
        "or @role='alert' or @aria-live='assertive' or contains(., 'Password incorrect') or contains(., 'User Details Not found')]"
    );

    public LoginPageObjects2(WebDriver driver) {
        this.driver = driver;
        // default explicit wait used throughout (can be tuned)
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Navigate to login page and wait for email field
    public void resetToLoginPage(String url) {
        try {
            driver.get(url);
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
        } catch (Exception e) {
            System.out.println("⚠️ Could not load login page: " + e.getMessage());
        }
    }

    public void enterEmail(String email) {
        WebElement emailBox = wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
        emailBox.clear();
        if (email != null && !email.isEmpty()) emailBox.sendKeys(email);
    }

    public void enterPassword(String password) {
        WebElement passBox = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField));
        passBox.clear();
        if (password != null && !password.isEmpty()) passBox.sendKeys(password);
    }

    public void clickLoginButton() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        try {
            button.click();
        } catch (Exception e) {
            // fallback to JS click could be used by caller if needed
            System.out.println("Click failed, falling back to default click: " + e.getMessage());
            button.click();
        }
    }

    /**
     * Generic success detection:
     * - Option A: URL changes away from '/login'
     * - Option B: presence of a logout element or link
     */
    public boolean isDashboardOpened() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(6));

            // Option A: URL no longer contains /login
            boolean urlChanged = shortWait.until(d -> {
                try { return !d.getCurrentUrl().toLowerCase().contains("/login"); }
                catch (Exception ex) { return false; }
            });
            if (urlChanged) return true;

            // Option B: look for logout controls (links/buttons with 'logout' text or href)
            By logoutSelectors = By.xpath(
                "//a[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'logout')]" +
                " | //button[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'logout')]" +
                " | //a[contains(translate(@href,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'logout')]"
            );
            List<WebElement> logoutEls = shortWait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(logoutSelectors));
            return logoutEls != null && !logoutEls.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get error message: first try snackbar/toast then field errors.
     */
    public String getErrorMessage() {
        // Try snackbar / toast first with a short explicit wait
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            WebElement alert = shortWait.until(ExpectedConditions.visibilityOfElementLocated(snackBarAlert));
            String text = alert.getText();
            if (text != null && !text.trim().isEmpty()) return text.trim();
        } catch (Exception ignored) {
            // continue to field-level checks
        }

        // Check field-level validation messages
        try {
            if (driver.findElements(emailError).size() > 0 && driver.findElement(emailError).isDisplayed()) {
                return driver.findElement(emailError).getText().trim();
            }
            if (driver.findElements(passwordError).size() > 0 && driver.findElement(passwordError).isDisplayed()) {
                return driver.findElement(passwordError).getText().trim();
            }
        } catch (Exception ignored) {}

        return "No visible error message";
    }
}
