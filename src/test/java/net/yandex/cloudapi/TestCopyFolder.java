package net.yandex.cloudapi;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.apache.http.HttpStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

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

        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при копировании пустой папки. Ожидался %s; ответ: %s %s",
                        SC_CREATED, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_CREATED);
    }


    @Test
    @DisplayName("Проверка успешного копирования непустой папки")
    public void folderWithSubFolderCopyTest(){
        //создание подпапки
        String subfolderName = Folder.folderRandomName(8);
        FolderUtils.subfolderCreate(accessToken, folderFrom.getName(), subfolderName);
        Response response = FolderUtils.copyFolder(accessToken, folderFrom.getName(), folderTo.getName(), false);
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при копировании непустой папки. Ожидался %s; ответ: %s %s",
                        SC_ACCEPTED, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_ACCEPTED);
    }

    @Test
    @DisplayName("Проверка невозможности скопировать папку, если в целевой директории уже есть папка с таким именем без указания overwrite")
    public void folderReCopyTestWithoutOverwrite(){
        //создание папки с путем, равным целевому
        FolderUtils.folderCreate(accessToken, folderTo.getName());

        Response response = FolderUtils.copyFolder(accessToken, folderFrom.getName(), folderTo.getName(), false);
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при копировании папки, если в целевой директории уже есть папка с таким именем без указания overwrite. Ожидался %s; ответ: %s %s",
                        SC_CONFLICT, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_CONFLICT);
    }

    @Test
    @DisplayName("Проверка возможности скопировать папку, если в целевой директории уже есть папка с таким именем, но указан overwrite")
    public void folderReCopyTestWithOverwrite(){
        //создание папки с путем, равным целевому
        FolderUtils.folderCreate(accessToken, folderTo.getName());

        Response response = FolderUtils.copyFolder(accessToken, folderFrom.getName(), folderTo.getName(), true);

        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при копировании папки, если в целевой директории уже есть папка с таким именем, но указан overwrite. Ожидался %s; ответ: %s %s",
                        SC_CREATED, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_CREATED);
    }

    @Test
    @DisplayName("Проверка невозможности скопировать несуществующую папку")
    public void absentFolderCopyTest(){
        String randomPath = Folder.folderRandomName(10);
        Response response = FolderUtils.copyFolder(accessToken, randomPath, folderTo.getName(), false);
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при копировании несуществующей папки. Ожидался %s; ответ: %s %s",
                        SC_NOT_FOUND, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_NOT_FOUND);
    }

    @Test
    @DisplayName("Проверка невозможности скопировать папку без указания пути к создаваемому ресурсу")
    public void folderCopyTestWithoutPathTo(){
        Response response = FolderUtils.copyFolder(accessToken, folderFrom.getName(), "", false);
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при копировании папки без указания пути к создаваемому ресурсу. Ожидался %s; ответ: %s %s",
                        SC_BAD_REQUEST, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_BAD_REQUEST);
      }

    @Test
    @DisplayName("Проверка невозможности скопировать папку без указания токена авторизации")
    public void folderCopyTestWithoutAuthorization(){
        Response response = FolderUtils.copyFolder("", folderFrom.getName(), folderTo.getName(), false);
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при копировании папки без указания токена авторизации. Ожидался %s; ответ: %s %s",
                        SC_UNAUTHORIZED, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_UNAUTHORIZED);
     }

    @Test
    @DisplayName("Проверка невозможности скопировать папку без указания пути к копируемому ресурсу.")
    public void folderCopyTestWithoutPathFrom(){
        Response response = FolderUtils.copyFolder(accessToken, "", folderTo.getName(), false);
        assertThat(response.getStatusCode())
                .as("HTTP статус ответа при копировании папки без указания пути к копируемому ресурсу. Ожидался %s; ответ: %s %s",
                        SC_BAD_REQUEST, response.getStatusCode(), response.jsonPath().getString("message"))
                .isEqualTo(SC_BAD_REQUEST);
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
