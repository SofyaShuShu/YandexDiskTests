package net.yandex.cloudapi;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.apache.http.HttpStatus.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestCopyFolder {
    private static String accessToken;
    private Folder folderFrom;
    private Folder folderTo;


    @BeforeEach
    @DisplayName("Предусловия для проверок копирования папок на Диске")
    @Description("Установка базового URL и создание тестовых папок")
    public void setUp() {
        Utils.setUp();
        accessToken = Utils.getDiskToken();
        folderFrom = new Folder(Folder.folderRandomName(7));
        FolderUtils.folderCreate(accessToken, folderFrom.getName());
        folderTo = new Folder(Folder.folderRandomName(20));

    }

    @Test
    @DisplayName("Проверка успешного копирования пустой папки")
    public void folderEmptyCopyTest(){
        Response response = FolderUtils.copyFolder(accessToken, folderFrom.getName(), folderTo.getName(), false);
        assertEquals(SC_CREATED, response.getStatusCode(),
                "Ожидался код " + SC_CREATED + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Проверка успешного копирования непустой папки")
    public void folderWithSubFolderCopyTest(){
        //создание подпапки
        String subfolderName = Folder.folderRandomName(8);
        FolderUtils.subfolderCreate(accessToken, folderFrom.getName(), subfolderName);
        Response response = FolderUtils.copyFolder(accessToken, folderFrom.getName(), folderTo.getName(), false);
        assertEquals(SC_ACCEPTED, response.getStatusCode(),
                "Ожидался код " + SC_ACCEPTED + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Проверка невозможности скопировать папку, если в целевой директории уже есть папка с таким именем без указания overwrite")
    public void folderReCopyTestWithoutOverwrite(){
        //создание папки с путем, равным целевому
        FolderUtils.folderCreate(accessToken, folderTo.getName());

        Response response = FolderUtils.copyFolder(accessToken, folderFrom.getName(), folderTo.getName(), false);
        assertEquals(SC_CONFLICT, response.getStatusCode(),
                "Ожидался код " + SC_CONFLICT + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Проверка возможности скопировать папку, если в целевой директории уже есть папка с таким именем, но указан overwrite")
    public void folderReCopyTestWithOverwrite(){
        //создание папки с путем, равным целевому
        FolderUtils.folderCreate(accessToken, folderTo.getName());

        Response response = FolderUtils.copyFolder(accessToken, folderFrom.getName(), folderTo.getName(), true);
        assertEquals(SC_CREATED, response.getStatusCode(),
                "Ожидался код " + SC_CREATED + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Проверка невозможности скопировать несуществующую папку")
    public void absentFolderCopyTest(){
        String randomPath = Folder.folderRandomName(10);
        Response response = FolderUtils.copyFolder(accessToken, randomPath, folderTo.getName(), false);
        assertEquals(SC_NOT_FOUND, response.getStatusCode(),
                "Ожидался код " + SC_NOT_FOUND + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Проверка невозможности скопировать папку без указания пути к создаваемому ресурсу")
    public void folderCopyTestWithoutPathTo(){
        Response response = FolderUtils.copyFolder(accessToken, folderFrom.getName(), "", false);
        assertEquals(SC_BAD_REQUEST, response.getStatusCode(),
                "Ожидался код " + SC_BAD_REQUEST + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Проверка невозможности скопировать папку без указания токена авторизации")
    public void folderCopyTestWithoutAuthorization(){
        Response response = FolderUtils.copyFolder("", folderFrom.getName(), folderTo.getName(), false);
        assertEquals(SC_UNAUTHORIZED, response.getStatusCode(),
                "Ожидался код " + SC_UNAUTHORIZED + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Проверка невозможности скопировать папку без указания пути к копируемому ресурсу.")
    public void folderCopyTestWithoutPathFrom(){
        Response response = FolderUtils.copyFolder(accessToken, "", folderTo.getName(), false);
        assertEquals(SC_BAD_REQUEST, response.getStatusCode(),
                "Ожидался код " + SC_BAD_REQUEST + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @AfterEach
    @DisplayName("Постусловия для проверок копирования папок на Диске")
    @Description("Безвозвратное удаление созданных во время теста папок")
    public void tearDown(){
        if(folderTo != null){
            FolderUtils.folderDelete(accessToken, folderTo.getName(), true);
        }
        if(folderFrom != null){
            FolderUtils.folderDelete(accessToken, folderFrom.getName(), true);
        }
    }
}
