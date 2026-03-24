package net.yandex.cloudapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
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

        assertThat(response.getStatusCode())
                .as("HTTP статус ответа, получения метаинформации о папке в корзине, если в запросе не указаны fields, которые нужно вернуть. Ожидался %s; ответ: %s %s",
                        SC_OK, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_OK);

        JsonNode root = objectMapper.readTree(json);

        assertSoftly(softly -> {
            softly.assertThat(root.has("name")).as("Нет поля: name").isTrue();
            softly.assertThat(root.has("_embedded")).as("Нет поля: _embedded").isTrue();
            softly.assertThat(root.has("created")).as("Нет поля: created").isTrue();
            softly.assertThat(root.has("modified")).as("Нет поля: modified").isTrue();
            softly.assertThat(root.has("path")).as("Нет поля: path").isTrue();
            softly.assertThat(root.has("type")).as("Нет поля: type").isTrue();
            softly.assertThat(root.has("resource_id")).as("Нет поля: resource_id").isTrue();
            softly.assertThat(root.has("revision")).as("Нет поля: revision").isTrue();
            softly.assertThat(root.has("comment_ids")).as("Нет поля: comment_ids").isTrue();
            softly.assertThat(root.has("exif")).as("Нет поля: exif").isTrue();
            softly.assertThat(root.has("origin_path")).as("Нет поля: origin_path").isTrue();

                //ресурс не опубликован, поля public_key быть не должно
            softly.assertThat(root.has("public_key")).as("Обнаружено поле: public_key, хотя ресурс не опубликован").isFalse();
            softly.assertThat(root.has("public_url")).as("Обнаружено поле: public_url, хотя ресурс не опубликован").isFalse();
        });
    }

    @Test
    @DisplayName("Проверка успешного получения метаинформации о папке в корзине, когда в запросе указано только свойство name, которое нужно вернуть")
    public void folderInfoFromDiskTestWithFieldsInTrash() throws Exception {
        Response response = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "name");
        String json = response.getBody().asString();

        assertThat(response.getStatusCode())
                .as("HTTP статус ответа получения метаинформации о папке в корзине, если в запросе указано только свойство name. Ожидался %s; ответ: %s %s",
                        SC_OK, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_OK);


        JsonNode root = objectMapper.readTree(json);

        assertSoftly(softly -> {
            softly.assertThat(root.has("name")).as("Нет поля: name").isTrue();

            //в ответе не должно быть никаких полей, кроме name
            softly.assertThat(root.has("_embedded")).as("Обнаружено поле: _embedded").isFalse();
            softly.assertThat(root.has("created")).as("Обнаружено поле: created").isFalse();
            softly.assertThat(root.has("modified")).as("Обнаружено поле: modified").isFalse();
            softly.assertThat(root.has("path")).as("Обнаружено поле: path").isFalse();
            softly.assertThat(root.has("type")).as("Обнаружено поле: type").isFalse();
            softly.assertThat(root.has("resource_id")).as("Обнаружено поле: resource_id").isFalse();
            softly.assertThat(root.has("revision")).as("Обнаружено поле: revision").isFalse();
            softly.assertThat(root.has("comment_ids")).as("Обнаружено поле: comment_ids").isFalse();
            softly.assertThat(root.has("exif")).as("Обнаружено поле: exif").isFalse();

            softly.assertThat(root.has("origin_path")).as("Обнаружено поле: origin_path, хотя ресурс не в корзине").isFalse();
            softly.assertThat(root.has("public_key")).as("Обнаружено поле: public_key, хотя ресурс не опубликован").isFalse();
            softly.assertThat(root.has("public_url")).as("Обнаружено поле: public_url, хотя ресурс не опубликован").isFalse();
        });
    }

    @Test
    @DisplayName("Проверка невозможности получения информации о ресурсе, который отсутствует в корзине")
    public void missingFolderInfoFromDiskTestInTrash() {
        //перед тестом удаляется перемещенная в корзину на этапе BeforeAll папка
       FolderUtils.folderDeleteFromTrash(accessToken, trashDirContents);

        Response response = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "");
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при получении информации о папке, которая отсутствует в корзине. Ожидался %s; ответ: %s %s",
                        SC_NOT_FOUND, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_NOT_FOUND);
    }

    @Test
    @DisplayName("Проверка невозможности получения информации о папке в корзине без токена авторизации")
    public void folderInfoFromDiskTestWithoutAuthorizationInTrash() {
        Response response = FolderUtils.metaInformationFromFolderInTrash("", trashDirContents, "");

        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при получении информации о папке в корзине без токена авторизации. Ожидался %s; ответ: %s %s",
                        SC_UNAUTHORIZED, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_UNAUTHORIZED);
        }


    @Test
    @DisplayName("Проверка невозможности получения информации о папке в корзине без указания path")
    public void folderInfoFromDiskTestWithoutPathInTrash() {
        Response response = FolderUtils.metaInformationFromFolderInTrash(accessToken, "", "");
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при получении информации о папке в корзине без указания path. Ожидался %s; ответ: %s %s",
                        SC_NOT_FOUND, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_NOT_FOUND);
    }

    @AfterAll
    @DisplayName("Постусловия для проверок получения метаинформации о папке в Корзине")
    @Description("Очистка корзины после тестов")
    public static void tearDown(){
         Utils.clearTrash(accessToken);
    }
}
