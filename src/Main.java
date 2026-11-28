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

public class Main {
    private String minecraftInstallation = getDefaultMinecraftInstallation();

    private final Display display = new Display();
    private final Shell shell = new Shell();

    private Text pathSelectText;
    private Button pathSelectChoice;
    private Button pathSelectOpen;

    private Combo versionSelect;
    private Combo loaderSelect;

    private static String getDefaultMinecraftInstallation() {
        final String OS = System.getProperty("os.name");
        if (OS.contains("Windows")) {
            return System.getenv("appdata") + "\\.minecraft";
        } else {
            return System.getProperty("user.home") + "/.minecraft";
        }
    }

    void main() {
        GridLayout appLayout;
        GridLayout contextLayout;
        GridLayout modsLayout;
        GridLayout issuesLayout;

        Group contextArea;
        Group modsArea;
        Group issuesArea;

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
        pathSelectText.setText(minecraftInstallation);
        gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
//        gridData.widthHint = 350;
        pathSelectText.setLayoutData(gridData);
        pathSelectText.pack();

        pathSelectChoice = new Button(pathArea, SWT.PUSH|SWT.CENTER);
        pathSelectChoice.setText("..");
        pathSelectChoice.addSelectionListener(new PathSelectionChoiceListener());
        gridData = new GridData(SWT.CENTER, SWT.CENTER, false, true);
        gridData.widthHint = 30;
        pathSelectChoice.setLayoutData(gridData);
        pathSelectChoice.pack();

        pathSelectOpen = new Button(pathArea, SWT.PUSH|SWT.CENTER);
        pathSelectOpen.setText("Open");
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

//        Version version = new Version("/home/thaddeus/Downloads/iris-fabric-1.11.7+mc26.3.jar");
//        Project project = version.getProject();
    }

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

    private class PathSelectionGoListener implements SelectionListener {

        @Override
        public void widgetSelected(SelectionEvent selectionEvent) {
            // TODO: We should probably explicitly check that each directory
            //       _is_ in fact a directory. I will worry about this later.
            if (Files.notExists(Path.of(minecraftInstallation))) {
                // TODO tasteful user error message
                return;
            }

            Path modsPath = Path.of(minecraftInstallation + "/mods");
            if (Files.notExists(modsPath)) {
                try {
                    Files.createDirectory(modsPath);
                } catch (IOException e) {
                    throw new RuntimeException(e); // TODO
                }
            }

            System.out.println("Open");
        }

        @Override
        public void widgetDefaultSelected(SelectionEvent selectionEvent) {
            // TODO: figure out what to put here
        }
    }
}