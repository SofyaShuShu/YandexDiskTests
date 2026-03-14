package net.yandex.cloudapi;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class FolderUtils {


    //метод для создания папки
    public static Response folderCreate(String accessToken, String pathToFolder){
        Response response =
                given()
                        .header("Content-type", "application/json")
                        .header("Authorization", "OAuth " + accessToken)
                        .queryParam("path", pathToFolder)
                        .queryParam("fields", "name,_embedded.items.path")
                        .when()
                        .put(Urls.FILES_AND_FOLDERS_URL);
        return response;
    }

    //метод для создания подпапки
    public static Response subfolderCreate(String accessToken, String parentFolderName, String childFolderName){
        Response response =
                given()
                        .header("Authorization", "OAuth " + accessToken)
                        .queryParam("path", parentFolderName + "/" + childFolderName)
                        .queryParam("fields", "name,_embedded.items.path")
                        .when()
                        .put(Urls.FILES_AND_FOLDERS_URL);
        return response;
    }

    //метод для удаления папки с Диска
    public static Response folderDelete(String accessToken, String folderName, boolean permanently){
        Response response =
                given()
                        .header("Authorization", "OAuth " + accessToken)
                        .queryParam("path", folderName)
                        .queryParam("permanently", permanently)
                        .when()
                        .delete(Urls.FILES_AND_FOLDERS_URL);
        return response;
    }

    //метод для удаления папки, находящейся в корзине
    public static Response folderDeleteFromTrash(String accessToken, String folderName){
        Response response =
                given()
                        .header("Authorization", "OAuth " + accessToken)
                        .queryParam("path", folderName)
                        .when()
                        .delete(Urls.TRASH_URL);
        return response;
    }


    //метод для копирования папки
    public static Response copyFolder(String accessToken, String from, String to, boolean overwrite){
    Response response =
             given()
                .header("Authorization", "OAuth " + accessToken)
                .queryParams("from", from)
                .queryParams("path", to)
                .queryParams("overwrite", overwrite)
                .when()
                .post(Urls.COPY_RESOURCES_URL);
    return response;
    }

    //метод для получения метаинформации о папке на Диске
    public static Response metaInformationFromFolderOnDisk(String accessToken, String path, String fields){
        Response response =
                given()
                        .header("Authorization", "OAuth " + accessToken)
                        .queryParams("path", path)
                        .queryParams("fields", fields)
                        .when()
                        .get(Urls.FILES_AND_FOLDERS_URL);
        return response;
    }

    //метод для получения метаинформации о папке в Корзине
    public static Response metaInformationFromFolderInTrash(String accessToken, String pathToTrash, String fields){
        Response response =
                given()
                        .header("Authorization", "OAuth " + accessToken)
                        .queryParams("path", pathToTrash)
                        .queryParams("fields", fields)
                        .when()
                        .get(Urls.TRASH_URL);
        return response;
    }

    //метод для получения информации о содержимом Корзины
    public static String getTrashInfo(String accessToken, String folderName){
        Response response =
                given()
                        .header("Authorization", "OAuth " + accessToken)
                        .queryParams("path", "trash:/")
                        .when()
                        .get(Urls.TRASH_URL);

        String trashPath = response.jsonPath()
                .getString("_embedded.items.find { it.name.startsWith('" + folderName + "') }.path");
        return trashPath != null ? trashPath : "/trash/trash/";
    }
    }

