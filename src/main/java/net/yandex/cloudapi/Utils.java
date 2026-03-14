package net.yandex.cloudapi;

import io.github.cdimascio.dotenv.Dotenv;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class Utils {
    //Метод получает токен авторизации для Диска
    public static String getDiskToken(){
        Dotenv dotenv = Dotenv.configure()
                .load();
        return dotenv.get("DISK_TOKEN");
    }

    //Метод назначает базовый URI
    public static void setUp(){
        RestAssured.baseURI = Urls.BASE_URL;
    }

    //метод для очистки корзины
    public static Response clearTrash(String accessToken){
            Response response =
                    given()
                            .header("Authorization", "OAuth " + accessToken)
                            .when()
                            .delete(Urls.DELETE_URL);
            return response;
        }


    public static void waitGetMetaInformationFromFolderInTrash(String accessToken, String pathToTrash, String fields, int Statuscode){
        await()
                .atMost(20, SECONDS)
                .pollInterval(1, SECONDS)
                .ignoreExceptions()
                .untilAsserted(() -> {
                   Response responseWait = FolderUtils.metaInformationFromFolderInTrash(accessToken, pathToTrash, fields);

                    assertEquals(Statuscode, responseWait.getStatusCode());
                });
    }
    public static void waitGetMetaInformationFromFolderOnDisk(String accessToken, String path, String fields, int Statuscode){
        await()
                .atMost(20, SECONDS)
                .pollInterval(1, SECONDS)
                .ignoreExceptions()
                .untilAsserted(() -> {
                    Response responseWait = FolderUtils.metaInformationFromFolderOnDisk(accessToken, path, fields);

                    assertEquals(Statuscode, responseWait.getStatusCode());
                });
    }

    public static void waitFolderCreateSuccess(String accessToken, String path, String fields, int Statuscode){
        await()
                .atMost(20, SECONDS)
                .pollInterval(1, SECONDS)
                .ignoreExceptions()
                .untilAsserted(() -> {

                    Response responseWait = FolderUtils.metaInformationFromFolderOnDisk(accessToken, path, fields);

                    assertEquals(Statuscode, responseWait.getStatusCode());
                });
    }
}
