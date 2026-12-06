package modrinth;

import org.json.JSONObject;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;

/**
 * A file as defined by the Modrinth API.
 *
 * @author Thaddeus Schelp
 */
public class File {
    /**
     * The type of file.
     */
    public enum Type {
        REQUIRED_RESOURCE_PACK,
        OPTIONAL_RESOURCE_PACK,
        SOURCES_JAR,
        DEV_JAR,
        JAVADOC_JAR,
        UNKNOWN,
        SIGNATURE,
        NULLABLE
    }

    final public String id;
    /// The SHA-512 hash of the file.
    final public String hash;
    /// A direct link to the file
    public URL url;
    /// The name of the file
    final public String filename;
    /// Whether this file is the primary one for its version. Only a maximum of one file per version will have this set
    /// to true. If there are not any primary files, it can be inferred that the first file is the primary one.
    final public boolean primary;
    /// The size of the file in bytes
    final public int size;
    public Type type;

    /**
     * Creates a new File object from a JSON object.
     * @param obj The JSON object to create the File object from.
     */
    public File(JSONObject obj) {
        id = obj.optString("id");
        hash = obj.getJSONObject("hashes").getString("sha512");
        try {
            url = URI.create(obj.getString("url")).toURL();
        } catch (MalformedURLException _) {}
        filename = obj.getString("filename");
        primary = obj.getBoolean("primary");
        size = obj.getInt("size");
        String typeString = obj.optString("file_type");
        if (typeString != null && !typeString.isEmpty()) type = Type.valueOf(typeString.toUpperCase());
    }
}
