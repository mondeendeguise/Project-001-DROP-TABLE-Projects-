package modrinth;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Objects;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A specific version of a Modrinth project
 *
 * @author Thaddeus Schelp
 */
public class Version {
    /**
     * A dependency that a verison has on something else
     */
    public static class Dependency {
        /**
         * The type of dependency that this version has
         */
        public enum Type {
            REQUIRED,
            OPTIONAL,
            INCOMPATIBLE,
            EMBEDDED
        }

        /// The ID of the version that this version depends on
        public String versionId;
        /// The ID of the project that this version depends on
        public String projectId;
        /// The file name of the dependency, mostly used for showing external dependencies on modpacks
        public String filename;
        /// The type of dependency that this version has
        public Type type;

        public Dependency(JSONObject obj) {
            versionId = obj.optString("version_id");
            projectId = obj.optString("project_id");
            filename = obj.optString("file_name");
            type = Type.valueOf(obj.getString("dependency_type").toUpperCase());
        }
    }

    public enum Type {
        RELEASE,
        BETA,
        ALPHA,
    }

    /// The name of this version
    public String name;
    /// The version number. Ideally will follow semantic versioning
    public String number;
    /// The changelog for this version
    public String changelog;
    /// A list of specific versions of projects that this version depends on
    public Dependency[] dependencies;
    /// A list of versions of Minecraft that this version supports
    public String[] gameVersions;
    /// The release channel for this version
    public Type type;
    /// The mod loaders that this version supports. In case of resource packs, use “minecraft”
    public String[] loaders;
    /// Whether the version is featured or not
    public boolean featured;
    public Modrinth.Status status;
    /// The ID of the version, encoded as a base62 string
    public String id;
    /// The ID of the project this version is for
    public String projectId;
    /// The ID of the author who published this version
    public String authorId;
    public String publishDate;
    /// The number of times this version has been downloaded
    public int downloadCount;
    /// The environment a project or version supports. For an explanation of each environment, see the blog post
    /// [here](https://modrinth.com/news/article/new-environments/#new-system)
    public Modrinth.Environment environment;
    /// A list of files available for download for this version
    public modrinth.File[] files;

    /**
     * Builds the version from a matching JSON object.
     * @param obj The JSON object to build the version from. Must match the schema defined
     *            <a href="https://docs.modrinth.com/api/operations/getversion/">here</a>
     */
    public Version(JSONObject obj) {
        id = obj.getString("id");
        projectId = obj.getString("project_id");
        authorId = obj.getString("author_id");
        publishDate = obj.getString("date_published");
        downloadCount = obj.getInt("downloads");
        number = obj.getString("version_number");
        environment = Modrinth.Environment.valueOf(obj.getString("environment").toUpperCase());

        name = obj.optString("name");
        changelog = obj.optString("changelog");
        String typeString = obj.optString("version_type");
        if (typeString != null && !typeString.isEmpty()) type = Type.valueOf(typeString.toUpperCase());
        featured = obj.optBoolean("featured");
        String statusString = obj.getString("status");
        if (statusString != null && !statusString.isEmpty()) status = Modrinth.Status.valueOf(statusString.toUpperCase());
        JSONArray arr = obj.optJSONArray("game_versions");
        if (arr != null) gameVersions = arr.toList().toArray(String[]::new);
        arr = obj.optJSONArray("loaders");
        if (arr != null) loaders = arr.toList().toArray(String[]::new);
        final JSONArray fileArray = obj.optJSONArray("files");
        if (fileArray != null) files = IntStream.range(0, fileArray.length())
                .mapToObj(i -> new modrinth.File(fileArray.getJSONObject(i)))
                .toArray(modrinth.File[]::new);
        final JSONArray dependencyArray = obj.optJSONArray("dependencies");
        if (dependencyArray != null) dependencies = IntStream.range(0, dependencyArray.length())
                .mapToObj(i -> new Dependency(dependencyArray.getJSONObject(i)))
                .toArray(Dependency[]::new);
    }

    /**
     * Builds the version from a path to a mod file.
     * @param path The path to the mod file.
     */
    public Version(String path) {
        JSONObject obj = null;
        try (InputStream in = Files.newInputStream(Path.of(path))) {
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            byte[] buffer = new byte[8192];
            for (int n; (n = in.read(buffer)) != -1; )
                digest.update(buffer, 0, n);
            obj = Modrinth.getVersionFromHash(HexFormat.of().formatHex(digest.digest()));
        } catch (IOException | NoSuchAlgorithmException _) {}
        assert obj != null;
        this(obj);
    }

    /**
     * Fetches the versions of the files at the given paths.
     * @param paths The array of paths to the files to fetch the version of.
     * @return The versions of the files at the given paths.
     */
    public static Version[] fromFiles(List<Path> paths) {
        String[] hashes = new String[paths.size()];
        for (int i = 0; i < paths.size(); ++i) {
            try (InputStream in = Files.newInputStream(paths.get(i))) {
                MessageDigest digest = MessageDigest.getInstance("SHA-512");
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) != -1; )
                    digest.update(buffer, 0, n);
                hashes[i] = HexFormat.of().formatHex(digest.digest());
            } catch (IOException | NoSuchAlgorithmException _) {}
        }
        JSONObject obj;
        try {
            obj = Modrinth.getVersionsFromHashes(hashes);
        } catch (IOException _) {
            return new Version[0];
        }
        Version[] versions = new Version[hashes.length];
        int i = 0;
        for (String hash : hashes) {
            JSONObject versionObj = obj.optJSONObject(hash);
            if (versionObj == null) continue;
            versions[i++] = new Version(obj.getJSONObject(hash));
        }
        versions = Arrays.copyOf(versions, i);
        return versions;
    }

    /**
     * Gets the project this version belongs to.
     * @return The project this version belongs to.
     */
    public Project getProject() {
        try {
            return new Project(Modrinth.getProjectFromIdOrSlug(projectId));
        } catch (IOException _) {}
        return null;
    }
}