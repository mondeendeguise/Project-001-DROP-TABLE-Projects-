package modrinth;

import edu.princeton.cs.algs4.ST;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.ImageData;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Arrays;
import java.util.stream.IntStream;

/**
 * A project as defined by the Modrinth API.
 *
 * @author Thaddeus Schelp
 */
public class Project implements Comparable<Project> {
    /**
     * The Type of a {@code Project}
     */
    public enum Type {
        MOD,
        MODPACK,
        RESOURCEPACK,
        SHADER
    }

    /**
     * The monetization status of a {@code Project}
     */
    public enum Monetization {
        MONETIZED,
        DEMONETIZED,
        FORCE_DEMONETIZED
    }

    /**
     * The License of a {@code Project}
     * @param id The ID of the license
     * @param name The name of the license
     * @param url The URL of the license
     */
    public record License (String id, String name, URL url) {}

    /// The ID of the project, encoded as a base62
    final public String id;
    /// The ID of the team that has ownership of this project
    final public String team;
    /// The title or name of the project
    final public String title;
    /// A short sentence summarizing the project, no more than a sentence or two.
    final public String description;
    /// A long form description of the project
    final public String body;
    /// The status of the project
    final public Modrinth.Status status;
    /// The project type of the project
    final public Type type;
    /// A list of all the categories that the project has.
    final public String[] categories;
    /// All the environments that versions of this project support. Not in any particular order, we recommend using the
    /// environment information on a version instead. For an explanation of each environment, see the blog post
    /// [here](https://modrinth.com/news/article/new-environments/#new-system)
    final public Modrinth.Environment[] environment;
    /// A list of all of the game versions supported by the project
    final public String[] gameVersions;
    /// A list of all of the loaders supported by the project. These vary based on project type.
    final public String[] loaders;
    /// A list of the version IDs of the project
    final public String[] versions;
    /// The license of the project
    final public License license;
    /// The date the project was created
    final public String dateCreated;
    /// The date the latest version of the project was created
    final public String dateUpdated;
    /// The total number of downloads of the project
    final public int downloadCount;
    /// The total number of users following the project
    final public int followerCount;
    /// A list of images that have been uploaded to the project’s gallery
    final public ImageData[] gallery;
    /// The ID of the moderation thread associated with this project
    final public String thread_id;
    /// The monetization status of the project
    final public Monetization monetization;
    public String thread_id;
    /// The monetization status of the project
    public Monetization monetization;
    /// The slug of a project, used for vanity URLs. Regex: ^[\w!@$()`.+,"\-']{3,64}$
    final public String slug;
    /// The ID of the organization that owns this project
    final public String organization;
    /// The requested status when submitting for review or scheduling the project for release.
    /// Approved status refers to “Public” visibility.
    public Modrinth.Status requested;
    /// The date the project was first published
    final public String datePublished;
    /// The date the project’s status was submitted to moderators for review
    final public String dateQueuedForReview;
    /// The project’s icon
    public ImageData icon;
    /// The RGB color of the project, automatically generated from the project icon
    final public Color color;
    /// An optional link to where to submit bugs or issues with the project
    public URL issues;
    /// An optional link to the source code of the project
    public URL source;
    /// An optional link to the project’s wiki page or other relevant information
    public URL wiki;
    /// An optional invite link to the project’s discord.
    public URL discord;
    /// A list of donation links for the project
    public URL[] donations;

    /**
     * Builds the project from a matching JSON object.
     * @param obj The JSON object to build the project from. Must match the schema defined
     *            <a href="https://docs.modrinth.com/api/operations/getproject/">here</a>
     */
    public Project(JSONObject obj) {
        id = obj.getString("id");
        team = obj.getString("team");
        title = obj.getString("title");
        description = obj.getString("description");
        body = obj.getString("body");
        status = Modrinth.Status.valueOf(obj.getString("status").toUpperCase());
        type = Type.valueOf(obj.getString("project_type").toUpperCase());
        JSONArray categoriesArr = obj.getJSONArray("categories");
        JSONArray additionalCategoriesArr = obj.getJSONArray("additional_categories");
        categories = new String[categoriesArr.length() + additionalCategoriesArr.length()];
        for (int i = 0; i < categoriesArr.length(); ++i)
            categories[i] = categoriesArr.get(i).toString();
        for (int i = 0; i < additionalCategoriesArr.length(); ++i)
            categories[i + categoriesArr.length()] = additionalCategoriesArr.get(i).toString();
        JSONArray environmentArr = obj.getJSONArray("environment");
        environment = new Modrinth.Environment[environmentArr.length()];
        for (int i = 0; i < environmentArr.length(); ++i)
            environment[i] = Modrinth.Environment.valueOf(environmentArr.get(i).toString().toUpperCase());
        gameVersions = obj.getJSONArray("game_versions").toList().toArray(String[]::new);
        loaders = obj.getJSONArray("loaders").toList().toArray(String[]::new);
        versions = obj.getJSONArray("versions").toList().toArray(String[]::new);
        JSONObject licenseObj = obj.getJSONObject("license");
        URL url = null;
        try {
            String str = licenseObj.optString("url");
            if (str != null && !str.isEmpty()) url = URI.create(str).toURL();
        } catch (MalformedURLException _) {}
        license = new License(licenseObj.getString("id"), licenseObj.getString("name"), url);
        dateCreated = obj.getString("published");
        dateUpdated = obj.getString("updated");
        downloadCount = obj.getInt("downloads");
        followerCount = obj.getInt("followers");
        JSONArray galleryJson = obj.getJSONArray("gallery");
        gallery = new ImageData[galleryJson.length()];
        for (int i = 0; i < galleryJson.length(); i++) {
            String iconUrlString = galleryJson.getJSONObject(i).getString("url");
            try {
                gallery[i] = new ImageData(URI.create(iconUrlString).toURL().openStream());
            } catch (IOException _) {}
        }
        thread_id = obj.getString("thread_id");
        monetization = Monetization.valueOf(obj.getString("monetization_status").toUpperCase());
        slug = obj.optString("slug");
        organization = obj.optString("organization");
        String requestedStatusString = obj.optString("requested_status");
        if (requestedStatusString != null && !requestedStatusString.isEmpty())
            requested = Modrinth.Status.valueOf(requestedStatusString.toUpperCase());
        datePublished = obj.optString("approved");
        dateQueuedForReview = obj.optString("queued");
        icon = null;
        String iconUrlString = obj.optString("icon_url");
        if (iconUrlString != null && !iconUrlString.isEmpty()) {
            try {
                icon = new ImageData(URI.create(iconUrlString).toURL().openStream()).scaledTo(50, 50);
            } catch (IOException _) {}
        }
        int colorInt = obj.optInt("color");
        int r = ((colorInt >> 16) & 0xff);
        int g = ((colorInt >>  8) & 0xff);
        int b = ((colorInt      ) & 0xff);
        int a = ((colorInt >> 24) & 0xff);
        color = new Color(r, g, b, a);
        try {
            String issuesString = obj.optString("issues");
            if (issuesString != null && !issuesString.isEmpty()) issues = URI.create(issuesString).toURL();
        } catch (MalformedURLException _) {}
        try {
            String sourceString = obj.optString("source_url");
            if (sourceString != null && !sourceString.isEmpty()) source = URI.create(sourceString).toURL();
        } catch (MalformedURLException _) {}
        try {
            String wikiString = obj.optString("wiki_url");
            if (wikiString != null && !wikiString.isEmpty()) wiki = URI.create(wikiString).toURL();
        } catch (MalformedURLException _) {}
        try {
            String discordString = obj.optString("discord_url");
            if (discordString != null && !discordString.isEmpty()) discord = URI.create(discordString).toURL();
        } catch (MalformedURLException _) {}
        JSONArray arr = obj.optJSONArray("donations_url");
        if (arr != null) {
            String[] donationsStrings = arr.toList().toArray(String[]::new);
            donations = new URL[donationsStrings.length];
            Arrays.setAll(donations, i -> {
                try {
                    return URI.create(donationsStrings[i]).toURL();
                } catch (MalformedURLException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    /**
     * Retrieves all versions of this project that are compatible with the specified loader and version.
     * @param loader The loader to filter with.
     * @param version The version to filter with.
     * @return An array of compatible versions.
     */
    public Version[] getAllCompatibleVersions(String loader, String version) {
        try {
            JSONArray array = Modrinth.getCompatibleVersions(this.id, loader, version);
            Version[] versions = new Version[array.length()];
            for (int i = 0; i < array.length(); i++)
                versions[i] = new Version(array.getJSONObject(i));
            return versions;
        } catch (IOException _) {
            return new Version[0];
        }
    }

    /**
     * Retrieves Modrinth projects matching the specified project IDs, slugs, or a mixture of both.
     * If the request fails, an empty array is returned.
     * @param idsAndOrSlugs The project IDs and/or slugs to retrieve.
     * @return An array of matching Project objects, or an empty array if the request fails.
     */
    public static Project[] fromIdsAndOrSlugs(String[] idsAndOrSlugs) {
        idsAndOrSlugs = Arrays.stream(idsAndOrSlugs)
                .distinct().toArray(String[]::new);
        JSONArray array;
        try {
            array = Modrinth.getProjectsFromIdsAndOrSlugs(
                    idsAndOrSlugs
            );
        } catch (IOException _) {
            return new Project[0];
        }

        Project[] projects = new Project[array.length()];
        IntStream.range(0, array.length()).parallel().forEach(i -> projects[i] = new Project(array.getJSONObject(i)));

        ST<String, Project> st = new ST<>();
        for (Project project : projects)
            st.put(project.id, project);
        int i = 0;
        for (String idAndOrSlug : idsAndOrSlugs) {
            Project project = st.get(idAndOrSlug);
            if (project != null) projects[i++] = project;
        }
        return projects;
    }

    @Override
    public String toString() {
        return title;
    }

    @Override
    public int compareTo(Project o) {
        return this.id.compareTo(o.id);
    }
}
