package modrinth;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;

/**
 * A class for interacting with the Modrinth API.
 *
 * @author Thaddeus Schelp
 */
public class Modrinth {
    /**
     * Environments in which a mod should be installed.
     */
    public enum Environment {
        CLIENT_AND_SERVER,
        CLIENT_ONLY,
        CLIENT_ONLY_SERVER_OPTIONAL,
        SINGLEPLAYER_ONLY,
        SERVER_ONLY,
        SERVER_ONLY_CLIENT_OPTIONAL,
        DEDICATED_SERVER_ONLY,
        CLIENT_OR_SERVER,
        CLIENT_OR_SERVER_PREFERS_BOTH,
        UNKNOWN
    }

    /**
     * A status of a project on Modrinth.
     */
    public enum Status {
        APPROVED,
        ARCHIVED,
        REJECTED,
        DRAFT,
        UNLISTED,
        LISTED,
        PROCESSING,
        WITHHELD,
        SCHEDULED,
        PRIVATE,
        UNKNOWN
    }

    static String VERSION_FILE_ENDPOINT = "https://api.modrinth.com/v2/version_file/";
    static String VERSION_FILES_ENDPOINT = "https://api.modrinth.com/v2/version_files";
    static String VERSION_ENDPOINT = "https://api.modrinth.com/v2/version/";
    static String PROJECT_ENDPOINT = "https://api.modrinth.com/v2/project/";
    static String PROJECTS_ENDPOINT = "https://api.modrinth.com/v2/projects/";

    /**
     * Gets a version from its hash.
     * @param hash The hash of the version to get.
     * @return The version.
     * @throws IOException If the request fails.
     */
    static JSONObject getVersionFromHash(String hash) throws IOException {
        return new JSONObject(new JSONTokener(URI.create(VERSION_FILE_ENDPOINT + hash).toURL().openStream()));
    }

    /**
     * Gets versions from their hashes.
     * @param hashes The hashes of the versions to get.
     * @return A JSONObject mapping hashes to their respective versions.
     */
    static JSONObject getVersionsFromHashes(String[] hashes) throws IOException{
        try (HttpClient client = HttpClient.newHttpClient()) {
            String body = Arrays.toString(hashes);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(VERSION_FILES_ENDPOINT))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return new JSONObject(new JSONTokener(response.body()));
        } catch (InterruptedException _) {}
        return new JSONObject(new JSONTokener(""));
    }

    /**
     * Gets a version from its ID.
     * @param id The ID of the version to get.
     * @return The version.
     * @throws IOException If the request fails.
     */
    static JSONObject getVersionFromId(String id) throws IOException {
        return new JSONObject(new JSONTokener(URI.create(VERSION_ENDPOINT + id).toURL().openStream()));
    }

    /**
     * Gets a project from its ID or slug.
     * @param idOrSlug The ID or slug of the project to get.
     * @return The project.
     * @throws IOException If the request fails.
     */
    static JSONObject getProjectFromIdOrSlug(String idOrSlug) throws IOException {
        return new JSONObject(new JSONTokener(URI.create(PROJECT_ENDPOINT + idOrSlug).toURL().openStream()));
    }

    /**
     * Gets projects from their IDs or slugs.
     * @param idsAndOrSlugs The IDs or slugs of the projects to get.
     * @return The projects.
     * @throws IOException If the request fails.
     */
    static JSONArray getProjectsFromIdsAndOrSlugs(String[] idsAndOrSlugs) throws IOException {
        return new JSONArray(new JSONTokener(URI.create(PROJECTS_ENDPOINT + "?ids="+ String.join(",", idsAndOrSlugs))
                .toURL()
                .openStream()));
    }
}
