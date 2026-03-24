package net.yandex.cloudapi;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.apache.http.HttpStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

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
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при удалении пустой папки (с перемещением в корзину). Ожидался %s; ответ: %s",
                        SC_NO_CONTENT, response.getStatusCode())
                .isEqualTo(SC_NO_CONTENT);

        //Проверка, что папка отсутствует на диске
        Response responseMetainformationFromDisk = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "");
        Utils.waitGetMetaInformationFromFolderOnDisk(accessToken, folder.getName(), "", SC_NOT_FOUND);
        assertThat(responseMetainformationFromDisk.getStatusCode())
                .as("HTTP статус ответа отсутствия папки на диске после перемещения в корзину. Ожидался %s; ответ: %s",
                        SC_NOT_FOUND, response.getStatusCode())
                .isEqualTo(SC_NOT_FOUND);

        //Проверка, что папка появилась в Корзине
        trashDirContents = FolderUtils.getTrashInfo(accessToken, folder.getName());
        Utils.waitGetMetaInformationFromFolderInTrash(accessToken, trashDirContents, "", SC_OK);

        Response responseMetainformationFromTrash = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "");
        assertThat(responseMetainformationFromTrash.getStatusCode())
                .as("HTTP статус ответа появления папки в Корзине. Ожидался %s; ответ: %s",
                        SC_OK, response.getStatusCode())
                .isEqualTo(SC_OK);
        }


    @Test
    @DisplayName("Тест успешного удаления папки, в которой есть вложенная папка")
    public void folderWithSubfolderDeleteTest(){
        //создаем вложенную папку
        childFolder = new Folder(Folder.folderRandomName(5));
        FolderUtils.subfolderCreate(accessToken, folder.getName(), childFolder.getName());
        Utils.waitFolderCreateSuccess(accessToken, folder.getName() + "/" + childFolder.getName(), "", SC_OK);

        Response response = FolderUtils.folderDelete(accessToken, folder.getName(), false);
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа перемещения непустой папки в Корзину. Ожидался %s; ответ: %s %s",
                        SC_ACCEPTED, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_ACCEPTED);

        //Проверка, что папка отсутствует на диске
        Utils.waitGetMetaInformationFromFolderOnDisk(accessToken, folder.getName(), "", SC_NOT_FOUND);
        Response responseMetainformationFromDisk = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "");
        assertThat(responseMetainformationFromDisk.getStatusCode())
                 .as("HTTP статус ответа отсутствия непустой папки на Диске после удаления. Ожидался %s; ответ: %s",
                         SC_NOT_FOUND, response.getStatusCode())
                 .isEqualTo(SC_NOT_FOUND);

        //Проверка, что папка появилась в Корзине
        trashDirContents = FolderUtils.getTrashInfo(accessToken, folder.getName());
        Utils.waitGetMetaInformationFromFolderInTrash(accessToken, trashDirContents, "", SC_OK);

        Response responseMetainformationFromTrash = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "name");
        assertThat(responseMetainformationFromTrash.getStatusCode())
                .as("HTTP статус ответа появления непустой папки в Корзине после удаления. Ожидался %s; ответ: %s %s",
                        SC_OK, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_OK);
    }

    @Test
    @DisplayName("Тест успешного безвозвратного удаления пустой папки")
    public void folderDeleteTestWithoutTrash(){
        Response response = FolderUtils.folderDelete(accessToken, folder.getName(), true);
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа удаления пустой папки без перемещения в Корзину. Ожидался %s; ответ: %s",
                        SC_NO_CONTENT, response.getStatusCode())
                .isEqualTo(SC_NO_CONTENT);

        //Проверка, что папка отсутствует на диске
        Response responseMetainformationFromDisk = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "");
        Utils.waitGetMetaInformationFromFolderOnDisk(accessToken, folder.getName(), "", SC_NOT_FOUND);
        assertThat(responseMetainformationFromDisk.getStatusCode())
                .as("HTTP статус ответа отсутствия папки на Диске. Ожидался %s; ответ: %s %s",
                        SC_NOT_FOUND, response.getStatusCode())
                .isEqualTo(SC_NOT_FOUND);


        //Проверка, что папка отсутствует в Корзине
        trashDirContents = FolderUtils.getTrashInfo(accessToken, folder.getName());
        Utils.waitGetMetaInformationFromFolderInTrash(accessToken, trashDirContents, "", SC_NOT_FOUND);
        Response responseMetainformationFromTrash = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "");
        assertThat(responseMetainformationFromTrash.getStatusCode())
                .as("HTTP статус ответа отсутствия папки в Корзине. Ожидался %s; ответ: %s",
                        SC_NOT_FOUND, response.getStatusCode())
                .isEqualTo(SC_NOT_FOUND);
    }

    @Test
    @DisplayName("Тест успешного безвозвратного удаления непустой папки")
    public void folderWithSubfolderDeleteTestWithoutTrash(){
        //создаем вложенную папку
        childFolder = new Folder(Folder.folderRandomName(5));
        FolderUtils.subfolderCreate(accessToken, folder.getName(), childFolder.getName());
        Utils.waitFolderCreateSuccess(accessToken, folder.getName() + "/" + childFolder.getName(), "", SC_OK);

        Response response = FolderUtils.folderDelete(accessToken, folder.getName(), true);
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа удаления непустой папки без перемещения в Корзину. Ожидался %s; ответ: %s %s",
                        SC_ACCEPTED, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_ACCEPTED);

        //Проверка, что папка отсутствует на диске
        Utils.waitGetMetaInformationFromFolderOnDisk(accessToken, folder.getName(), "", SC_NOT_FOUND);
        Response responseMetainformationFromDisk = FolderUtils.metaInformationFromFolderOnDisk(accessToken, folder.getName(), "");
        assertThat(responseMetainformationFromDisk.getStatusCode())
                .as("HTTP статус ответа отсутствия непустой папки на Диске. Ожидался %s; ответ: %s %s",
                        SC_NOT_FOUND, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_NOT_FOUND);

        //Проверка, что папка отсутствует в Корзине
        trashDirContents = FolderUtils.getTrashInfo(accessToken, folder.getName());
        Utils.waitGetMetaInformationFromFolderInTrash(accessToken, trashDirContents, "", SC_NOT_FOUND);

        Response responseMetainformationFromTrash = FolderUtils.metaInformationFromFolderInTrash(accessToken, trashDirContents, "name");
        assertThat(responseMetainformationFromTrash.getStatusCode())
                .as("HTTP статус ответа отсутствия непустой папки в Корзине. Ожидался %s; ответ: %s %s",
                        SC_NOT_FOUND, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_NOT_FOUND);
    }


    @Test
    @DisplayName("Проверка невозможности повторного удаления уже удаленной папки")
    public void folderReDeleteTest(){
        FolderUtils.folderDelete(accessToken, folder.getName(), false);
        Response response = FolderUtils.folderDelete(accessToken, folder.getName(), false);
        assertThat(response.getStatusCode())
                .as("HTTP статус повторного удаления уже удаленной папки. Ожидался %s; ответ: %s %s",
                        SC_NOT_FOUND, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_NOT_FOUND);
    }

    @Test
    @DisplayName("Проверка невозможности удаления папки неавторизованным пользователем")
    public void folderDeleteWithoutAuthorizationTest(){
        Response response = FolderUtils.folderDelete("", folder.getName(), false);
        assertThat(response.getStatusCode())
                .as("HTTP статус удаления папки неавторизованным пользователем. Ожидался %s; ответ: %s %s",
                        SC_UNAUTHORIZED, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_UNAUTHORIZED);
     }

    @Test
    @DisplayName("Проверка невозможности удаления папки без указания пути")
    public void folderDeleteWithoutPathTest(){
        Response response = FolderUtils.folderDelete(accessToken, "", false);
        assertThat(response.getStatusCode())
                .as("HTTP статус удаления папки без указания пути. Ожидался %s; ответ: %s %s",
                        SC_BAD_REQUEST, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_BAD_REQUEST);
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

