
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class BookingTests {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }

    @Test
    void testGetAllBookings() {
        given()
                .when()
                .get("/booking")
                .then()
                .log().all()              // <-- LOG COMPLETO EN TERMINAL
                .statusCode(200)
                .body("bookingid", not(empty()));
    }

    @Test
    void testCreateBooking() {
        String requestBody = """
        {
          "firstname": "Anibal",
          "lastname": "Test",
          "totalprice": 150,
          "depositpaid": true,
          "bookingdates": {
            "checkin": "2025-09-01",
            "checkout": "2025-09-10"
          },
          "additionalneeds": "Breakfast"
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/booking")
                .then()
                .log().all()              // <-- LOG
                .statusCode(200)
                .body("booking.firstname", equalTo("Anibal"))
                .body("booking.lastname", equalTo("Test"));
    }

    @Test
    void testGetBookingById() {
        // Primero creamos un booking para asegurar un ID válido
        String createBody = """
        {
          "firstname": "Anibal",
          "lastname": "Lookup",
          "totalprice": 180,
          "depositpaid": true,
          "bookingdates": {
            "checkin": "2025-09-02",
            "checkout": "2025-09-07"
          },
          "additionalneeds": "WiFi"
        }
        """;

        int bookingId =
                given()
                        .contentType(ContentType.JSON)
                        .body(createBody)
                        .when()
                        .post("/booking")
                        .then()
                        .log().all()          // <-- LOG de la creación
                        .statusCode(200)
                        .extract().path("bookingid");

        given()
                .when()
                .get("/booking/" + bookingId)
                .then()
                .log().all()              // <-- LOG de la consulta por ID
                .statusCode(200)
                .body("firstname", equalTo("Anibal"))
                .body("lastname", equalTo("Lookup"));
    }

    @Test
    void testUpdateBooking() {
        // Crear booking base
        int bookingId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                {
                  "firstname": "Anibal",
                  "lastname": "Update",
                  "totalprice": 200,
                  "depositpaid": false,
                  "bookingdates": {
                    "checkin": "2025-09-05",
                    "checkout": "2025-09-15"
                  },
                  "additionalneeds": "Dinner"
                }
                """)
                        .when()
                        .post("/booking")
                        .then()
                        .log().all()
                        .statusCode(200)
                        .extract().path("bookingid");

        // Obtener token
        String token =
                given()
                        .contentType(ContentType.JSON)
                        .body("{\"username\":\"admin\", \"password\":\"password123\"}")
                        .when()
                        .post("/auth")
                        .then()
                        .log().all()
                        .statusCode(200)
                        .body("token", notNullValue())
                        .extract().path("token");

        // Actualizar booking (PUT)
        given()
                .contentType(ContentType.JSON)
                .cookie("token", token)
                .body("""
            {
              "firstname": "AnibalUpdated",
              "lastname": "Changed",
              "totalprice": 300,
              "depositpaid": true,
              "bookingdates": {
                "checkin": "2025-09-20",
                "checkout": "2025-09-25"
              },
              "additionalneeds": "Lunch"
            }
            """)
                .when()
                .put("/booking/" + bookingId)
                .then()
                .log().all()
                .statusCode(200)
                .body("firstname", equalTo("AnibalUpdated"))
                .body("lastname", equalTo("Changed"));
    }

    @Test
    void testDeleteBooking() {
        // Crear booking a eliminar
        int bookingId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                {
                  "firstname": "Delete",
                  "lastname": "Me",
                  "totalprice": 100,
                  "depositpaid": true,
                  "bookingdates": {
                    "checkin": "2025-09-01",
                    "checkout": "2025-09-03"
                  },
                  "additionalneeds": "None"
                }
                """)
                        .when()
                        .post("/booking")
                        .then()
                        .log().all()
                        .statusCode(200)
                        .extract().path("bookingid");

        // Token para autorización
        String token =
                given()
                        .contentType(ContentType.JSON)
                        .body("{\"username\":\"admin\", \"password\":\"password123\"}")
                        .when()
                        .post("/auth")
                        .then()
                        .log().all()
                        .statusCode(200)
                        .body("token", notNullValue())
                        .extract().path("token");

        // Eliminar booking
        given()
                .cookie("token", token)
                .when()
                .delete("/booking/" + bookingId)
                .then()
                .log().all()
                .statusCode(201); // La API devuelve 201 al eliminar

        // Verificar que ya no existe
        given()
                .when()
                .get("/booking/" + bookingId)
                .then()
                .log().all()
                .statusCode(404);
    }
}
