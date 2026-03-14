package net.yandex.cloudapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.apache.http.HttpStatus.*;


public class MetaInformationFromFolderInTrashTest {
    private static String accessToken;
    private static String pathToFolder;
    private static String trashDirContents;
    private final ObjectMapper objectMapper = new ObjectMapper();


    @BeforeEach
    @DisplayName("Предусловия для проверок получения метаинформации о папке в Корзине")
    @Description("Установка базового URL, создание и удаление тестовых папок, получение пути к удаленному файлу в корзине")
    public void setUp() {
        Utils.setUp();
        accessToken = Utils.getDiskToken();
        pathToFolder = Folder.folderRandomName(7);
        FolderUtils.folderCreate(accessToken, pathToFolder);
        FolderUtils.folderDelete(accessToken, pathToFolder, false);
        trashDirContents = FolderUtils.getTrashInfo(accessToken, pathToFolder);
    }

    @Test
    @DisplayName("Проверка успешного получения метаинформации о папке в корзине без указания в запросе fields, которые нужно вернуть")
    public void folderInfoFromDiskTestWithoutFieldsInTrash() throws Exception {
        Response response = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "");
        String json = response.getBody().asString();
        assertEquals(SC_OK, response.getStatusCode(),
                "Ожидался код " + SC_OK + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));

        JsonNode root = objectMapper.readTree(json);
        assertAll(
                () -> assertTrue(root.has("_embedded"), "Нет поля: _embedded"),
                () -> assertTrue(root.has("name"), "Нет поля: name"),
                () -> assertTrue(root.has("created"), "Нет поля: created"),
                () -> assertTrue(root.has("modified"), "Нет поля: modified"),
                () -> assertTrue(root.has("path"), "Нет поля: path"),
                () -> assertTrue(root.has("type"), "Нет поля: type"),
                () -> assertTrue(root.has("resource_id"), "Нет поля: resource_id"),
                () -> assertTrue(root.has("revision"), "Нет поля: revision"),
                () -> assertTrue(root.has("comment_ids"), "Нет поля: comment_ids"),
                () -> assertTrue(root.has("exif"), "Нет поля: exif"),
                () -> assertTrue(root.has("origin_path"), "Нет поля: origin_path, хотя ресурс в корзине"),

                //ресурс не опубликован, поля public_key быть не должно
                () -> assertFalse(root.has("public_key"), "Обнаружено поле: public_key, хотя ресурс не ресурс не опубликован"),
                () -> assertFalse(root.has("public_url"), "Обнаружено поле: public_url, хотя ресурс не ресурс не опубликован")
        );

    }

    @Test
    @DisplayName("Проверка успешного получения метаинформации о папке в корзине, когда в запросе указано только свойство name, которое нужно вернуть")
    public void folderInfoFromDiskTestWithFieldsInTrash() throws Exception {
        Response response = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "name");
        String json = response.getBody().asString();
        assertEquals(SC_OK, response.getStatusCode(),
                "Ожидался код " + SC_OK + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));

        JsonNode root = objectMapper.readTree(json);
        assertAll(
                () -> assertTrue(root.has("name"), "Нет поля: name"),
                //в ответе не должно быть никаких полей, кроме name
                () -> assertFalse(root.has("_embedded"), "Обнаружено поле: _embedded"),
                () -> assertFalse(root.has("created"), "Обнаружено поле: created"),
                () -> assertFalse(root.has("modified"), "Обнаружено поле: modified"),
                () -> assertFalse(root.has("path"), "Обнаружено поле: path"),
                () -> assertFalse(root.has("type"), "Обнаружено поле: type"),
                () -> assertFalse(root.has("resource_id"), "Обнаружено поле: resource_id"),
                () -> assertFalse(root.has("revision"), "Обнаружено поле: revision"),
                () -> assertFalse(root.has("comment_ids"), "Обнаружено поле: comment_ids"),
                () -> assertFalse(root.has("exif"), "Обнаружено поле: exif"),
                () -> assertFalse(root.has("origin_path"), "Обнаружено поле: origin_path, хотя ресурс не в корзине"),
                () -> assertFalse(root.has("public_key"), "Обнаружено поле: public_key, хотя ресурс не ресурс не опубликован"),
                () -> assertFalse(root.has("public_url"), "Обнаружено поле: public_url, хотя ресурс не ресурс не опубликован")
        );

    }

    @Test
    @DisplayName("Проверка невозможности получения информации о ресурсе, который отсутствует в корзине")
    public void missingFolderInfoFromDiskTestInTrash() {
        //перед тестом удаляется перемещенная в корзину на этапе BeforeAll папка
       FolderUtils.folderDeleteFromTrash(accessToken, trashDirContents);

        Response response = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "");
        assertEquals(SC_NOT_FOUND, response.getStatusCode(),
                "Ожидался код " + SC_NOT_FOUND + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));

    }

    @Test
    @DisplayName("Проверка невозможности получения информации о папке в корзине без токена авторизации")
    public void folderInfoFromDiskTestWithoutAuthorizationInTrash() {
        Response response = FolderUtils.metaInformationFromFolderInTrash("", trashDirContents, "");
        assertEquals(SC_UNAUTHORIZED, response.getStatusCode(),
                "Ожидался код " + SC_UNAUTHORIZED + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Проверка невозможности получения информации о папке в корзине без указания path")
    public void folderInfoFromDiskTestWithoutPathInTrash() {
        Response response = FolderUtils.metaInformationFromFolderInTrash(accessToken, "", "");
        assertEquals(SC_NOT_FOUND, response.getStatusCode(),
                "Ожидался код " + SC_NOT_FOUND + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @AfterAll
    @DisplayName("Постусловия для проверок получения метаинформации о папке в Корзине")
    @Description("Очистка корзины после тестов")
    public static void tearDown(){
         Utils.clearTrash(accessToken);
    }
}
