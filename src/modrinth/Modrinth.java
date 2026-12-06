package modrinth;

import edu.princeton.cs.algs4.Queue;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * A class for interacting with the Modrinth API.
 *
 * @author Thaddeus Schelp
 * @author Ash Bullock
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

    final static String VERSION_FILE_ENDPOINT = "https://api.modrinth.com/v2/version_file/";
    final static String VERSION_FILES_ENDPOINT = "https://api.modrinth.com/v2/version_files";
    final static String VERSION_ENDPOINT = "https://api.modrinth.com/v2/version/";
    final static String VERSIONS_ENDPOINT = "https://api.modrinth.com/v2/versions";
    final static String PROJECT_ENDPOINT = "https://api.modrinth.com/v2/project/";
    final static String PROJECTS_ENDPOINT = "https://api.modrinth.com/v2/projects";
    final static String PROJECT_VERSION_ENDPOINT_EXTENSION = "/version";
    final static String GAME_VERSIONS_ENDPOINT = "https://api.modrinth.com/v2/tag/game_version";
    final static String LOADERS_ENDPOINT = "https://api.modrinth.com/v2/tag/loader";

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
            StringBuilder sb = new StringBuilder("{\"algorithm\": \"sha512\", \"hashes\": [");
            boolean isFirst = true;
            for (String hash : hashes) {
                if (!isFirst) sb.append(", ");
                sb.append('"').append(hash).append('"');
                isFirst = false;
            }
            sb.append("]}");

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(VERSION_FILES_ENDPOINT))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(sb.toString()))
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
     * Gets versions from their IDs or slugs.
     * @param idsAndOrSlugs The IDs or slugs of the versions to get.
     * @return The versions.
     * @throws IOException If the request fails.
     */
    static JSONArray getVersionsFromIdsAndOrSlugs(String[] idsAndOrSlugs) throws IOException {
        StringBuilder sb = new StringBuilder(VERSIONS_ENDPOINT);
        sb.append("?ids=%5B");
        boolean isFirst = true;
        for (String idAndOrSlug : idsAndOrSlugs) {
            if (!isFirst) sb.append("%2C");
            sb.append("%22").append(idAndOrSlug).append("%22");
            isFirst = false;
        }
        sb.append("%5D");
        return new JSONArray(new JSONTokener(URI.create(sb.toString())
                .toURL()
                .openStream()));
    }

    /**
     * Gets projects from their IDs or slugs.
     * @param idsAndOrSlugs The IDs or slugs of the projects to get.
     * @return The projects.
     * @throws IOException If the request fails.
     */
    static JSONArray getProjectsFromIdsAndOrSlugs(String[] idsAndOrSlugs) throws IOException {
        StringBuilder sb = new StringBuilder(PROJECTS_ENDPOINT);
        sb.append("?ids=%5B");
        boolean isFirst = true;
        for (String idAndOrSlug : idsAndOrSlugs) {
            if (!isFirst) sb.append("%2C");
            sb.append("%22").append(idAndOrSlug).append("%22");
            isFirst = false;
        }
        sb.append("%5D");
        return new JSONArray(new JSONTokener(URI.create(sb.toString())
                .toURL()
                .openStream()));
    }

    /**
     * Gets projects from their IDs or slugs.
     * @param projectIdOrSlug The ID or slug of the project to get versions of.
     * @param loader The loader to get versions for.
     * @param version The version to get versions for.
     * @return The compatible versions.
     * @throws IOException If the request fails.
     */
    static JSONArray getCompatibleVersions(String projectIdOrSlug, String loader, String version) throws IOException {
        String sb = PROJECT_ENDPOINT + projectIdOrSlug + PROJECT_VERSION_ENDPOINT_EXTENSION +
                "?loaders=%5B%22" + loader + "%22%5D" +
                "&game_versions=%5B%22" + version + "%22%5D";
        return new JSONArray(new JSONTokener(URI.create(sb)
                .toURL()
                .openStream()));
    }

    /**
     * Gets all available _game_ versions excluding snapshots.
     *
     * @return All available _game_ versions.
     */
    public static Queue<String> getGameVersions() {
        Queue<String> gameVersions = new Queue<>();
        try {
            JSONArray array = new JSONArray(new JSONTokener(URI.create(GAME_VERSIONS_ENDPOINT)
                    .toURL()
                    .openStream()));

            for (int i = 0; i < array.length(); ++i) {
                JSONObject obj = array.getJSONObject(i);
                if (obj.getString("version_type").equals("snapshot"))
                    continue;
                gameVersions.enqueue(obj.getString("version"));
            }
        } catch (IOException e) {
            System.err.println("failed to get game versions" + e);
        }
        return gameVersions;
    }

    /**
     * Gets all available mod loaders.
     *
     * @return All available mod loaders.
     */
    public static Queue<String> getLoaders() {
        Queue<String> loaders = new Queue<>();
        try {
            JSONArray array = new JSONArray(new JSONTokener(URI.create(LOADERS_ENDPOINT)
                    .toURL()
                    .openStream()));

            for (int i = 0; i < array.length(); ++i) {
                JSONObject obj = array.getJSONObject(i);
                JSONArray supportedProjectTypes = obj.getJSONArray("supported_project_types");
                boolean isModLoader = false;
                for (int j = 0; j < supportedProjectTypes.length(); ++j)
                    if (supportedProjectTypes.get(j).equals("mod"))
                        isModLoader = true;

                if (isModLoader)
                    loaders.enqueue(obj.getString("name"));
            }
        } catch (IOException e) {
            System.err.println("failed to get loaders" + e);
        }
        return loaders;
    }
}