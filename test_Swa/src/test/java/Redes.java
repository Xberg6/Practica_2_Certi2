import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.chrome.ChromeDriver;
import io.github.bonigarcia.wdm.WebDriverManager;

import java.time.Duration;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Redes {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();
        driver.get("https://www.saucedemo.com/");
        login("standard_user", "secret_sauce");
    }

    private void login(String user, String pass) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("user-name"))).sendKeys(user);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("password"))).sendKeys(pass);
        wait.until(ExpectedConditions.elementToBeClickable(By.name("login-button"))).click();
    }

    @Test
    @Order(1)
    public void testAddToCartAndVerifyBadge() {
        WebElement firstItem = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".inventory_item button")));
        firstItem.click();
        WebElement cartBadge = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("shopping_cart_badge")));
        Assertions.assertEquals("1", cartBadge.getText(), "El contador del carrito debería ser 1");
    }

    @Test
    @Order(2)
    public void testRemoveItemFromCart() {
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".inventory_item button"))).click();
        driver.findElement(By.className("shopping_cart_link")).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.cart_button"))).click();
        Assertions.assertTrue(driver.findElements(By.className("cart_item")).isEmpty(),
                "El carrito debería estar vacío después de eliminar el producto");
    }

    @Test
    @Order(3)
    public void testSortProductsByPriceLowToHigh() {
        WebElement sortDropdown = wait.until(ExpectedConditions.elementToBeClickable(By.className("product_sort_container")));
        sortDropdown.click();
        sortDropdown.findElement(By.cssSelector("option[value='lohi']")).click();

        WebElement firstPrice = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("inventory_item_price")));
        Assertions.assertTrue(firstPrice.getText().contains("7.99"),
                "El primer producto debería ser el más barato ($7.99)");
    }

    @Test
    @Order(4)
    public void testCheckoutProcess() {
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".inventory_item button"))).click();
        driver.findElement(By.className("shopping_cart_link")).click();
        driver.findElement(By.id("checkout")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("first-name"))).sendKeys("Anibal");
        driver.findElement(By.id("last-name")).sendKeys("Tester");
        driver.findElement(By.id("postal-code")).sendKeys("12345");
        driver.findElement(By.id("continue")).click();

        WebElement summary = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("summary_total_label")));
        Assertions.assertTrue(summary.getText().contains("Total"),
                "Debería mostrarse el resumen del checkout con el Total");
    }

    @Test
    @Order(5)
    public void testClickLinkedInFooter() {
        WebElement linkedinLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[normalize-space()='LinkedIn']")));
        linkedinLink.click();

        // Cambia a la nueva pestaña abierta
        for (String windowHandle : driver.getWindowHandles()) {
            driver.switchTo().window(windowHandle);
        }

        Assertions.assertTrue(driver.getCurrentUrl().contains("linkedin"),
                "El link del footer debería redirigir a LinkedIn");
    }
    @Test @Order(6)
    void productDetailsConsistency() {
        WebElement firstCard = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".inventory_item")));
        String nameInCard = firstCard.findElement(By.cssSelector(".inventory_item_name")).getText();
        String priceInCard = firstCard.findElement(By.cssSelector(".inventory_item_price")).getText();

        firstCard.findElement(By.cssSelector(".inventory_item_name")).click();

        WebElement nameDetail = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".inventory_details_name")));
        WebElement priceDetail = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".inventory_details_price")));

        Assertions.assertEquals(nameInCard, nameDetail.getText(), "El nombre en card y detalle debe coincidir");
        Assertions.assertEquals(priceInCard, priceDetail.getText(), "El precio en card y detalle debe coincidir");
    }

    @Test @Order(7)
    void sortHighToLowShowsHighestFirst() {
        WebElement sort = wait.until(ExpectedConditions.elementToBeClickable(By.className("product_sort_container")));
        sort.click();
        sort.findElement(By.cssSelector("option[value='hilo']")).click();

        WebElement firstPrice = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".inventory_item:first-of-type .inventory_item_price")));
        Assertions.assertTrue(firstPrice.getText().contains("49.99"),
                "Con 'High to Low' el primer precio debería ser $49.99");
    }

    @Test @Order(8)
    void menuAboutLinkRedirectsToSauceLabs_Robust() {
        WebElement burgerMenu = wait.until(ExpectedConditions.elementToBeClickable(By.id("react-burger-menu-btn")));
        burgerMenu.click();
        wait.until(ExpectedConditions.attributeToBe(By.cssSelector("div.bm-menu-wrap"), "aria-hidden", "false"));
        WebElement aboutLink = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("about_sidebar_link")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", aboutLink);
        String originalHandle = driver.getWindowHandle();
        wait.until(d -> d.getWindowHandles().size() > 1 || !d.getCurrentUrl().contains("saucedemo"));
        if (driver.getWindowHandles().size() > 1) {
            for (String h : driver.getWindowHandles()) {
                if (!h.equals(originalHandle)) {
                    driver.switchTo().window(h);
                    break;
                }
            }
        }
        wait.until(d -> d.getCurrentUrl() != null && !d.getCurrentUrl().isBlank());
        String url = driver.getCurrentUrl().toLowerCase();
        Assertions.assertTrue(url.contains("saucelabs"));
    }

    @Test @Order(9)
    void continueShoppingReturnsToInventory() {
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".inventory_item .btn"))).click();
        driver.findElement(By.className("shopping_cart_link")).click();

        WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("continue-shopping")));
        continueBtn.click();

        wait.until(ExpectedConditions.urlContains("inventory.html"));
        Assertions.assertFalse(driver.findElements(By.cssSelector(".inventory_list .inventory_item")).isEmpty(),
                "Debería verse el listado de productos tras 'Continue Shopping'");
    }

    @Test @Order(10)
    void resetAppStateClearsCart() {
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".inventory_item:nth-of-type(1) .btn"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".inventory_item:nth-of-type(2) .btn"))).click();

        WebElement badge = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("shopping_cart_badge")));
        Assertions.assertEquals("2", badge.getText(), "El badge debería mostrar 2");

        driver.findElement(By.id("react-burger-menu-btn")).click();
        WebElement resetLink = wait.until(ExpectedConditions.elementToBeClickable(By.id("reset_sidebar_link")));
        resetLink.click();

        WebElement closeMenu = wait.until(ExpectedConditions.elementToBeClickable(By.id("react-burger-cross-btn")));
        closeMenu.click();

        Assertions.assertTrue(driver.findElements(By.className("shopping_cart_badge")).isEmpty(),
                "Tras Reset App State, el carrito debe quedar vacío (badge ausente)");
    }
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
