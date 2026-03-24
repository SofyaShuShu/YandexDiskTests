package net.yandex.cloudapi;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.apache.http.HttpStatus.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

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

        assertThat(response.getStatusCode())
                .as("HTTP статус ответа получения метаинформации о папке на Диске, если в запросе не указаны fields, которые нужно вернуть. Ожидался %s; ответ: %s %s",
                        SC_OK, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_OK);

        JsonNode root = objectMapper.readTree(json);
        assertSoftly(softly -> {
                softly.assertThat(root.has("name")).as("Нет поля: name").isTrue();
                softly.assertThat(root.has("_embedded")).as("Нет поля: _embedded").isTrue();
                softly.assertThat(root.has("created")).as("Нет поля: created").isTrue();
                softly.assertThat(root.has("path")).as("Нет поля: path").isTrue();
                softly.assertThat(root.has("type")).as("Нет поля: type").isTrue();
                softly.assertThat(root.has("modified")).as("Нет поля: modified").isTrue();
                softly.assertThat(root.has("resource_id")).as("Нет поля: resource_id").isTrue();
                softly.assertThat(root.has("revision")).as("Нет поля: revision").isTrue();
                softly.assertThat(root.has("comment_ids")).as("Нет поля: comment_ids").isTrue();
                softly.assertThat(root.has("exif")).as("Нет поля: exif").isTrue();

                //ресурс находится на диске, поля origin_path быть не должно
                softly.assertThat(root.has("origin_path")).as("Обнаружено поле: origin_path, хотя ресурс не в корзине").isFalse();
                //ресурс не опубликован, поля public_key быть не должно
                softly.assertThat(root.has("public_key")).as("Обнаружено поле: public_key, хотя ресурс не опубликован").isFalse();
                softly.assertThat(root.has("public_url")).as("Обнаружено поле: public_url, хотя ресурс не опубликован").isFalse();
        });
    }

    @Test
    @DisplayName("Проверка успешного получения метаинформации о папке, когда в запросе указано только свойство name, которое нужно вернуть")
    public void folderInfoFromDiskTestWithFields() throws Exception {
        Response response = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "name");
        String json = response.getBody().asString();

        assertThat(response.getStatusCode())
                .as("HTTP статус ответа получения метаинформации о папке на Диске, если в запросе указано только свойство name. Ожидался %s; ответ: %s %s",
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

            softly.assertThat(root.has("origin_path")).as("Обнаружено поле: origin_path, хотя папка не в корзине").isFalse();
            softly.assertThat(root.has("public_key")).as("Обнаружено поле: public_key, хотя папка не опубликована").isFalse();
            softly.assertThat(root.has("public_url")).as("Обнаружено поле: public_url, хотя папка не опубликована").isFalse();
        });
    }

    @Test
    @DisplayName("Проверка невозможности получения информации о ресурсе, который отсутствует на диске")
    public void missingFolderInfoFromDiskTest() {
        //перед тестом удаляется созданная на этапе BeforeAll папка
        FolderUtils.folderDelete(accessToken, folder.getName(), true);

        Response response = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "");

            assertThat(response.getStatusCode())
                    .as("HTTP статус ответа получения метаинформации о папке, которая отсутствует на Диске. Ожидался %s; ответ: %s %s",
                            SC_NOT_FOUND, response.getStatusCode(), response.jsonPath().getString("message"))
                    .isEqualTo(SC_NOT_FOUND);
    }

    @Test
    @DisplayName("Проверка невозможности получения информации о ресурсе без токена авторизации")
    public void folderInfoFromDiskTestWithoutAuthorization() {
         Response response = FolderUtils.metaInformationFromFolderOnDisk("", folder.getName(), "");

        assertThat(response.getStatusCode())
                .as("HTTP статус ответа получения метаинформации о папке на Диске без токена авторизации. Ожидался %s; ответ: %s %s",
                        SC_UNAUTHORIZED, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_UNAUTHORIZED);
    }

    @Test
    @DisplayName("Проверка невозможности получения информации о ресурсе без указания path")
    public void folderInfoFromDiskTestWithoutPath() {
        Response response = FolderUtils.metaInformationFromFolderOnDisk(accessToken, "", "");

        assertThat(response.getStatusCode())
                .as("HTTP статус ответа получения метаинформации о папке на Диске без указания path. Ожидался %s; ответ: %s %s",
                        SC_BAD_REQUEST, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_BAD_REQUEST);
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





