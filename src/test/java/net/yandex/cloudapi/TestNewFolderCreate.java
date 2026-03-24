package net.yandex.cloudapi;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;


import static org.apache.http.HttpStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

public class TestNewFolderCreate {
    private static String accessToken;
    private Folder folder;
    private final String ROOT_DIRECTORY = "https://cloud-api.yandex.net/v1/disk/resources?path=disk%3A%2F";


    @BeforeAll
    @DisplayName("Предусловия для проверок создания папок на Диске")
    @Description("Установка базового URI")
    public static void setUp() {
        Utils.setUp();
        accessToken = Utils.getDiskToken();
    }


    @ParameterizedTest(name = "Длина имени папки = {0}")
    @ValueSource(ints = {1, 2, 254, 255})
    @DisplayName("Проверка успешного создания папки")
    @Description("Параметризованный тест для проверки граничных значений длины имени папки: проверка кода и ссылки на созданную папку")
    public void folderCreateTestWith1Symbol(int nameLength){
        folder = new Folder(Folder.folderRandomName(nameLength));
        Response response = FolderUtils.folderCreate(accessToken, folder.getName());
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа создания папки (длина имени папки = %d). Ожидался %s; ответ: %s %s",
                        SC_CREATED, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_CREATED);

        String actualPath = response.jsonPath().getString("href");
        String expectedPath = ROOT_DIRECTORY + folder.getName();

        assertThat(actualPath)
            .as("Путь к созданной папке должен быть (длина имени папки = %d): %s, реальный путь: %s", expectedPath, actualPath)
            .isEqualTo(expectedPath);

    }


    @Test
    @DisplayName("Проверка невозможности создания папки с длиной имени 256 символов: проверка граничных значений длины имени папки")
    public void folderCreateTestWith256Symbols(){
        folder = new Folder(Folder.folderRandomName(256));
        System.out.println(folder.getName());
        Response response = FolderUtils.folderCreate(accessToken, folder.getName());
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при создании папки с длиной имени 256 символов. Ожидался %s; ответ: %s %s",
                        SC_BAD_REQUEST, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_BAD_REQUEST);
    }

    @Test
    @DisplayName("Проверка невозможности создания папки без указания path")
    public void folderCreateTestWithoutPath(){
        Response response = FolderUtils.folderCreate(accessToken, "");
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при создании папки без указания path. Ожидался %s; ответ: %s %s",
                        SC_BAD_REQUEST, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_BAD_REQUEST);
    }

    @Test
    @DisplayName("Проверка невозможности создания папки без авторизации")
    public void folderCreateTestWithoutAuthorization(){
        folder = new Folder(Folder.folderRandomName(10));
        Response response = FolderUtils.folderCreate("", folder.getName());
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при создании папки без авторизации. Ожидался %s; ответ: %s %s",
                        SC_UNAUTHORIZED, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_UNAUTHORIZED);
    }

    @Test
    @DisplayName("Проверка невозможности повторного создания папки с одинаковым именем и путем")
    public void folderCreateTesWithDuplicateName(){
        folder = new Folder(Folder.folderRandomName(10));
        //создание первой папки
        FolderUtils.folderCreate(accessToken, folder.getName());
        //попытка создания ее дубликата
        Response response = FolderUtils.folderCreate(accessToken, folder.getName());
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при повторном создании папки с одинаковым именем и путем. Ожидался %s; ответ: %s %s",
                        SC_CONFLICT, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_CONFLICT);
    }

    @AfterEach
    @DisplayName("Постусловия для проверок создания папок на Диске")
    @Description("Безвозвратное удаление созданных во время теста папок")
    public void tearDown(){
        if(folder != null){
        FolderUtils.folderDelete(accessToken, folder.getName(), true);
        }
    }
}
