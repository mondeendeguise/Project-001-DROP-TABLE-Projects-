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
    private Button pathSelectChoice;
    private Button pathSelectOpen;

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

        pathSelectChoice = new Button(pathArea, SWT.PUSH|SWT.CENTER);
        pathSelectChoice.setText("Choose Directory");
        pathSelectChoice.addSelectionListener(new PathSelectionChoiceListener());
        gridData = new GridData(SWT.CENTER, SWT.CENTER, false, true);
//        gridData.widthHint = 30;
        pathSelectChoice.setLayoutData(gridData);
        pathSelectChoice.pack();

        pathSelectOpen = new Button(pathArea, SWT.PUSH|SWT.CENTER);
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

    /**
     * Populates the mods area with mod cards.
     */
    private void populateMods() {
        for (int i = 0; i < versions.length; ++i) {
            ModCard card = new ModCard(modsArea, SWT.NONE, display, versions[i], projects[i]);
            card.pack();
        }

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
                List<Path> paths = files.toList();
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