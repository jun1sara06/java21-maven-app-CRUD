package com.example.funcionales;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioFuncionalIT {

    private static final String URL_APP = "https://mern-crud-mpfr.onrender.com/";

    private static WebDriver driver;
    private static WebDriverWait wait;

    @BeforeAll
    static void iniciarNavegador() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    @AfterAll
    static void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }

    @BeforeEach
    void cargarPaginaPrincipal() {
        cerrarModalSiEstaAbierto();
        driver.get(URL_APP);
    }

    private String generarEmailUnico(String prefijo) {
        return prefijo + "." + System.currentTimeMillis() + "@correo.com";
    }

    private void cerrarModalSiEstaAbierto() {
        try {
            List<WebElement> botonesCerrar = driver
                    .findElements(By.cssSelector("div.modal i.close.icon, i.close.icon"));
            if (!botonesCerrar.isEmpty() && botonesCerrar.get(0).isDisplayed()) {
                botonesCerrar.get(0).click();
            } else {
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            }
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.ui.modals.dimmer.visible")));
        } catch (Exception ignored) {
        }
    }

    private void abrirFormularioNuevo() {
        cerrarModalSiEstaAbierto();
        driver.get(URL_APP);
        WebElement botonAgregar = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(., 'Add New')]")));
        botonAgregar.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
    }

    private void limpiarYEnviarTexto(WebElement input, String texto) {
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        input.sendKeys(Keys.BACK_SPACE);
        input.sendKeys(texto);
    }

    private void seleccionarGenero(String genero) {
        if (genero == null || genero.isEmpty()) {
            return;
        }
        String textoVisible = genero.equalsIgnoreCase("f") ? "Female" : "Male";
        WebElement dropdown = wait.until(
                ExpectedConditions
                        .elementToBeClickable(By.cssSelector("div.ui.selection.dropdown, div[role='listbox']")));
        dropdown.click();
        WebElement opcion = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//div[@role='option'][contains(., '" + textoVisible + "') or contains(., '" + genero
                                + "')]")));
        opcion.click();
    }

    private void llenarYGuardarFormulario(String nombre, String email, String edad, String genero) {
        WebElement inputNombre = driver.findElement(By.name("name"));
        inputNombre.clear();
        inputNombre.sendKeys(nombre);

        WebElement inputEmail = driver.findElement(By.name("email"));
        inputEmail.clear();
        inputEmail.sendKeys(email);

        WebElement inputEdad = driver.findElement(By.name("age"));
        inputEdad.clear();
        inputEdad.sendKeys(edad);

        seleccionarGenero(genero);

        WebElement botonGuardar = driver
                .findElement(By.xpath("//form//button[contains(., 'Add') or contains(., 'Save')]"));
        botonGuardar.click();
    }

    private void crearUsuarioEnApp(String nombre, String email, String edad, String genero) {
        abrirFormularioNuevo();
        llenarYGuardarFormulario(nombre, email, edad, genero);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//td[contains(., '" + email + "')]")));
        cerrarModalSiEstaAbierto();
    }

    private void eliminarUsuarioSiExiste(String email) {
        try {
            cerrarModalSiEstaAbierto();
            driver.get(URL_APP);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("table")));
            List<WebElement> filas = driver.findElements(By.xpath("//tr[td[contains(., '" + email + "')]]"));
            if (!filas.isEmpty()) {
                WebElement botonDelete = filas.get(0).findElement(By.xpath(".//button[contains(., 'Delete')]"));
                botonDelete.click();
                WebElement botonConfirmar = wait.until(
                        ExpectedConditions.elementToBeClickable(
                                By.xpath("//div[contains(@class,'modal')]//button[contains(., 'Yes')]")));
                botonConfirmar.click();
                wait.until(ExpectedConditions
                        .invisibilityOfElementLocated(By.xpath("//td[contains(., '" + email + "')]")));
            }
        } catch (Exception ignored) {
        }
    }

    @Test
    void crearUsuarioCaminoFeliz() {
        String email = generarEmailUnico("crear.ok");
        try {
            abrirFormularioNuevo();
            llenarYGuardarFormulario("Carlos Ruiz", email, "28", "m");

            WebElement celdaEmail = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//td[contains(., '" + email + "')]")));
            assertTrue(celdaEmail.isDisplayed());
        } finally {
            eliminarUsuarioSiExiste(email);
        }
    }

    @Test
    void crearUsuarioCorreoDuplicadoNoFeliz() {
        String email = generarEmailUnico("duplicado");
        try {
            crearUsuarioEnApp("Laura Gomez", email, "25", "f");

            abrirFormularioNuevo();
            llenarYGuardarFormulario("Laura Copia", email, "30", "f");

            WebElement mensajeError = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath(
                                    "//div[contains(@class,'modal')]//*[contains(translate(., 'EMAIL', 'email'), 'email') and (contains(., 'exist') or contains(., 'taken') or contains(., 'already'))]")));
            assertTrue(mensajeError.isDisplayed());
        } finally {
            eliminarUsuarioSiExiste(email);
        }
    }

    @Test
    void editarUsuarioCaminoFeliz() {
        String email = generarEmailUnico("editar.ok");
        try {
            crearUsuarioEnApp("Pedro Solis", email, "24", "m");

            WebElement fila = wait.until(
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//tr[td[contains(., '" + email + "')]]")));
            fila.findElement(By.xpath(".//button[contains(., 'Edit')]")).click();

            WebElement inputNombre = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//div[contains(@class,'modal')]//input[@name='name']")));
            limpiarYEnviarTexto(inputNombre, "Pedro Editado");

            WebElement botonGuardar = wait.until(
                    ExpectedConditions.elementToBeClickable(By.xpath("//div[contains(@class,'modal')]//form//button")));
            botonGuardar.click();

            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath(
                                    "//div[contains(@class,'modal')]//*[contains(@class,'message') or contains(., 'updated') or contains(., 'Successfully')]")),
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//td[contains(., 'Pedro Editado')]"))));
            cerrarModalSiEstaAbierto();

            WebElement celdaActualizada = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//td[contains(., 'Pedro Editado')]")));
            assertTrue(celdaActualizada.isDisplayed());
        } finally {
            eliminarUsuarioSiExiste(email);
        }
    }

    @Test
    void editarUsuarioCorreoInvalidoNoFeliz() {
        String email = generarEmailUnico("editar.fail");
        try {
            crearUsuarioEnApp("Sofia Diaz", email, "27", "f");

            WebElement fila = wait.until(
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//tr[td[contains(., '" + email + "')]]")));
            fila.findElement(By.xpath(".//button[contains(., 'Edit')]")).click();

            WebElement inputEmail = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//div[contains(@class,'modal')]//input[@name='email']")));
            limpiarYEnviarTexto(inputEmail, "correo-sin-arroba");

            WebElement botonGuardar = wait.until(
                    ExpectedConditions.elementToBeClickable(By.xpath("//div[contains(@class,'modal')]//form//button")));
            botonGuardar.click();

            String mensajeHtml5 = inputEmail.getDomProperty("validationMessage");
            boolean modalSigueAbierto = !driver
                    .findElements(By.xpath("//div[contains(@class,'modal')]//input[@name='email']")).isEmpty();
            assertTrue((mensajeHtml5 != null && !mensajeHtml5.isEmpty()) || modalSigueAbierto);

            cerrarModalSiEstaAbierto();
            driver.get(URL_APP);
            WebElement celdaOriginal = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//td[contains(., '" + email + "')]")));
            assertTrue(celdaOriginal.isDisplayed());
        } finally {
            eliminarUsuarioSiExiste(email);
        }
    }

    @Test
    void borrarUsuarioCaminoFeliz() {
        String email = generarEmailUnico("borrar.ok");
        try {
            crearUsuarioEnApp("Mario Vargas", email, "31", "m");

            WebElement fila = wait.until(
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//tr[td[contains(., '" + email + "')]]")));
            fila.findElement(By.xpath(".//button[contains(., 'Delete')]")).click();

            WebElement botonConfirmar = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//div[contains(@class,'modal')]//button[contains(., 'Yes')]")));
            botonConfirmar.click();

            boolean desaparecio = wait.until(
                    ExpectedConditions.invisibilityOfElementLocated(By.xpath("//td[contains(., '" + email + "')]")));
            assertTrue(desaparecio);
        } finally {
            eliminarUsuarioSiExiste(email);
        }
    }

    @Test
    void cancelarBorradoUsuarioCaminoNoFeliz() {
        String email = generarEmailUnico("cancelar.delete");
        try {
            crearUsuarioEnApp("Elena Torres", email, "29", "f");

            WebElement fila = wait.until(
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//tr[td[contains(., '" + email + "')]]")));
            fila.findElement(By.xpath(".//button[contains(., 'Delete')]")).click();

            WebElement botonCancelar = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//div[contains(@class,'modal')]//button[contains(., 'No')]")));
            botonCancelar.click();

            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.xpath("//div[contains(@class,'modal')]//button[contains(., 'No')]")));
            List<WebElement> celdas = driver.findElements(By.xpath("//td[contains(., '" + email + "')]"));
            assertFalse(celdas.isEmpty());
        } finally {
            eliminarUsuarioSiExiste(email);
        }
    }
}