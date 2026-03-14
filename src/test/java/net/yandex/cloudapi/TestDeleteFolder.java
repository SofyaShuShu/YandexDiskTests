package net.yandex.cloudapi;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.apache.http.HttpStatus.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestDeleteFolder {
    private static String accessToken;
    private String trashDirContents;
    private Folder folder;
    private Folder childFolder;


    @BeforeEach
    @DisplayName("Предусловия для проверок удаления папок с Диска")
    @Description("Установка базового URL и создание папки")
    public void setUp() {
        Utils.setUp();
        accessToken = Utils.getDiskToken();
        folder = new Folder(Folder.folderRandomName(7));
        FolderUtils.folderCreate(accessToken, folder.getName());
    }

    @Test
    @DisplayName("Тест успешного удаления пустой папки (с перемещением в корзину)")
    public void folderDeleteTest(){
        Response response = FolderUtils.folderDelete(accessToken, folder.getName(), false);
        assertEquals(SC_NO_CONTENT, response.getStatusCode(),
                "Ожидался код " + SC_NO_CONTENT + ", сервер вернул код " + response.getStatusCode());

        //Проверка, что папка отсутствует на диске
        Response responseMetainformationFromDisk = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "");
        Utils.waitGetMetaInformationFromFolderOnDisk(accessToken, folder.getName(), "", SC_NOT_FOUND);
        assertEquals(SC_NOT_FOUND, responseMetainformationFromDisk.getStatusCode(),
                "Ожидался код " + SC_NOT_FOUND + ", сервер вернул код " + responseMetainformationFromDisk.getStatusCode());

        //Проверка, что папка появилась в Корзине
        trashDirContents = FolderUtils.getTrashInfo(accessToken, folder.getName());
        Utils.waitGetMetaInformationFromFolderInTrash(accessToken, trashDirContents, "", SC_OK);

        Response responseMetainformationFromTrash = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "");
        assertEquals(SC_OK, responseMetainformationFromTrash.getStatusCode(),
                "Ожидался код " + SC_OK + ", сервер вернул код " + responseMetainformationFromTrash.getStatusCode());
        }


    @Test
    @DisplayName("Тест успешного удаления папки, в которой есть вложенная папка")
    public void folderWithSubfolderDeleteTest(){
        //создаем вложенную папку
        childFolder = new Folder(Folder.folderRandomName(5));
        FolderUtils.subfolderCreate(accessToken, folder.getName(), childFolder.getName());
        Utils.waitFolderCreateSuccess(accessToken, folder.getName() + "/" + childFolder.getName(), "", SC_OK);

        Response response = FolderUtils.folderDelete(accessToken, folder.getName(), false);
        assertEquals(SC_ACCEPTED, response.getStatusCode(),
                "Ожидался код " + SC_ACCEPTED + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));

        //Проверка, что папка отсутствует на диске
        Response responseMetainformationFromDisk = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "");
        Utils.waitGetMetaInformationFromFolderOnDisk(accessToken, folder.getName(), "", SC_NOT_FOUND);

        assertEquals(SC_NOT_FOUND, responseMetainformationFromDisk.getStatusCode(),
                "Ожидался код " + SC_NOT_FOUND + ", сервер вернул код " + responseMetainformationFromDisk.getStatusCode() + " " + responseMetainformationFromDisk.jsonPath().getString("message"));

        //Проверка, что папка появилась в Корзине
        trashDirContents = FolderUtils.getTrashInfo(accessToken, folder.getName());
        Utils.waitGetMetaInformationFromFolderInTrash(accessToken, trashDirContents, "", SC_OK);

        Response responseMetainformationFromTrash = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "name");
        assertEquals(SC_OK, responseMetainformationFromTrash.getStatusCode(),
                "Ожидался код " + SC_OK + ", сервер вернул код " + responseMetainformationFromTrash.getStatusCode() + " " + responseMetainformationFromTrash.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Тест успешного безвозвратного удаления пустой папки")
    public void folderDeleteTestWithoutTrash(){
        Response response = FolderUtils.folderDelete(accessToken, folder.getName(), true);
        assertEquals(SC_NO_CONTENT, response.getStatusCode(),
                "Ожидался код " + SC_NO_CONTENT + ", сервер вернул код " + response.getStatusCode());

        //Проверка, что папка отсутствует на диске
        Response responseMetainformationFromDisk = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "");
        Utils.waitGetMetaInformationFromFolderOnDisk(accessToken, folder.getName(), "", SC_NOT_FOUND);
        assertEquals(SC_NOT_FOUND, responseMetainformationFromDisk.getStatusCode(),
                "Ожидался код " + SC_NOT_FOUND + ", сервер вернул код " + responseMetainformationFromDisk.getStatusCode());


        //Проверка, что папка отсутствует в Корзине
        trashDirContents = FolderUtils.getTrashInfo(accessToken, folder.getName());
        Utils.waitGetMetaInformationFromFolderInTrash(accessToken, trashDirContents, "", SC_NOT_FOUND);
        Response responseMetainformationFromTrash = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "");
        assertEquals(SC_NOT_FOUND, responseMetainformationFromTrash.getStatusCode(),
                "Ожидался код " + SC_NOT_FOUND + ", сервер вернул код " + responseMetainformationFromTrash.getStatusCode());
    }

    @Test
    @DisplayName("Тест успешного безвозвратного удаления непустой папки")
    public void folderWithSubfolderDeleteTestWithoutTrash(){
        //создаем вложенную папку
        childFolder = new Folder(Folder.folderRandomName(5));
        FolderUtils.subfolderCreate(accessToken, folder.getName(), childFolder.getName());
        Utils.waitFolderCreateSuccess(accessToken, folder.getName() + "/" + childFolder.getName(), "", SC_OK);

        Response response = FolderUtils.folderDelete(accessToken, folder.getName(), true);
        assertEquals(SC_ACCEPTED, response.getStatusCode(),
                "Ожидался код " + SC_ACCEPTED + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));

        //Проверка, что папка отсутствует на диске
        Response responseMetainformationFromDisk = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "");
        Utils.waitGetMetaInformationFromFolderOnDisk(accessToken, folder.getName(), "", SC_NOT_FOUND);

        assertEquals(SC_NOT_FOUND, responseMetainformationFromDisk.getStatusCode(),
                "Ожидался код " + SC_NOT_FOUND + ", сервер вернул код " + responseMetainformationFromDisk.getStatusCode() + " " + responseMetainformationFromDisk.jsonPath().getString("message"));

        //Проверка, что папка отсутствует в Корзине
        trashDirContents = FolderUtils.getTrashInfo(accessToken, folder.getName());
        Utils.waitGetMetaInformationFromFolderInTrash(accessToken, trashDirContents, "", SC_NOT_FOUND);

        Response responseMetainformationFromTrash = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "name");
        assertEquals(SC_NOT_FOUND, responseMetainformationFromTrash.getStatusCode(),
                "Ожидался код " + SC_NOT_FOUND + ", сервер вернул код " + responseMetainformationFromTrash.getStatusCode() + " " + responseMetainformationFromTrash.jsonPath().getString("message"));
    }


    @Test
    @DisplayName("Проверка невозможности повторного удаления уже удаленной папки")
    public void folderReDeleteTest(){
        FolderUtils.folderDelete(accessToken, folder.getName(), false);
        Response response = FolderUtils.folderDelete(accessToken, folder.getName(), false);
        assertEquals(SC_NOT_FOUND, response.getStatusCode(),
                "Ожидался код " + SC_NOT_FOUND + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Проверка невозможности удаления папки неавторизованным пользователем")
    public void folderDeleteWithoutAuthorizationTest(){
        Response response = FolderUtils.folderDelete("", folder.getName(), false);
        assertEquals(SC_UNAUTHORIZED, response.getStatusCode(),
                "Ожидался код " + SC_UNAUTHORIZED + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Проверка невозможности удаления папки без указания пути")
    public void folderDeleteWithoutPathTest(){
        Response response = FolderUtils.folderDelete(accessToken, "", false);
        assertEquals(SC_BAD_REQUEST, response.getStatusCode(),
                "Ожидался код " + SC_BAD_REQUEST + ", сервер вернул код " + response.getStatusCode() + " " + response.jsonPath().getString("message"));
        }

    @AfterEach
    @DisplayName("Безвозвратное удаление созданных во время теста папок")
    public void tearDown(){
        if(folder != null){
            FolderUtils.folderDelete(accessToken, folder.getName(), true);
        }

        if(childFolder != null){
            FolderUtils.folderDelete(accessToken, childFolder.getName(), true);
        }
    }

    @AfterAll
    @DisplayName("Постусловия для проверок удаления папок с Диска")
    @Description("Очистка корзины после тестов")
    public static void clearTrash(){
        Utils.clearTrash(accessToken);
    }
  }

