package net.yandex.cloudapi;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.apache.http.HttpStatus.*;
import static org.junit.jupiter.api.Assertions.*;

public class MetaInformationFromFolderOnDiskTest {
    private static String accessToken;
    private ObjectMapper objectMapper = new ObjectMapper();
    private Folder folder;


    @BeforeEach
    @DisplayName("Предусловия для проверок получения метаинформации о папке на Диске")
    @Description("Установка базового URL и создание тестовых папок")

    public void setUp() {
        Utils.setUp();
        accessToken = Utils.getDiskToken();
        folder = new Folder(Folder.folderRandomName(7));
        FolderUtils.folderCreate(accessToken, folder.getName());
    }

    @Test
    @DisplayName("Проверка успешного получения метаинформации о папке на Диске без указания в запросе fields, которые нужно вернуть")
    public void folderInfoFromDiskTestWithoutFields() throws Exception {
        Response response = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "");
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
                //ресурс находится на диске, поля origin_path быть не должно
                () -> assertFalse(root.has("origin_path"), "Обнаружено поле: origin_path, хотя ресурс не в корзине"),
                //ресурс не опубликован, поля public_key быть не должно
                () -> assertFalse(root.has("public_key"), "Обнаружено поле: public_key, хотя ресурс не ресурс не опубликован"),
                () -> assertFalse(root.has("public_url"), "Обнаружено поле: public_url, хотя ресурс не ресурс не опубликован")
        );

    }

    @Test
    @DisplayName("Проверка успешного получения метаинформации о папке, когда в запросе указано только свойство name, которое нужно вернуть")
    public void folderInfoFromDiskTestWithFields() throws Exception {
        Response response = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "name");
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
    @DisplayName("Проверка невозможности получения информации о ресурсе, который отсутствует на диске")
    public void missingFolderInfoFromDiskTest() {
        //перед тестом удаляется созданная на этапе BeforeAll папка
        FolderUtils.folderDelete(accessToken, folder.getName(), true);

        Response response = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "");
        assertEquals(SC_NOT_FOUND, response.getStatusCode(),
                "Ожидался код " + SC_NOT_FOUND + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));

    }

    @Test
    @DisplayName("Проверка невозможности получения информации о ресурсе без токена авторизации")
    public void folderInfoFromDiskTestWithoutAuthorization() {
         Response response = FolderUtils.metaInformationFromFolderOnDisk("", folder.getName(), "");
        assertEquals(SC_UNAUTHORIZED, response.getStatusCode(),
                "Ожидался код " + SC_UNAUTHORIZED + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));

    }

    @Test
    @DisplayName("Проверка невозможности получения информации о ресурсе без указания path")
    public void folderInfoFromDiskTestWithoutPath() {
        Response response = FolderUtils.metaInformationFromFolderOnDisk(accessToken, "", "");
        assertEquals(SC_BAD_REQUEST, response.getStatusCode(),
                "Ожидался код " + SC_BAD_REQUEST + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));

    }
    @AfterEach
    @DisplayName("Постусловия для проверок получения метаинформации о папке на Диске")
    @Description("Безвозвратное удаление созданных во время теста папок")
    public void tearDown(){
        if(folder != null){
            FolderUtils.folderDelete(accessToken, folder.getName(), true);
        }
    }
}





