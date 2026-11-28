package modrinth;

import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.IOException;
import java.net.URI;
import java.net.URL;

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
    static String VERSION_ENDPOINT = "https://api.modrinth.com/v2/version/";
    static String PROJECT_ENDPOINT = "https://api.modrinth.com/v2/project/";

    /**
     * Gets a version from its hash.
     * @param hash The hash of the version to get.
     * @return The version.
     * @throws IOException If the request fails.
     */
    static JSONObject getVersionFromHash(String hash) throws IOException {
        return makeRequest(URI.create(VERSION_FILE_ENDPOINT + hash).toURL());
    }

    /**
     * Gets a version from its ID.
     * @param id The ID of the version to get.
     * @return The version.
     * @throws IOException If the request fails.
     */
    static JSONObject getVersionFromId(String id) throws IOException {
        return makeRequest(URI.create(VERSION_ENDPOINT + id).toURL());
    }

    /**
     * Gets a project from its ID or slug.
     * @param idOrSlug The ID or slug of the project to get.
     * @return The project.
     * @throws IOException If the request fails.
     */
    static JSONObject getProjectFromIdOrSlug(String idOrSlug) throws IOException {
        return makeRequest(URI.create(PROJECT_ENDPOINT + idOrSlug).toURL());
    }

    /**
     * Makes an HTTP request and interprets the results as JSON.
     * @param url The URL to make the request to.
     * @return The response.
     * @throws IOException If the request fails.
     */
    private static JSONObject makeRequest(URL url) throws IOException {
        return new JSONObject(new JSONTokener(url.openStream()));
    }
}
