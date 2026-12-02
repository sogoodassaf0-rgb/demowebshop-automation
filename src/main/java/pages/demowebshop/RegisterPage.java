package pages.demowebshop;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage {
    private WebDriver driver;

    private By genderMale = By.id("gender-male");
    private By genderFemale = By.id("gender-female");
    private By firstNameInput = By.id("FirstName");
    private By lastNameInput = By.id("LastName");
    private By emailInput = By.id("Email");
    private By passwordInput = By.id("Password");
    private By confirmPasswordInput = By.id("ConfirmPassword");
    private By registerButton = By.id("register-button");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
    }

    public void open() {
        driver.get("https://demowebshop.tricentis.com/register");
    }

    public void register(String gender, String firstName, String lastName, String email, String password, String confirmPassword) {
        if ("M".equalsIgnoreCase(gender)) {
            driver.findElement(genderMale).click();
        } else if ("F".equalsIgnoreCase(gender)) {
            driver.findElement(genderFemale).click();
        }
        driver.findElement(firstNameInput).sendKeys(firstName);
        driver.findElement(lastNameInput).sendKeys(lastName);
        driver.findElement(emailInput).sendKeys(email);
        driver.findElement(passwordInput).sendKeys(password);
        driver.findElement(confirmPasswordInput).sendKeys(confirmPassword);
        driver.findElement(registerButton).click();
    }
}