import modrinth.File;
import modrinth.Project;
import modrinth.Version;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.AutoscalingMode;
import org.eclipse.swt.graphics.Device;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;

/**
 * A card that displays information about an issue.
 *
 * @author Thaddeus Schelp
 */
public class IssueCard extends Composite {
    private static final ImageData DOWN_RIGHT_BENT_ARROW = new ImageData("res/DownRightBentArrow.png").scaledTo(50, 50);
    private static final ImageData TRASH_CAN = new ImageData("res/TrashCan.png").scaledTo(50, 50);
    private static final ImageData DOWNLOAD = new ImageData("res/Download.png").scaledTo(50, 50);

    final private AppData data;

    /**
     * Creates an issue card composite that displays the projects and versions involved in an issue.
     *
     * @param parent             the parent composite that contains this issue card
     * @param style              the SWT style flags to apply to this composite
     * @param device             the SWT device used to create images and retrieve system colors
     * @param instigatingVersion the version that caused or triggered the issue
     * @param instigatingProject the project that caused or triggered the issue
     * @param offendingVersion   the missing or conflicting version
     * @param offendingProject   the missing or conflicting project
     */
    IssueCard(AppData data,
              Composite parent,
              int style,
              Device device,
              Version instigatingVersion,
              Project instigatingProject,
              Version offendingVersion,
              Project offendingProject
    ) {
        super(parent, style);
        this.data = data;

        GridLayout layout = new GridLayout();
        layout.numColumns = 4;
        this.setLayout(layout);

        GridData gridData;

        Image instigatingIcon = new Image(device, instigatingProject.icon);
        Label instigatingIconLabel = new Label(this, SWT.None);
        instigatingIconLabel.setImage(instigatingIcon);
        instigatingIconLabel.setAutoscalingMode(AutoscalingMode.ENABLED);
        gridData = new GridData();
        gridData.heightHint = 50;
        gridData.widthHint = 50;
        gridData.verticalSpan = 2;
        instigatingIconLabel.setLayoutData(gridData);
        instigatingIconLabel.pack();

        Label modLabel = new Label(this, SWT.None);
        modLabel.setText(instigatingProject.title);
        gridData = new GridData();
        gridData.horizontalSpan = 2;
        modLabel.setLayoutData(gridData);
        modLabel.pack();

        Image trashCanIcon = new Image(device, TRASH_CAN);
        Button deleteButton = new Button(this, SWT.PUSH | SWT.CENTER);
        deleteButton.addSelectionListener(new DeleteButtonListener(instigatingVersion));
        deleteButton.setImage(trashCanIcon);
        deleteButton.setAutoscalingMode(AutoscalingMode.ENABLED);
        gridData = new GridData();
        gridData.heightHint = 50;
        gridData.widthHint = 50;
        gridData.grabExcessHorizontalSpace = true;
        gridData.horizontalAlignment = SWT.RIGHT;
        gridData.verticalSpan = 2;
        deleteButton.setLayoutData(gridData);
        deleteButton.pack();

        if (instigatingVersion.name != null) {
            Label versionLabel = new Label(this, SWT.None);
            versionLabel.setText(instigatingVersion.name);
            gridData = new GridData();
            gridData.horizontalSpan = 2;
            versionLabel.setLayoutData(gridData);
            versionLabel.setForeground(device.getSystemColor(SWT.COLOR_TITLE_INACTIVE_FOREGROUND));
            versionLabel.pack();
        }

        Image downLeftBentArrow = new Image(device, DOWN_RIGHT_BENT_ARROW);
        Label downLeftBentArrowIcon = new Label(this, SWT.None);
        downLeftBentArrowIcon.setImage(downLeftBentArrow);
        downLeftBentArrowIcon.setAutoscalingMode(AutoscalingMode.ENABLED);
        gridData = new GridData();
        gridData.heightHint = 50;
        gridData.widthHint = 50;
        gridData.verticalSpan = 2;
        downLeftBentArrowIcon.setLayoutData(gridData);
        downLeftBentArrowIcon.pack();

        Image offendingIcon = new Image(device, offendingProject.icon);
        Label offendingIconLabel = new Label(this, SWT.None);
        offendingIconLabel.setImage(offendingIcon);
        offendingIconLabel.setAutoscalingMode(AutoscalingMode.ENABLED);
        gridData = new GridData();
        gridData.heightHint = 50;
        gridData.widthHint = 50;
        gridData.verticalSpan = 2;
        offendingIconLabel.setLayoutData(gridData);
        offendingIconLabel.pack();

        Label offendingModLabel = new Label(this, SWT.None);
        offendingModLabel.setText(offendingProject.title);
        gridData = new GridData();
        offendingModLabel.setLayoutData(gridData);
        offendingModLabel.pack();

        Image downloadIcon = new Image(device, DOWNLOAD);
        Button downloadButton = new Button(this, SWT.PUSH | SWT.CENTER);
        downloadButton.addSelectionListener(new InstallButtonListener(offendingVersion, offendingProject));
        downloadButton.setImage(downloadIcon);
        downloadButton.setAutoscalingMode(AutoscalingMode.ENABLED);
        gridData = new GridData();
        gridData.heightHint = 50;
        gridData.widthHint = 50;
        gridData.grabExcessHorizontalSpace = true;
        gridData.horizontalAlignment = SWT.RIGHT;
        gridData.verticalSpan = 2;
        downloadButton.setLayoutData(gridData);
        downloadButton.pack();

        if (offendingVersion.name != null) {
            Label versionLabel = new Label(this, SWT.None);
            versionLabel.setText(offendingVersion.name);
            gridData = new GridData();
            versionLabel.setLayoutData(gridData);
            versionLabel.setForeground(device.getSystemColor(SWT.COLOR_TITLE_INACTIVE_FOREGROUND));
            versionLabel.pack();
        }
    }

    /**
     * Handles deleting offending versions when delete button is pressed.
     *
     * @author Thaddeus Schelp
     */
    private class DeleteButtonListener implements SelectionListener {
        final Version version;

        DeleteButtonListener(Version version) {
            this.version = version;
        }

        @Override
        public void widgetSelected(SelectionEvent selectionEvent) {
            Path mods = data.minecraftDirectory.toPath().resolve("mods");
            for (File modFile : version.files)
                mods.resolve(modFile.filename).toFile().renameTo(mods.resolve(modFile.filename + ".disabled").toFile());
            data.main.versions = Arrays.stream(data.main.versions).filter(v -> !Objects.equals(v.id, version.id)).toArray(Version[]::new);
            data.main.projects = Arrays.stream(data.main.projects).filter(p -> !Objects.equals(p.id, version.projectId)).toArray(Project[]::new);
            data.main.populateMods();
        }

        @Override
        public void widgetDefaultSelected(SelectionEvent selectionEvent) {

        }
    }

    /**
     * Handles installing dependent mods when install button is pressed.
     *
     * @author Thaddeus Schelp
     */
    private class InstallButtonListener implements SelectionListener {
        final Version version;
        final Project project;

        InstallButtonListener(Version version, Project project) {
            this.version = version;
            this.project = project;
        }

        @Override
        public void widgetSelected(SelectionEvent selectionEvent) {
            Path mods = data.minecraftDirectory.toPath().resolve("mods");
            for (File modFile : version.files) {
                if (!modFile.primary) continue;
                java.io.File potentialDisabledFile = new java.io.File(mods.resolve(modFile.filename) + ".disabled");
                if (potentialDisabledFile.exists())
                    potentialDisabledFile.renameTo(mods.resolve(modFile.filename).toFile());
                else
                    try(FileOutputStream fos = new FileOutputStream(mods.resolve(modFile.filename).toFile())) {
                        ReadableByteChannel rbc = Channels.newChannel(modFile.url.openStream());
                        fos.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);
                    } catch (IOException _) {}
                data.main.versions = Arrays.copyOf(data.main.versions, data.main.versions.length + 1);
                data.main.versions[data.main.versions.length - 1] = version;
                data.main.projects = Arrays.copyOf(data.main.projects, data.main.projects.length + 1);
                data.main.projects[data.main.projects.length - 1] = project;
                data.main.populateMods();
            }
        }

        @Override
        public void widgetDefaultSelected(SelectionEvent selectionEvent) {
        }
    }
}
