import edu.princeton.cs.algs4.*;
import modrinth.Project;
import modrinth.Version;

import org.eclipse.swt.SWT;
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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * Main class for the dependency resolver.
 *
 * @author Ash Bullock
 */
public class Main {
    private String minecraftInstallation = getDefaultMinecraftInstallation();

    private Version[] versions;
    private Project[] projects;

    private final Display display = new Display();
    private final Shell shell = new Shell(display);

    Group modsArea;
    Group issuesArea;

    private Text pathSelectText;
    private Combo versionSelect;
    private Combo loaderSelect;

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
        if (Files.exists(Path.of(minecraftInstallation))) pathSelectText.setText(minecraftInstallation);
        else pathSelectText.setMessage(minecraftInstallation);
        gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
//        gridData.widthHint = 350;
        pathSelectText.setLayoutData(gridData);
        pathSelectText.pack();

        Button pathSelectChoice = new Button(pathArea, SWT.PUSH | SWT.CENTER);
        pathSelectChoice.setText("Choose Directory");
        pathSelectChoice.addSelectionListener(new PathSelectionChoiceListener());
        gridData = new GridData(SWT.CENTER, SWT.CENTER, false, true);
//        gridData.widthHint = 30;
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

        Label loaderSelectLabel = new Label(contextArea, SWT.LEFT);
        loaderSelectLabel.setText("Loader:");
        gridData = new GridData(SWT.BEGINNING, SWT.CENTER, false, false);
        loaderSelectLabel.setLayoutData(gridData);
        loaderSelectLabel.pack();

        loaderSelect = new Combo(contextArea, SWT.DROP_DOWN);
        gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
        loaderSelect.setLayoutData(gridData);
        loaderSelect.pack();

        // Mods

        modsLayout = new GridLayout();
        modsArea = new Group(shell, SWT.SHADOW_ETCHED_OUT);
        modsArea.setLayout(modsLayout);
        gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
        modsArea.setLayoutData(gridData);

        Label modsLabel = new Label(modsArea, SWT.LEFT);
        modsLabel.setText("Mods");
        modsLabel.pack();

        // Issues

        issuesLayout = new GridLayout();
        issuesArea = new Group(shell, SWT.SHADOW_ETCHED_OUT);
        issuesArea.setLayout(issuesLayout);
        gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
        issuesArea.setLayoutData(gridData);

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

    /**
     * Populates the mods area with mod cards.
     */
    private void populateMods() {
        for (int i = 0; i < versions.length; ++i) {
            ModCard card = new ModCard(modsArea, SWT.NONE, display, versions[i], projects[i]);
            card.pack();
        }

        // Find missing dependencies
        Queue<Dep> dependencyQueue = new Queue<>();
        for (int i = 0; i < versions.length; ++i)
            dependencyQueue.enqueue(new Dep(projects[i], versions[i]));
        ST<String, Version> versionSt = new ST<>();
        ST<String, Project> projectSt = new ST<>();
        ST<String, Integer> idToIndex = new ST<>();
        List<String> indexToId = new ArrayList<>();
        int id = 0;  // ROOT = 0;
        while (!dependencyQueue.isEmpty()) {
            List<Version.Dependency> dependencies = new ArrayList<>();
            while(!dependencyQueue.isEmpty()) {
                Dep dependency = dependencyQueue.dequeue();
                // Add this project to the graph.
                if (projectSt.contains(dependency.project.id)) continue;
                projectSt.put(dependency.project.id, dependency.project);
                idToIndex.put(dependency.project.id, ++id);
                indexToId.add(dependency.project.id);

                // Add this the specific version or all compatible versions to the graph.
                if (dependency.version != null) {
                    versionSt.put(dependency.version.id, dependency.version);
                    idToIndex.put(dependency.version.id, ++id);
                    indexToId.add(dependency.version.id);
                    dependencies.addAll(Arrays.stream(dependency.version.dependencies).toList());
                }
                else {
                    for (Version version : dependency.project.getAllCompatibleVersions(loaderSelect.getText(), versionSelect.getText())) {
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

//        Digraph digraph = new Digraph(vertexCount);
//        for (String v : required.keys())
//            for (String dep : required.get(v))
//                digraph.addEdge(idToIndex.get(v), idToIndex.get(dep));
//
//        // Find missing dependencies
//        TopologicalX topological = new TopologicalX(digraph);
//        for (Integer i : topological.order())
//            if (missingDependenciesById.contains(indexToId.get(i)) && !versionsById.contains(indexToId.get(i)))
//                System.out.println(missingDependenciesById.get(indexToId.get(i)).projectId);

        IssueCard issueCard = new IssueCard(issuesArea, SWT.NONE, display, versions[0], projects[0], versions[1], projects[1]);
        GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
        issueCard.setLayoutData(gridData);
        issueCard.pack();
    }

    /**
     * Handles the selection of a path in the path selection text entry.
     */
    private class PathSelectionChoiceListener implements SelectionListener {
        @Override
        public void widgetSelected(SelectionEvent selectionEvent) {
            DirectoryDialog fd = new DirectoryDialog(shell);
            fd.setFilterPath(minecraftInstallation);
            String path = fd.open();
            if (path != null) {
                minecraftInstallation = path;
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

            Path modsPath = Path.of(pathSelectText.getText() + "/mods");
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