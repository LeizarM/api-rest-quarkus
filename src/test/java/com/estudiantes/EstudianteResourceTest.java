package com.estudiantes;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
class EstudianteResourceTest {

    private static final String PEPE = """
            {"nombres":"Pepe","apellidos":"Perales","ci":"12345678",
             "correo":"pepe.perales@gmail.com","carrera":"Ingeniería de Sistemas","semestre":%d}""";

    @Test
    void cicloCrud() {
        var creado = given().contentType(ContentType.JSON).body(PEPE.formatted(3))
                .when().post("/estudiante")
                .then().statusCode(201).body("carrera", is("Ingeniería de Sistemas"))
                .extract();
        int id = creado.path("id");
        String ruta = "/estudiante/" + id;
        assertThat(creado.header("Location"), endsWith(ruta));

        given().get("/estudiante").then().statusCode(200).body("id", hasItem(id));
        given().get(ruta).then().statusCode(200).body("semestre", is(3));

        given().contentType(ContentType.JSON).body(PEPE.formatted(4))
                .put(ruta).then().statusCode(200).body("semestre", is(4));
        given().get(ruta).then().body("semestre", is(4));

        given().delete(ruta).then().statusCode(204);
        given().get(ruta).then().statusCode(404);
    }

    @Test
    void devuelve404SiNoExiste() {
        given().get("/estudiante/999999").then().statusCode(404);
        given().delete("/estudiante/999999").then().statusCode(404);
        given().contentType(ContentType.JSON).body(PEPE.formatted(1))
                .put("/estudiante/999999").then().statusCode(404);
    }

    @Test
    void devuelve400SinCuerpo() {
        given().contentType(ContentType.JSON).post("/estudiante").then().statusCode(400);
    }
}
