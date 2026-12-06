import edu.princeton.cs.algs4.*;
import modrinth.Modrinth;
import modrinth.Project;
import modrinth.Version;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.DirectoryDialog;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Main class for the dependency resolver.
 *
 * @author Ash Bullock
 */
public class Main {
    public Version[] versions;
    public Project[] projects;
    private ModCard[] modCards;
    private IssueCard[] issueCards;

    private final Queue<String> gameVersions = Modrinth.getGameVersions();
    private final Queue<String> loaders = Modrinth.getLoaders();

    public final Display display = new Display();
    private final Shell shell = new Shell(display);

    public Group modsArea;
    private ScrolledComposite modsScroller;
    public Group issuesArea;
    private ScrolledComposite issuesScroller;

    private Text pathSelectText;
    private Combo versionSelect;
    private Combo loaderSelect;

    private final AppData data = new AppData();

    /**
     * Gets the default Minecraft installation path.
     * @return The default Minecraft installation path.
     */
    private static String getDefaultMinecraftInstallation() {
        final String OS = System.getProperty("os.name");
        if (OS.contains("Windows")) {
            return System.getenv("appdata") + "\\.minecraft";
        } else {
            return System.getProperty("user.home") + "/.minecraft";
        }
    }

    /**
     * Main client. Handles the application's logic and GUI.
     */
    void main() {
        data.minecraftDirectory = new File(getDefaultMinecraftInstallation());
        data.main = this;

        GridLayout appLayout;
        GridLayout contextLayout;
        GridLayout modsLayout;
        GridLayout issuesLayout;

        Group contextArea;

        GridData gridData;

        shell.setText("Project 001\"); DROP TABLE Projects;");

        appLayout = new GridLayout();
        appLayout.numColumns = 1;
        shell.setLayout(appLayout);

        // Context

        contextLayout = new GridLayout();
        contextLayout.numColumns = 4;
        contextArea = new Group(shell, SWT.SHADOW_ETCHED_OUT);
        contextArea.setLayout(contextLayout);
        gridData = new GridData(SWT.FILL, SWT.BEGINNING, true, false);
        contextArea.setLayoutData(gridData);

        GridLayout pathLayout = new GridLayout();
        pathLayout.numColumns = 4;
        Composite pathArea = new Composite(contextArea, SWT.NONE);
        pathArea.setLayout(pathLayout);
        gridData = new GridData(SWT.FILL, SWT.BEGINNING, true, true);
        gridData.horizontalSpan = 4;
        pathArea.setLayoutData(gridData);

        Label pathSelectLabel = new Label(pathArea, SWT.LEFT);
        pathSelectLabel.setText("Path:");
        gridData = new GridData(SWT.BEGINNING, SWT.CENTER, false, false);
        pathSelectLabel.setLayoutData(gridData);
        pathSelectLabel.pack();

        pathSelectText = new Text(pathArea, SWT.LEFT);
        if (Files.exists(data.minecraftDirectory.toPath())) pathSelectText.setText(data.minecraftDirectory.toString());
        else pathSelectText.setMessage(data.minecraftDirectory.toString());
        gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
        pathSelectText.setLayoutData(gridData);
        pathSelectText.pack();

        Button pathSelectChoice = new Button(pathArea, SWT.PUSH | SWT.CENTER);
        pathSelectChoice.setText("Choose Directory");
        pathSelectChoice.addSelectionListener(new PathSelectionChoiceListener());
        gridData = new GridData(SWT.CENTER, SWT.CENTER, false, true);
        pathSelectChoice.setLayoutData(gridData);
        pathSelectChoice.pack();

        Button pathSelectOpen = new Button(pathArea, SWT.PUSH | SWT.CENTER);
        pathSelectOpen.setText("Start");
        pathSelectOpen.addSelectionListener(new PathSelectionGoListener());
        gridData = new GridData(SWT.CENTER, SWT.CENTER, false, false);
        gridData.widthHint = 50;
        pathSelectOpen.setLayoutData(gridData);
        pathSelectOpen.pack();

        pathArea.pack();

        Label versionSelectLabel = new Label(contextArea, SWT.LEFT);
        versionSelectLabel.setText("Version:");
        gridData = new GridData(SWT.BEGINNING, SWT.CENTER, false, false);
        versionSelectLabel.setLayoutData(gridData);
        versionSelectLabel.pack();

        versionSelect = new Combo(contextArea, SWT.DROP_DOWN);
        gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
        versionSelect.setLayoutData(gridData);
        versionSelect.pack();

        for (String version : gameVersions) {
            versionSelect.add(version);
        }

        Label loaderSelectLabel = new Label(contextArea, SWT.LEFT);
        loaderSelectLabel.setText("Loader:");
        gridData = new GridData(SWT.BEGINNING, SWT.CENTER, false, false);
        loaderSelectLabel.setLayoutData(gridData);
        loaderSelectLabel.pack();

        loaderSelect = new Combo(contextArea, SWT.DROP_DOWN);
        gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
        loaderSelect.setLayoutData(gridData);
        loaderSelect.pack();

        for (String loader : loaders) {
            loaderSelect.add(loader);
        }

        // Mods
        modsLayout = new GridLayout();
        gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
        modsScroller = new ScrolledComposite(shell, SWT.V_SCROLL);
        modsScroller.setLayout(modsLayout);
        modsScroller.setLayoutData(gridData);
        modsArea = new Group(modsScroller, SWT.SHADOW_ETCHED_OUT);
        modsArea.setLayout(modsLayout);
        modsArea.setLayoutData(gridData);
        modsScroller.setContent(modsArea);
        modsScroller.setExpandHorizontal(true);
        modsScroller.setExpandVertical(true);
        modsScroller.setMinSize(modsArea.computeSize(SWT.DEFAULT, SWT.DEFAULT));

        Label modsLabel = new Label(modsArea, SWT.LEFT);
        modsLabel.setText("Mods");
        modsLabel.pack();

        // Issues
        issuesLayout = new GridLayout();
        gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
        issuesScroller = new ScrolledComposite(shell, SWT.V_SCROLL);
        issuesScroller.setLayout(issuesLayout);
        issuesScroller.setLayoutData(gridData);
        issuesArea = new Group(issuesScroller, SWT.NONE);
        issuesArea.setLayout(issuesLayout);
        issuesArea.setLayoutData(gridData);
        issuesScroller.setContent(issuesArea);
        issuesScroller.setExpandHorizontal(true);
        issuesScroller.setExpandVertical(true);
        issuesScroller.setMinSize(issuesArea.computeSize(SWT.DEFAULT, SWT.DEFAULT));

        Label issuesLabel = new Label(issuesArea, SWT.LEFT);
        issuesLabel.setText("Issues");
        issuesLabel.pack();

        contextArea.pack();
        modsArea.pack();
        issuesArea.pack();
        shell.pack();
        shell.open();

        while (!shell.isDisposed()) {
            if (!display.readAndDispatch()) display.sleep();
        }

        display.dispose();
    }

    record Dep(Project project, Version version) {}

    public void updateModList() {
        if (modCards != null)
            for (ModCard card : modCards)
                if (card != null)
                    card.dispose();
        modCards = new ModCard[versions.length];
        for (int i = 0; i < versions.length; ++i) {
            modCards[i] = new ModCard(modsArea, SWT.NONE, display, versions[i], projects[i]);
            modCards[i].pack();
        }
        modsArea.layout();
        modsScroller.setContent(modsArea);
        modsScroller.setExpandHorizontal(true);
        modsScroller.setExpandVertical(true);
        modsScroller.setMinSize(modsArea.computeSize(SWT.DEFAULT, SWT.DEFAULT));
    }

    /**
     * Populates the mods area with mod cards.
     */
    public void populateMods() {
        updateModList();

        // Find missing dependencies
        Queue<Dep> dependencyQueue = new Queue<>();
        for (int i = 0; i < versions.length; ++i)
            dependencyQueue.enqueue(new Dep(projects[i], versions[i]));
        ST<String, Version> versionSt = new ST<>();
        ST<String, Project> projectSt = new ST<>();
        ST<Project, TreeSet<Version>> projectToVersions = new ST<>();
        ST<String, Integer> idToIndex = new ST<>();
        List<String> indexToId = new ArrayList<>();
        indexToId.add("ROOT");
        idToIndex.put("ROOT", 0);
        int id = 0;  // ROOT = 0;
        while (!dependencyQueue.isEmpty()) {
            List<Version.Dependency> dependencies = new ArrayList<>();
            while(!dependencyQueue.isEmpty()) {
                Dep dependency = dependencyQueue.dequeue();
                // Add this project to the graph.
                if (projectSt.contains(dependency.project.id)) continue;
                projectSt.put(dependency.project.id, dependency.project);

                // Add this the specific version or all compatible versions to the graph.
                if (dependency.version != null) {
                    TreeSet<Version> projectVersions = projectToVersions.get(dependency.project);
                    if (projectVersions == null)
                        projectToVersions.put(dependency.project, new TreeSet<>(Arrays.stream(new Version[]{dependency.version}).toList()));
                    else
                        if (projectVersions.contains(dependency.version)) continue;
                        else projectVersions.add(dependency.version);
                    versionSt.put(dependency.version.id, dependency.version);
                    idToIndex.put(dependency.version.id, ++id);
                    indexToId.add(dependency.version.id);
                    dependencies.addAll(Arrays.stream(dependency.version.dependencies).toList());
                }
                else {
                    if (projectToVersions.contains(dependency.project)) continue;
                    TreeSet<Version> projectVersions = new TreeSet<>(Arrays.stream(dependency.project.getAllCompatibleVersions(loaderSelect.getText(), versionSelect.getText())).toList());
                    projectToVersions.put(dependency.project, projectVersions);
                    for (Version version : projectVersions) {
                        versionSt.put(version.id, version);
                        idToIndex.put(version.id, ++id);
                        indexToId.add(version.id);
                        dependencies.addAll(Arrays.stream(version.dependencies).toList());
                    }
                }
            }
            // Get all new projects and versions
            List<String> versionIds = new ArrayList<>();
            List<String> projectIds = new ArrayList<>();
            for (Version.Dependency dependency : dependencies) {
                if (projectSt.contains(dependency.projectId)) continue;
                if (!dependency.versionId.isEmpty())
                    versionIds.add(dependency.versionId);
                projectIds.add(dependency.projectId);
            }
            Project[] newProjects = Project.fromIdsAndOrSlugs(projectIds.toArray(new String[0]));
            Version[] newVersions = Version.fromIdsAndOrSlugs(versionIds.toArray(new String[0]));

            // Generate new deps and add them to the queue
            ST<String, Project> newProjectSt = new ST<>();
            for (Project newProject : newProjects)
                newProjectSt.put(newProject.id, newProject);
            for (Version newVersion : newVersions)
                dependencyQueue.enqueue(new Dep(newProjectSt.get(newVersion.projectId), newVersion));
            for (Project newProject : newProjects)
                dependencyQueue.enqueue(new Dep(newProject, null));
        }

        // Build graph
        Digraph digraph = new Digraph(id + 1 + projectSt.size());
        for (Version version : versions)
            digraph.addEdge(0, idToIndex.get(version.id));
        for (String versionId : versionSt.keys()) {
            Version version = versionSt.get(versionId);
            for (Version.Dependency dependency : version.dependencies)
                for (Version dep : projectToVersions.get(projectSt.get(dependency.projectId)))
                    digraph.addEdge(idToIndex.get(version.id), idToIndex.get(dep.id));
        }
        int firstEndpoint = id + 1;
        for (String projectId : projectSt.keys()) {
            int endpoint = ++id;
            for (Version version : projectToVersions.get(projectSt.get(projectId))) {
                digraph.addEdge(idToIndex.get(version.id), endpoint);
            }
        }

        // Deduplicate and filter
        TreeSet<Version> missing = new TreeSet<>();
        BreadthFirstDirectedPaths bfdp = new BreadthFirstDirectedPaths(digraph, 0);
        for (Integer endpoint : IntStream.range(firstEndpoint, id + 1).toArray()) {
            for (Integer i : bfdp.pathTo(endpoint)) {
                if (i == 0 || i >= firstEndpoint) continue;
                Version version = versionSt.get(indexToId.get(i));
                if (Arrays.stream(versions).anyMatch(v -> Objects.equals(v.id, version.id))) continue;
                missing.add(version);
                break;
            }
        }

        // Resolve dependencies and build issue cards
        List<IssueCard> tmpIssueCards = new ArrayList<>();
        GridData gridData = new GridData(SWT.FILL, SWT.BEGINNING, true, false);
        gridData.minimumHeight = 100;
        for (String versionId : versionSt.keys()) {
            Version instigatingVersion = versionSt.get(versionId);
            Project instigatingProject = projectSt.get(instigatingVersion.projectId);
            for (Integer i : digraph.adj(idToIndex.get(versionId))) {
                if (i == 0 || i >= firstEndpoint) continue;
                Version offendingVersion = versionSt.get(indexToId.get(i));
                if (missing.contains(offendingVersion)) {
                    Project offendingProject = projectSt.get(offendingVersion.projectId);
                    IssueCard issueCard = new IssueCard(data, issuesArea, SWT.NONE, display, instigatingVersion, instigatingProject, offendingVersion, offendingProject);
                    issueCard.setLayoutData(gridData);
                    tmpIssueCards.add(issueCard);
                    missing.remove(offendingVersion);
                }
            }
        }

        if (issueCards != null)
            for (IssueCard card : issueCards)
                if (card != null)
                    card.dispose();
        issueCards = tmpIssueCards.toArray(new IssueCard[0]);
        for (IssueCard issueCard : issueCards)
            issueCard.pack();
        issuesArea.layout();
        issuesScroller.setContent(issuesArea);
        issuesScroller.setExpandHorizontal(true);
        issuesScroller.setExpandVertical(true);
        issuesScroller.setMinSize(issuesArea.computeSize(SWT.DEFAULT, SWT.DEFAULT));
    }

    /**
     * Handles the selection of a path in the path selection text entry.
     */
    private class PathSelectionChoiceListener implements SelectionListener {
        @Override
        public void widgetSelected(SelectionEvent selectionEvent) {
            DirectoryDialog fd = new DirectoryDialog(shell);
            fd.setFilterPath(data.minecraftDirectory.toString());
            String path = fd.open();
            if (path != null) {
                data.minecraftDirectory = new File(path);
                pathSelectText.setText(path);
            }
        }

        @Override
        public void widgetDefaultSelected(SelectionEvent selectionEvent) {
            // TODO: figure out what to put here
        }
    }

    /**
     * Handles the path when the open button is pressed.
     */
    private class PathSelectionGoListener implements SelectionListener {
        @Override
        public void widgetSelected(SelectionEvent selectionEvent) {
            if (pathSelectText.getText().isEmpty() || Files.notExists(Path.of(pathSelectText.getText()))) {
                pathSelectText.setText("");
                pathSelectText.setMessage("Path does not exist!");
                return;
            }

            data.minecraftDirectory = new File(pathSelectText.getText());

            Path modsPath = data.minecraftDirectory.toPath().resolve("mods");
            if (Files.notExists(modsPath)) {
                try {
                    Files.createDirectory(modsPath);
                } catch (IOException _) {}  // We have already guaranteed that the parent exists.
            }

            try (Stream<Path> files = Files.list(modsPath)) {
                List<Path> paths = files.toList().stream().filter(path -> path.getFileName().toString().endsWith(".jar")).toList();
                versions = Version.fromFiles(paths);
                String[] ids = new String[versions.length];
                for (int i = 0; i < versions.length; ++i) {
//                    if (versions[i] == null)
                    ids[i] = versions[i].projectId;
                }
                projects = Project.fromIdsAndOrSlugs(ids);
                populateMods();
            } catch (IOException e) {
                throw new RuntimeException(e); // TODO
            }
        }

        @Override
        public void widgetDefaultSelected(SelectionEvent selectionEvent) {
            // TODO: figure out what to put here
        }
    }
}